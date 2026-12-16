package main

import core.Assembler
import core.Interpreter
import java.io.File
import java.nio.file.Files
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    try {
        when (args.firstOrNull()) {
            "run" -> interpret(parseRunArguments(args.drop(1)))
            "assemble" -> assemble(parseArguments(args.drop(1)))
            else -> assemble(parseArguments(args.asList()))
        }
    } catch (error: Exception) {
        System.err.println("Error: ${error.message}")
        exitProcess(1)
    }
}

private fun checkOutput(input: File, output: File) {
    require(!output.exists() || !Files.isSameFile(input.toPath(), output.toPath())) {
        "Input and output must be different files"
    }
}

private fun assemble(options: LaunchOptions) {
    val source = File(options.source)
    val output = File(options.output)
    checkOutput(source, output)
    val program = Assembler().assemble(source.readText())
    output.outputStream().buffered().use { stream ->
        for (instruction in program) {
            val bytes = instruction.encode()
            stream.write(bytes)
            if (options.test) println(bytes.joinToString(", ") { "0x%02X".format(it) })
        }
    }
    println("Assembled instructions: ${program.size}")
}

private fun interpret(options: RunOptions) {
    val input = File(options.input)
    val dump = File(options.dump)
    checkOutput(input, dump)
    val vm = Interpreter()
    val count = vm.run(input.readBytes())
    val range = options.range
    dump.bufferedWriter().use { out ->
        out.appendLine("{")
        out.appendLine("  \"from\": ${range.first},")
        out.appendLine("  \"to\": ${range.last},")
        out.appendLine("  \"cells\": [")
        for (address in range) {
            out.append("    {\"address\": $address, \"value\": ${vm[address]}}")
            if (address != range.last) out.append(',')
            out.appendLine()
        }
        out.appendLine("  ]")
        out.appendLine("}")
    }
    println("Executed instructions: $count")
}
