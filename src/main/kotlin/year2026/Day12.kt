package year2026

import aoc.IAocTaskKt
import year2026.Day12.Companion.NONE
import java.util.PriorityQueue
import kotlin.collections.ArrayDeque
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.associate
import kotlin.collections.contains
import kotlin.collections.drop
import kotlin.collections.dropWhile
import kotlin.collections.first
import kotlin.collections.indexOfFirst
import kotlin.collections.isNotEmpty
import kotlin.collections.joinToString
import kotlin.collections.map
import kotlin.collections.minus
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.plusAssign
import kotlin.collections.set
import kotlin.collections.toLongArray
import kotlin.collections.toTypedArray

typealias DoorTable = Array<LongArray>

class Day12 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day12.txt"

    override fun solvePartOne(lines: List<String>) {
        val rooms = splitIntoGroups(lines).map { Room.create(it) }
        val expansions = 8
        var tables = rooms.associate { it.id.single() to doorTableOfMundane(it.mundane) }   // lvl 0
        repeat(expansions + 1) {
            val previous = tables
            tables = rooms.associate { it.id.single() to doorTableOfBlock(it.recursive, previous) }
        }
        println(tables['T']!![Door.W.ordinal][Door.E.ordinal])
    }

    private fun doorTableOfBlock(names: Grid, childTables: Map<Char, DoorTable>): DoorTable =
        Door.entries.map { from ->
            val dist = dijkstra(State(from.position(names.size), from), names, childTables)
            Door.entries.map { to -> dist[State(to.position(names.size), to)] ?: NONE }.toLongArray()
        }.toTypedArray()

    private fun dijkstra(start: State, names: Grid, childTables: Map<Char, DoorTable>): Map<State, Long> {
        val dist = mutableMapOf(start to 0L)
        val queue = PriorityQueue<Pair<Long, State>>(compareBy { it.first })
        queue.add(0L to start)
        while (queue.isNotEmpty()) {
            val (d, state) = queue.poll()
            if (d > dist[state]!!) {
                continue
            }
            for (neighbour in neighbours(state, names, childTables)) {
                val newDist = d + neighbour.second
                if (neighbour.first !in dist || newDist < dist[neighbour.first]!!) {
                    dist[neighbour.first] = newDist
                    queue.add(newDist to neighbour.first)
                }
            }
        }
        return dist
    }

    override fun solvePartTwo(lines: List<String>) {
        println("*")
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

    private fun neighbours(state: State, names: Grid, childTables: Map<Char, DoorTable>): List<Pair<State, Long>> {
        val result = mutableListOf<Pair<State, Long>>()
        val table = childTables[names[state.pos]]!!

        // inside the frame
        for (other in Door.entries - state.door) {
            val cost = table[state.door.ordinal][other.ordinal]
            if (cost != NONE) {
                result += Pair(State(state.pos, other), cost)
            }
        }

        // neighboring frame
        val neighPos = state.pos + state.door
        if (neighPos.isInBounds(names.size)) {
            result += Pair(State(neighPos, state.door.opposite()), 1L)
        }
        return result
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

    data class State(val pos: Point, val door: Door)

    companion object {
        const val NONE = Long.MAX_VALUE
    }
}

private fun DoorTable.pretty(): String =
    joinToString("\n") { row -> row.joinToString(" ") { cell -> if (cell == NONE) "-" else cell.toString() } }
