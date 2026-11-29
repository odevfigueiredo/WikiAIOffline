package com.wikiaioffline

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ZimDocumentTreeTest {
    @Test fun findsArchivesInSubfoldersAndSkipsCyclesDuplicatesAndUnsupportedFiles() {
        val folders = mapOf(
            "root" to listOf(
                ZimTreeEntry("science", "Ciências", directory = true),
                ZimTreeEntry("first", "Zoologia.ZIM"),
                ZimTreeEntry("notes", "leia.txt"),
                ZimTreeEntry("virtual", "remoto.zim", readable = false)
            ),
            "science" to listOf(
                ZimTreeEntry("root", "Ciclo", directory = true),
                ZimTreeEntry("first", "zoologia.zim"),
                ZimTreeEntry("second", "Anatomia.zim"),
                ZimTreeEntry("third", "Anatomia.zim")
            )
        )
        val queried = mutableListOf<String>()
        val results = scanZimTree("root") { id, add ->
            queried += id
            folders.getValue(id).forEach(add)
        }
        assertEquals(listOf("root", "science"), queried)
        assertEquals(listOf("second", "third", "first"), results.map { it.id })
    }

    @Test fun rejectsExcessiveNestingInsteadOfReturningPartialResults() {
        assertThrows(IOException::class.java) {
            scanZimTree("0") { id, add ->
                add(ZimTreeEntry((id.toInt() + 1).toString(), "Pasta", directory = true))
                add(ZimTreeEntry("archive$id", "arquivo$id.zim"))
            }
        }
    }

    @Test fun rejectsTooManyFiles() {
        assertThrows(IOException::class.java) {
            scanZimTree("root") { _, add ->
                repeat(MAX_ZIM_FOLDER_FILES + 1) { add(ZimTreeEntry("$it", "$it.zim")) }
            }
        }
    }

    @Test fun rejectsTooManyExaminedEntriesEvenWithoutArchives() {
        assertThrows(IOException::class.java) {
            scanZimTree("root") { _, add ->
                repeat(MAX_ZIM_FOLDER_ENTRIES + 1) { add(ZimTreeEntry("$it", "$it.txt")) }
            }
        }
    }
}
