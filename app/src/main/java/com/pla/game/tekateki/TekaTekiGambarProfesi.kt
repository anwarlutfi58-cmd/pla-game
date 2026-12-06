package com.pla.game.tekateki

/** Soal bergambar tema Profesi: data saja, terpisah dari data teks tema ini. Ilustrasi di res/drawable. */
object TekaTekiGambarProfesi {
    val soal: List<TekaTekiGambarSoal> = listOf(
        TekaTekiGambarSoal("Koki", "pekerja dapur yang memasak makanan; memakai topi tinggi putih dan celemek; bekerja di restoran atau hotel", "gambar_koki", listOf("Pramusaji", "Barista", "Penjahit")),
        TekaTekiGambarSoal("Dokter", "tenaga medis yang memeriksa dan mengobati orang sakit; memakai jas putih; alat pemeriksanya tergantung di leher", "gambar_dokter", listOf("Perawat", "Bidan", "Apoteker")),
        TekaTekiGambarSoal("Pelukis", "seniman yang membuat karya dengan cat dan kuas; memakai palet berisi warna; karyanya dipajang di galeri", "gambar_pelukis", listOf("Penulis", "Fotografer", "Pembatik"))
    )
}
