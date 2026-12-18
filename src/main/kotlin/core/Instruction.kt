package core

import java.nio.ByteBuffer
import java.nio.ByteOrder

const val LOAD_CONST = 0
const val READ_MEM = 4
const val WRITE_MEM = 7
const val BITREVERSE = 6

const val INSTRUCTION_SIZE = 9
val INSTRUCTION_ORDER: ByteOrder = ByteOrder.LITTLE_ENDIAN

private const val OPCODE_BITS = 3
private const val WORD_BITS = 21
private const val OFFSET_BITS = 5

private const val OPCODE_MASK = (1 shl OPCODE_BITS) - 1

const val MEMORY_SIZE = 1 shl WORD_BITS
const val MIN_WORD = 0
const val MAX_WORD = MEMORY_SIZE - 1
const val MAX_OFFSET = (1 shl OFFSET_BITS) - 1

private const val B_START = OPCODE_BITS
private const val C_START = B_START + WORD_BITS
private const val D_START = C_START + WORD_BITS

private const val READ_C_START = B_START + OFFSET_BITS
private const val READ_D_START = READ_C_START + WORD_BITS

private const val UNUSED_FIELD = 0


data class Instruction(
    val a: Int,
    val b: Int,
    val c: Int,
    val d: Int? = null,
) {
    fun encode(): ByteArray {
        val cStart = if (a == READ_MEM) READ_C_START else C_START
        val dStart = if (a == READ_MEM) READ_D_START else D_START

        val bits = a.toLong() or
            (b.toLong() shl B_START) or
            (c.toLong() shl cStart) or
            ((d ?: UNUSED_FIELD).toLong() shl dStart)

        return ByteBuffer.allocate(INSTRUCTION_SIZE)
            .order(INSTRUCTION_ORDER)
            .putLong(bits)
            .array()
    }

    companion object {
        fun decode(bits: Long): Instruction {
            val opcode = bits.toInt() and OPCODE_MASK

            fun field(start: Int, mask: Int) =
                (bits ushr start).toInt() and mask

            return when (opcode) {
                LOAD_CONST -> {
                    Instruction(
                        a = opcode,
                        b = field(start = B_START, mask = MAX_WORD),
                        c = field(start = C_START, mask = MAX_WORD),
                    )
                }
                READ_MEM -> {
                    Instruction(
                        a = opcode,
                        b = field(start = B_START, mask = MAX_OFFSET),
                        c = field(start = READ_C_START, mask = MAX_WORD),
                        d = field(start = READ_D_START, mask = MAX_WORD),
                    )
                }
                WRITE_MEM, BITREVERSE -> {
                    Instruction(
                        a = opcode,
                        b = field(start = B_START, mask = MAX_WORD),
                        c = field(start = C_START, mask = MAX_WORD),
                        d = field(start = D_START, mask = MAX_OFFSET),
                    )
                }
                else -> {
                    error(message = "Unknown opcode: $opcode")
                }
            }
        }
    }
}
