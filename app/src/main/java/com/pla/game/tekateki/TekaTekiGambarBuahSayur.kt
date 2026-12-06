package com.pla.game.tekateki

/** Soal bergambar tema Buah dan Sayur: data saja, terpisah dari data teks tema ini. Ilustrasi di res/drawable. */
object TekaTekiGambarBuahSayur {
    val soal: List<TekaTekiGambarSoal> = listOf(
        TekaTekiGambarSoal("Pisang", "buah berkulit kuning yang dikupas sebelum dimakan; bentuknya melengkung; bergerombol dalam satu sisir", "gambar_pisang", listOf("Jagung", "Mentimun", "Singkong")),
        TekaTekiGambarSoal("Apel", "buah bulat berkulit merah atau hijau mengkilap; dagingnya renyah dan manis; ada ungkapan satu sehari menjauhkan dokter", "gambar_apel", listOf("Tomat", "Jeruk", "Pir")),
        TekaTekiGambarSoal("Wortel", "sayur akar berwarna oranye; baik untuk kesehatan mata; makanan kesukaan kelinci dalam cerita", "gambar_wortel", listOf("Ubi Jalar", "Lobak", "Cabai"))
    )
}
