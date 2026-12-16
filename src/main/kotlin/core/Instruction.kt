package core

import java.nio.ByteBuffer
import java.nio.ByteOrder

const val READ_MEM = 4
private const val INSTRUCTION_SIZE = 9

data class Instruction(val a: Int, val b: Int, val c: Int, val d: Int? = null) {
    fun encode(): ByteArray {
        val cStart = if (a == READ_MEM) 8 else 24
        val dStart = cStart + 21
        val bits = a.toLong() or (b.toLong() shl 3) or (c.toLong() shl cStart) or ((d ?: 0).toLong() shl dStart)

        return ByteBuffer.allocate(INSTRUCTION_SIZE)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putLong(bits)
            .array()
    }
}
