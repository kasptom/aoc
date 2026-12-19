package year2026

import aoc.IAocTaskKt

class Day04 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day04.txt"

    override fun solvePartOne(lines: List<String>) {
        val totalCount = lines.map { line -> minInstructions(line) }
//            .onEachIndexed { index, i -> println("${lines[index]} -> $i") }
            .sum()
        println(totalCount)
    }

    private fun minInstructions(line: String): Int {
        if (line.all { it == '?' }) {
            return 1
        }
        return (1..line.length).first { canRepeat(line, it) }
    }

    private fun canRepeat(line: String, period: Int): Boolean {
        return line.withIndex()
            .filter { it.value != '?' }
            .groupBy({ it.index % period }, { it.value })
            .values
            .all { it.toSet().size == 1 }
    }

    override fun solvePartTwo(lines: List<String>) {
        val megaBarCode = lines.reduce { a, b -> a + b }
        println(minInstructions(megaBarCode))
    }

}
