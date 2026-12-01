package year2026

import aoc.IAocTaskKt

class Day01 : IAocTaskKt {
    override fun getFileName(): String {
        return "aoc2026/day01.txt"
    }

    override fun solvePartOne(lines: List<String>) {
        val numbers = lines.map { it.toInt() }
        val numToCount = numbers.groupBy { it }
            .mapValuesTo( mutableMapOf()) { it.value.size }
        val counts = numToCount.entries.sortedByDescending { it.value }
        val top3Counts = counts.take(3)
        val sumOfTop3Counts = top3Counts.fold(1) { acc, entry -> acc * entry.key }
        println(sumOfTop3Counts)
    }

    override fun solvePartTwo(lines: List<String>) {
        val numbers = lines.map { it.toInt() }
        val numToCount = numbers.groupBy { it }
            .mapValuesTo( mutableMapOf()) { it.value.size }
        val counts = numToCount.entries.sortedBy { it.value }
        val top3Counts = counts.take(3)
        val sumOfTop3Counts = top3Counts.fold(1) { acc, entry -> acc * entry.key }
        println(sumOfTop3Counts)
    }
}
