package core

data class Instruction(val a: Int, val b: Int, val c: Int, val d: Int? = null) {
    fun fields(): String {
        val result = "A=$a, B=$b, C=$c"
        return if (d == null) result else "$result, D=$d"
    }
}
