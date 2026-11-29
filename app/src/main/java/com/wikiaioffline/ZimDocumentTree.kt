package com.wikiaioffline

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.CancellationSignal
import android.os.OperationCanceledException
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

private val projection = arrayOf(
    Document.COLUMN_DOCUMENT_ID,
    Document.COLUMN_DISPLAY_NAME,
    Document.COLUMN_MIME_TYPE,
    Document.COLUMN_FLAGS
)

internal const val MAX_ZIM_FOLDER_DEPTH = 6
internal const val MAX_ZIM_FOLDER_DIRECTORIES = 256
internal const val MAX_ZIM_FOLDER_ENTRIES = 10_000
internal const val MAX_ZIM_FOLDER_FILES = 128

internal data class ZimTreeEntry(
    val id: String,
    val displayName: String,
    val directory: Boolean = false,
    val readable: Boolean = true
)

/**
 * Lista arquivos .zim da pasta autorizada e de até seis níveis de subpastas.
 * Inclui até 128 arquivos e consulta até 256 pastas e 10.000 entradas.
 * Ao exceder um limite, retorna um erro para evitar importar uma parte sem aviso.
 * Os URIs resultantes mantêm o prefixo da árvore concedida pelo seletor.
 */
internal suspend fun findZimDocuments(context: Context, tree: Uri): List<Uri> =
    withContext(Dispatchers.IO) {
        require(tree.scheme == ContentResolver.SCHEME_CONTENT && DocumentsContract.isTreeUri(tree)) {
            "Selecione uma pasta do aparelho."
        }
        val resolver = context.contentResolver
        suspendCancellableCoroutine { continuation ->
            val cancellation = CancellationSignal()
            continuation.invokeOnCancellation { cancellation.cancel() }
            val result = runCatching {
                val documents = scanZimTree(DocumentsContract.getTreeDocumentId(tree)) { directoryId, visit ->
                    continuation.context.ensureActive()
                    val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, directoryId)
                    try {
                        resolver.query(children, projection, null, null, null, cancellation)?.use { rows ->
                            val idColumn = rows.getColumnIndexOrThrow(Document.COLUMN_DOCUMENT_ID)
                            val nameColumn = rows.getColumnIndexOrThrow(Document.COLUMN_DISPLAY_NAME)
                            val mimeColumn = rows.getColumnIndexOrThrow(Document.COLUMN_MIME_TYPE)
                            val flagsColumn = rows.getColumnIndex(Document.COLUMN_FLAGS)
                            while (rows.moveToNext()) {
                                continuation.context.ensureActive()
                                val flags = if (flagsColumn >= 0) rows.getInt(flagsColumn) else 0
                                visit(ZimTreeEntry(
                                    id = rows.getString(idColumn).orEmpty(),
                                    displayName = rows.getString(nameColumn).orEmpty(),
                                    directory = rows.getString(mimeColumn) == Document.MIME_TYPE_DIR,
                                    readable = flags and (Document.FLAG_PARTIAL or Document.FLAG_VIRTUAL_DOCUMENT) == 0
                                ))
                            }
                        } ?: throw IOException("O seletor não conseguiu listar a pasta.")
                    } catch (error: OperationCanceledException) {
                        throw CancellationException("Busca de ZIMs cancelada.", error)
                    } catch (error: RuntimeException) {
                        if (error is CancellationException) throw error
                        throw IOException("Não foi possível ler a pasta selecionada.", error)
                    }
                }
                documents.map { DocumentsContract.buildDocumentUriUsingTree(tree, it.id) }
            }
            continuation.resumeWith(result)
        }
    }

/** Converte documentos descendentes para o URI cuja permissão foi concedida. */
internal fun zimDocumentGrantUri(uri: Uri): Uri {
    val authority = uri.authority ?: return uri
    if (uri.scheme != ContentResolver.SCHEME_CONTENT || !DocumentsContract.isTreeUri(uri)) return uri
    return DocumentsContract.buildTreeDocumentUri(authority, DocumentsContract.getTreeDocumentId(uri))
}

internal fun scanZimTree(
    rootId: String,
    forEachChild: (String, (ZimTreeEntry) -> Unit) -> Unit
): List<ZimTreeEntry> {
    val directories = HashSet<String>()
    val pending = ArrayDeque<Pair<String, Int>>()
    val documents = LinkedHashMap<String, ZimTreeEntry>()
    directories.add(rootId)
    pending.add(rootId to 0)
    var totalEntries = 0
    while (pending.isNotEmpty()) {
        val (directoryId, depth) = pending.removeFirst()
        forEachChild(directoryId) { entry ->
            if (++totalEntries > MAX_ZIM_FOLDER_ENTRIES) {
                throw IOException("A pasta contém muitas entradas. Selecione uma subpasta.")
            }
            if (entry.id.isBlank() || !entry.readable) return@forEachChild
            if (entry.directory) {
                if (directories.add(entry.id)) {
                    if (directories.size > MAX_ZIM_FOLDER_DIRECTORIES || depth >= MAX_ZIM_FOLDER_DEPTH) {
                        throw IOException("A pasta contém muitas subpastas. Selecione uma subpasta.")
                    }
                    pending.add(entry.id to depth + 1)
                }
            } else if (entry.displayName.endsWith(".zim", ignoreCase = true)) {
                documents.putIfAbsent(entry.id, entry)
                if (documents.size > MAX_ZIM_FOLDER_FILES) {
                    throw IOException("A pasta contém mais de $MAX_ZIM_FOLDER_FILES arquivos ZIM.")
                }
            }
        }
    }
    return documents.values.sortedWith(compareBy({ it.displayName.lowercase(Locale.ROOT) }, { it.id }))
}
