import core.Assembler
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.yaml.snakeyaml.error.YAMLException

class AssemblerTest {
    private val assembler = Assembler()

    @Test
    fun specification() {
        val source = File("tests/programs/spec.yaml").readText()
        val program = assembler.assemble(source)
        val expected = listOf(
            "A=0, B=94, C=795",
            "A=4, B=25, C=283, D=352",
            "A=7, B=417, C=373, D=2",
            "A=6, B=362, C=516, D=22"
        )
        assertEquals(expected, program.map { it.fields() })
    }

    @Test
    fun invalidCommands() {
        val commands = listOf(
            "unknown: {}",
            "load_const: {address: 0}",
            "load_const: {address: 0, value: 2097152}",
            "load_const: {address: 0, value: 1, extra: 2}",
            "read_mem: {offset: 32, pointer: 0, target: 1}"
        )
        for (command in commands) {
            assertFailsWith<IllegalArgumentException>(command) {
                assembler.assemble("program:\n  - $command")
            }
        }
    }

    @Test
    fun duplicateOperand() {
        assertFailsWith<YAMLException> {
            assembler.assemble("program:\n  - load_const: {address: 0, value: 1, value: 2}")
        }
    }
}
