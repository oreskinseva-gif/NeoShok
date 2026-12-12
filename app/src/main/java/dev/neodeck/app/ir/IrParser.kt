package dev.neodeck.app.ir

/**
 * Парсер файлов Flipper IR (.ir).
 *
 * Кодирование протоколов адаптировано из Dolphy (unvoiddd/Dolphy-App,
 * cameleonnbss/dolphy-enhanced), лицензия GPL-3.0.
 */
object IrParser {

    fun parse(text: String): List<IrButton> {
        val out = mutableListOf<IrButton>()
        var block = mutableListOf<String>()

        fun flush() {
            parseBlock(block)?.let(out::add)
            block = mutableListOf()
        }

        for (line in text.lineSequence()) {
            if (line.trimStart().startsWith("name:")) {
                flush()
                block = mutableListOf(line)
            } else if (block.isNotEmpty()) {
                block.add(line)
            }
        }
        flush()
        return out
    }

    private fun parseBlock(lines: List<String>): IrButton? {
        if (lines.isEmpty()) return null

        var name: String? = null
        var freq = 38000
        var freqSet = false
        var pattern: IntArray? = null
        var proto: String? = null
        var addressBytes = listOf<Int>()
        var commandBytes = listOf<Int>()

        for (line in lines) {
            val t = line.trim()
            when {
                t.startsWith("name:") -> name = t.substringAfter(':').trim()
                t.startsWith("frequency:") -> {
                    freq = t.substringAfter(':').trim().toFloatOrNull()?.toInt() ?: freq
                    freqSet = true
                }
                t.startsWith("data:") -> {
                    pattern = t.substringAfter(':').trim()
                        .split(Regex("\\s+"))
                        .mapNotNull { it.toIntOrNull() }
                        .toIntArray()
                        .takeIf { it.isNotEmpty() }
                }
                t.startsWith("protocol:") -> proto = t.substringAfter(':').trim()
                t.startsWith("address:") -> addressBytes = parseHexBytes(t.substringAfter(':'))
                t.startsWith("command:") -> commandBytes = parseHexBytes(t.substringAfter(':'))
            }
        }

        val buttonName = name ?: return null
        val rawPattern = pattern
        if (rawPattern != null) {
            return IrButton(buttonName, freq, rawPattern, proto ?: "RAW")
        }

        val protoKey = proto?.uppercase() ?: return null
        if (addressBytes.isEmpty() || commandBytes.isEmpty()) return null

        val addressInt = bytesToIntLE(addressBytes)
        val commandInt = bytesToIntLE(commandBytes)

        val pat: IntArray? = when (protoKey) {
            "NEC" -> {
                val address = addressInt and 0xFF
                val command = commandInt and 0xFF
                val data = address or ((address.inv() and 0xFF) shl 8) or
                    ((command and 0xFF) shl 16) or ((command.inv() and 0xFF) shl 24)
                buildPdwm(9000, 4500, 560, 1690, 560, 560, intToBytesLE(data, 4), 32)
            }
            "NECEXT" -> {
                val address = addressInt and 0xFFFF
                val command = commandInt and 0xFFFF
                val data = address or ((command and 0xFFFF) shl 16)
                buildPdwm(9000, 4500, 560, 1690, 560, 560, intToBytesLE(data, 4), 32)
            }
            "NEC42" -> {
                val address = addressInt and 0x1FFF
                val command = commandInt and 0xFF
                val data1 = (address and 0x1FFF) or
                    ((address.inv() and 0x1FFF) shl 13) or
                    ((command and 0x3F) shl 26)
                val data2 = ((command and 0xC0) ushr 6) or
                    ((command.inv() and 0xFF) shl 2)
                val bytes = ByteArray(8)
                val b1 = intToBytesLE(data1, 4)
                val b2 = intToBytesLE(data2, 4)
                System.arraycopy(b1, 0, bytes, 0, 4)
                System.arraycopy(b2, 0, bytes, 4, 4)
                buildPdwm(9000, 4500, 560, 1690, 560, 560, bytes, 42)
            }
            "SAMSUNG32" -> {
                val address = addressInt and 0xFF
                val command = commandInt and 0xFF
                val data = address or (address shl 8) or
                    ((command and 0xFF) shl 16) or ((command.inv() and 0xFF) shl 24)
                buildPdwm(4500, 4500, 550, 1650, 550, 550, intToBytesLE(data, 4), 32)
            }
            "KASEIKYO" -> {
                val address = addressInt and 0x3FFFFFF
                val command = commandInt and 0x3FF
                val data = ByteArray(6)
                val id = (address ushr 24) and 0x3
                val vendorId = (address ushr 8) and 0xFFFF
                val genre1 = (address ushr 4) and 0xF
                val genre2 = address and 0xF
                data[0] = (vendorId and 0xFF).toByte()
                data[1] = ((vendorId ushr 8) and 0xFF).toByte()
                var vendorParity = (data[0].toInt() and 0xFF) xor (data[1].toInt() and 0xFF)
                vendorParity = (vendorParity and 0xF) xor (vendorParity ushr 4)
                data[2] = ((vendorParity and 0xF) or (genre1 shl 4)).toByte()
                data[3] = ((genre2 and 0xF) or ((command and 0xF) shl 4)).toByte()
                data[4] = ((id shl 6) or ((command ushr 4) and 0x3F)).toByte()
                data[5] = (data[2].toInt() xor data[3].toInt() xor data[4].toInt()).toByte()
                buildPdwm(3456, 1728, 432, 1296, 432, 432, data, 48)
            }
            "RCA" -> {
                val address = addressInt and 0xF
                val command = commandInt and 0xFF
                val data = address or ((command and 0xFF) shl 4) or
                    ((address.inv() and 0xF) shl 12) or ((command.inv() and 0xFF) shl 16)
                buildPdwm(4000, 4000, 500, 2000, 500, 1000, intToBytesLE(data, 4), 24)
            }
            "PIONEER" -> {
                val address = addressInt and 0xFF
                val command = commandInt and 0xFF
                val data = ByteArray(5)
                data[0] = address.toByte()
                data[1] = (address.inv() and 0xFF).toByte()
                data[2] = command.toByte()
                data[3] = (command.inv() and 0xFF).toByte()
                data[4] = 0
                buildPdwm(8500, 4225, 500, 1500, 500, 500, data, 33)
            }
            "SIRC" -> {
                val address = addressInt and 0x1F
                val command = commandInt and 0x7F
                val data = command or (address shl 7)
                buildPdwm(2400, 600, 1200, 600, 600, 600, intToBytesLE(data, 3), 12)
            }
            "SIRC15" -> {
                val address = addressInt and 0xFF
                val command = commandInt and 0x7F
                val data = command or (address shl 7)
                buildPdwm(2400, 600, 1200, 600, 600, 600, intToBytesLE(data, 3), 15)
            }
            "SIRC20" -> {
                val address = addressInt and 0x1FFF
                val command = commandInt and 0x7F
                val data = command or (address shl 7)
                buildPdwm(2400, 600, 1200, 600, 600, 600, intToBytesLE(data, 4), 20)
            }
            "RC5", "RC5X" -> {
                val address = addressInt and 0x1F
                val command = commandInt and 0x3F
                var data = 0x01
                if (protoKey == "RC5") data = data or 0x02
                data = data or ((reverseByte(address) ushr 3) shl 3)
                data = data or ((reverseByte(command) ushr 2) shl 8)
                val b0 = (data.inv() and 0xFF).toByte()
                val b1 = ((data ushr 8).inv() and 0xFF).toByte()
                buildManchester(0, 0, 888, byteArrayOf(b0, b1), 14)
            }
            "RC6" -> {
                val address = addressInt and 0xFF
                val command = commandInt and 0xFF
                var data = 0x01
                data = data or (reverseByte(address) shl 5)
                data = data or (reverseByte(command) shl 13)
                buildManchester(2666, 889, 444, intToBytesLE(data, 4), 21, toggleBitDoubleIndex = 4)
            }
            else -> null
        }

        return pat?.let {
            IrButton(
                name = buttonName,
                frequency = if (freqSet) freq else protocolFrequency(protoKey, freq),
                pattern = it,
                protocol = protoKey,
            )
        }
    }

    private fun protocolFrequency(proto: String, defaultFreq: Int): Int = when (proto) {
        "SIRC", "SIRC15", "SIRC20", "PIONEER" -> 40000
        "RC5", "RC5X", "RC6" -> 36000
        else -> defaultFreq
    }

    private fun parseHexBytes(raw: String): List<Int> {
        if (raw.isBlank()) return emptyList()
        return raw.trim().split(Regex("\\s+")).mapNotNull { it.toIntOrNull(16) }
    }

    private fun bytesToIntLE(bytes: List<Int>): Int {
        var value = 0
        for (i in bytes.indices) {
            value = value or ((bytes[i] and 0xFF) shl (8 * i))
        }
        return value
    }

    private fun intToBytesLE(value: Int, count: Int): ByteArray {
        val out = ByteArray(count)
        for (i in 0 until count) {
            out[i] = ((value ushr (8 * i)) and 0xFF).toByte()
        }
        return out
    }

    private fun reverseByte(value: Int): Int {
        var v = value and 0xFF
        var out = 0
        for (i in 0 until 8) {
            if ((v and (1 shl i)) != 0) out = out or (1 shl (7 - i))
        }
        return out and 0xFF
    }

    private fun buildPdwm(
        preambleMark: Int,
        preambleSpace: Int,
        bit1Mark: Int,
        bit1Space: Int,
        bit0Mark: Int,
        bit0Space: Int,
        data: ByteArray,
        bits: Int,
    ): IntArray {
        val out = ArrayList<Int>(2 + bits * 2 + 1)
        if (preambleMark > 0) out.add(preambleMark)
        if (preambleSpace > 0) out.add(preambleSpace)
        val pwm = bit1Space == bit0Space
        for (i in 0 until bits) {
            val b = (data[i / 8].toInt() ushr (i % 8)) and 0x1
            if (b == 1) {
                out.add(bit1Mark)
                if (!pwm || i != bits - 1) out.add(bit1Space)
            } else {
                out.add(bit0Mark)
                if (!pwm || i != bits - 1) out.add(bit0Space)
            }
        }
        if (!pwm) out.add(bit1Mark)
        return out.toIntArray()
    }

    private fun buildManchester(
        preambleMark: Int,
        preambleSpace: Int,
        halfBit: Int,
        data: ByteArray,
        bits: Int,
        toggleBitDoubleIndex: Int = -1,
    ): IntArray {
        val out = ArrayList<Int>(2 + bits * 2)
        var currentLevelMark = true

        fun emit(markLevel: Boolean, duration: Int) {
            if (duration <= 0) return
            if (out.isEmpty()) {
                if (!markLevel) {
                    out.add(1)
                    currentLevelMark = true
                }
            }
            if (out.isEmpty()) {
                out.add(duration)
                currentLevelMark = markLevel
                return
            }
            if (currentLevelMark == markLevel) {
                out[out.lastIndex] = out.last() + duration
            } else {
                out.add(duration)
                currentLevelMark = markLevel
            }
        }

        if (preambleMark > 0) emit(true, preambleMark)
        if (preambleSpace > 0) emit(false, preambleSpace)

        for (i in 0 until bits) {
            val b = (data[i / 8].toInt() ushr (i % 8)) and 0x1
            val firstIsMark = b == 1
            val firstDur = halfBit * if (i == toggleBitDoubleIndex) 2 else 1
            emit(firstIsMark, firstDur)
            emit(!firstIsMark, halfBit)
        }
        return out.toIntArray()
    }
}
