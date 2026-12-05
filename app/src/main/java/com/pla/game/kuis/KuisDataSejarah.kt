package com.pla.game.kuis

/** Bank soal Kuis kategori Sejarah: file ini hanya berisi soal sejarah Indonesia. */
object KuisDataSejarah {
    val soal: List<KuisSoal> = listOf(
        KuisSoal("Siapa proklamator kemerdekaan Indonesia bersama Mohammad Hatta?", listOf("Soeharto", "Soekarno", "Jenderal Sudirman", "Tan Malaka"), 1),
        KuisSoal("Kemerdekaan Indonesia diproklamasikan pada tahun?", listOf("1942", "1945", "1949", "1950"), 1),
        KuisSoal("Kerajaan kuno terbesar yang berpusat di Jawa Timur adalah?", listOf("Sriwijaya", "Majapahit", "Demak", "Banten"), 1),
        KuisSoal("Pahlawan wanita yang berasal dari Aceh adalah?", listOf("Kartini", "Cut Nyak Dien", "Dewi Sartika", "Martha Christina Tiahahu"), 1),
        KuisSoal("Presiden pertama Republik Indonesia adalah?", listOf("Soeharto", "Soekarno", "B. J. Habibie", "Abdurrahman Wahid"), 1),
        KuisSoal("Sumpah Pemuda diikrarkan pada tahun?", listOf("1908", "1928", "1945", "1965"), 1),
        KuisSoal("Teks proklamasi kemerdekaan dibacakan di kota?", listOf("Bandung", "Jakarta", "Yogyakarta", "Surabaya"), 1),
        KuisSoal("Perang Diponegoro terjadi di wilayah?", listOf("Sumatra", "Jawa", "Kalimantan", "Sulawesi"), 1),
        KuisSoal("Organisasi pergerakan nasional pertama yang berdiri tahun 1908 adalah?", listOf("Budi Utomo", "Sarekat Islam", "Partai Nasional Indonesia", "Muhammadiyah"), 0),
        KuisSoal("Hari Kebangkitan Nasional diperingati setiap tanggal?", listOf("1 Juni", "20 Mei", "28 Oktober", "10 November"), 1)
    )
}
