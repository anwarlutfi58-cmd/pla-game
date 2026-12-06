package com.pla.game.tekateki

/** Soal bergambar tema Hewan: data saja, terpisah dari data teks tema ini. Ilustrasi di res/drawable. */
object TekaTekiGambarHewan {
    val soal: List<TekaTekiGambarSoal> = listOf(
        TekaTekiGambarSoal("Kucing", "hewan peliharaan berkumis; suka mengeong dan tidur lama; pandai menangkap tikus", "gambar_kucing", listOf("Anjing", "Kelinci", "Tupai")),
        TekaTekiGambarSoal("Katak", "hewan yang bisa hidup di air dan di darat; melompat dengan kaki belakang panjang; bersuara di malam hari dekat kolam", "gambar_katak", listOf("Tokek", "Belut", "Siput")),
        TekaTekiGambarSoal("Kupu-Kupu", "serangga bersayap lebar berwarna indah; berasal dari ulat yang berubah bentuk; suka hinggap di bunga", "gambar_kupu", listOf("Capung", "Lebah", "Kunang-Kunang"))
    )
}
