package year2026

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class Day05Test {
    @Test
    fun testSumOfNumbers1() {
        // given
        val day05 = Day05()

        // when
        val actual = day05.sumOfNumbers("[9] [*9] [/2] [1->9] [oct] [bksp]")
        val actual2 = day05.sumOfNumbers2("[9] [*9] [/2] [1->9] [oct] [bksp]")

        // then
        assertEquals(4268, actual)
        assertEquals(35332647, actual2)
    }
}