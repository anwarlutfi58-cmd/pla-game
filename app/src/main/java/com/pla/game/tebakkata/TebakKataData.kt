package com.pla.game.tebakkata

/** Data Tebak Kata: file ini hanya berisi daftar kata dan petunjuknya. */
data class KataTebakan(val kata: String, val petunjuk: String)

object TebakKataData {
    val daftar: List<KataTebakan> = listOf(
        KataTebakan("SEKOLAH", "Tempat anak belajar setiap hari"),
        KataTebakan("BUKU", "Benda berisi halaman untuk dibaca"),
        KataTebakan("PISANG", "Buah berkulit kuning yang disukai monyet"),
        KataTebakan("SUNGAI", "Aliran air panjang menuju laut"),
        KataTebakan("GUNUNG", "Tanah yang menjulang sangat tinggi"),
        KataTebakan("SEPEDA", "Kendaraan roda dua yang dikayuh"),
        KataTebakan("HUJAN", "Air yang turun dari langit"),
        KataTebakan("KUCING", "Hewan peliharaan yang suka mengeong"),
        KataTebakan("DOKTER", "Pekerjaan yang mengobati orang sakit"),
        KataTebakan("PELANGI", "Lengkungan warna-warni di langit setelah hujan")
    )
}
