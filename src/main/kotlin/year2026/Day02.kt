package year2026

import aoc.IAocTaskKt

class Day02 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day02.txt"

    override fun solvePartOne(lines: List<String>) {
        val program = lines.first()
        val pattern = PATTERN
        println(solveProgram(program, pattern))
    }

    override fun solvePartTwo(lines: List<String>) {
        TODO("Not yet implemented")
    }

    fun solveProgram(code: String, pattern: String): Int {
        var distance = 0
        var prev = pattern[0]
        val longPattern = pattern + pattern
        for (letter in code) {
            val startIdx = longPattern.indexOf(prev)
            val cost = longPattern.indexOf(letter, startIdx + 1) - startIdx
            distance += cost
            prev = letter
        }
        return distance
    }

    companion object {
        const val PATTERN = "roygbv"
    }
}
