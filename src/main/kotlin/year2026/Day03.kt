package year2026

import aoc.IAocTaskKt

class Day03 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day03.txt"

    override fun solvePartOne(lines: List<String>) {
        val grid = lines.map { line ->
            line.chunked(1)
                .map { it[0] }
                .toTypedArray()
        }
            .toTypedArray()
        val maxSize = grid.size
        var count = 0
        for (size in 2..maxSize) {
            for (i in 0..maxSize - size) {
                for (j in 0..maxSize - size) {
                    if (grid[i][j] == '#' && grid[i][j + size - 1] == '#' && grid[i + size - 1][j] == '#' && grid[i + size - 1][j + size - 1] == '#') {
                        count++
                    }
                }
            }
        }
        println(count)
    }

    override fun solvePartTwo(lines: List<String>) {
        val grid = lines.map { line ->
            line.chunked(1)
                .map { it[0] }
                .toTypedArray()
        }
            .toTypedArray()
        val maxSize = grid.size
        var count = 0
        for (size in 2..maxSize) {
            for (i in 0..maxSize - size) {
                for (r in 0 until size - 1) {
                    for (j in 0..maxSize - size) {
                        if (grid[i][j + r] == '#' && grid[i + r][j + size - 1] == '#' && grid[i + size - 1 - r][j] == '#' && grid[i + size - 1][j + size - 1 - r] == '#') {
                            count++
                        }
                    }
                }

            }
        }
        println(count)
    }
}