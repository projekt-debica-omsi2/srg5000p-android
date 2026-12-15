package pl.rg.srg5000p

import android.graphics.Bitmap
import java.io.*
import java.net.InetSocketAddress
import java.net.Socket

/** Minimalny klient VNC (RFB 3.8, bez hasla, kodowanie Raw) - pokazuje ekran oryginalnego programu z Linuksa (Termux). */
class VncClient(private val onFrame: (Bitmap) -> Unit, private val onState: (String) -> Unit) {
    private var sock: Socket? = null
    private var out: DataOutputStream? = null
    @Volatile private var run = false
    @Volatile var width = 640; @Volatile var height = 480
    val connected get() = sock != null && run

    fun start(host: String, port: Int) {
        stop(); run = true
        Thread {
            while (run) {
                try { session(host, port) } catch (e: Exception) { onState("Brak polaczenia (${e.message}) - ponawiam...") }
                closeSock()
                if (run) try { Thread.sleep(3000) } catch (_: InterruptedException) {}
            }
        }.start()
    }

    fun stop() { run = false; closeSock() }
    private fun closeSock() { try { sock?.close() } catch (_: Exception) {}; sock = null; out = null }

    private fun session(host: String, port: Int) {
        onState("Lacze z $host:$port ...")
        val s = Socket(); s.connect(InetSocketAddress(host, port), 3000); s.tcpNoDelay = true; sock = s
        val inp = DataInputStream(BufferedInputStream(s.getInputStream(), 1 shl 16))
        val o = DataOutputStream(BufferedOutputStream(s.getOutputStream())); out = o
        val ver = ByteArray(12); inp.readFully(ver)
        o.write("RFB 003.008\n".toByteArray()); o.flush()
        val n = inp.readUnsignedByte()
        if (n == 0) { val l = inp.readInt(); val m = ByteArray(l); inp.readFully(m); throw IOException(String(m)) }
        val types = ByteArray(n); inp.readFully(types)
        if (!types.contains(1.toByte())) throw IOException("serwer wymaga hasla (nieobslugiwane)")
        o.writeByte(1); o.flush()
        if (inp.readInt() != 0) throw IOException("odmowa VNC")
        o.writeByte(1); o.flush()                                  // ClientInit (shared)
        width = inp.readUnsignedShort(); height = inp.readUnsignedShort()
        inp.skipBytes(16)                                          // format serwera - ustawiamy wlasny
        val nl = inp.readInt(); inp.skipBytes(nl)
        // SetPixelFormat: 32 bpp, depth 24, little-endian, true colour, max 255, shifts R16 G8 B0
        synchronized(o) {
            o.writeByte(0); o.write(ByteArray(3))
            o.writeByte(32); o.writeByte(24); o.writeByte(0); o.writeByte(1)
            o.writeShort(255); o.writeShort(255); o.writeShort(255)
            o.writeByte(16); o.writeByte(8); o.writeByte(0); o.write(ByteArray(3))
            o.writeByte(2); o.writeByte(0); o.writeShort(1); o.writeInt(0)   // SetEncodings: Raw
            o.flush()
        }
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        requestUpdate(false)
        onState("Polaczono: ${width}x$height")
        while (run) {
            when (inp.readUnsignedByte()) {
                0 -> {
                    inp.skipBytes(1); val rects = inp.readUnsignedShort()
                    repeat(rects) {
                        val x = inp.readUnsignedShort(); val y = inp.readUnsignedShort()
                        val w = inp.readUnsignedShort(); val h = inp.readUnsignedShort(); val enc = inp.readInt()
                        if (enc != 0) throw IOException("nieobslugiwane kodowanie $enc")
                        val raw = ByteArray(w * h * 4); inp.readFully(raw)
                        val px = IntArray(w * h)
                        for (i in px.indices) {
                            val b = raw[i * 4].toInt() and 0xFF; val g = raw[i * 4 + 1].toInt() and 0xFF; val r = raw[i * 4 + 2].toInt() and 0xFF
                            px[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                        }
                        if (x + w <= width && y + h <= height) bmp.setPixels(px, 0, w, x, y, w, h)
                    }
                    onFrame(bmp); requestUpdate(true)
                }
                1 -> { inp.skipBytes(1); inp.readUnsignedShort(); val c = inp.readUnsignedShort(); inp.skipBytes(c * 6) }
                2 -> {}
                3 -> { inp.skipBytes(3); val l = inp.readInt(); inp.skipBytes(l) }
                else -> throw IOException("nieznany komunikat VNC")
            }
        }
    }

    private fun requestUpdate(inc: Boolean) {
        val o = out ?: return
        synchronized(o) { o.writeByte(3); o.writeByte(if (inc) 1 else 0); o.writeShort(0); o.writeShort(0); o.writeShort(width); o.writeShort(height); o.flush() }
    }

    fun key(sym: Int, down: Boolean) {
        val o = out ?: return
        try { synchronized(o) { o.writeByte(4); o.writeByte(if (down) 1 else 0); o.writeShort(0); o.writeInt(sym); o.flush() } } catch (_: Exception) {}
    }

    fun pointer(x: Int, y: Int, mask: Int) {
        val o = out ?: return
        try { synchronized(o) { o.writeByte(5); o.writeByte(mask); o.writeShort(x.coerceIn(0, width - 1)); o.writeShort(y.coerceIn(0, height - 1)); o.flush() } } catch (_: Exception) {}
    }
}
