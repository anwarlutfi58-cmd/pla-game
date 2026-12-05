package com.pla.game.tebakkata

/** Logika Tebak Kata saja: kata level ini, huruf tertebak, nyawa. Tanpa tampilan. */
class TebakKataEngine {
    var target: KataTebakan = TebakKataData.bank.first()
        private set
    var level = 1; private set
    val tertebak = mutableSetOf<Char>()
    var nyawa = 7; private set
    var selesai = false; private set
    var menang = false; private set

    /** Nyawa menyusut di level tinggi agar makin menantang. */
    fun nyawaUntuk(level: Int): Int = when {
        level <= 200 -> 7
        level <= 500 -> 6
        level <= 800 -> 5
        else -> 4
    }

    fun mulai(levelBaru: Int) {
        level = levelBaru
        target = TebakKataData.untukLevel(level)
        tertebak.clear()
        nyawa = nyawaUntuk(level)
        selesai = false
        menang = false
    }

    fun tampilan(): String = target.kata.map { c ->
        when {
            !c.isLetter() -> c
            c in tertebak -> c
            else -> '_'
        }
    }.joinToString(" ")

    fun tebak(huruf: Char): String {
        if (selesai) return "Permainan sudah selesai."
        if (huruf in tertebak) return "Huruf $huruf sudah pernah ditebak."
        tertebak.add(huruf)
        return if (huruf in target.kata) {
            if (target.kata.all { !it.isLetter() || it in tertebak }) {
                selesai = true; menang = true
                "Selamat! Kamu berhasil menebak kata ${target.kata} dengan sisa nyawa $nyawa."
            } else {
                "Benar, huruf $huruf ada pada kata ini. Nyawa masih $nyawa."
            }
        } else {
            nyawa--
            if (nyawa <= 0) {
                selesai = true
                "Nyawa habis. Kata yang benar adalah ${target.kata}."
            } else {
                "Huruf $huruf tidak ada. Nyawa tersisa $nyawa."
            }
        }
    }
}
