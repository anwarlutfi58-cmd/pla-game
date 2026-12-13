package com.pla.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Uji struktur keamanan manifest (upgrade keamanan 14 Des 2026, daftar
 * periksa KEAMANAN-RILIS.md): backup aplikasi mati, lalu lintas teks
 * jernih mati, izin hanya VIBRATE, dan hanya Activity peluncur yang
 * exported. Bila uji ini merah, rilis tidak boleh diterbitkan sebelum
 * alasannya ditinjau dan dicatat di KEAMANAN-RILIS.md.
 */
class ManifestSecurityTest {

    private fun manifest(): String {
        val a = File("src/main/AndroidManifest.xml")
        val f = if (a.exists()) a else File("app/src/main/AndroidManifest.xml")
        return f.readText()
    }

    @Test
    fun backupMatiDanCleartextMati() {
        val xml = manifest()
        assertTrue(
            "allowBackup wajib false",
            xml.contains("android:allowBackup=\"false\"")
        )
        assertTrue(
            "usesCleartextTraffic wajib false",
            xml.contains("android:usesCleartextTraffic=\"false\"")
        )
    }

    @Test
    fun izinHanyaVibrate() {
        val izin = Regex("""<uses-permission\s+android:name="([^"]+)"""")
            .findAll(manifest()).map { it.groupValues[1] }.toList()
        assertEquals(listOf("android.permission.VIBRATE"), izin)
    }

    @Test
    fun hanyaPeluncurYangExported() {
        val xml = manifest()
        val exportedTrue = Regex(
            """<activity[^>]*android:name="([^"]+)"[^>]*android:exported="true""""
        ).findAll(xml).map { it.groupValues[1] }.toList()
        assertEquals(listOf("com.pla.game.MainActivity"), exportedTrue)
        // Tidak ada service/receiver/provider yang dideklarasikan sendiri.
        assertTrue("tidak ada <service> sendiri", !xml.contains("<service"))
        assertTrue("tidak ada <receiver> sendiri", !xml.contains("<receiver"))
        assertTrue("tidak ada <provider> sendiri", !xml.contains("<provider"))
    }
}
