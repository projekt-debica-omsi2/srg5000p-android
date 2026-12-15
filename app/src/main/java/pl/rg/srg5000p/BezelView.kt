package pl.rg.srg5000p

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View

/** Obudowa SRG-5000P (Canvas, bez HTML). W otworze: ekran oryginalnego programu (VNC). Dotyk w ekran = mysz, przyciski = klawisze. */
class BezelView(ctx: Context) : View(ctx) {
    private class Btn(val name: String, val x: Float, val y: Float, val w: Float, val h: Float, val label: String, val round: Boolean = false)
    private val LW = 930f; private val LH = 640f
    private val hx = 150f; private val hy = 80f; private val hw = 640f; private val hh = 480f
    private val rx = hx + hw + 40
    private val btns = listOf(
        Btn("POWER", 50f, 70f, 50f, 50f, "", true),
        Btn("F1", 42f, 145f, 66f, 56f, "▷"), Btn("F2", 42f, 227f, 66f, 56f, "▷"),
        Btn("F3", 42f, 309f, 66f, 56f, "▷"), Btn("F4", 42f, 391f, 66f, 56f, "▷"),
        Btn("F5", rx + 18, 150f, 66f, 56f, "⊘"), Btn("F6", rx + 18, 230f, 66f, 56f, "⇄"),
        Btn("C", rx + 18, 310f, 66f, 56f, "C"), Btn("ENTER", rx + 2, 470f, 100f, 64f, "ENTER ↵")
    )
    @Volatile var frame: Bitmap? = null
    var message: String = ""; set(v) { field = v; postInvalidate() }
    var powerOn = true; set(v) { field = v; postInvalidate() }
    var onKey: (String, Boolean) -> Unit = { _, _ -> }
    var onPointer: (Int, Int, Int) -> Unit = { _, _, _ -> }   // x,y w pikselach ekranu, maska przyciskow
    private var pressed: Btn? = null; private var downT = 0L; private var inScreen = false
    private val p = Paint(Paint.ANTI_ALIAS_FLAG); private val fp = Paint(Paint.FILTER_BITMAP_FLAG)
    private fun sc() = minOf(width / LW, height / LH)
    private fun ox() = (width - LW * sc()) / 2; private fun oy() = (height - LH * sc()) / 2

    override fun onDraw(c: Canvas) {
        c.drawColor(Color.parseColor("#15171a"))
        c.save(); c.translate(ox(), oy()); c.scale(sc(), sc())
        p.style = Paint.Style.FILL; p.color = Color.parseColor("#8f8c84"); c.drawRoundRect(4f, 4f, LW - 4, LH - 4, 28f, 28f, p)
        p.color = Color.parseColor("#6d6b64"); c.drawRoundRect(hx - 14, hy - 14, hx + hw + 14, hy + hh + 14, 14f, 14f, p)
        p.color = Color.BLACK; c.drawRect(hx, hy, hx + hw, hy + hh, p)
        val bm = frame
        if (powerOn && bm != null) c.drawBitmap(bm, null, RectF(hx, hy, hx + hw, hy + hh), fp)
        else { p.color = Color.parseColor("#888888"); p.textSize = 20f; p.typeface = Typeface.DEFAULT
            c.drawText(if (!powerOn) "Wylaczony - czerwony przycisk wlacza" else message, hx + 30, hy + hh / 2, p) }
        p.color = Color.parseColor("#222222"); c.drawOval(rx + 40, 62f, rx + 66, 88f, p)
        p.color = Color.parseColor("#c9c6bd"); c.drawRect(rx + 14, 100f, rx + 88, 134f, p)
        p.color = Color.parseColor("#111111"); c.drawOval(42f, 480f, 104f, 542f, p)
        for (b in btns) {
            val down = b === pressed
            if (b.round) { p.color = if (powerOn) Color.parseColor("#d00000") else Color.parseColor("#4a1515"); c.drawOval(b.x, b.y, b.x + b.w, b.y + b.h, p) }
            else {
                p.color = Color.parseColor("#77746d"); c.drawRoundRect(b.x, b.y + 4, b.x + b.w, b.y + b.h + 4, 10f, 10f, p)
                p.color = if (down) Color.parseColor("#9fd3b0") else Color.parseColor("#d6d3cb"); c.drawRoundRect(b.x, b.y, b.x + b.w, b.y + b.h, 10f, 10f, p)
                p.color = if (b.name == "C") Color.parseColor("#d21f1f") else Color.parseColor("#222222")
                p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.DEFAULT_BOLD; p.textSize = if (b.name == "ENTER") 15f else 26f
                c.drawText(b.label, b.x + b.w / 2, b.y + b.h / 2 + 9, p); p.textAlign = Paint.Align.LEFT
            }
        }
        p.color = Color.parseColor("#333333"); p.textSize = 14f; p.typeface = Typeface.DEFAULT; c.drawText("SRG-5000P", LW / 2 - 40, hy + hh + 44, p)
        c.restore()
    }

    private fun lx(ex: Float) = (ex - ox()) / sc()
    private fun ly(ey: Float) = (ey - oy()) / sc()
    private fun hit(ex: Float, ey: Float): Btn? { val x = lx(ex); val y = ly(ey)
        return btns.firstOrNull { x >= it.x && x <= it.x + it.w && y >= it.y && y <= it.y + it.h } }
    private fun inHole(ex: Float, ey: Float) = lx(ex) in hx..(hx + hw) && ly(ey) in hy..(hy + hh)

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val sx = (lx(e.x) - hx).toInt(); val sy = (ly(e.y) - hy).toInt()
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (powerOn && inHole(e.x, e.y)) { inScreen = true; onPointer(sx, sy, 1) }
                else { pressed = hit(e.x, e.y); downT = System.currentTimeMillis(); invalidate() }
            }
            MotionEvent.ACTION_MOVE -> if (inScreen) onPointer(sx, sy, 1)
            MotionEvent.ACTION_UP -> {
                if (inScreen) { onPointer(sx, sy, 0); inScreen = false }
                else { val b = pressed; pressed = null; invalidate()
                    if (b != null && hit(e.x, e.y) === b) onKey(b.name, System.currentTimeMillis() - downT > 700) }
            }
            MotionEvent.ACTION_CANCEL -> { if (inScreen) onPointer(sx, sy, 0); inScreen = false; pressed = null; invalidate() }
        }
        return true
    }
}
