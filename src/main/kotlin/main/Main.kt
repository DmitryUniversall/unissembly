package main

import core.Assembler
import java.io.File
import java.nio.file.Files
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    try {
        val options = parseArguments(args)
        val source = File(options.source)
        val output = File(options.output)
        require(!output.exists() || !Files.isSameFile(source.toPath(), output.toPath())) {
            "Source and output must be different files"
        }
        val program = Assembler().assemble(source.readText())

        output.outputStream().buffered().use { stream ->
            for (instruction in program) {
                val bytes = instruction.encode()
                stream.write(bytes)

                if (options.test) println(bytes.joinToString(", ") { "0x%02X".format(it) })
            }
        }
        println("Assembled instructions: ${program.size}")
    } catch (error: Exception) {
        System.err.println("Error: ${error.message}")
        exitProcess(1)
    }
}
