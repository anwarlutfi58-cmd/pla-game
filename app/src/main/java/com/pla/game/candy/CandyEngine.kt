package com.pla.game.candy

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Logika Candy (match-3 ala Candy Crush): tukar dua permen bersebelahan,
 * baris tiga atau lebih permen sejenis hilang, permen di atasnya jatuh dan
 * permen baru masuk dari atas, berantai bila cocok baru terbentuk. Murni
 * Kotlin tanpa dependensi Android, jadi bisa diuji unit tanpa emulator.
 *
 * Papan jenis disimpan baris-per-baris: papan[baris][kolom], nilai 0..5
 * untuk enam jenis permen, -1 hanya sesaat saat sel sedang dikosongkan,
 * dan [JENIS_BOM] untuk sel bom warna (bom tidak berwarna). Jenis khusus
 * tiap sel disimpan terpisah di [papanKhusus]: [BIASA], [BERGARIS_H]
 * (meledak membersihkan satu baris), [BERGARIS_V] (membersihkan satu
 * kolom), [TERBUNGKUS] (meledak dua kali, tiap ledakan 3x3), [BOM_WARNA].
 *
 * Permen khusus mengikuti acuan Candy Crush:
 * - cocok 4 lurus menciptakan permen bergaris di sel pertukaran (atau sel
 *   tengah baris); arah garisnya mengikuti arah tukar terakhir (tukar
 *   mendatar -> bergaris mendatar, tukar menurun -> bergaris menurun),
 *   dan pada gelombang rantai tanpa tukar arahnya mengikuti arah baris.
 * - cocok 5 lurus menciptakan bom warna.
 * - bentuk T/L/silang (baris 3 mendatar dan 3 menurun berbagi satu sel)
 *   menciptakan permen terbungkus di sel bersama itu.
 * - dua permen khusus bersebelahan boleh ditukar sebagai kombo walau
 *   tanpa cocok-3; bergaris+terbungkus membersihkan 3 baris + 3 kolom.
 * - bom warna ditukar permen biasa menghilangkan semua permen warna itu;
 *   bom+bom membersihkan seluruh papan; bom+bergaris mengubah semua
 *   permen warna target menjadi bergaris lalu meledakkannya;
 *   bom+terbungkus: PENYEDERHANAAN — semua permen warna target meledak
 *   dengan radius 3x3 sekaligus dalam satu gelombang (di permainan acuan
 *   tiap permen berubah jadi terbungkus dan meledak dua kali berurutan).
 * - permen khusus yang ikut cocok-3 biasa ikut meledak dan efeknya bisa
 *   merantai ke permen khusus lain di jalur ledakannya. Bom warna yang
 *   kena ledakan ikut meledak menghilangkan satu warna acak di papan.
 * - permen khusus yang terpilih sebagai sel penciptaan permen khusus baru
 *   ditimpa tanpa meledak (penyederhanaan; langka).
 *
 * Skor: tiap permen yang hilang bernilai 10 + 5 * gelombang rantai
 * (gelombang pertama 10, kedua 15, ketiga 20, dan seterusnya).
 *
 * Akhir level ala Sugar Crush: bila target tercapai saat langkah masih
 * tersisa, tiap sisa langkah mengubah satu permen acak menjadi bergaris
 * dan meledakkannya (deterministik dari rng mesin) sebelum level selesai.
 */
class CandyEngine {

    /** Satu permen khusus yang tercipta dari satu tukar. */
    data class InfoKhusus(val khusus: Int, val baris: Int, val kolom: Int, val jenis: Int)

    /** Ringkasan satu tukar sah, untuk pengumuman aksesibilitas. */
    data class InfoTukar(
        val hilang: Int,
        val gelombang: Int,
        val khususTercipta: List<InfoKhusus>,
        val khususMeledak: List<Int>,
        val bonusLangkah: Int,
        val skorDidapat: Int
    )

    var level = 1; private set
    var target = 0; private set
    var skor = 0; private set
    var langkahTersisa = 0; private set
    var papan: Array<IntArray> = Array(UKURAN) { IntArray(UKURAN) }; private set
    var papanKhusus: Array<IntArray> = Array(UKURAN) { IntArray(UKURAN) }; private set
    var selesai = false; private set
    var menang = false; private set
    var infoTerakhir: InfoTukar? = null; private set

    private var rng = Random(0)

    // Pelacak untuk InfoTukar selama satu tukar diproses.
    private val tercipta = mutableListOf<InfoKhusus>()
    private val meledakKhusus = mutableListOf<Int>()
    private var gelombangHitung = 0
    private var bonusHitung = 0

    fun mulai(levelBaru: Int) {
        level = levelBaru
        target = CandyLevel.targetSkor(level)
        skor = 0
        langkahTersisa = CandyLevel.langkah(level)
        papan = CandyLevel.papanAwal(level)
        papanKhusus = Array(UKURAN) { IntArray(UKURAN) }
        rng = Random(InstallSeed.mix(GAME_ID, level, 29L))
        selesai = false
        menang = false
        infoTerakhir = null
    }

    /**
     * Suntik papan awal khusus untuk pengujian deterministik. Bukan jalur
     * produksi: rng memakai benih tetap agar hasil uji tidak bergantung
     * pada benih pemasangan.
     */
    fun mulaiDenganPapan(
        levelBaru: Int,
        papanAwal: Array<IntArray>,
        langkah: Int,
        papanKhususAwal: Array<IntArray>? = null,
        skorAwal: Int = 0
    ) {
        level = levelBaru
        target = CandyLevel.targetSkor(level)
        skor = skorAwal
        langkahTersisa = langkah
        papan = Array(UKURAN) { papanAwal[it].copyOf() }
        papanKhusus = if (papanKhususAwal == null) {
            Array(UKURAN) { IntArray(UKURAN) }
        } else {
            Array(UKURAN) { papanKhususAwal[it].copyOf() }
        }
        rng = Random(BENIH_UJI + levelBaru)
        selesai = false
        menang = false
        infoTerakhir = null
    }

    fun namaJenis(jenis: Int): String = when (jenis) {
        0 -> "merah"
        1 -> "kuning"
        2 -> "hijau"
        3 -> "biru"
        4 -> "ungu"
        5 -> "oranye"
        else -> "bom warna"
    }

    /** Nama jenis khusus saja, mis. "bergaris mendatar"; kosong bila biasa. */
    fun namaKhusus(khusus: Int): String = when (khusus) {
        BERGARIS_H -> "bergaris mendatar"
        BERGARIS_V -> "bergaris menurun"
        TERBUNGKUS -> "terbungkus"
        BOM_WARNA -> "bom warna"
        else -> ""
    }

    /** Nama lengkap satu sel, mis. "merah bergaris mendatar" atau "bom warna". */
    fun namaPermen(baris: Int, kolom: Int): String {
        val khusus = papanKhusus[baris][kolom]
        if (khusus == BOM_WARNA) return "bom warna"
        val dasar = namaJenis(papan[baris][kolom])
        val tambahan = namaKhusus(khusus)
        return if (tambahan.isEmpty()) dasar else "$dasar $tambahan"
    }

    fun jumlahKhusus(): Int {
        var total = 0
        for (baris in 0 until UKURAN) {
            for (kolom in 0 until UKURAN) {
                if (papanKhusus[baris][kolom] != BIASA) total++
            }
        }
        return total
    }

    fun bintang(): Int = CandyLevel.bintang(skor, level)

    fun posisi(baris: Int, kolom: Int): Int = baris * UKURAN + kolom
    fun barisDari(posisi: Int): Int = posisi / UKURAN
    fun kolomDari(posisi: Int): Int = posisi % UKURAN

    fun bersebelahan(a: Int, b: Int): Boolean {
        val ba = barisDari(a); val ka = kolomDari(a)
        val bb = barisDari(b); val kb = kolomDari(b)
        return (ba == bb && kotlin.math.abs(ka - kb) == 1) ||
            (ka == kb && kotlin.math.abs(ba - bb) == 1)
    }

    /**
     * Tukar dua posisi. Mengembalikan jumlah permen yang hilang bila tukar
     * sah (membentuk cocok, atau kombo permen khusus), atau -1 bila tidak
     * bersebelahan, level sudah selesai, atau tukar tidak membentuk baris
     * cocok (papan dikembalikan). Tukar yang sah memakai satu langkah.
     */
    fun tukar(a: Int, b: Int): Int {
        if (selesai) return -1
        if (!bersebelahan(a, b)) return -1
        infoTerakhir = null
        tercipta.clear()
        meledakKhusus.clear()
        gelombangHitung = 0
        bonusHitung = 0
        val skorSebelum = skor
        val tukarMendatar = barisDari(a) == barisDari(b)
        tukarSel(a, b)
        val khususA = papanKhusus[barisDari(a)][kolomDari(a)]
        val khususB = papanKhusus[barisDari(b)][kolomDari(b)]
        var total: Int
        if (khususA == BOM_WARNA || khususB == BOM_WARNA) {
            langkahTersisa--
            total = prosesKomboBom(a, b, khususA, khususB)
            total += prosesRantai(null, null)
        } else if (khususA != BIASA && khususB != BIASA) {
            langkahTersisa--
            total = prosesKomboKhusus(a, b, khususA, khususB)
            total += prosesRantai(null, null)
        } else {
            if (cariCocokPada(papan).isEmpty()) {
                tukarSel(a, b)
                return -1
            }
            langkahTersisa--
            total = prosesRantai(a to b, tukarMendatar)
        }
        if (!adaLangkah()) acakUlang()
        if (skor >= target) {
            total += bonusSugarCrush()
            selesai = true
            menang = true
        } else if (langkahTersisa <= 0) {
            selesai = true
            menang = false
        }
        infoTerakhir = InfoTukar(
            hilang = total,
            gelombang = gelombangHitung,
            khususTercipta = tercipta.toList(),
            khususMeledak = meledakKhusus.toList(),
            bonusLangkah = bonusHitung,
            skorDidapat = skor - skorSebelum
        )
        return total
    }

    /** Ada langkah sah: satu cocok-3 dari satu tukar, atau satu kombo khusus bersebelahan. */
    fun adaLangkah(): Boolean {
        if (adaLangkahPada(papan)) return true
        for (baris in 0 until UKURAN) {
            for (kolom in 0 until UKURAN) {
                val khusus1 = papanKhusus[baris][kolom]
                if (khusus1 == BIASA) continue
                val tetangga = listOf(baris to kolom + 1, baris + 1 to kolom)
                for ((b2, k2) in tetangga) {
                    if (b2 >= UKURAN || k2 >= UKURAN) continue
                    val khusus2 = papanKhusus[b2][k2]
                    // Bom warna bisa ditukar dengan permen apa pun; dua
                    // permen khusus lain bisa ditukar sebagai kombo.
                    if (khusus1 == BOM_WARNA || khusus2 == BOM_WARNA || khusus2 != BIASA) {
                        return true
                    }
                }
            }
        }
        return false
    }

    // ------------------------------------------------------------------
    // Kombo tukar yang melibatkan permen khusus
    // ------------------------------------------------------------------

    private fun prosesKomboBom(a: Int, b: Int, khususA: Int, khususB: Int): Int {
        val posisiBom = if (khususA == BOM_WARNA) a else b
        val posisiLain = if (khususA == BOM_WARNA) b else a
        val khususLain = if (khususA == BOM_WARNA) khususB else khususA
        val jenisLain = papan[barisDari(posisiLain)][kolomDari(posisiLain)]
        meledakKhusus.add(BOM_WARNA)
        return when {
            khususLain == BOM_WARNA -> {
                // Bom + bom: seluruh papan dibersihkan.
                meledakKhusus.add(BOM_WARNA)
                ledakkan((0 until UKURAN * UKURAN).toSet(), 0, emptySet())
            }
            khususLain == BERGARIS_H || khususLain == BERGARIS_V -> {
                // Semua permen warna target berubah jadi bergaris lalu meledak.
                val selWarna = selBerjenis(jenisLain)
                var giliran = 0
                for (p in selWarna) {
                    papanKhusus[barisDari(p)][kolomDari(p)] =
                        if (giliran % 2 == 0) BERGARIS_H else BERGARIS_V
                    giliran++
                }
                ledakkan(selWarna + posisiBom, 0, emptySet())
            }
            khususLain == TERBUNGKUS -> {
                // Penyederhanaan: semua permen warna target meledak radius
                // 3x3 sekaligus (acuan: jadi terbungkus, meledak dua kali).
                val awal = mutableSetOf(posisiBom)
                for (p in selBerjenis(jenisLain)) awal.addAll(sel3x3(p))
                awal.addAll(sel3x3(posisiLain))
                ledakkan(awal, 0, emptySet())
            }
            else -> {
                // Bom + permen biasa: semua permen warna itu hilang.
                ledakkan(selBerjenis(jenisLain) + posisiBom, 0, emptySet())
            }
        }
    }

    private fun prosesKomboKhusus(a: Int, b: Int, khususA: Int, khususB: Int): Int {
        val pasangan = setOf(khususA, khususB)
        return when {
            TERBUNGKUS in pasangan && (BERGARIS_H in pasangan || BERGARIS_V in pasangan) -> {
                // Bergaris + terbungkus: 3 baris + 3 kolom berpusat di sel target.
                val awal = mutableSetOf<Int>()
                val barisTengah = barisDari(b)
                val kolomTengah = kolomDari(b)
                for (baris in (barisTengah - 1)..(barisTengah + 1)) {
                    if (baris in 0 until UKURAN) {
                        for (kolom in 0 until UKURAN) awal.add(posisi(baris, kolom))
                    }
                }
                for (kolom in (kolomTengah - 1)..(kolomTengah + 1)) {
                    if (kolom in 0 until UKURAN) {
                        for (baris in 0 until UKURAN) awal.add(posisi(baris, kolom))
                    }
                }
                ledakkan(awal, 0, emptySet())
            }
            khususA == TERBUNGKUS && khususB == TERBUNGKUS -> {
                // Terbungkus + terbungkus: ledakan 5x5 dua kali berurutan.
                var total = ledakkan(sel5x5(b), 0, emptySet())
                total += ledakkan(sel5x5(b), 0, emptySet())
                total
            }
            else -> {
                // Bergaris + bergaris: keduanya meledak sesuai arah masing-masing.
                ledakkan(setOf(a, b), 0, emptySet())
            }
        }
    }

    // ------------------------------------------------------------------
    // Rantai cocok dan penciptaan permen khusus
    // ------------------------------------------------------------------

    private data class Run(val sel: List<Int>, val mendatar: Boolean)

    /** Semua baris cocok (3+ sejenis) sebagai daftar run mendatar/menurun. */
    private fun analisisRun(): List<Run> {
        val hasil = mutableListOf<Run>()
        for (baris in 0 until UKURAN) {
            var awal = 0
            while (awal < UKURAN) {
                val jenis = papan[baris][awal]
                var akhir = awal + 1
                while (akhir < UKURAN && papan[baris][akhir] == jenis) akhir++
                if (jenis >= 0 && akhir - awal >= 3) {
                    hasil.add(Run((awal until akhir).map { posisi(baris, it) }, true))
                }
                awal = akhir
            }
        }
        for (kolom in 0 until UKURAN) {
            var awal = 0
            while (awal < UKURAN) {
                val jenis = papan[awal][kolom]
                var akhir = awal + 1
                while (akhir < UKURAN && papan[akhir][kolom] == jenis) akhir++
                if (jenis >= 0 && akhir - awal >= 3) {
                    hasil.add(Run((awal until akhir).map { posisi(it, kolom) }, false))
                }
                awal = akhir
            }
        }
        return hasil
    }

    /**
     * Tentukan sel penciptaan permen khusus dari run gelombang ini.
     * Prioritas: sel silang T/L -> terbungkus, run 5+ -> bom warna,
     * run 4 -> bergaris. Sel penciptaan diutamakan sel pertukaran yang
     * masuk run; bila tidak ada, sel tengah run.
     */
    private fun tentukanKreasi(
        runs: List<Run>,
        pasanganTukar: Pair<Int, Int>?,
        tukarMendatar: Boolean?
    ): Map<Int, Int> {
        val hasil = mutableMapOf<Int, Int>()
        val selMendatar = runs.filter { it.mendatar }.flatMap { it.sel }.toSet()
        val selMenurun = runs.filter { !it.mendatar }.flatMap { it.sel }.toSet()
        for (p in selMendatar intersect selMenurun) hasil[p] = TERBUNGKUS
        for (run in runs.sortedByDescending { it.sel.size }) {
            val kandidat = when {
                pasanganTukar != null && pasanganTukar.first in run.sel -> pasanganTukar.first
                pasanganTukar != null && pasanganTukar.second in run.sel -> pasanganTukar.second
                else -> run.sel[run.sel.size / 2]
            }
            if (kandidat in hasil) continue
            when {
                run.sel.size >= 5 -> hasil[kandidat] = BOM_WARNA
                run.sel.size == 4 -> hasil[kandidat] = when {
                    tukarMendatar != null && pasanganTukar != null &&
                        (kandidat == pasanganTukar.first || kandidat == pasanganTukar.second) ->
                        if (tukarMendatar) BERGARIS_H else BERGARIS_V
                    run.mendatar -> BERGARIS_H
                    else -> BERGARIS_V
                }
            }
        }
        return hasil
    }

    /**
     * Proses gelombang cocok berantai sampai papan tenang. [pasanganTukar]
     * dan [tukarMendatar] hanya berlaku pada gelombang pertama (dari tukar
     * pemain); gelombang rantai berikutnya memakai arah run.
     */
    private fun prosesRantai(
        pasanganTukar: Pair<Int, Int>?,
        tukarMendatar: Boolean?
    ): Int {
        var total = 0
        var ronde = 0
        var pertama = true
        var pengaman = 0
        while (pengaman++ < 100) {
            val runs = analisisRun()
            if (runs.isEmpty()) break
            gelombangHitung++
            val kreasi = tentukanKreasi(
                runs,
                if (pertama) pasanganTukar else null,
                if (pertama) tukarMendatar else null
            )
            for ((p, khususBaru) in kreasi) {
                val baris = barisDari(p); val kolom = kolomDari(p)
                if (khususBaru == BOM_WARNA) papan[baris][kolom] = JENIS_BOM
                papanKhusus[baris][kolom] = khususBaru
                tercipta.add(InfoKhusus(khususBaru, baris, kolom, papan[baris][kolom]))
            }
            val cocok = runs.flatMap { it.sel }.toSet()
            total += ledakkan(cocok - kreasi.keys, ronde, kreasi.keys)
            ronde++
            pertama = false
        }
        return total
    }

    // ------------------------------------------------------------------
    // Ledakan dan efek khusus
    // ------------------------------------------------------------------

    /**
     * Kumpulkan seluruh sel yang hilang dari set awal, mengembangkan efek
     * permen khusus secara berantai. Mengembalikan set akhir dan daftar
     * posisi permen terbungkus yang meledak (untuk gelombang keduanya).
     * Sel pada [lindungi] (sel penciptaan) tidak pernah ikut hilang.
     */
    private fun kumpulkanLedakan(
        awal: Set<Int>,
        lindungi: Set<Int>
    ): Pair<Set<Int>, List<Int>> {
        val hasil = awal.filter { it !in lindungi }.toMutableSet()
        val antre = ArrayDeque(hasil)
        val terbungkusMeledak = mutableListOf<Int>()
        while (antre.isNotEmpty()) {
            val p = antre.removeFirst()
            val baris = barisDari(p); val kolom = kolomDari(p)
            val khusus = papanKhusus[baris][kolom]
            if (khusus == BIASA) continue
            meledakKhusus.add(khusus)
            val tambahan: Set<Int> = when (khusus) {
                BERGARIS_H -> (0 until UKURAN).map { posisi(baris, it) }.toSet()
                BERGARIS_V -> (0 until UKURAN).map { posisi(it, kolom) }.toSet()
                TERBUNGKUS -> {
                    terbungkusMeledak.add(p)
                    sel3x3(p)
                }
                BOM_WARNA -> {
                    // Bom yang kena ledakan ikut meledak: satu warna acak hilang.
                    val warna = warnaAcakDiPapan()
                    if (warna >= 0) selBerjenis(warna) else emptySet()
                }
                else -> emptySet()
            }
            for (q in tambahan) {
                if (q !in lindungi && hasil.add(q)) antre.add(q)
            }
        }
        return hasil to terbungkusMeledak
    }

    /**
     * Ledakkan set awal (dengan rantai efek khusus), tambah skor memakai
     * pengali gelombang [ronde], jatuhkan permen, lalu proses gelombang
     * kedua tiap permen terbungkus (ledakan 3x3 lagi di posisi yang sama
     * sesudah jatuhan singkat — penyederhanaan tanpa jeda animasi).
     */
    private fun ledakkan(awal: Set<Int>, ronde: Int, lindungi: Set<Int>): Int {
        val (semua, terbungkusList) = kumpulkanLedakan(awal, lindungi)
        var hilang = semua.size
        skor += semua.size * (10 + 5 * ronde)
        for (p in semua) {
            papan[barisDari(p)][kolomDari(p)] = -1
            papanKhusus[barisDari(p)][kolomDari(p)] = BIASA
        }
        jatuhkan()
        for (p in terbungkusList) {
            val (gelombangDua, _) = kumpulkanLedakan(sel3x3(p), lindungi)
            hilang += gelombangDua.size
            skor += gelombangDua.size * (10 + 5 * ronde)
            for (q in gelombangDua) {
                papan[barisDari(q)][kolomDari(q)] = -1
                papanKhusus[barisDari(q)][kolomDari(q)] = BIASA
            }
            jatuhkan()
        }
        return hilang
    }

    /** Sugar Crush: tiap sisa langkah menjadi satu ledakan bergaris acak. */
    private fun bonusSugarCrush(): Int {
        var total = 0
        while (langkahTersisa > 0) {
            langkahTersisa--
            val kandidat = mutableListOf<Int>()
            for (baris in 0 until UKURAN) {
                for (kolom in 0 until UKURAN) {
                    if (papanKhusus[baris][kolom] == BIASA && papan[baris][kolom] >= 0) {
                        kandidat.add(posisi(baris, kolom))
                    }
                }
            }
            if (kandidat.isEmpty()) break
            val p = kandidat[rng.nextInt(kandidat.size)]
            papanKhusus[barisDari(p)][kolomDari(p)] =
                if (rng.nextBoolean()) BERGARIS_H else BERGARIS_V
            bonusHitung++
            total += ledakkan(setOf(p), gelombangHitung, emptySet())
            total += prosesRantai(null, null)
        }
        return total
    }

    // ------------------------------------------------------------------
    // Utilitas papan
    // ------------------------------------------------------------------

    private fun selBerjenis(jenis: Int): Set<Int> {
        val hasil = mutableSetOf<Int>()
        for (baris in 0 until UKURAN) {
            for (kolom in 0 until UKURAN) {
                if (papan[baris][kolom] == jenis) hasil.add(posisi(baris, kolom))
            }
        }
        return hasil
    }

    private fun sel3x3(tengah: Int): Set<Int> {
        val hasil = mutableSetOf<Int>()
        val barisTengah = barisDari(tengah); val kolomTengah = kolomDari(tengah)
        for (baris in (barisTengah - 1)..(barisTengah + 1)) {
            for (kolom in (kolomTengah - 1)..(kolomTengah + 1)) {
                if (baris in 0 until UKURAN && kolom in 0 until UKURAN) {
                    hasil.add(posisi(baris, kolom))
                }
            }
        }
        return hasil
    }

    private fun sel5x5(tengah: Int): Set<Int> {
        val hasil = mutableSetOf<Int>()
        val barisTengah = barisDari(tengah); val kolomTengah = kolomDari(tengah)
        for (baris in (barisTengah - 2)..(barisTengah + 2)) {
            for (kolom in (kolomTengah - 2)..(kolomTengah + 2)) {
                if (baris in 0 until UKURAN && kolom in 0 until UKURAN) {
                    hasil.add(posisi(baris, kolom))
                }
            }
        }
        return hasil
    }

    private fun warnaAcakDiPapan(): Int {
        val warna = mutableSetOf<Int>()
        for (baris in 0 until UKURAN) {
            for (kolom in 0 until UKURAN) {
                if (papan[baris][kolom] >= 0) warna.add(papan[baris][kolom])
            }
        }
        if (warna.isEmpty()) return -1
        return warna.elementAt(rng.nextInt(warna.size))
    }

    private fun tukarSel(a: Int, b: Int) {
        val ba = barisDari(a); val ka = kolomDari(a)
        val bb = barisDari(b); val kb = kolomDari(b)
        val tmp = papan[ba][ka]
        papan[ba][ka] = papan[bb][kb]
        papan[bb][kb] = tmp
        val tmpKhusus = papanKhusus[ba][ka]
        papanKhusus[ba][ka] = papanKhusus[bb][kb]
        papanKhusus[bb][kb] = tmpKhusus
    }

    /** Permen di atas jatuh mengisi sel kosong (jenis khusus ikut terbawa); sel paling atas diisi permen baru. */
    private fun jatuhkan() {
        for (kolom in 0 until UKURAN) {
            val isi = mutableListOf<Pair<Int, Int>>()
            for (baris in UKURAN - 1 downTo 0) {
                if (papan[baris][kolom] != -1) {
                    isi.add(papan[baris][kolom] to papanKhusus[baris][kolom])
                }
            }
            var tulis = UKURAN - 1
            for ((jenis, khusus) in isi) {
                papan[tulis][kolom] = jenis
                papanKhusus[tulis][kolom] = khusus
                tulis--
            }
            while (tulis >= 0) {
                papan[tulis][kolom] = rng.nextInt(JENIS)
                papanKhusus[tulis][kolom] = BIASA
                tulis--
            }
        }
    }

    /**
     * Acak ulang warna permen biasa bila sudah tidak ada langkah sah,
     * sampai ada lagi. Permen khusus tetap di tempatnya; bila 200 kali
     * gagal, papan diganti papan awal polos level ini.
     */
    private fun acakUlang() {
        val posisiBiasa = mutableListOf<Int>()
        val isi = mutableListOf<Int>()
        for (baris in 0 until UKURAN) {
            for (kolom in 0 until UKURAN) {
                if (papanKhusus[baris][kolom] == BIASA && papan[baris][kolom] >= 0) {
                    posisiBiasa.add(posisi(baris, kolom))
                    isi.add(papan[baris][kolom])
                }
            }
        }
        if (isi.isNotEmpty()) {
            repeat(200) {
                isi.shuffle(rng)
                for ((i, p) in posisiBiasa.withIndex()) {
                    papan[barisDari(p)][kolomDari(p)] = isi[i]
                }
                if (cariCocokPada(papan).isEmpty() && adaLangkahPada(papan)) return
            }
        }
        papan = CandyLevel.papanAwal(level)
        papanKhusus = Array(UKURAN) { IntArray(UKURAN) }
    }

    companion object {
        const val UKURAN = CandyLevel.UKURAN
        const val JENIS = CandyLevel.JENIS
        const val GAME_ID = 24L

        /** Nilai jenis khusus per sel. */
        const val BIASA = 0
        const val BERGARIS_H = 1
        const val BERGARIS_V = 2
        const val TERBUNGKUS = 3
        const val BOM_WARNA = 4

        /** Nilai papan untuk sel bom warna (bom tidak punya warna). */
        const val JENIS_BOM = -2

        private const val BENIH_UJI = 0xC0FFEEL

        /** Semua sel yang masuk baris cocok (tiga atau lebih sejenis mendatar/menurun). */
        fun cariCocokPada(papan: Array<IntArray>): Set<Pair<Int, Int>> {
            val hasil = mutableSetOf<Pair<Int, Int>>()
            for (baris in 0 until UKURAN) {
                var awal = 0
                while (awal < UKURAN) {
                    val jenis = papan[baris][awal]
                    var akhir = awal + 1
                    while (akhir < UKURAN && papan[baris][akhir] == jenis) akhir++
                    if (jenis >= 0 && akhir - awal >= 3) {
                        for (kolom in awal until akhir) hasil.add(baris to kolom)
                    }
                    awal = akhir
                }
            }
            for (kolom in 0 until UKURAN) {
                var awal = 0
                while (awal < UKURAN) {
                    val jenis = papan[awal][kolom]
                    var akhir = awal + 1
                    while (akhir < UKURAN && papan[akhir][kolom] == jenis) akhir++
                    if (jenis >= 0 && akhir - awal >= 3) {
                        for (baris in awal until akhir) hasil.add(baris to kolom)
                    }
                    awal = akhir
                }
            }
            return hasil
        }

        /** Ada satu tukar bersebelahan yang membentuk baris cocok. */
        fun adaLangkahPada(papan: Array<IntArray>): Boolean {
            for (baris in 0 until UKURAN) {
                for (kolom in 0 until UKURAN) {
                    val tetangga = listOf(baris to kolom + 1, baris + 1 to kolom)
                    for ((b2, k2) in tetangga) {
                        if (b2 >= UKURAN || k2 >= UKURAN) continue
                        val salinan = Array(UKURAN) { papan[it].copyOf() }
                        val tmp = salinan[baris][kolom]
                        salinan[baris][kolom] = salinan[b2][k2]
                        salinan[b2][k2] = tmp
                        if (cariCocokPada(salinan).isNotEmpty()) return true
                    }
                }
            }
            return false
        }
    }
}
