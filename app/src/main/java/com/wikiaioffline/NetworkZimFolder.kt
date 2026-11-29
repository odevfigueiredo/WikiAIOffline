package com.wikiaioffline

import com.hierynomus.msdtyp.AccessMask.FILE_LIST_DIRECTORY
import com.hierynomus.msdtyp.AccessMask.FILE_READ_ATTRIBUTES
import com.hierynomus.msdtyp.AccessMask.FILE_READ_DATA
import com.hierynomus.mserref.NtStatus
import com.hierynomus.msfscc.FileAttributes.FILE_ATTRIBUTE_DIRECTORY
import com.hierynomus.msfscc.FileAttributes.FILE_ATTRIBUTE_REPARSE_POINT
import com.hierynomus.msfscc.fileinformation.FileBasicInformation
import com.hierynomus.mssmb2.SMBApiException
import com.hierynomus.mssmb2.SMB2CreateDisposition.FILE_OPEN
import com.hierynomus.mssmb2.SMB2CreateOptions.FILE_DIRECTORY_FILE
import com.hierynomus.mssmb2.SMB2CreateOptions.FILE_NON_DIRECTORY_FILE
import com.hierynomus.mssmb2.SMB2CreateOptions.FILE_OPEN_REPARSE_POINT
import com.hierynomus.mssmb2.SMB2CreateOptions.FILE_SEQUENTIAL_ONLY
import com.hierynomus.mssmb2.SMB2Dialect
import com.hierynomus.mssmb2.SMB2ShareAccess.FILE_SHARE_READ
import com.hierynomus.mssmb2.SMB2ShareAccess.FILE_SHARE_WRITE
import com.hierynomus.smbj.SMBClient
import com.hierynomus.smbj.SmbConfig
import com.hierynomus.smbj.auth.AuthenticationContext
import com.hierynomus.smbj.auth.NtlmAuthenticator
import com.hierynomus.smbj.common.SMBRuntimeException
import com.hierynomus.smbj.connection.Connection
import com.hierynomus.smbj.paths.PathResolver
import com.hierynomus.smbj.share.Directory
import com.hierynomus.smbj.share.DiskShare
import com.hierynomus.smbj.share.File as SmbFile
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

internal data class NetworkZimLocation(
    val ip: String,
    val share: String,
    val folder: String = "",
    val username: String = "",
    val password: String = "",
    val domain: String = ""
) {
    fun child(name: String): NetworkZimLocation {
        val path = (networkZimFolderParts(folder) + requireComponent(name)).joinToString("/")
        networkZimFolderParts(path)
        return copy(folder = path)
    }

    fun parent(): NetworkZimLocation? = networkZimFolderParts(folder).takeIf { it.isNotEmpty() }
        ?.let { copy(folder = it.dropLast(1).joinToString("/")) }

    override fun toString(): String = "NetworkZimLocation(ip=$ip, share=$share, folder=$folder)"
}

internal data class NetworkZimEntry(
    val name: String,
    val size: Long?,
    val isDirectory: Boolean,
    val lastModifiedMillis: Long? = null
)

internal object NetworkZimFolder {
    suspend fun list(location: NetworkZimLocation): List<NetworkZimEntry> =
        withTimeoutOrNull(35_000) {
            val folder = networkZimFolderParts(location.folder)
            withShare(location) { share ->
                share.withDirectory(folder, list = true) { directory ->
                    val entries = mutableListOf<NetworkZimEntry>()
                    val iterator = smb { directory.iterator() }
                    var count = 0
                    while (iterator.hasNext()) {
                        currentCoroutineContext().ensureActive()
                        if (++count > 10_000) {
                            throw IOException("A pasta tem entradas demais. Abra uma subpasta menor.")
                        }
                        val info = smb { iterator.next() }
                        val name = info.fileName
                        if (!isComponent(name) || isReparsePoint(info.fileAttributes)) continue
                        val isDirectory = info.fileAttributes and FILE_ATTRIBUTE_DIRECTORY.value != 0L
                        if (!isDirectory && !name.endsWith(".zim", ignoreCase = true)) continue
                        entries += NetworkZimEntry(
                            name = name,
                            size = info.endOfFile.takeIf { !isDirectory && it >= 0 },
                            isDirectory = isDirectory,
                            lastModifiedMillis = info.lastWriteTime.toEpochMillis().takeIf { it > 0 }
                        )
                    }
                    entries.sortedWith(compareByDescending<NetworkZimEntry> { it.isDirectory }
                        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name })
                }
            }
        } ?: throw IOException("A pasta SMB demorou demais para responder.")

    /** The stream only stays open during [consume]. Each read checks cancellation. */
    suspend fun <T> download(
        location: NetworkZimLocation,
        name: String,
        consume: suspend (InputStream, Long?) -> T
    ): T {
        val fileName = requireComponent(name)
        require(fileName.endsWith(".zim", ignoreCase = true)) { "Selecione um arquivo com extensão .zim." }
        val folder = networkZimFolderParts(location.folder)
        return withShare(location) { share ->
            share.withDirectory(folder, list = false) {
                val path = (folder + fileName).joinToString("\\")
                val entry = smb {
                    share.open(path, setOf(FILE_READ_DATA, FILE_READ_ATTRIBUTES), null, setOf(FILE_SHARE_READ),
                        FILE_OPEN, setOf(FILE_NON_DIRECTORY_FILE, FILE_OPEN_REPARSE_POINT, FILE_SEQUENTIAL_ONLY))
                }
                try {
                    val file = entry as? SmbFile ?: throw IOException("O caminho selecionado não é um arquivo ZIM.")
                    val info = smb { file.fileInformation }
                    checkNotReparsePoint(info.basicInformation.fileAttributes)
                    val size = info.standardInformation.endOfFile.takeIf { it >= 0 }
                    val context = currentCoroutineContext()
                    val input = object : FilterInputStream(smb { file.inputStream }) {
                        override fun read(): Int = receive { super.read() }

                        override fun read(bytes: ByteArray, offset: Int, length: Int): Int =
                            receive { super.read(bytes, offset, length) }

                        // A remote stream's default skip can move the read offset without releasing prefetched data.
                        override fun skip(count: Long): Long {
                            val buffer = ByteArray(count.coerceIn(0, 8192).toInt())
                            var remaining = count
                            while (remaining > 0) {
                                val read = read(buffer, 0, minOf(buffer.size.toLong(), remaining).toInt())
                                if (read == -1) break
                                remaining -= read
                            }
                            return count - remaining
                        }

                        private inline fun receive(action: () -> Int): Int {
                            context.ensureActive()
                            return try {
                                smb(action).also { context.ensureActive() }
                            } catch (error: IOException) {
                                context.ensureActive()
                                throw error
                            }
                        }
                    }
                    input.use { consume(it, size) }
                } finally {
                    runCatching { entry.close() }
                }
            }
        }
    }

    private suspend fun <T> withShare(location: NetworkZimLocation, action: suspend (DiskShare) -> T): T {
        val ip = networkZimAddress(location.ip)
        val shareName = requireComponent(location.share.trim())
        val username = location.username.trim()
        val domain = location.domain.trim()
        require(username.isNotEmpty() || (location.password.isEmpty() && domain.isEmpty())) {
            "Informe o usuário SMB ou deixe usuário, senha e domínio vazios para acesso como convidado."
        }
        return withContext(Dispatchers.IO) {
            val sockets = PrivateSmbSocketFactory(ip)
            val cancellation = launch(start = CoroutineStart.UNDISPATCHED) {
                try {
                    awaitCancellation()
                } finally {
                    sockets.close()
                }
            }
            try {
                val config = SmbConfig.builder()
                    .withDialects(SMB2Dialect.SMB_3_1_1, SMB2Dialect.SMB_3_0_2, SMB2Dialect.SMB_3_0,
                        SMB2Dialect.SMB_2_1, SMB2Dialect.SMB_2_0_2)
                    .withAuthenticators(NtlmAuthenticator.Factory())
                    .withSigningRequired(username.isNotEmpty())
                    .withDfsEnabled(false)
                    .withMultiProtocolNegotiate(false)
                    .withSocketFactory(sockets)
                    .withTimeout(12, TimeUnit.SECONDS)
                    .withSoTimeout(16, TimeUnit.SECONDS)
                    .build()
                SMBClient(config).use { client ->
                    val connection = smb { client.connect(ip.hostAddress, SMB_PORT) }
                    val session = smb { authenticate(connection, username, location.password, domain) }
                    if (username.isNotEmpty() && (session.isGuest || session.isAnonymous)) {
                        throw IOException("O servidor aceitou somente acesso como convidado. Confira o usuário e a senha SMB.")
                    }
                    val disk = smb { session.connectShare(shareName) } as? DiskShare
                        ?: throw IOException("Informe um compartilhamento SMB de arquivos.")
                    if (disk.treeConnect.isDfsShare) throw IOException("Informe um compartilhamento SMB direto, sem DFS.")
                    // Keep the authenticated tree, but disable SMBJ's automatic symlink path resolution.
                    action(DiskShare(disk.smbPath, disk.treeConnect, PathResolver.LOCAL))
                }
            } catch (error: IOException) {
                currentCoroutineContext().ensureActive()
                throw error
            } finally {
                cancellation.cancel()
            }
        }
    }

    private fun authenticate(connection: Connection, username: String, password: String, domain: String) =
        if (username.isEmpty()) {
            connection.authenticate(AuthenticationContext.guest())
        } else {
            val chars = password.toCharArray()
            val auth = AuthenticationContext(username, chars, domain.ifEmpty { null })
            try {
                connection.authenticate(auth)
            } finally {
                chars.fill('\u0000')
                // Version 0.14.0 copies the supplied array and exposes its session copy through getPassword().
                auth.password.fill('\u0000')
            }
        }

    private suspend fun <T> DiskShare.withDirectory(
        segments: List<String>,
        list: Boolean,
        action: suspend (Directory) -> T
    ): T {
        suspend fun openPrefix(depth: Int): T {
            currentCoroutineContext().ensureActive()
            val isTarget = depth == segments.size
            val access = if (isTarget && list) setOf(FILE_READ_ATTRIBUTES, FILE_LIST_DIRECTORY)
                else setOf(FILE_READ_ATTRIBUTES)
            val path = segments.take(depth).joinToString("\\")
            val entry = smb {
                open(path, access, null, setOf(FILE_SHARE_READ, FILE_SHARE_WRITE), FILE_OPEN,
                    setOf(FILE_DIRECTORY_FILE, FILE_OPEN_REPARSE_POINT))
            }
            try {
                val directory = entry as? Directory ?: throw IOException("O caminho SMB não é uma pasta.")
                checkNotReparsePoint(smb { directory.getFileInformation(FileBasicInformation::class.java) }.fileAttributes)
                return if (isTarget) action(directory) else openPrefix(depth + 1)
            } finally {
                runCatching { entry.close() }
            }
        }
        return openPrefix(if (segments.isEmpty()) 0 else 1)
    }
}

internal fun networkZimAddress(ip: String): Inet4Address {
    val literal = ip.trim()
    require(literal.length in 7..15) { "Digite um endereço IPv4 privado, como 192.168.1.10." }
    val parts = literal.split('.')
    val octets = parts.map { part ->
        part.takeIf { it.length in 1..3 && it.all { digit -> digit in '0'..'9' } }
            ?.toIntOrNull()?.takeIf { it in 0..255 && part == it.toString() }
    }
    require(octets.size == 4 && octets.none { it == null }) { "Digite um endereço IPv4 privado, como 192.168.1.10." }
    val bytes = octets.map { checkNotNull(it).toByte() }.toByteArray()
    val address = InetAddress.getByAddress(bytes) as Inet4Address
    require(address.isSiteLocalAddress) { "O servidor SMB precisa estar em uma rede IPv4 privada." }
    return address
}

internal fun networkZimFolderParts(folder: String): List<String> {
    if (folder.isBlank()) return emptyList()
    val parts = folder.takeIf { it.length <= 1_024 }?.trimEnd('/', '\\')?.split('/', '\\')
    require(parts != null && parts.size <= 20 && parts.all(::isComponent)) {
        "Digite um caminho de pasta dentro do compartilhamento SMB, como Livros/Wikipedia."
    }
    return parts
}

private fun isComponent(name: String): Boolean = name.length in 1..255 && name.isNotBlank() &&
    name.last() != '.' && name.last() != ' ' && name.none { it.isISOControl() || it in "\\/:*?\"<>|" }

private fun requireComponent(name: String): String {
    require(isComponent(name)) { "Informe um nome válido dentro do compartilhamento SMB." }
    return name
}

private fun isReparsePoint(attributes: Long): Boolean = attributes and FILE_ATTRIBUTE_REPARSE_POINT.value != 0L

private fun checkNotReparsePoint(attributes: Long) {
    if (isReparsePoint(attributes)) throw IOException("Abra a pasta ou arquivo original, sem atalhos SMB.")
}

private inline fun <T> smb(action: () -> T): T = try {
    action()
} catch (error: SMBApiException) {
    val message = when (error.status) {
        NtStatus.STATUS_LOGON_FAILURE, NtStatus.STATUS_PASSWORD_EXPIRED, NtStatus.STATUS_ACCOUNT_DISABLED ->
            "O servidor SMB recusou o usuário ou a senha."
        NtStatus.STATUS_ACCESS_DENIED -> "O servidor SMB não concedeu acesso à pasta ou arquivo."
        NtStatus.STATUS_BAD_NETWORK_NAME -> "Compartilhamento SMB não encontrado. Confira o nome."
        NtStatus.STATUS_OBJECT_NAME_NOT_FOUND, NtStatus.STATUS_OBJECT_PATH_NOT_FOUND, NtStatus.STATUS_NOT_A_DIRECTORY ->
            "A pasta ou arquivo SMB não foi encontrado."
        NtStatus.STATUS_STOPPED_ON_SYMLINK -> "Abra a pasta ou arquivo original, sem atalhos SMB."
        NtStatus.STATUS_IO_TIMEOUT -> "O servidor SMB demorou demais para responder."
        else -> "O servidor SMB não completou a operação. Confira a rede e as permissões."
    }
    throw IOException(message, error)
} catch (error: SocketTimeoutException) {
    throw IOException("O servidor SMB demorou demais para responder.", error)
} catch (error: SMBRuntimeException) {
    throw IOException("Não foi possível continuar a conexão SMB2/SMB3. Confira a rede e o compartilhamento.", error)
} catch (error: IOException) {
    throw IOException("A comunicação com o servidor SMB falhou. Confira o endereço e a rede.", error)
}

private const val SMB_PORT = 445

private class PrivateSmbSocketFactory(private val address: Inet4Address) : SocketFactory() {
    private val lock = Any()
    private var socket: Socket? = null
    private var closed = false

    override fun createSocket(host: String, port: Int): Socket {
        require(host == address.hostAddress && port == SMB_PORT) { "Endereço SMB diferente do solicitado." }
        val opened = Socket(Proxy.NO_PROXY)
        try {
            synchronized(lock) {
                if (closed || socket != null) throw IOException("A conexão SMB foi encerrada.")
                socket = opened
            }
            opened.connect(InetSocketAddress(address, port), 5_000)
            return opened
        } catch (error: Exception) {
            runCatching { opened.close() }
            throw error
        }
    }

    override fun createSocket(address: InetAddress, port: Int): Socket =
        createSocket(checkNotNull(address.hostAddress), port)

    override fun createSocket(host: String, port: Int, localAddress: InetAddress, localPort: Int): Socket =
        throw IOException("A conexão SMB precisa usar o endereço configurado.")

    override fun createSocket(address: InetAddress, port: Int, localAddress: InetAddress, localPort: Int): Socket =
        throw IOException("A conexão SMB precisa usar o endereço configurado.")

    fun close() {
        val active = synchronized(lock) {
            closed = true
            socket.also { socket = null }
        }
        runCatching { active?.close() }
    }
}
