package com.pla.game.candy

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Candy: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object CandyNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Candy"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, CandyHelpActivity::class.java))
        }
    }

    /**
     * Teks keadaan permainan untuk tombol Sebutkan Keadaan: skor, target,
     * sisa langkah, dan semua permen khusus di papan beserta posisinya.
     */
    fun sebutkanKeadaan(engine: CandyEngine): String {
        val sb = StringBuilder()
        sb.append("Skor ${engine.skor} dari target ${engine.target}. ")
        sb.append("Langkah tersisa ${engine.langkahTersisa}. ")
        val khusus = mutableListOf<String>()
        for (baris in 0 until CandyEngine.UKURAN) {
            for (kolom in 0 until CandyEngine.UKURAN) {
                if (engine.papanKhusus[baris][kolom] != CandyEngine.BIASA) {
                    khusus.add(
                        "permen ${engine.namaPermen(baris, kolom)} di baris ${baris + 1} kolom ${kolom + 1}"
                    )
                }
            }
        }
        if (khusus.isEmpty()) {
            sb.append("Tidak ada permen khusus di papan.")
        } else {
            sb.append("Ada ${khusus.size} permen khusus di papan: ")
            sb.append(khusus.joinToString("; "))
            sb.append(".")
        }
        return sb.toString()
    }
}
