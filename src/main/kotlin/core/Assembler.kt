package core

import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.SafeConstructor

private const val MAX_WORD = 2_097_151
private const val MAX_OFFSET = 31

class Assembler {
    fun assemble(source: String): List<Instruction> {
        val options = LoaderOptions()
        options.isAllowDuplicateKeys = false
        val yaml = Yaml(SafeConstructor(options))
        val document = yaml.load<Any?>(source)
        require(document is Map<*, *> && document.keys == setOf("program")) {
            "Expected a YAML document with one key: program"
        }

        val commands = document["program"]
        require(commands is List<*>) { "Expected a list of commands" }
        return commands.map { parseInstruction(it) }
    }

    private fun parseInstruction(command: Any?): Instruction {
        require(command is Map<*, *> && command.size == 1) { "Expected one command" }
        val (name, args) = command.entries.first()
        require(args is Map<*, *>) { "Expected operands for $name" }

        val instruction = when (name) {
            "load_const" -> Instruction(0, args.number("address"), args.number("value"))
            "read_mem" -> Instruction(
                READ_MEM, args.number("offset"), args.number("pointer"), args.number("target")
            )
            "write_mem" -> Instruction(
                7, args.number("source"), args.number("pointer"), args.number("offset")
            )
            "bitreverse" -> Instruction(
                6, args.number("source"), args.number("pointer"), args.number("offset")
            )
            else -> throw IllegalArgumentException("Unknown command: $name")
        }

        val expected = if (instruction.d == null) 2 else 3
        require(args.size == expected) { "Extra operand for $name" }
        return instruction
    }

    private fun Map<*, *>.number(name: String): Int {
        val value = this[name]
        val max = if (name == "offset") MAX_OFFSET else MAX_WORD
        require(value is Int && value in 0..max) { "Expected $name in 0..$max" }
        return value
    }
}
