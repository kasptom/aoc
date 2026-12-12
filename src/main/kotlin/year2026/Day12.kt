package year2026

import aoc.IAocTaskKt

class Day12 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day12_test.txt"

    override fun solvePartOne(lines: List<String>) {
        val rooms = splitIntoGroups(lines).map { Room.create(it) }
        rooms.forEach { println(it) }

        Door.entries.forEach { println("$it ${it.position(5)} ${it.opposite()}") }
    }

    override fun solvePartTwo(lines: List<String>) {
        println("...")
    }

    private fun splitIntoGroups(lines: List<String>): List<List<String>> {
        val groups = mutableListOf<List<String>>()
        var current = mutableListOf<String>()
        var blanks = 0

        for (line in lines) {
            if (line.isBlank()) {
                blanks++
                continue
            }
            if (blanks >= 2 && current.isNotEmpty()) {
                groups += current
                current = mutableListOf()
            } else if (blanks == 1) {
                current += ""   // keep the single blank inside the group
            }
            blanks = 0
            current += line
        }
        if (current.isNotEmpty()) groups += current
        return groups
    }

    data class Room(val id: String, val recursive: Grid, val mundane: Grid) {
        companion object {
            fun create(lines: List<String>): Room {
                val id = lines.first().removePrefix("Room ").removeSuffix(":").trim('"')
                val body = lines.drop(1).dropWhile { it.isBlank() }
                val separator = body.indexOfFirst { it.isBlank() }
                val recursive = Grid.create(body.subList(0, separator))
                val mundane = Grid.create(body.subList(separator + 1, body.size))
                return Room(id, recursive, mundane)
            }
        }
    }

    data class Grid(val rows: List<String>, val cols: List<String>) {
        companion object {
            fun create(rows: List<String>): Grid {
                val cols = rows.first().indices.map { idx ->
                    rows.map { row -> row[idx] }.joinToString("")
                }
                return Grid(rows, cols)
            }
        }
    }

    enum class Door(val dir: Point) {
        N(Point(0, -1)),
        E(Point(1, 0)),
        S(Point(0, 1)),
        W(Point(-1, 0));

        fun position(size: Int): Point {
            val mid = size / 2
            return Point(mid + dir.x * mid, mid + dir.y * mid)
        }

        fun opposite(): Door {
            return when (this) {
                N -> S
                E -> W
                S -> N
                W -> E
            }
        }
    }

    data class Point(val x: Int, val y: Int)
}
