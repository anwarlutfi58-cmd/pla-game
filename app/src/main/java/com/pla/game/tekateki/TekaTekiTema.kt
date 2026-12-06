package com.pla.game.tekateki

/** Satu butir bank tema Teka-Teki: nama jawaban dan ciri khasnya yang unik. */
data class TekaTekiItem(val nama: String, val ciri: String)

/** Satu tema Teka-Teki: id stabil (untuk penyimpanan progres), nama tampilan, bank butir teksnya, dan bank soal bergambarnya. */
data class TekaTekiTemaInfo(
    val id: String,
    val nama: String,
    val sebutan: String,
    val bank: List<TekaTekiItem>,
    val gambar: List<TekaTekiGambarSoal> = emptyList()
)

/**
 * Daftar tema Teka-Teki. Bank tiap tema ada di file datanya sendiri
 * (TekaTekiDataHewan.kt, TekaTekiDataBuahSayur.kt, dan seterusnya);
 * tema "klasik" memakai soal tertulis di TekaTekiData.kt.
 */
object TekaTekiTema {
    const val ID_KLASIK = "klasik"

    val daftar: List<TekaTekiTemaInfo> = listOf(
        TekaTekiTemaInfo("hewan", "Hewan", "hewan", TekaTekiDataHewan.item + TekaTekiDataHewan2.item, TekaTekiGambarHewan.soal),
        TekaTekiTemaInfo("buahsayur", "Buah dan Sayur", "buah atau sayur", TekaTekiDataBuahSayur.item + TekaTekiDataBuahSayur2.item, TekaTekiGambarBuahSayur.soal),
        TekaTekiTemaInfo("bendarumah", "Benda di Rumah", "benda di rumah", TekaTekiDataBendaRumah.item + TekaTekiDataBendaRumah2.item, TekaTekiGambarBendaRumah.soal),
        TekaTekiTemaInfo("alam", "Alam", "hal tentang alam", TekaTekiDataAlam.item + TekaTekiDataAlam2.item, TekaTekiGambarAlam.soal),
        TekaTekiTemaInfo("makanan", "Makanan dan Minuman", "makanan atau minuman", TekaTekiDataMakanan.item + TekaTekiDataMakanan2.item, TekaTekiGambarMakanan.soal),
        TekaTekiTemaInfo("profesi", "Profesi", "profesi atau pekerjaan", TekaTekiDataProfesi.item + TekaTekiDataProfesi2.item, TekaTekiGambarProfesi.soal),
        TekaTekiTemaInfo("kendaraan", "Kendaraan", "kendaraan atau alat angkut", TekaTekiDataKendaraan.item + TekaTekiDataKendaraan2.item, TekaTekiGambarKendaraan.soal),
        TekaTekiTemaInfo("tubuh", "Tubuh dan Kesehatan", "hal tentang tubuh dan kesehatan", TekaTekiDataTubuh.item + TekaTekiDataTubuh2.item, TekaTekiGambarTubuh.soal),
        TekaTekiTemaInfo(ID_KLASIK, "Klasik", "teka-teki klasik", emptyList(), emptyList())
    )

    fun byId(id: String?): TekaTekiTemaInfo =
        daftar.firstOrNull { it.id == id } ?: daftar.first()

    fun isKlasik(id: String): Boolean = id == ID_KLASIK
}
