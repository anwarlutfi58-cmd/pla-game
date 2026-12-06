package com.pla.game.tekateki

/** Data soal Teka-Teki. Menambah soal cukup edit file ini saja. */
data class TekaTekiSoal(
    val pertanyaan: String,
    val pilihan: List<String>,
    val jawabanBenar: Int,
    val penjelasan: String,
    /** Nama drawable ilustrasi untuk soal bergambar ("Tebak Gambar"); null untuk soal teks biasa. */
    val gambar: String? = null,
    /** Petunjuk teks soal bergambar, dibacakan untuk pemain TalkBack. Tidak memuat jawabannya. */
    val petunjukGambar: String? = null
)

object TekaTekiData {
    val soal: List<TekaTekiSoal> = listOf(
        TekaTekiSoal("Aku punya kota tapi tak ada rumah, punya hutan tapi tak ada pohon, punya sungai tapi tak ada air. Siapakah aku?", listOf("Peta", "Globe", "Atlas digital", "Mimpi"), 0, "Peta menggambarkan kota, hutan, dan sungai tanpa wujud aslinya."),
        TekaTekiSoal("Apa yang naik tetapi tidak pernah turun?", listOf("Balon", "Umur", "Harga beras", "Pesawat"), 1, "Umur selalu bertambah dan tidak pernah berkurang."),
        TekaTekiSoal("Aku selalu di depanmu, tetapi kamu tidak pernah bisa melihatku. Siapakah aku?", listOf("Hidung", "Masa depan", "Bayangan", "Kacamata"), 1, "Masa depan selalu ada di depan kita tetapi tidak terlihat."),
        TekaTekiSoal("Apa yang punya leher tetapi tidak punya kepala?", listOf("Gitar", "Botol", "Kemeja", "Jerapah"), 1, "Botol punya leher botol tetapi tidak punya kepala."),
        TekaTekiSoal("Semakin banyak diambil, semakin besar jadinya. Apakah itu?", listOf("Lubang", "Utang", "Kue", "Tabungan"), 0, "Lubang membesar setiap kali tanahnya diambil."),
        TekaTekiSoal("Apa yang bisa berlari tetapi tidak pernah berjalan?", listOf("Mobil", "Air sungai", "Kuda", "Angin ribut"), 1, "Air sungai dikatakan mengalir atau berlari, tetapi tidak berjalan."),
        TekaTekiSoal("Aku dibeli untuk makan, tetapi tidak pernah dimakan. Siapakah aku?", listOf("Sendok", "Piring", "Meja makan", "Kompor"), 1, "Piring dibeli untuk keperluan makan tetapi piringnya sendiri tidak dimakan."),
        TekaTekiSoal("Apa yang punya banyak kunci tetapi tidak bisa membuka satu pintu pun?", listOf("Piano", "Tukang kunci", "Brankas", "Gembok"), 0, "Piano punya banyak tuts yang disebut kunci, tetapi bukan untuk membuka pintu."),
        TekaTekiSoal("Semakin dikeringkan, semakin basah jadinya. Apakah itu?", listOf("Handuk", "Jemuran", "Spons cuci", "Baju hujan"), 0, "Handuk menyerap air saat dipakai mengeringkan, sehingga handuknya menjadi basah."),
        TekaTekiSoal("Apa yang ada di tengah-tengah laut?", listOf("Ikan", "Huruf U", "Pulau", "Perahu"), 1, "Di tengah kata laut ada huruf U."),
        TekaTekiSoal("Aku bisa dipecahkan tanpa disentuh. Siapakah aku?", listOf("Telur", "Janji", "Kaca", "Rekor lari"), 1, "Janji bisa diingkari atau dipecahkan tanpa disentuh secara fisik."),
        TekaTekiSoal("Apa yang dimiliki semua orang, semakin dipakai semakin berkurang, dan tidak bisa dibeli?", listOf("Waktu", "Nama baik", "Umur dan waktu", "Kesabaran"), 2, "Waktu dan umur terus berkurang dan tidak bisa dibeli kembali."),
        TekaTekiSoal("Benda apa yang bertambah berat justru ketika dibalik?", listOf("Angka enam menjadi sembilan", "Timbangan", "Karung beras", "Baterai"), 0, "Angka 6 bila dibalik menjadi 9, nilainya lebih besar."),
        TekaTekiSoal("Apa yang selalu datang tetapi tidak pernah tiba?", listOf("Besok", "Kereta malam", "Paket kiriman", "Hujan"), 0, "Besok selalu disebut akan datang, tetapi saat tiba ia menjadi hari ini."),
        TekaTekiSoal("Aku punya gigi tetapi tidak bisa menggigit. Siapakah aku?", listOf("Sisir", "Gergaji besi", "Resleting", "Semua jawaban benar"), 3, "Sisir, gergaji, dan resleting sama-sama punya gigi tetapi tidak menggigit."),
        TekaTekiSoal("Apa yang bisa mengelilingi dunia sambil tetap berada di sudut?", listOf("Perangko", "Satelit", "Paspor", "Kompas"), 0, "Perangko menempel di sudut amplop dan bisa terkirim keliling dunia."),
        TekaTekiSoal("Semakin banyak kamu beri makan, semakin besar dia, tetapi diberi minum dia mati. Siapakah aku?", listOf("Api", "Tanaman", "Hewan ternak", "Balon udara"), 0, "Api membesar dengan bahan bakar dan padam bila disiram air."),
        TekaTekiSoal("Apa yang turun tetapi tidak pernah naik?", listOf("Hujan", "Lift rusak", "Harga diskon", "Daun kering"), 0, "Hujan turun ke bawah dan tidak naik kembali sebagai hujan."),
        TekaTekiSoal("Aku ringan seperti bulu, tetapi orang terkuat pun tidak bisa menahanku lama. Siapakah aku?", listOf("Napas", "Kapas", "Awan", "Balon gas"), 0, "Menahan napas tidak bisa dilakukan lama, sekuat apa pun orangnya."),
        TekaTekiSoal("Apa yang punya satu mata tetapi tidak bisa melihat?", listOf("Jarum", "Kamera rusak", "Badai", "Kancing"), 0, "Jarum punya lubang yang disebut mata jarum, tetapi tidak bisa melihat."),
        TekaTekiSoal("Bila kamu menjatuhkanku, aku pecah. Bila kamu tersenyum padaku, aku tersenyum balik. Siapakah aku?", listOf("Cermin", "Layar ponsel", "Foto", "Kaca jendela"), 0, "Cermin memantulkan senyummu dan pecah bila terjatuh."),
        TekaTekiSoal("Apa yang menjadi milikmu, tetapi lebih sering dipakai orang lain daripada kamu sendiri?", listOf("Namamu", "Sepedamu", "Bajumu", "Ponselmu"), 0, "Nama kita lebih sering disebut oleh orang lain."),
        TekaTekiSoal("Aku berbicara tanpa mulut dan mendengar tanpa telinga. Siapakah aku?", listOf("Gema", "Radio", "Telepon", "Rekaman"), 0, "Gema memantulkan suara tanpa mulut dan telinga."),
        TekaTekiSoal("Apa yang bisa diisi tanpa pernah penuh, dan semakin diisi semakin ringan?", listOf("Balon yang diisi udara", "Ember bocor", "Perut kenyang", "Tas kosong"), 0, "Balon berisi udara atau gas ringan terasa tetap ringan.")
    )
}
