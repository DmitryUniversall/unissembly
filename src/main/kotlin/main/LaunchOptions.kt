package main

data class LaunchOptions(val source: String, val output: String, val test: Boolean)

fun parseArguments(args: Array<String>): LaunchOptions {
    val paths = mutableMapOf<String, String>()
    var test = false
    val arguments = args.iterator()

    while (arguments.hasNext()) {
        val option = arguments.next()
        if (option == "--test") {
            require(!test) { "Duplicate --test" }
            test = true
            continue
        }

        require(option == "--source" || option == "--output") { "Unknown option: $option" }
        require(option !in paths) { "Duplicate $option" }
        paths[option] = readPath(arguments, option)
    }

    val source = requireNotNull(paths["--source"]) { "Missing --source" }
    val output = requireNotNull(paths["--output"]) { "Missing --output" }
    return LaunchOptions(source, output, test)
}

private fun readPath(arguments: Iterator<String>, option: String): String {
    require(arguments.hasNext()) { "Missing path for $option" }
    val path = arguments.next()
    require(path.isNotBlank() && !path.startsWith("--")) { "Missing path for $option" }
    return path
}
