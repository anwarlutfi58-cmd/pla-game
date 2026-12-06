package com.pla.game.tekateki

/** Soal bergambar tema Kendaraan: data saja, terpisah dari data teks tema ini. Ilustrasi di res/drawable. */
object TekaTekiGambarKendaraan {
    val soal: List<TekaTekiGambarSoal> = listOf(
        TekaTekiGambarSoal("Mobil", "kendaraan beroda empat bermesin; dikemudikan dengan setir; membawa penumpang di jalan raya", "gambar_mobil", listOf("Bus", "Truk", "Bajaj")),
        TekaTekiGambarSoal("Sepeda", "kendaraan beroda dua yang dikayuh kaki; tidak bermesin; ada bel kecil di setangnya", "gambar_sepeda", listOf("Sepeda Motor", "Becak", "Vespa")),
        TekaTekiGambarSoal("Kapal Laut", "alat angkut besar yang berlayar di laut; membawa penumpang dan barang antar pelabuhan; berlabuh dengan jangkar", "gambar_kapal", listOf("Perahu", "Kapal Selam", "Rakit"))
    )
}
