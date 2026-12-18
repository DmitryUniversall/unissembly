package main

import java.io.File
import java.nio.file.Files
import kotlin.system.exitProcess

import com.google.gson.stream.JsonWriter

import core.Assembler
import core.Interpreter

private const val RUN_COMMAND = "run"
private const val ASSEMBLE_COMMAND = "assemble"
private const val COMMAND_TOKEN_COUNT = 1
private const val EXIT_FAILURE = 1
private const val BYTE_SEPARATOR = ", "
private const val BYTE_FORMAT = "0x%02X"
private const val JSON_INDENT = "    "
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
    writeDump(file = dump, vm = vm, range = options.range)

    println(message = "Executed instructions: $count")
}


private fun writeDump(file: File, vm: Interpreter, range: IntRange) {
    JsonWriter(file.bufferedWriter()).use { json ->
        json.setIndent(JSON_INDENT)
        json.beginObject()
        json.name(DUMP_FROM).value(range.first)
        json.name(DUMP_TO).value(range.last)
        json.name(DUMP_CELLS).beginArray()

        for (address in range) {
            json.beginObject()
            json.name(CELL_ADDRESS).value(address)
            json.name(CELL_VALUE).value(vm[address].toLong())
            json.endObject()
        }

        json.endArray()
        json.endObject()
    }
}
