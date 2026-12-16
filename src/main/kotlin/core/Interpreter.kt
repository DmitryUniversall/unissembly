package core

import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val CELLS_PER_INSTRUCTION = 2

class Interpreter {
    private val memory = IntArray(MAX_WORD + 1)

    fun run(program: ByteArray): Int {
        require(program.size % INSTRUCTION_SIZE == 0) { "Incomplete instruction" }
        val count = program.size / INSTRUCTION_SIZE
        require(count * CELLS_PER_INSTRUCTION <= memory.size) { "Program too large" }
        memory.fill(0)
        val input = ByteBuffer.wrap(program).order(ByteOrder.LITTLE_ENDIAN)
        val end = count * CELLS_PER_INSTRUCTION
        for (pc in 0 until end step CELLS_PER_INSTRUCTION) {
            memory[pc] = input.int
            memory[pc + 1] = input.int
            require(input.get().toInt() == 0) { "Invalid instruction padding" }
        }

        for (pc in 0 until end step CELLS_PER_INSTRUCTION) {
            val low = memory[pc].toUInt().toLong()
            val high = memory[pc + 1].toLong() shl Int.SIZE_BITS
            execute(Instruction.decode(low or high))
        }
        return count
    }

    private fun execute(instruction: Instruction) {
        val (opcode, b, c, d) = instruction
        when (opcode) {
            LOAD_CONST -> memory[b] = c
            READ_MEM -> memory[requireNotNull(d)] = memory[address(c, b)]
            WRITE_MEM -> memory[address(c, requireNotNull(d))] = memory[b]
            BITREVERSE -> memory[address(c, requireNotNull(d))] = Integer.reverse(memory[b])
            else -> error("Unknown opcode: $opcode")
        }
    }

    private fun address(pointer: Int, offset: Int): Int {
        val address = memory[pointer].toUInt().toLong() + offset
        require(address in 0L..MAX_WORD.toLong()) { "Address out of bounds: $address" }
        return address.toInt()
    }

    operator fun get(address: Int): UInt = memory[address].toUInt()
}
