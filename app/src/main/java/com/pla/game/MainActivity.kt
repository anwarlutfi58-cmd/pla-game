package com.pla.game

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.batuguntingkertas.BatuGuntingKertasStartActivity
import com.pla.game.candy.CandyStartActivity
import com.pla.game.geser2048.Geser2048StartActivity
import com.pla.game.hanoi.HanoiStartActivity
import com.pla.game.labirin.LabirinStartActivity
import com.pla.game.perangkapal.PerangKapalStartActivity
import com.pla.game.polasuara.PolaSuaraStartActivity
import com.pla.game.ranjau.RanjauStartActivity
import com.pla.game.sambungkata.SambungKataStartActivity
import com.pla.game.susunkata.SusunKataStartActivity
import com.pla.game.tebakdadu.TebakDaduStartActivity
import com.pla.game.tebakwarna.TebakWarnaStartActivity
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
        GameMenuItem("Mencocokkan Gambar", "Cocokkan tiga gambar sejenis dari permainan asli Lutfi", com.matchtriple.pro.MainActivity::class.java),
        GameMenuItem("Tic-Tac-Toe", "Permainan X dan O melawan komputer di papan tiga kali tiga", TicTacToeStartActivity::class.java),
        GameMenuItem("Tebak Angka", "Tebak angka rahasia dari satu sampai seratus", TebakAngkaStartActivity::class.java),
        GameMenuItem("Memori Pasangan", "Buka kartu dan temukan semua pasangan yang sama", MemoriStartActivity::class.java),
        GameMenuItem("Kuis Pengetahuan", "Soal pilihan ganda pengetahuan umum dengan skor akhir", KuisStartActivity::class.java),
        GameMenuItem("Batu Gunting Kertas", "Adu batu, gunting, kertas melawan komputer", BatuGuntingKertasStartActivity::class.java),
        GameMenuItem("Tebak Kata", "Tebak kata Bahasa Indonesia huruf demi huruf", TebakKataStartActivity::class.java),
        GameMenuItem("Sudoku Mini", "Isi kotak empat kali empat dengan angka satu sampai empat", SudokuMiniStartActivity::class.java),
        GameMenuItem("Reaksi Cepat", "Ketuk secepatnya begitu sinyal muncul, catat waktu reaksimu", ReaksiCepatStartActivity::class.java),
        GameMenuItem("Puzzle Geser", "Geser ubin angka sampai urut dari satu sampai delapan", PuzzleGeserStartActivity::class.java),
        GameMenuItem("Geser 2048", "Geser dan gabungkan ubin angka di papan empat kali empat sampai target tercapai", Geser2048StartActivity::class.java),
        GameMenuItem("Ikuti Pola Suara", "Dengarkan urutan nada lalu ulangi dengan tombol nada yang benar", PolaSuaraStartActivity::class.java),
        GameMenuItem("Ranjau", "Buka sel yang aman dan hindari ranjau yang tersembunyi", RanjauStartActivity::class.java),
        GameMenuItem("Labirin", "Telusuri labirin dari awal sampai pintu keluar", LabirinStartActivity::class.java),
        GameMenuItem("Menara Hanoi", "Pindahkan tumpukan cakram antar tiga tiang dengan aturan Hanoi", HanoiStartActivity::class.java),
        GameMenuItem("Sambung Kata", "Sambung kata dari huruf terakhir kata sebelumnya", SambungKataStartActivity::class.java),
        GameMenuItem("Susun Kata", "Susun huruf yang teracak menjadi kata yang benar", SusunKataStartActivity::class.java),
        GameMenuItem("Perang Kapal", "Tebak dan tenggelamkan kapal lawan di petak lautan", PerangKapalStartActivity::class.java),
        GameMenuItem("Tebak Dadu", "Tebak kategori hasil kocokan dua dadu dan kumpulkan poin", TebakDaduStartActivity::class.java),
        GameMenuItem("Tebak Warna", "Pilih ubin yang warnanya sama dengan warna yang dicari", TebakWarnaStartActivity::class.java),
        GameMenuItem("Candy", "Tukar dua permen bersebelahan, cocokkan tiga atau lebih permen sewarna dan raih tiga bintang", CandyStartActivity::class.java)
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
