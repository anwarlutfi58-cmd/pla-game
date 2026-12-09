package com.pla.game.tekateki

import android.content.Context

/**
 * Wadah butir Teka-Teki tambahan dari gudang data TXT
 * (assets/data/tekateki/<tema>-tambahan.txt). Diisi sekali oleh
 * [TekaTekiDataLoader]; kunci petanya adalah id tema TekaTekiTema.
 */
object TekaTekiBankTxt {
    @Volatile
    var tambahan: Map<String, List<TekaTekiItem>> = emptyMap()
        private set

    fun isi(peta: Map<String, List<TekaTekiItem>>) {
        tambahan = peta
    }

    fun untukTema(temaId: String): List<TekaTekiItem> = tambahan[temaId] ?: emptyList()
}

/**
 * Pemuat gudang data TXT Teka-Teki. Format tiap baris: Nama|ciri
 * (ciri boleh memuat beberapa petunjuk dipisah koma atau titik koma).
 * Butir TXT digabungkan ke bank tema oleh [TekaTekiLevelGenerator].
 */
object TekaTekiDataLoader {
    private val BERKAS = mapOf(
        "hewan" to "hewan-tambahan.txt",
        "buahsayur" to "buahsayur-tambahan.txt",
        "bendarumah" to "bendarumah-tambahan.txt",
        "alam" to "alam-tambahan.txt",
        "makanan" to "makanan-tambahan.txt",
        "profesi" to "profesi-tambahan.txt",
        "kendaraan" to "kendaraan-tambahan.txt",
        "tubuh" to "tubuh-tambahan.txt"
    )

    @Volatile
    private var sudahMuat = false

    fun muat(context: Context) {
        if (sudahMuat) return
        synchronized(this) {
            if (sudahMuat) return
            val perBerkas = HashMap<String, List<String>>()
            for ((_, nama) in BERKAS) {
                perBerkas[nama] = try {
                    context.assets.open("data/tekateki/$nama").bufferedReader().readLines()
                } catch (e: Exception) {
                    emptyList()
                }
            }
            TekaTekiBankTxt.isi(bangun(perBerkas))
            sudahMuat = true
        }
    }

    /** Bangun peta tema -> butir dari isi berkas mentah (dipakai juga oleh uji). */
    fun bangun(perBerkas: Map<String, List<String>>): Map<String, List<TekaTekiItem>> {
        val hasil = HashMap<String, List<TekaTekiItem>>()
        for ((temaId, nama) in BERKAS) {
            val baris = perBerkas[nama] ?: continue
            val butir = baris.map { it.trim() }.filter { it.isNotEmpty() }.mapNotNull { l ->
                val p = l.split("|", limit = 2)
                if (p.size == 2 && p[0].isNotBlank() && p[1].isNotBlank()) {
                    TekaTekiItem(p[0].trim(), p[1].trim())
                } else null
            }
            // Nama yang sama dengan bank tertulis tema tidak diduplikat di sini;
            // penyaringan terhadap bank kode dilakukan generator.
            hasil[temaId] = butir.distinctBy { it.nama.lowercase() }
        }
        return hasil
    }
}
