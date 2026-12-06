package com.pla.game.tebakwarna

/**
 * Data warna Tebak Warna: nama warna Bahasa Indonesia dan nilai warnanya.
 * File ini hanya berisi data warna.
 */
object TebakWarnaData {
    data class Warna(val nama: String, val argb: Int)

    val daftar: List<Warna> = listOf(
        Warna("Merah", 0xFFE53935.toInt()),
        Warna("Biru", 0xFF1E88E5.toInt()),
        Warna("Hijau", 0xFF43A047.toInt()),
        Warna("Kuning", 0xFFFDD835.toInt()),
        Warna("Oranye", 0xFFFB8C00.toInt()),
        Warna("Ungu", 0xFF8E24AA.toInt()),
        Warna("Merah Muda", 0xFFEC407A.toInt()),
        Warna("Cokelat", 0xFF6D4C41.toInt()),
        Warna("Hitam", 0xFF212121.toInt()),
        Warna("Putih", 0xFFF5F5F5.toInt()),
        Warna("Abu-abu", 0xFF757575.toInt()),
        Warna("Biru Muda", 0xFF29B6F6.toInt()),
        Warna("Hijau Muda", 0xFF9CCC65.toInt()),
        Warna("Emas", 0xFFD4A017.toInt()),
        Warna("Perak", 0xFFB0BEC5.toInt()),
        Warna("Krem", 0xFFD7CCC8.toInt()),
        Warna("Toska", 0xFF26A69A.toInt()),
        Warna("Marun", 0xFF8E0000.toInt())
    )

    /** Warna teks yang terbaca di atas warna ini: hitam untuk warna terang, putih untuk warna gelap. */
    fun teksDiAtas(argb: Int): Int {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        val terang = (0.299 * r + 0.587 * g + 0.114 * b) > 150
        return if (terang) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
    }
}
