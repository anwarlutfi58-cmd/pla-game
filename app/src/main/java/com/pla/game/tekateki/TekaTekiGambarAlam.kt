package com.pla.game.tekateki

/** Soal bergambar tema Alam: data saja, terpisah dari data teks tema ini. Ilustrasi di res/drawable. */
object TekaTekiGambarAlam {
    val soal: List<TekaTekiGambarSoal> = listOf(
        TekaTekiGambarSoal("Matahari", "bintang terdekat dari bumi; terbit pagi hari dan memberi cahaya serta panas; membuat jemuran kering", "gambar_matahari", listOf("Bulan", "Bintang", "Pelangi")),
        TekaTekiGambarSoal("Pohon", "tanaman besar berbatang kayu; berdaun rindang dan berakar di tanah; memberi keteduhan dan oksigen", "gambar_pohon", listOf("Bunga", "Rumput", "Bakau")),
        TekaTekiGambarSoal("Pelangi", "busur warna-warni di langit setelah hujan; warnanya merah sampai ungu; muncul saat cahaya matahari bertemu titik air", "gambar_pelangi", listOf("Awan", "Petir", "Kabut"))
    )
}
