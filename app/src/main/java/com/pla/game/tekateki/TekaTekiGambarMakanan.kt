package com.pla.game.tekateki

/** Soal bergambar tema Makanan dan Minuman: data saja, terpisah dari data teks tema ini. Ilustrasi di res/drawable. */
object TekaTekiGambarMakanan {
    val soal: List<TekaTekiGambarSoal> = listOf(
        TekaTekiGambarSoal("Es Krim", "makanan beku manis yang dijilat; disajikan di cone renyah atau gelas; cepat meleleh di udara panas", "gambar_eskrim", listOf("Puding", "Biskuit", "Permen")),
        TekaTekiGambarSoal("Donat", "kue goreng berbentuk cincin berlubang di tengah; ditaburi gula atau cokelat; temannya kopi", "gambar_donat", listOf("Bagel", "Onde-Onde", "Wajik")),
        TekaTekiGambarSoal("Roti", "makanan dari tepung yang dipanggang mengembang; diiris untuk sarapan; enak dioles selai", "gambar_roti", listOf("Biskuit", "Kue", "Lontong"))
    )
}
