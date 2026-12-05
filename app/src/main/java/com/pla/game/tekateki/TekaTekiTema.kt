package com.pla.game.tekateki

/** Satu butir bank tema Teka-Teki: nama jawaban dan ciri khasnya yang unik. */
data class TekaTekiItem(val nama: String, val ciri: String)

/** Satu tema Teka-Teki: id stabil (untuk penyimpanan progres), nama tampilan, dan bank butirnya. */
data class TekaTekiTemaInfo(
    val id: String,
    val nama: String,
    val sebutan: String,
    val bank: List<TekaTekiItem>
)

/**
 * Daftar tema Teka-Teki. Bank tiap tema ada di file datanya sendiri
 * (TekaTekiDataHewan.kt, TekaTekiDataBuahSayur.kt, dan seterusnya);
 * tema "klasik" memakai soal tertulis di TekaTekiData.kt.
 */
object TekaTekiTema {
    const val ID_KLASIK = "klasik"

    val daftar: List<TekaTekiTemaInfo> = listOf(
        TekaTekiTemaInfo("hewan", "Hewan", "hewan", TekaTekiDataHewan.item),
        TekaTekiTemaInfo("buahsayur", "Buah dan Sayur", "buah atau sayur", TekaTekiDataBuahSayur.item),
        TekaTekiTemaInfo("bendarumah", "Benda di Rumah", "benda di rumah", TekaTekiDataBendaRumah.item),
        TekaTekiTemaInfo("alam", "Alam", "hal tentang alam", TekaTekiDataAlam.item),
        TekaTekiTemaInfo("makanan", "Makanan dan Minuman", "makanan atau minuman", TekaTekiDataMakanan.item),
        TekaTekiTemaInfo("profesi", "Profesi", "profesi atau pekerjaan", TekaTekiDataProfesi.item),
        TekaTekiTemaInfo("kendaraan", "Kendaraan", "kendaraan atau alat angkut", TekaTekiDataKendaraan.item),
        TekaTekiTemaInfo("tubuh", "Tubuh dan Kesehatan", "hal tentang tubuh dan kesehatan", TekaTekiDataTubuh.item),
        TekaTekiTemaInfo(ID_KLASIK, "Klasik", "teka-teki klasik", emptyList())
    )

    fun byId(id: String?): TekaTekiTemaInfo =
        daftar.firstOrNull { it.id == id } ?: daftar.first()

    fun isKlasik(id: String): Boolean = id == ID_KLASIK
}
