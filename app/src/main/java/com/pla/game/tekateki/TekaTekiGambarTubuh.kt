package com.pla.game.tekateki

/** Soal bergambar tema Tubuh dan Kesehatan: data saja, terpisah dari data teks tema ini. Ilustrasi di res/drawable. */
object TekaTekiGambarTubuh {
    val soal: List<TekaTekiGambarSoal> = listOf(
        TekaTekiGambarSoal("Mata", "indera untuk melihat; sepasang di wajah; berkedip dan bisa menangis", "gambar_mata", listOf("Hidung", "Telinga", "Mulut")),
        TekaTekiGambarSoal("Gigi", "bagian keras di dalam mulut untuk mengunyah; berwarna putih; disikat dua kali sehari agar sehat", "gambar_gigi", listOf("Lidah", "Gusi", "Bibir")),
        TekaTekiGambarSoal("Jantung", "organ di dada yang memompa darah ke seluruh tubuh; berdetak terus tanpa henti; bentuknya sering jadi lambang cinta", "gambar_jantung", listOf("Paru-Paru", "Otak", "Hati"))
    )
}
