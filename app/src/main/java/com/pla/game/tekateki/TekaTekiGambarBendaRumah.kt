package com.pla.game.tekateki

/** Soal bergambar tema Benda di Rumah: data saja, terpisah dari data teks tema ini. Ilustrasi di res/drawable. */
object TekaTekiGambarBendaRumah {
    val soal: List<TekaTekiGambarSoal> = listOf(
        TekaTekiGambarSoal("Kursi", "perabot berkaki empat untuk duduk; ada sandaran punggungnya; pasangannya meja", "gambar_kursi", listOf("Lemari", "Tangga", "Bufet")),
        TekaTekiGambarSoal("Lampu", "alat penerang ruangan; menyala saat gelap; ada yang digantung dan ada yang berdiri", "gambar_lampu", listOf("Lilin", "Senter", "Kipas Angin")),
        TekaTekiGambarSoal("Cangkir", "wadah kecil bertangkai untuk minuman panas; lebih kecil dari gelas; sering berpasangan dengan tatakan", "gambar_cangkir", listOf("Gelas", "Teko", "Termos"))
    )
}
