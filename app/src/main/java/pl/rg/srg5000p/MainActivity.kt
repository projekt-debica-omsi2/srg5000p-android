package pl.rg.srg5000p

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.EditText

/** Obudowa SRG-5000P + ekran oryginalnego programu (VNC z Linuksa w Termux, 127.0.0.1:5900). Przyciski = klawisze do programu.
 *  Klawisze (F1-F6, Backspace=C, Enter) sa HIPOTETYCZNE - nie potwierdzone sprzetowo. */
class MainActivity : Activity() {
    private lateinit var view: BezelView
    private lateinit var vnc: VncClient
    private val keys = mapOf("F1" to 0xFFBE, "F2" to 0xFFBF, "F3" to 0xFFC0, "F4" to 0xFFC1, "F5" to 0xFFC2, "F6" to 0xFFC3, "C" to 0xFF08, "ENTER" to 0xFF0D)

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        view = BezelView(this); setContentView(view)
        view.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        vnc = VncClient({ bm -> view.frame = bm; view.postInvalidate() }, { m -> view.message = m })
        view.onPointer = { x, y, m -> vnc.pointer(x, y, m) }
        view.onKey = { k, long -> key(k, long) }
        connect()
    }

    private fun prefs() = getSharedPreferences("rg", Context.MODE_PRIVATE)
    private fun connect() {
        val hp = prefs().getString("hp", "127.0.0.1:5900")!!.split(":")
        view.powerOn = true; view.message = "Lacze z programem w Termux..."
        vnc.start(hp[0], hp.getOrNull(1)?.toIntOrNull() ?: 5900)
    }

    private fun key(k: String, long: Boolean) {
        when (k) {
            "POWER" -> if (view.powerOn)
                AlertDialog.Builder(this).setTitle("Potwierdzenie").setMessage("Wylaczyc ekran (rozlaczyc od programu)? Program w Termux dziala dalej.")
                    .setNegativeButton("Anuluj", null).setPositiveButton("Potwierdzam") { _, _ -> vnc.stop(); view.powerOn = false }.show()
            else connect()
            "F5" -> if (long) {
                val et = EditText(this); et.setText(prefs().getString("hp", "127.0.0.1:5900"))
                AlertDialog.Builder(this).setTitle("Adres VNC (host:port)").setView(et).setNegativeButton("Anuluj", null)
                    .setPositiveButton("Zapisz") { _, _ -> prefs().edit().putString("hp", et.text.toString().trim()).apply(); vnc.stop(); connect() }.show()
            } else send("F5")
            else -> send(k)
        }
    }

    private fun send(k: String) {
        val sym = keys[k] ?: return
        Thread { vnc.key(sym, true); Thread.sleep(80); vnc.key(sym, false) }.start()
    }

    override fun onDestroy() { vnc.stop(); super.onDestroy() }
}
