package com.example.itantra.semantic.protocol

object CRC16 {

    private const val POLYNOMIAL = 0x1021
    private const val INITIAL_VALUE = 0xFFFF

    fun compute(data: ByteArray): Int {
        var crc = INITIAL_VALUE

        for (byte in data) {
            crc = crc xor ((byte.toInt() and 0xFF) shl 8)

            repeat(8) {
                crc = if ((crc and 0x8000) != 0) {
                    ((crc shl 1) xor POLYNOMIAL) and 0xFFFF
                } else {
                    (crc shl 1) and 0xFFFF
                }
            }
        }

        return crc
    }
}