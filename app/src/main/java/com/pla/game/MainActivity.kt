package com.pla.game

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.batuguntingkertas.BatuGuntingKertasStartActivity
import com.pla.game.kuis.KuisStartActivity
import com.pla.game.memori.MemoriStartActivity
import com.pla.game.puzzlegeser.PuzzleGeserStartActivity
import com.pla.game.reaksicepat.ReaksiCepatStartActivity
import com.pla.game.sudokumini.SudokuMiniStartActivity
import com.pla.game.tebakangka.TebakAngkaStartActivity
import com.pla.game.tebakkata.TebakKataStartActivity
import com.pla.game.tekateki.TekaTekiStartActivity
import com.pla.game.tictactoe.TicTacToeStartActivity

/**
 * Menu utama PLA Game.
 * Menambah permainan baru cukup: tambah folder+file permainan itu,
 * satu entri di daftar ini, dan satu baris activity di AndroidManifest.
 */
class MainActivity : AppCompatActivity() {

    private val games = listOf(
        GameMenuItem("Ular Tangga", "Permainan papan klasik, kocok dadu dan naik tangga, hindari ular", com.pla.ulartangga.MainActivity::class.java),
        GameMenuItem("Catur", "Permainan catur melawan komputer atau satu lawan satu", com.pla.catur.MainActivity::class.java),
        GameMenuItem("Teka-Teki", "Jawab teka-teki Bahasa Indonesia, kumpulkan skor setinggi-tingginya", TekaTekiStartActivity::class.java),
        GameMenuItem("Tic-Tac-Toe", "Permainan X dan O melawan komputer di papan tiga kali tiga", TicTacToeStartActivity::class.java),
        GameMenuItem("Tebak Angka", "Tebak angka rahasia dari satu sampai seratus", TebakAngkaStartActivity::class.java),
        GameMenuItem("Memori Pasangan", "Buka kartu dan temukan semua pasangan yang sama", MemoriStartActivity::class.java),
        GameMenuItem("Kuis Pengetahuan", "Soal pilihan ganda pengetahuan umum dengan skor akhir", KuisStartActivity::class.java),
        GameMenuItem("Batu Gunting Kertas", "Adu batu, gunting, kertas melawan komputer", BatuGuntingKertasStartActivity::class.java),
        GameMenuItem("Tebak Kata", "Tebak kata Bahasa Indonesia huruf demi huruf", TebakKataStartActivity::class.java),
        GameMenuItem("Sudoku Mini", "Isi kotak empat kali empat dengan angka satu sampai empat", SudokuMiniStartActivity::class.java),
        GameMenuItem("Reaksi Cepat", "Ketuk secepatnya begitu sinyal muncul, catat waktu reaksimu", ReaksiCepatStartActivity::class.java),
        GameMenuItem("Puzzle Geser", "Geser ubin angka sampai urut dari satu sampai delapan", PuzzleGeserStartActivity::class.java)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val listView = findViewById<ListView>(R.id.listGames)
        // Setiap baris punya OnClickListener sendiri di adapter (jalur
        // TalkBack / ACTION_CLICK); listener ListView ini cadangan untuk
        // sentuhan fisik.
        listView.adapter = GameMenuAdapter(this, games) { item ->
            startActivity(Intent(this, item.target))
        }
        listView.setOnItemClickListener { _, _, position, _ ->
            startActivity(Intent(this, games[position].target))
        }
    }
}
