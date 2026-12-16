package core

import java.nio.ByteBuffer
import java.nio.ByteOrder

const val LOAD_CONST = 0
const val READ_MEM = 4
const val WRITE_MEM = 7
const val BITREVERSE = 6
const val INSTRUCTION_SIZE = 9
const val MAX_WORD = 2_097_151
const val MAX_OFFSET = 31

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

    companion object {
        fun decode(bits: Long): Instruction {
            val opcode = bits.toInt() and 7
            fun field(start: Int, mask: Int) = (bits ushr start).toInt() and mask

            return when (opcode) {
                LOAD_CONST -> Instruction(opcode, field(3, MAX_WORD), field(24, MAX_WORD))
                READ_MEM -> Instruction(
                    opcode, field(3, MAX_OFFSET), field(8, MAX_WORD), field(29, MAX_WORD)
                )
                WRITE_MEM, BITREVERSE -> Instruction(
                    opcode, field(3, MAX_WORD), field(24, MAX_WORD), field(45, MAX_OFFSET)
                )
                else -> error("Unknown opcode: $opcode")
            }
        }
    }
}
