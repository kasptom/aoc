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
        val program = lines.first()
        val pattern = PATTERN
        println(solveProgram2(program, pattern))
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

    fun solveProgram2(code: String, pattern: String): Int {
        var distance = 0
        val letterToCount = mutableMapOf<Char, Int>()
        for (letter in code) {
            letterToCount[letter] = code.count { it == letter }
        }
        val longPattern = pattern + pattern
        val letterToNextFurthest = mutableMapOf<Char, List<Char>>()
        letterToCount.putIfAbsent('r', 0)
        for (letter in letterToCount.keys) {
            letterToNextFurthest[letter] = longPattern.substring(longPattern.indexOf(letter) + 1)
                .take(5)
                .reversed()
                .chunked(1)
                .map { it[0] }
                .toList()
        }
        var prev = pattern[0]
        val used = mutableSetOf<Char>()
        used.add(prev)
        distance += letterToCount[prev]!! * 6

        for (i in 1..letterToNextFurthest.size) {
            val nextLetter = letterToNextFurthest[prev]!!.firstOrNull { !used.contains(it) && letterToCount.keys.contains(it) }
            if (nextLetter == null) {
                break
            }
            val cost = longPattern.indexOf(nextLetter, longPattern.indexOf(prev) + 1) - longPattern.indexOf(prev)
            distance += cost
            distance += (letterToCount[nextLetter]!! - 1) * 6
            used.add(nextLetter)
            prev = nextLetter
        }
        // rrbbyy
        return distance
    }

    companion object {
        const val PATTERN = "roygbv"
    }
}
