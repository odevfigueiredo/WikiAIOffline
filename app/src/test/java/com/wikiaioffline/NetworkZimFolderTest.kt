package com.wikiaioffline

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class NetworkZimFolderTest {
    @Test
    fun allowsOnlyCanonicalPrivateIpv4Literals() {
        for (literal in listOf("10.0.0.8", "172.16.0.8", "172.31.255.254", "192.168.0.8")) {
            assertEquals(literal, networkZimAddress(literal).hostAddress)
        }
        for (invalid in listOf(
            "172.32.0.1", "169.254.0.1", "127.0.0.1", "1.1.1.1", "::ffff:192.168.0.8",
            "arquivos.local", "192.168.0.8:445", "192.168.0.008", "192.168.8", "192.168.0.256"
        )) {
            assertThrows(invalid, IllegalArgumentException::class.java) { networkZimAddress(invalid) }
        }
    }

    @Test
    fun navigatesInsideShareWithCredentialsHiddenFromLogs() {
        val location = NetworkZimLocation("192.168.0.8", "Acervo", "Fontes\\Português/",
            "nome-do-usuario", "senha-temporaria", "dominio-privado")
        val child = location.child("Edição 2026")
        assertEquals("Fontes/Português/Edição 2026", child.folder)
        assertEquals("Fontes/Português", child.parent()?.folder)
        assertEquals("", location.parent()?.parent()?.folder)
        assertNull(location.parent()?.parent()?.parent())
        assertEquals("senha-temporaria", child.password)
        assertFalse(location.toString().contains(location.username))
        assertFalse(location.toString().contains(location.password))
        assertFalse(location.toString().contains(location.domain))
    }

    @Test
    fun refusesPathsOutsideShareAndDownloadsOtherThanZimBeforeConnecting() {
        val root = NetworkZimLocation("192.168.0.8", "Acervo")
        for (invalid in listOf("A/../B", "A/./B", "/A", "\\\\host\\share", "A//B", "A:B", "A. ", "A\u0000B")) {
            assertThrows(invalid, IllegalArgumentException::class.java) { networkZimFolderParts(invalid) }
        }
        assertThrows(IllegalArgumentException::class.java) { root.child("A/B") }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { NetworkZimFolder.list(root.copy(share = "\\\\server\\Acervo")) }
        }
        for (invalid in listOf("../arquivo.zim", "A\\arquivo.zim", "arquivo.zim.exe", "arquivo.zim:stream")) {
            assertThrows(invalid, IllegalArgumentException::class.java) {
                runBlocking { NetworkZimFolder.download(root, invalid) { _, _ -> error("Invalid file opened") } }
            }
        }
    }
}
