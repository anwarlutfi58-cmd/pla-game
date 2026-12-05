package com.pla.game.tebakkata

/** Logika Tebak Kata saja: kata terpilih, huruf tertebak, nyawa. Tanpa tampilan. */
class TebakKataEngine {
    var target: KataTebakan = TebakKataData.daftar.first()
        private set
    val tertebak = mutableSetOf<Char>()
    var nyawa = 6; private set
    var selesai = false; private set
    var menang = false; private set

    fun mulai() {
        target = TebakKataData.daftar.random()
        tertebak.clear()
        nyawa = 6
        selesai = false
        menang = false
    }

    fun tampilan(): String = target.kata.map { if (it in tertebak) it else '_' }.joinToString(" ")

    fun tebak(huruf: Char): String {
        if (selesai) return "Permainan sudah selesai. Tekan Main Lagi untuk kata baru."
        if (huruf in tertebak) return "Huruf $huruf sudah pernah ditebak."
        tertebak.add(huruf)
        return if (huruf in target.kata) {
            if (target.kata.all { it in tertebak }) {
                selesai = true; menang = true
                "Selamat! Kamu berhasil menebak kata ${target.kata} dengan sisa nyawa $nyawa."
            } else {
                "Benar, huruf $huruf ada pada kata ini. Nyawa masih $nyawa."
            }
        } else {
            nyawa--
            if (nyawa <= 0) {
                selesai = true
                "Nyawa habis. Kata yang benar adalah ${target.kata}. Tekan Main Lagi untuk mencoba lagi."
            } else {
                "Huruf $huruf tidak ada. Nyawa tersisa $nyawa."
            }
        }
    }
}
