package main

import java.io.File
import java.nio.file.Files
import kotlin.system.exitProcess

import core.Assembler
import core.Interpreter

private const val RUN_COMMAND = "run"
private const val ASSEMBLE_COMMAND = "assemble"
private const val COMMAND_TOKEN_COUNT = 1
private const val EXIT_FAILURE = 1
private const val BYTE_SEPARATOR = ", "
private const val BYTE_FORMAT = "0x%02X"
private const val DUMP_FROM = "from"
private const val DUMP_TO = "to"
private const val DUMP_CELLS = "cells"
private const val CELL_ADDRESS = "address"
private const val CELL_VALUE = "value"


fun main(args: Array<String>) {
    try {
        val options = args.drop(n = COMMAND_TOKEN_COUNT)
        when (args.firstOrNull()) {
            RUN_COMMAND -> interpret(
                options = parseRunArguments(args = options),
            )
            ASSEMBLE_COMMAND -> assemble(
                options = parseArguments(args = options),
            )
            else -> assemble(options = parseArguments(args = args.asList()))
        }
    } catch (error: Exception) {
        System.err.println("Error: ${error.message}")
        exitProcess(status = EXIT_FAILURE)
    }
}


private fun checkOutput(input: File, output: File) {
    if (!output.exists()) return
    require(value = !Files.isSameFile(input.toPath(), output.toPath())) {
        "Input and output must be different files"
    }
}


private fun assemble(options: LaunchOptions) {
    val source = File(options.source)
    val output = File(options.output)
    checkOutput(input = source, output = output)
    val program = Assembler().assemble(source = source.readText())
    output.outputStream().buffered().use { stream ->
        for (instruction in program) {
            val bytes = instruction.encode()
            stream.write(bytes)
            if (options.test) {
                val hex = bytes.joinToString(separator = BYTE_SEPARATOR) {
                    BYTE_FORMAT.format(it)
                }
                println(message = hex)
            }
        }
    }
    println(message = "Assembled instructions: ${program.size}")
}


private fun interpret(options: RunOptions) {
    val input = File(options.input)
    val dump = File(options.dump)
    checkOutput(input = input, output = dump)
    val vm = Interpreter()
    val count = vm.run(program = input.readBytes())
    val range = options.range
    dump.bufferedWriter().use { out ->
        out.appendLine(value = "{")
        out.appendLine(value = "  \"$DUMP_FROM\": ${range.first},")
        out.appendLine(value = "  \"$DUMP_TO\": ${range.last},")
        out.appendLine(value = "  \"$DUMP_CELLS\": [")
        for (address in range) {
            out.append("    {\"$CELL_ADDRESS\": $address, ")
            out.append("\"$CELL_VALUE\": ${vm[address]}}")
            if (address != range.last) out.append(',')
            out.appendLine()
        }
        out.appendLine(value = "  ]")
        out.appendLine(value = "}")
    }
    println(message = "Executed instructions: $count")
}
