package year2026

import aoc.IAocTaskKt

class Day10 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day10.txt"

    override fun solvePartOne(lines: List<String>) {
        val groups = parseGroups(lines)
        val groupSums = groups.map { grid -> robots(grid).sumOf { stepsToShelter(grid, it) } }
        println(groupSums.fold(1L) { acc, s -> acc * s })
    }

    override fun solvePartTwo(lines: List<String>) {
        // TODO
    }

    private fun parseGroups(lines: List<String>): List<List<String>> {
        val groups = mutableListOf<List<String>>()
        var current = mutableListOf<String>()
        for (line in lines) {
            if (line.isBlank()) {
                if (current.isNotEmpty()) groups.add(current)
                current = mutableListOf()
            } else {
                current.add(line.trimEnd())
            }
        }
        if (current.isNotEmpty()) groups.add(current)
        return groups
    }

    private fun robots(grid: List<String>): List<Pos> =
        grid.flatMapIndexed { y, row -> row.indices.filter { row[it] == '@' }.map { x -> Pos(x, y) } }

    private fun isFree(grid: List<String>, p: Pos): Boolean =
        p.y in grid.indices && p.x in grid[p.y].indices && grid[p.y][p.x] != '#'

    private fun stepsToShelter(grid: List<String>, start: Pos): Int {
        val dist = mutableMapOf(start to 0)
        val queue = ArrayDeque(listOf(start))
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            if (grid[cur.y][cur.x] == 'S') return dist[cur]!!
            for (next in cur.neighbours()) {
                if (next !in dist && isFree(grid, next)) {
                    dist[next] = dist[cur]!! + 1
                    queue.addLast(next)
                }
            }
        }
        error("Could not find shelter for robot at $start")
    }

    data class Pos(val x: Int, val y: Int) {
        fun neighbours() = listOf(Pos(x, y - 1), Pos(x, y + 1), Pos(x - 1, y), Pos(x + 1, y))
    }
}
