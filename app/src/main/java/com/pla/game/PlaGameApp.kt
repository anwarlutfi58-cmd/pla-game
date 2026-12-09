package com.pla.game

import android.app.Application
import com.pla.game.common.seed.InstallSeed

/**
 * Kelas Application PLA Game: satu-satunya tugasnya memuat (atau membuat
 * sekali) benih acak per pemasangan di [InstallSeed] sebelum permainan
 * apa pun dibuka, supaya seluruh generator konten memakai benih khas
 * perangkat ini sejak awal.
 */
class PlaGameApp : Application() {
    override fun onCreate() {
        super.onCreate()
        InstallSeed.get(this)
    }
}
