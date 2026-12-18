package core

import java.nio.ByteBuffer

private const val CELLS_PER_INSTRUCTION = Long.SIZE_BITS / Int.SIZE_BITS
private const val HIGH_CELL_OFFSET = 1
private const val PADDING_BYTE: Byte = 0
private const val EMPTY_CELL = 0
private const val PROGRAM_START = 0


class Interpreter {
    private val memory = IntArray(size = MEMORY_SIZE)

    fun run(program: ByteArray): Int {
        require(value = program.size % INSTRUCTION_SIZE == 0) {
            "Incomplete instruction"
        }
        val count = program.size / INSTRUCTION_SIZE
        val end = count * CELLS_PER_INSTRUCTION

        require(value = end <= memory.size) { "Program too large" }
        memory.fill(element = EMPTY_CELL)

        val input = ByteBuffer.wrap(program).order(INSTRUCTION_ORDER)
        val positions = PROGRAM_START until end step CELLS_PER_INSTRUCTION
        for (pc in positions) {
            memory[pc] = input.int
            memory[pc + HIGH_CELL_OFFSET] = input.int
            require(value = input.get() == PADDING_BYTE) {
                "Invalid instruction padding"
            }
        }

        for (pc in positions) {
            val low = memory[pc].toUInt().toLong()
            val high = memory[pc + HIGH_CELL_OFFSET].toLong() shl Int.SIZE_BITS
            execute(instruction = Instruction.decode(bits = low or high))
        }

        return count
    }

    private fun execute(instruction: Instruction) {
        val (opcode, b, c, d) = instruction
        when (opcode) {
            LOAD_CONST -> memory[b] = c
            READ_MEM -> {
                val source = calcAddress(pointer = c, offset = b)
                memory[requireNotNull(value = d)] = memory[source]
            }
            WRITE_MEM, BITREVERSE -> {
                val target = calcAddress(
                    pointer = c,
                    offset = requireNotNull(value = d),
                )
                memory[target] = if (opcode == BITREVERSE) {
                    Integer.reverse(memory[b])
                } else {
                    memory[b]
                }
            }
            else -> error(message = "Unknown opcode: $opcode")
        }
    }

    private fun calcAddress(pointer: Int, offset: Int): Int {
        val address = memory[pointer].toUInt().toLong() + offset
        require(value = address in memory.indices) {
            "Address out of bounds: $address"
        }
        return address.toInt()
    }

    operator fun get(address: Int): UInt = memory[address].toUInt()
}
