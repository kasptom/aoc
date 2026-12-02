package year2026

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class Day02Test {
    val sut = Day02()

    @ParameterizedTest
    @CsvSource(value = [
        "roygbv;11",
        "vbgyor;30",
        "vvvvvv;35"
    ], delimiter = ';')
    fun testPart1(input: String, expected: Int) {
        val result = sut.solveProgram(input, Day02.PATTERN)
        assertEquals(expected, result)
    }

    @ParameterizedTest
    @CsvSource(value = [
        "rybryb;32",
//        "vrvbvg;33",
//        "groovyyoyo;55",
//        "roygbvroygbvroygbv;103"
    ], delimiter = ';')
    fun testPart2(input: String, expected: Int) {
        val result = sut.solveProgram2(input, Day02.PATTERN)
        assertEquals(expected, result)
    }
}