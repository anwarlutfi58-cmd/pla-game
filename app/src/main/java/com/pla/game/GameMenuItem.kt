package com.pla.game

import android.app.Activity

/** Satu entri menu permainan: judul, deskripsi singkat, dan Activity tujuannya. */
data class GameMenuItem(
    val title: String,
    val description: String,
    val target: Class<out Activity>
)
