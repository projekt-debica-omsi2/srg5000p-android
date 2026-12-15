package pl.rg.srg5000p

/** RGPROTOCOL - format ramki POTWIERDZONY w kodzie autokomputer (analiza statyczna), NIE sprawdzony na sprzecie.
 *  FF 02 HEX2((adres<<2)+3) HEX2(len(dane)+2) HEX2(komenda) dane HEX2(sum8) 03 ; suma = suma znakow ASCII od pola adresu do konca danych. */
object RgProtocol {
    private fun hex2(x: Int): ByteArray = String.format("%02X", x and 0xFF).toByteArray(Charsets.US_ASCII)

    fun frame(addr: Int, cmd: Int, data: ByteArray = ByteArray(0), preamble: Boolean = true): ByteArray {
        require(addr in 0..63)
        var len = if (data.size < 0xFF) (data.size and 0xFF) + 2 else 0xFF
        len = len and 0xFF; if (len == 0) len = 0xFF
        val body = hex2((addr shl 2) + 3) + hex2(len) + hex2(cmd) + data
        return build(body, preamble)
    }

    /** Zapytanie o stan (tylko odczyt): FF 02 HEX2(adres<<2) HEX2(sum) 03 */
    fun stateFrame(addr: Int, preamble: Boolean = true): ByteArray {
        require(addr in 0..63)
        return build(hex2(addr shl 2), preamble)
    }

    private fun build(body: ByteArray, preamble: Boolean): ByteArray {
        val sum = body.fold(0) { a, b -> a + (b.toInt() and 0xFF) }
        val core = byteArrayOf(0x02) + body + hex2(sum) + byteArrayOf(0x03)
        return if (preamble) byteArrayOf(0xFF.toByte()) + core else core
    }

    fun hex(b: ByteArray): String = b.joinToString(" ") { String.format("%02X", it.toInt() and 0xFF) }
}
