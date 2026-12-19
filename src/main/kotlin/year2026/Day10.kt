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
        val groups = parseGroups(lines)
        val groupMoves = groups.map { shortestCommonSequence(it) }
        println(groupMoves.fold(1L) { acc, s -> acc * s })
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

    /**
     * All robots get the same move at the same time (up, down, left or right).
     * If a wall is in the way, that robot does not move.
     *
     * We search with A*. One state = the positions of all robots together.
     * We store a state as one Long number (each robot is one "digit" of this number).
     *
     * Our guess of the steps left = the biggest distance from any robot to S.
     * This guess is never too big, because one move changes each distance by 1 or less.
     */
    private fun shortestCommonSequence(grid: List<String>): Int {
        val robots = robots(grid).map { RobotMaze.of(grid, it) }
        val radix = LongArray(robots.size)
        var mul = 1L
        for (i in robots.indices) {
            radix[i] = mul
            mul *= robots[i].cells.size
        }

        fun decode(state: Long, i: Int): Int = ((state / radix[i]) % robots[i].cells.size).toInt()
        fun heuristic(state: Long): Int = robots.indices.maxOf { robots[it].distToShelter[decode(state, it)] }

        val start = robots.indices.sumOf { radix[it] * robots[it].startIdx }
        val bestG = HashMap<Long, Int>()
        bestG[start] = 0
        // a list of queues: buckets[f] holds the states where f = steps done + guessed steps left
        val buckets = ArrayList<ArrayDeque<Long>>()
        fun push(state: Long, f: Int) {
            while (buckets.size <= f) buckets.add(ArrayDeque())
            buckets[f].addLast(state)
        }
        push(start, heuristic(start))

        var f = 0
        while (f < buckets.size) {
            val bucket = buckets[f]
            if (bucket.isEmpty()) { f++; continue }
            val state = bucket.removeFirst()
            val h = heuristic(state)
            val g = bestG[state]!!
            if (g + h != f) continue // old entry, we already found a shorter way to this state
            if (h == 0) return g
            for (dir in 0 until 4) {
                var next = 0L
                for (i in robots.indices) {
                    next += radix[i] * robots[i].move[decode(state, i)][dir]
                }
                val ng = g + 1
                val known = bestG[next]
                if (known == null || ng < known) {
                    bestG[next] = ng
                    push(next, ng + heuristic(next))
                }
            }
        }
        error("No common sequence found")
    }

    /**
     * All the cells that one robot can reach. Each cell has a number from 0 to n-1.
     * - move: for each cell and each direction, the cell where the robot goes next
     * - distToShelter: for each cell, how many steps to S
     */
    class RobotMaze(val cells: List<Pos>, val startIdx: Int, val move: Array<IntArray>, val distToShelter: IntArray) {
        companion object {
            fun of(grid: List<String>, start: Pos): RobotMaze {
                val cells = mutableListOf(start)
                val index = mutableMapOf(start to 0)
                var i = 0
                while (i < cells.size) {
                    for (n in cells[i].neighbours()) {
                        if (n !in index && grid[n.y][n.x] != '#') {
                            index[n] = cells.size
                            cells.add(n)
                        }
                    }
                    i++
                }
                val move = Array(cells.size) { c -> IntArray(4) { d -> index[cells[c].neighbours()[d]] ?: c } }

                val dist = IntArray(cells.size) { -1 }
                val queue = ArrayDeque<Int>()
                cells.indices.filter { grid[cells[it].y][cells[it].x] == 'S' }.forEach { dist[it] = 0; queue.addLast(it) }
                while (queue.isNotEmpty()) {
                    val c = queue.removeFirst()
                    for (n in move[c]) if (dist[n] == -1) { dist[n] = dist[c] + 1; queue.addLast(n) }
                }
                return RobotMaze(cells, 0, move, dist)
            }
        }
    }

    data class Pos(val x: Int, val y: Int) {
        fun neighbours() = listOf(Pos(x, y - 1), Pos(x, y + 1), Pos(x - 1, y), Pos(x + 1, y))
    }
}
