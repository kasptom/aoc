package year2026

import aoc.IAocTaskKt

class Day09 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day09.txt"

    enum class Pipe(val char: Char, val north: Boolean, val south: Boolean, val east: Boolean, val west: Boolean, val cost: Int) {
        VERTICAL('|', true, true, false, false, 2),
        HORIZONTAL('-', false, false, true, true, 3),
        L('L', true, false, true, false, 11),
        J('J', true, false, false, true, 13),
        SEVEN('7', false, true, false, true, 7),
        F('F', false, true, true, false, 5);

        companion object {
            fun fromChar(c: Char): Pipe? = values().find { it.char == c }
        }

        fun connectsTo(dr: Int, dc: Int): Boolean {
            return when {
                dr == -1 && dc == 0 -> north
                dr == 1 && dc == 0 -> south
                dr == 0 && dc == 1 -> east
                dr == 0 && dc == -1 -> west
                else -> false
            }
        }
    }

    override fun solvePartOne(lines: List<String>) {
        val grid = deduceGrid(lines)
        var totalCost = 0L
        for (r in grid.indices) {
            for (c in grid[r].indices) {
                val pipe = Pipe.fromChar(grid[r][c]) ?: continue
                val positionFactor = 1L + r + 1000L * c
                totalCost += pipe.cost.toLong() * positionFactor
            }
        }
        println(totalCost)
    }

    private fun deduceGrid(lines: List<String>): Array<CharArray> {
        val rows = lines.size
        val cols = lines[0].length
        val grid = Array(rows) { r -> lines[r].toCharArray() }
        val possible = Array(rows) { r ->
            Array(cols) { c ->
                if (grid[r][c] == '.') {
                    Pipe.entries.toTypedArray().toMutableSet()
                } else if (grid[r][c] == '#') {
                    mutableSetOf()
                } else {
                    val p = Pipe.fromChar(grid[r][c])
                    if (p != null) mutableSetOf(p) else mutableSetOf()
                }
            }
        }

        var changed = true
        while (changed) {
            changed = false
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (grid[r][c] == '#') continue
                    val currentPossible = possible[r][c]
                    if (currentPossible.size <= 1 && grid[r][c] != '.') continue

                    val toRemove = mutableSetOf<Pipe>()
                    for (pipe in currentPossible) {
                        val directions = listOf(-1 to 0, 1 to 0, 0 to 1, 0 to -1)
                        for ((dr, dc) in directions) {
                            val nr = r + dr
                            val nc = c + dc
                            val pipeConnects = pipe.connectsTo(dr, dc)

                            if (pipeConnects) {
                                if (nr !in 0 until rows || nc !in 0 until cols) {
                                    toRemove.add(pipe)
                                    break
                                }
                                val neighborPossible = possible[nr][nc]
                                if (neighborPossible.isEmpty() || neighborPossible.none { it.connectsTo(-dr, -dc) }) {
                                    toRemove.add(pipe)
                                    break
                                }
                            } else {
                                if (nr in 0 until rows && nc in 0 until cols) {
                                    val neighborPossible = possible[nr][nc]
                                    if (neighborPossible.isNotEmpty() && neighborPossible.all { it.connectsTo(-dr, -dc) }) {
                                        toRemove.add(pipe)
                                        break
                                    }
                                }
                            }
                        }
                    }

                    if (toRemove.isNotEmpty()) {
                        if (currentPossible.removeAll(toRemove)) {
                            changed = true
                            if (currentPossible.size == 1) {
                                grid[r][c] = currentPossible.first().char
                            }
                        }
                    }
                }
            }
        }
        return grid
    }

    override fun solvePartTwo(lines: List<String>) {
        // TODO("Not yet implemented")
    }
}