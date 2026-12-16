package main

import core.MAX_WORD

data class LaunchOptions(val source: String, val output: String, val test: Boolean)

data class RunOptions(val input: String, val dump: String, val range: IntRange)

fun parseRunArguments(args: List<String>): RunOptions {
    val values = parseOptions(args, setOf("--input", "--dump", "--from", "--to"))
    val from = values.getValue("--from").toInt()
    val to = values.getValue("--to").toInt()
    require(from in 0..MAX_WORD && to in from..MAX_WORD) { "Invalid memory range: $from..$to" }
    return RunOptions(values.getValue("--input"), values.getValue("--dump"), from..to)
}

fun parseArguments(args: List<String>): LaunchOptions {
    val values = parseOptions(args, setOf("--source", "--output"), allowTest = true)
    return LaunchOptions(
        values.getValue("--source"), values.getValue("--output"), "--test" in values
    )
}

private fun parseOptions(
    args: List<String>, required: Set<String>, allowTest: Boolean = false
): Map<String, String> {
    val values = mutableMapOf<String, String>()
    val arguments = args.iterator()

    while (arguments.hasNext()) {
        val option = arguments.next()
        require(option !in values) { "Duplicate $option" }
        when {
            option in required -> values[option] = readValue(arguments, option)
            allowTest && option == "--test" -> values[option] = "true"
            else -> error("Unknown option: $option")
        }
    }
    for (key in required) require(key in values) { "Missing $key" }
    return values
}

private fun readValue(arguments: Iterator<String>, option: String): String {
    require(arguments.hasNext()) { "Missing value for $option" }
    val value = arguments.next()
    require(value.isNotBlank() && !value.startsWith("--")) { "Missing value for $option" }
    return value
}
