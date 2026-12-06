package com.pla.game.tekateki

/**
 * Satu soal "Tebak Gambar" Teka-Teki.
 *
 * [jawaban] adalah nama yang harus ditebak, [petunjuk] adalah teks
 * ciri-ciri yang dibacakan untuk pemain TalkBack (petunjuk TIDAK boleh
 * memuat nama jawabannya), dan [gambar] adalah nama berkas drawable
 * ilustrasinya (tanpa ekstensi) di res/drawable.
 *
 * Data soal bergambar tiap tema ada di file TekaTekiGambar<Tema>.kt
 * sendiri-sendiri, terpisah dari data teks tema itu.
 */
data class TekaTekiGambarSoal(
    val jawaban: String,
    val petunjuk: String,
    val gambar: String,
    val pengecoh: List<String>
)
