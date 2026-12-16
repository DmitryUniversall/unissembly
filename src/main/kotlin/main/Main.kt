package main

import core.Assembler
import java.io.File
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    try {
        val options = parseArguments(args)
        val source = File(options.source).readText()
        val program = Assembler().assemble(source)

        if (options.test) {
            for (instruction in program) {
                println(instruction.fields())
            }
        }
    } catch (error: Exception) {
        System.err.println("Error: ${error.message}")
        exitProcess(1)
    }
}
