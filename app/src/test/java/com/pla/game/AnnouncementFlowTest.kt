package com.pla.game

import com.pla.game.common.seed.InstallSeed
import com.pla.game.hanoi.HanoiAnnouncer
import com.pla.game.hanoi.HanoiEngine
import com.pla.game.labirin.LabirinAnnouncer
import com.pla.game.labirin.LabirinEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji alur pengumuman Labirin & Menara Hanoi: memainkan satu sesi
 * pendek secara terprogram dan memeriksa URUTAN teks pengumuman yang
 * akan didengar pemain tunanetra — pembuka (tujuan + cara + syarat
 * menang), langkah sah (keadaan baru), langkah tidak sah (alasan),
 * dan tombol dengar-ulang (keadaan sebenarnya).
 */
class AnnouncementFlowTest {

    @Test
    fun labirinAlurPengumumanSatuSesi() {
        InstallSeed.overrideForTest(424_242L)
        val e = LabirinEngine()
        e.mulai(1)
        val transkrip = mutableListOf<String>()

        val pembuka = LabirinAnnouncer.pembuka(e, 1)
        transkrip.add(pembuka)
        assertTrue("Pembuka harus memuat tujuan", pembuka.contains("Tujuan permainan"))
        assertTrue("Pembuka harus memuat cara bermain", pembuka.contains("Cara bermain"))
        assertTrue("Pembuka harus memuat syarat menang", pembuka.contains("Syarat menang"))
        assertTrue("Pembuka harus memuat jarak ke pintu keluar", pembuka.contains("Jarak terdekat ke pintu keluar ${e.jarakKeKeluar()} langkah"))

        // Langkah tidak sah: cari arah berdinding, pengumumannya harus tegas.
        val arahDinding = LabirinEngine.Arah.values().firstOrNull { e.adaDinding(it) }
        if (arahDinding != null) {
            assertFalse("Gerak ke dinding harus gagal", e.gerak(arahDinding))
            val tabrak = LabirinAnnouncer.menabrak(e, arahDinding)
            transkrip.add(tabrak)
            assertTrue(tabrak.startsWith("Tidak bisa ke ${LabirinAnnouncer.namaArah(arahDinding)}, ada dinding"))
        }

        // Main sampai keluar dengan strategi rakus menurut jarak BFS:
        // selalu ada tetangga yang jaraknya satu lebih kecil.
        var jaga = 0
        while (!e.sampaiKeluar() && jaga < 10000) {
            jaga++
            val jarakKini = e.jarakKeKeluar()
            var maju = false
            for (arah in LabirinEngine.Arah.values()) {
                if (e.adaDinding(arah)) continue
                val lawan = when (arah) {
                    LabirinEngine.Arah.ATAS -> LabirinEngine.Arah.BAWAH
                    LabirinEngine.Arah.BAWAH -> LabirinEngine.Arah.ATAS
                    LabirinEngine.Arah.KIRI -> LabirinEngine.Arah.KANAN
                    LabirinEngine.Arah.KANAN -> LabirinEngine.Arah.KIRI
                }
                e.gerak(arah)
                if (e.jarakKeKeluar() < jarakKini || e.sampaiKeluar()) {
                    transkrip.add(LabirinAnnouncer.sesudahGerak(e, arah))
                    maju = true
                    break
                }
                e.gerak(lawan)
            }
            assertTrue("Harus selalu ada langkah yang mendekatkan ke pintu keluar", maju)
        }
        assertTrue("Sesi labirin harus berakhir di pintu keluar", e.sampaiKeluar())
        val terakhir = transkrip.last()
        assertTrue("Pengumuman langkah terakhir harus memuat jarak 0", terakhir.contains("Jarak terdekat ke pintu keluar 0 langkah"))

        // Tombol "Saya di Mana": keadaan harus sama dengan keadaan sebenarnya.
        val keadaan = LabirinAnnouncer.keadaan(e, 1)
        assertTrue(keadaan.contains("baris ${e.baris + 1} kolom ${e.kolom + 1}"))
        assertTrue(keadaan.contains("Sudah ${e.langkah} langkah dipakai"))
        println("TRANSKRIP LABIRIN (${transkrip.size} pengumuman):")
        transkrip.forEach { println(" - $it") }
    }

    @Test
    fun hanoiAlurPengumumanSatuSesi() {
        InstallSeed.overrideForTest(424_242L)
        val e = HanoiEngine()
        e.mulai(1)
        val transkrip = mutableListOf<String>()

        val pembuka = HanoiAnnouncer.pembuka(e, 1)
        transkrip.add(pembuka)
        assertTrue(pembuka.contains("Tujuan permainan"))
        assertTrue(pembuka.contains("Cara bermain"))
        assertTrue(pembuka.contains("Aturan inti"))
        assertTrue(pembuka.contains("cakram yang lebih besar tidak boleh"))
        assertTrue(pembuka.contains("Syarat menang"))
        assertTrue(pembuka.contains("Susunan awal:"))
        for (t in 0..2) assertTrue(pembuka.contains(e.deskripsiTiang(t)))

        // Cari pasangan (dari, ke) yang tidak sah karena ukuran, memakai engine penjelajah.
        var pasangTakSah: Pair<Int, Int>? = null
        for (dari in 0..2) for (ke in 0..2) {
            if (dari == ke) continue
            val probe = HanoiEngine(); probe.mulai(1)
            if (probe.tiang[dari].isNotEmpty() && probe.tiang[ke].isNotEmpty() && !probe.pindah(dari, ke)) {
                pasangTakSah = dari to ke
            }
        }
        // Cari satu langkah sah.
        var pasangSah: Pair<Int, Int>? = null
        for (dari in 0..2) for (ke in 0..2) {
            if (dari == ke) continue
            val probe = HanoiEngine(); probe.mulai(1)
            if (probe.pindah(dari, ke)) { pasangSah = dari to ke; break }
        }
        assertTrue("Level 1 Hanoi harus punya langkah sah", pasangSah != null)
        val (dari, ke) = pasangSah!!
        val cakram = e.atasTiang(dari)!!

        val angkat = HanoiAnnouncer.mengangkat(e, dari)
        transkrip.add(angkat)
        assertTrue(angkat.startsWith("Mengangkat ${e.namaCakram(cakram)} dari Tiang ${dari + 1}"))

        if (pasangTakSah != null) {
            val (d2, k2) = pasangTakSah
            val c2 = e.atasTiang(d2)!!
            val takSah = HanoiAnnouncer.tidakSah(e, c2, k2)
            transkrip.add(takSah)
            assertTrue(takSah.contains("lebih besar dan tidak boleh"))
            assertTrue(takSah.contains(e.deskripsiTiang(k2)))
        }

        assertTrue(e.pindah(dari, ke))
        val sesudah = HanoiAnnouncer.sesudahPindah(e, cakram, dari, ke)
        transkrip.add(sesudah)
        assertTrue(sesudah.contains("dipindah dari Tiang ${dari + 1} ke Tiang ${ke + 1}"))
        assertTrue(sesudah.contains("Susunan sekarang:"))
        for (t in 0..2) assertTrue(sesudah.contains(e.deskripsiTiang(t)))
        assertTrue(sesudah.contains("Sudah ${e.langkah} langkah"))

        // Tombol "Sebutkan Keadaan" harus sama dengan keadaan sebenarnya.
        val keadaan = HanoiAnnouncer.keadaan(e, 1)
        for (t in 0..2) assertTrue(keadaan.contains(e.deskripsiTiang(t)))
        assertTrue(keadaan.contains("Sudah ${e.langkah} langkah dari target ${e.konfigurasi.targetLangkah}"))
        assertEquals("Urutan pengumuman sesi harus pembuka -> angkat -> ... -> pindah",
            true, transkrip.first().startsWith("Level 1 Menara Hanoi") && transkrip[1].startsWith("Mengangkat"))
        println("TRANSKRIP HANOI:")
        transkrip.forEach { println(" - $it") }
        println(" - $keadaan")
    }
}
