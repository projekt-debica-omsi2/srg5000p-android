package pl.rg.srg5000p

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.View

/** Natywny tester tablic w obudowie SRG-5000P. Nic nie jest wysylane automatycznie ani po polaczeniu; kazda ramka wymaga zatwierdzenia.
 *  Brak skanowania adresow, brak petli retransmisji, brak komend zmieniajacych konfiguracje/adres/firmware (0x38 reset pominiety). */
class MainActivity : Activity() {
    private lateinit var view: BezelView
    private lateinit var link: SerialLink
    private val logLines = ArrayDeque<String>()
    private var addr = 17
    private var cmd = 0
    private var writeMode = false
    private val bauds = listOf(4800, 9600, 19200)
    private val cmdsRead = listOf("STAN (tylko odczyt)", "0x00 ID (tylko odczyt)")
    private val cmdsWrite = listOf("0x0A Wyczysc", "0x08 Wyswietl")
    private fun cmds() = if (writeMode) cmdsRead + cmdsWrite else cmdsRead

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        view = BezelView(this); setContentView(view)
        view.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        link = SerialLink(this) { m -> runOnUiThread { log(m) } }
        view.onKey = { k, long -> key(k, long) }
        log("Start. Nic nie jest wysylane bez Twojego zatwierdzenia."); refresh()
    }

    private fun log(m: String) { logLines.addLast(m); while (logLines.size > 9) logLines.removeFirst(); refresh() }

    private fun frame(): ByteArray = when (cmds()[cmd]) {
        cmdsRead[0] -> RgProtocol.stateFrame(addr)
        cmdsRead[1] -> RgProtocol.frame(addr, 0x00)
        cmdsWrite[0] -> RgProtocol.frame(addr, 0x0A)
        else -> RgProtocol.frame(addr, 0x08)
    }

    private fun refresh() {
        val l = mutableListOf(
            "ADRES: %d  KOMENDA: %s".format(addr, cmds()[cmd]),
            "USB: %s  %d 8N1  TRYB ZAPISU: %s".format(if (link.connected) "POLACZONY" else "brak", link.baud, if (writeMode) "TAK" else "nie"),
            "RAMKA: " + RgProtocol.hex(frame()), "-".repeat(40))
        l += logLines
        view.screenLines = l.map { if (it.length > 52) it.take(52) else it }
    }

    private fun confirm(t: String, ok: () -> Unit) =
        AlertDialog.Builder(this).setTitle("Potwierdzenie").setMessage(t).setNegativeButton("Anuluj", null)
            .setPositiveButton("Potwierdzam") { _, _ -> ok() }.show()

    private fun key(k: String, long: Boolean) {
        when (k) {
            "F1" -> addr = (addr + 63) % 64                              // adres -1
            "F2" -> addr = (addr + 1) % 64                               // adres +1
            "F3" -> cmd = (cmd + cmds().size - 1) % cmds().size
            "F4" -> cmd = (cmd + 1) % cmds().size
            "F5" -> if (link.connected) link.disconnect() else link.connect()
            "F6" -> { link.baud = bauds[(bauds.indexOf(link.baud) + 1) % bauds.size]; if (link.connected) log("Predkosc zadziala po ponownym polaczeniu") }
            "C" -> if (long) {
                if (!writeMode) confirm("Wlaczyc TRYB ZAPISU (komendy zmieniajace tablice: wyczysc/wyswietl)?") { writeMode = true; cmd = 0; refresh() }
                else { writeMode = false; cmd = 0 }
            } else logLines.clear()
            "ENTER" -> {
                val f = frame()
                confirm("Wyslac RAMKE?\nAdres %d\n%s\n%d 8N1".format(addr, RgProtocol.hex(f), link.baud)) { link.send(f) }
            }
            "POWER" -> { if (view.powerOn) confirm("Wylaczyc (rozlaczyc USB i wyjsc)?") { link.disconnect(); view.powerOn = false; finish() } else view.powerOn = true }
        }
        refresh()
    }

    override fun onDestroy() { link.disconnect(); super.onDestroy() }
}
