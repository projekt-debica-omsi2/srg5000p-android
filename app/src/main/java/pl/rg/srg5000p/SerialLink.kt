package pl.rg.srg5000p

import android.app.PendingIntent
import android.content.*
import android.hardware.usb.UsbManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber

/** Konwerter USB-RS485 przez OTG. NIE ustawia RTS/DTR (konwerter ma sam sterowac kierunkiem). Nic nie wysyla samo z siebie. */
class SerialLink(private val ctx: Context, private val log: (String) -> Unit) {
    private val ACTION = "pl.rg.srg5000p.USB"
    private var port: UsbSerialPort? = null
    @Volatile private var running = false
    var baud = 9600
    val connected get() = port != null

    fun connect() {
        val mgr = ctx.getSystemService(Context.USB_SERVICE) as UsbManager
        val drv = UsbSerialProber.getDefaultProber().findAllDrivers(mgr).firstOrNull()
        if (drv == null) { log("Brak konwertera USB (OTG?)"); return }
        if (!mgr.hasPermission(drv.device)) {
            val flags = if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
            val pi = PendingIntent.getBroadcast(ctx, 0, Intent(ACTION).setPackage(ctx.packageName), flags)
            val rcv = object : BroadcastReceiver() {
                override fun onReceive(c: Context, i: Intent) { ctx.unregisterReceiver(this); open(mgr, drv) }
            }
            ContextCompat.registerReceiver(ctx, rcv, IntentFilter(ACTION), ContextCompat.RECEIVER_NOT_EXPORTED)
            mgr.requestPermission(drv.device, pi); log("Zezwol na dostep do USB"); return
        }
        open(mgr, drv)
    }

    private fun open(mgr: UsbManager, drv: com.hoho.android.usbserial.driver.UsbSerialDriver) {
        try {
            val con = mgr.openDevice(drv.device) ?: run { log("Brak zgody USB"); return }
            val p = drv.ports[0]; p.open(con)
            p.setParameters(baud, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)   // 8N1; RTS/DTR nietkniete
            port = p; running = true; log("Polaczono: %d 8N1".format(baud))
            Thread { readLoop(p) }.start()
        } catch (e: Exception) { log("Blad USB: " + e.message); port = null }
    }

    private fun readLoop(p: UsbSerialPort) {
        val buf = ByteArray(256)
        while (running) {
            try { val n = p.read(buf, 300); if (n > 0) log("RX: " + RgProtocol.hex(buf.copyOf(n))) } catch (e: Exception) { break }
        }
    }

    /** Wywolywane WYLACZNIE po zatwierdzeniu przez operatora. */
    fun send(b: ByteArray) {
        val p = port ?: run { log("Brak polaczenia - nie wyslano"); return }
        try { p.write(b, 1000); log("TX: " + RgProtocol.hex(b)) } catch (e: Exception) { log("Blad TX: " + e.message) }
    }

    fun disconnect() { running = false; try { port?.close() } catch (_: Exception) {}; port = null; log("Rozlaczono") }
}
