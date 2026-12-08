package year2026

import aoc.IAocTaskKt

class Day08 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day08.txt"

    override fun solvePartOne(lines: List<String>) {
        val seed = lines.first().split(": ").last()
        val start = lines[1].split(": ").last().toInt()
        val length = lines.last().split(": ").last().toInt()
        var password = seed

        var n = 1
        while (password.length < start + length) {
            password += password.substring(startIndex = n - 1, endIndex = 2 * n - 1).reversed()
            n++
        }
        println(password.substring(start - 1, start + length - 1))
    }

    override fun solvePartTwo(lines: List<String>) {
        val offset = 100000000000000
        val seed = lines.first().split(": ").last()
        val start = offset + lines[1].split(": ").last().toInt()
        val length = lines.last().split(": ").last().toInt()
        var password = seed
        // TODO ...
    }
}