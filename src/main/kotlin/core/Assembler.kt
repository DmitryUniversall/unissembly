package core

import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.SafeConstructor

private const val PROGRAM_KEY = "program"

private const val LOAD_COMMAND = "load_const"
private const val READ_COMMAND = "read_mem"
private const val WRITE_COMMAND = "write_mem"
private const val REVERSE_COMMAND = "bitreverse"

private const val ADDRESS = "address"
private const val VALUE = "value"
private const val OFFSET = "offset"
private const val POINTER = "pointer"
private const val TARGET = "target"
private const val SOURCE = "source"

private const val COMMANDS_PER_ENTRY = 1
private const val LOAD_OPERANDS = 2
private const val MEMORY_OPERANDS = 3


class Assembler {
    fun assemble(source: String): List<Instruction> {
        val options = LoaderOptions()
        options.isAllowDuplicateKeys = false

        val yaml = Yaml(SafeConstructor(options))
        val document = yaml.load<Any?>(source)
        val expectedKeys = setOf(element = PROGRAM_KEY)
        require(
            value = document is Map<*, *> && document.keys == expectedKeys,
        ) {
            "Expected a YAML document with one key: $PROGRAM_KEY"
        }

        val commands = document[PROGRAM_KEY]
        require(value = commands is List<*>) { "Expected a list of commands" }
        return commands.map { parseInstruction(command = it) }
    }

    private fun parseInstruction(command: Any?): Instruction {
        require(
            value = command is Map<*, *> && command.size == COMMANDS_PER_ENTRY,
        ) {
            "Expected one command"
        }
        val (name, args) = command.entries.first()
        require(value = args is Map<*, *>) { "Expected operands for $name" }

        val instruction = when (name) {
            LOAD_COMMAND -> Instruction(
                a = LOAD_CONST,
                b = args.number(name = ADDRESS),
                c = args.number(name = VALUE),
            )
            READ_COMMAND -> Instruction(
                a = READ_MEM,
                b = args.number(name = OFFSET),
                c = args.number(name = POINTER),
                d = args.number(name = TARGET),
            )
            WRITE_COMMAND, REVERSE_COMMAND -> Instruction(
                a = if (name == WRITE_COMMAND) WRITE_MEM else BITREVERSE,
                b = args.number(name = SOURCE),
                c = args.number(name = POINTER),
                d = args.number(name = OFFSET),
            )
            else -> throw IllegalArgumentException("Unknown command: $name")
        }

        val expected = if (instruction.d == null) {
            LOAD_OPERANDS
        } else {
            MEMORY_OPERANDS
        }
        require(value = args.size == expected) { "Extra operand for $name" }
        return instruction
    }

    private fun Map<*, *>.number(name: String): Int {
        val operand = this[name]
        val max = if (name == OFFSET) MAX_OFFSET else MAX_WORD
        val range = MIN_WORD..max
        require(value = operand is Int && operand in range) {
            "Expected $name in $range"
        }
        return operand
    }
}
