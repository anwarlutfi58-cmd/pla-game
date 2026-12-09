package com.pla.game.tekateki

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Penggambar soal bergambar generatif Teka-Teki: menggambar satu
 * [ObjekGen] dari primitif bentuknya langsung di kanvas (vektor, jadi
 * tajam di segala ukuran layar), dengan warna utama dari palet, warna
 * latar dari daftar latar, dan pilihan dibalik horizontal. Logika
 * gambarnya cermin dari pratinjau SVG yang diperiksa pembangun.
 */
class TekaTekiGambarGenDrawable(
    private val objek: ObjekGen,
    private val palet: Int,
    private val latar: Int,
    private val balik: Boolean
) : Drawable() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val skala = min(b.width(), b.height()) / 100f
        val geserX = b.left + (b.width() - skala * 100f) / 2f
        val geserY = b.top + (b.height() - skala * 100f) / 2f
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor(TekaTekiGambarGen.LATAR[latar % TekaTekiGambarGen.LATAR.size])
        canvas.drawRect(b, paint)
        canvas.save()
        canvas.translate(geserX, geserY)
        if (balik) {
            canvas.translate(100f * skala, 0f)
            canvas.scale(-1f, 1f)
        }
        canvas.scale(skala, skala)
        for (bentuk in objek.bentuk) gambarBentuk(canvas, bentuk)
        canvas.restore()
    }

    private fun warnaUntuk(bentuk: BentukGen): Int {
        val utama = Color.parseColor(objek.warnaUtama[palet % objek.warnaUtama.size])
        return when (bentuk.peran) {
            PeranGen.UTAMA -> utama
            PeranGen.AKSEN -> Color.parseColor(objek.warnaAksen)
            PeranGen.GELAP -> campur(utama, Color.BLACK, 0.38f)
            PeranGen.TERANG -> campur(utama, Color.WHITE, 0.38f)
            PeranGen.HITAM -> Color.parseColor("#212121")
            PeranGen.PUTIH -> Color.WHITE
            PeranGen.LATARW -> Color.parseColor(TekaTekiGambarGen.LATAR[latar % TekaTekiGambarGen.LATAR.size])
            PeranGen.KHUSUS -> Color.parseColor(bentuk.warnaMentah ?: "#000000")
        }
    }

    private fun campur(a: Int, b: Int, t: Float): Int = Color.rgb(
        (Color.red(a) + (Color.red(b) - Color.red(a)) * t).toInt(),
        (Color.green(a) + (Color.green(b) - Color.green(a)) * t).toInt(),
        (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t).toInt()
    )

    private fun gambarBentuk(canvas: Canvas, s: BentukGen) {
        paint.color = warnaUntuk(s)
        when (s.jenis) {
            JenisGen.LINGKARAN -> {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(s.x, s.y, s.w / 2f, paint)
            }
            JenisGen.OVAL -> putar(canvas, s) {
                paint.style = Paint.Style.FILL
                canvas.drawOval(RectF(s.x - s.w / 2f, s.y - s.h / 2f, s.x + s.w / 2f, s.y + s.h / 2f), paint)
            }
            JenisGen.KOTAK -> putar(canvas, s) {
                paint.style = Paint.Style.FILL
                canvas.drawRect(RectF(s.x, s.y, s.x + s.w, s.y + s.h), paint)
            }
            JenisGen.KOTAK_BULAT -> putar(canvas, s) {
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(RectF(s.x, s.y, s.x + s.w, s.y + s.h), 7f, 7f, paint)
            }
            JenisGen.SEGITIGA -> {
                paint.style = Paint.Style.FILL
                val path = Path()
                path.moveTo(s.x + s.w / 2f, s.y)
                path.lineTo(s.x + s.w, s.y + s.h)
                path.lineTo(s.x, s.y + s.h)
                path.close()
                canvas.drawPath(path, paint)
            }
            JenisGen.GARIS -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 5f
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(s.x, s.y, s.x + s.w, s.y + s.h, paint)
            }
            JenisGen.CINCIN -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 6f
                canvas.drawCircle(s.x, s.y, s.w / 2f, paint)
            }
            JenisGen.BINTANG -> {
                paint.style = Paint.Style.FILL
                val path = Path()
                for (i in 0 until 10) {
                    val sudut = -Math.PI / 2 + i * Math.PI / 5
                    val r = if (i % 2 == 0) s.w / 2f else s.w / 5f
                    val px = (s.x + s.w / 2f + r * cos(sudut)).toFloat()
                    val py = (s.y + s.h / 2f + r * sin(sudut)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                canvas.drawPath(path, paint)
            }
            JenisGen.SETENGAH -> {
                paint.style = Paint.Style.FILL
                val path = Path()
                val oval = RectF(s.x, s.y, s.x + s.w, s.y + 2f * s.h)
                path.addArc(oval, 180f, 180f)
                path.close()
                canvas.drawPath(path, paint)
            }
        }
        paint.style = Paint.Style.FILL
    }

    private inline fun putar(canvas: Canvas, s: BentukGen, blok: () -> Unit) {
        if (s.putar == 0f) {
            blok()
            return
        }
        val cx = if (s.jenis == JenisGen.OVAL) s.x else s.x + s.w / 2f
        val cy = if (s.jenis == JenisGen.OVAL) s.y else s.y + s.h / 2f
        canvas.save()
        canvas.rotate(s.putar, cx, cy)
        blok()
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Drawable opacity")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}
