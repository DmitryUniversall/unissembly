package main

import core.MAX_WORD
import core.MIN_WORD

private const val OPTION_PREFIX = "--"
private const val INPUT = "--input"
private const val DUMP = "--dump"
private const val FROM = "--from"
private const val TO = "--to"
private const val SOURCE = "--source"
private const val OUTPUT = "--output"
private const val TEST = "--test"
private val RUN_OPTIONS = setOf(
    INPUT,
    DUMP,
    FROM,
    TO,
)
private val ASSEMBLE_OPTIONS = setOf(SOURCE, OUTPUT)


data class LaunchOptions(
    val source: String,
    val output: String,
    val test: Boolean,
)


data class RunOptions(val input: String, val dump: String, val range: IntRange)


fun parseRunArguments(args: List<String>): RunOptions {
    val values = parseOptions(args = args, required = RUN_OPTIONS)
    val from = values.getValue(key = FROM).toInt()
    val to = values.getValue(key = TO).toInt()
    require(value = from in MIN_WORD..MAX_WORD && to in from..MAX_WORD) {
        "Invalid memory range: $from..$to"
    }
    return RunOptions(
        input = values.getValue(key = INPUT),
        dump = values.getValue(key = DUMP),
        range = from..to,
    )
}


fun parseArguments(args: List<String>): LaunchOptions {
    val values = parseOptions(
        args = args,
        required = ASSEMBLE_OPTIONS,
        allowTest = true,
    )
    return LaunchOptions(
        source = values.getValue(key = SOURCE),
        output = values.getValue(key = OUTPUT),
        test = TEST in values,
    )
}


private fun parseOptions(
    args: List<String>,
    required: Set<String>,
    allowTest: Boolean = false,
): Map<String, String> {
    val values = mutableMapOf<String, String>()
    val arguments = args.iterator()

    while (arguments.hasNext()) {
        val option = arguments.next()
        require(value = option !in values) { "Duplicate $option" }
        when {
            option in required -> values[option] = readValue(
                arguments = arguments,
                option = option,
            )
            allowTest && option == TEST -> values[option] = true.toString()
            else -> error(message = "Unknown option: $option")
        }
    }
    for (key in required) require(value = key in values) { "Missing $key" }
    return values
}


private fun readValue(arguments: Iterator<String>, option: String): String {
    val missingValue = "Missing value for $option"
    require(value = arguments.hasNext()) { missingValue }
    val value = arguments.next()
    val isOption = value.startsWith(prefix = OPTION_PREFIX)
    require(value = value.isNotBlank() && !isOption) { missingValue }
    return value
}
