package com.pla.game.common.seed

import android.content.Context
import java.security.SecureRandom

/**
 * Benih acak unik per pemasangan aplikasi (satu perangkat = satu benih).
 *
 * Dibuat SEKALI saat aplikasi pertama kali dijalankan (lewat
 * [com.pla.game.PlaGameApp]) dengan [SecureRandom], lalu disimpan
 * permanen di SharedPreferences "pla_install_seed". Semua pembangkit
 * konten level memakai benih gabungan [mix] dari benih ini + id
 * permainan + nomor level, sehingga:
 *  - isi level yang sama BERBEDA antar perangkat (antar pemain), dan
 *  - perjalanan satu pemain bisa memakai dek tanpa pengulangan yang
 *    urutannya khas perangkat itu.
 *
 * Benih tidak pernah berubah sesudah dibuat, jadi progres pemain lama
 * tidak ter-reset. Untuk uji, [overrideForTest] memasang nilai tetap.
 */
object InstallSeed {
    private const val PREFS = "pla_install_seed"
    private const val KEY = "seed_v1"

    /** Nilai cadangan deterministik bila benih belum pernah dimuat. */
    const val DEFAULT_SEED: Long = 4_294_967_291L

    @Volatile
    private var cached: Long? = null

    /** Muat (atau buat sekali) benih pemasangan ini. Idempoten. */
    fun get(context: Context): Long {
        cached?.let { return it }
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var nilai = prefs.getLong(KEY, 0L)
        if (nilai == 0L) {
            do {
                nilai = SecureRandom().nextLong()
            } while (nilai == 0L)
            prefs.edit().putLong(KEY, nilai).apply()
        }
        cached = nilai
        return nilai
    }

    /** Benih saat ini; [DEFAULT_SEED] bila belum dimuat (mis. di uji murni). */
    fun current(): Long = cached ?: DEFAULT_SEED

    /** Khusus uji: pasang nilai benih tetap (null = kembali ke bawaan). */
    fun overrideForTest(seed: Long?) {
        cached = seed
    }

    /**
     * Campur (benih pemasangan, id permainan, level, ekstra) menjadi satu
     * benih 64-bit. Memakai pengacakan SplitMix64 yang bijektif pada tiap
     * langkahnya, jadi level berbeda selalu memberi benih berbeda dan
     * perangkat berbeda memberi rangkaian yang berbeda pula.
     */
    fun mix(gameId: Long, level: Int, extra: Long = 0L): Long {
        var z = current() + 0x9E3779B97F4A7C15uL.toLong()
        z = splitmix(z + gameId * 0xBF58476D1CE4E5B9uL.toLong())
        z = splitmix(z + level.toLong() * 0x94D049BB133111EBuL.toLong())
        z = splitmix(z + extra * 0x2545F4914F6CDD1DuL.toLong())
        return z
    }

    private fun splitmix(z0: Long): Long {
        var z = z0 + 0x9E3779B97F4A7C15uL.toLong()
        z = (z xor (z ushr 30)) * 0xBF58476D1CE4E5B9uL.toLong()
        z = (z xor (z ushr 27)) * 0x94D049BB133111EBuL.toLong()
        return z xor (z ushr 31)
    }
}
