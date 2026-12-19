package year2026

import aoc.IAocTaskKt
import kotlin.math.sqrt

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
        val offset = 100000000000000L
        val seed = lines.first().split(": ").last()
        val start = offset + lines[1].split(": ").last().toLong()
        val length = lines.last().split(": ").last().toInt()

        fun charAt(pos: Long): Char {
            var p = pos
            val l = seed.length.toLong()
            while (p >= l) {
                val q = p - l
                // n: n(n-1)/2 <= q < n(n+1)/2
                var n = ((sqrt(8.0 * q + 1) + 1) / 2).toLong()
                while (n * (n - 1) / 2 > q) {
                    n--
                }
                while (n * (n + 1) / 2 <= q) {
                    n++
                }
                val j = q - n * (n - 1) / 2
                p = 2 * n - 2 - j
            }
            return seed[p.toInt()]
        }

        val password = (0 until length).map { charAt(start - 1 + it) }.joinToString("")
        println(password)
    }
}