package year2026

import aoc.IAocTaskKt
import year2026.Day12.Companion.NONE
import kotlin.collections.toLongArray

typealias DoorTable = Array<LongArray>

class Day12 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day12_test.txt"

    override fun solvePartOne(lines: List<String>) {
        val rooms = splitIntoGroups(lines).map { Room.create(it) }
        rooms.forEach { println(it) }

        val t = rooms.first().mundane
        val dist = bfs(t, Door.W.position(t.size))
        Door.entries.forEach { println("W -> $it: ${dist[it.position(t.size)]}") }
        rooms.forEach { println("${it.id}:\n${doorTableOfMundane(it.mundane).pretty()}\n") }
    }

    override fun solvePartTwo(lines: List<String>) {
        println("...")
    }

    private fun bfs(walls: Grid, start: Point): Map<Point, Long> {
        val queue = ArrayDeque<Point>()
        val dist = mutableMapOf(start to 0L)
        queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (door in Door.entries) {
                val next = current + door
                if (!next.isInBounds(walls.size) || walls[next] != '.' || next in dist) {
                    continue
                }
                dist[next] = dist[current]!! + 1
                queue.add(next)
            }
        }
        return dist
    }

    private fun doorTableOfMundane(walls: Grid): DoorTable =
        Door.entries.map { from ->
            val dist = bfs(walls, from.position(walls.size))
            Door.entries.map { to -> dist[to.position(walls.size)] ?: NONE }.toLongArray()
        }.toTypedArray()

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

    data class Grid(val rows: List<String>) {
        val size = rows.size

        operator fun get(p: Point): Char = rows[p.y][p.x]

        companion object {
            fun create(rows: List<String>): Grid {
                return Grid(rows)
            }
        }
    }

    enum class Door(val dir: Point) {
        N(Point(0, -1)),
        E(Point(1, 0)),
        S(Point(0, 1)),
        W(Point(-1, 0));

        operator fun plus(door: Door): Point = Point(dir.x + door.dir.x, dir.y + door.dir.y)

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

    data class Point(val x: Int, val y: Int) {
        operator fun plus(door: Door): Point = Point(x + door.dir.x, y + door.dir.y)

        fun isInBounds(size: Int): Boolean = x in 0 until size && y in 0 until size
    }

    companion object {
        const val NONE = Long.MAX_VALUE
    }
}

private fun DoorTable.pretty(): String =
    joinToString("\n") { row -> row.joinToString(" ") { cell -> if (cell == NONE) "-" else cell.toString() } }
