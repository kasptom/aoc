package year2026

import aoc.IAocTaskKt

class Day07 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day07.txt"

    override fun solvePartOne(lines: List<String>) {
        val clues = lines.map { Clue.parse(it) }
        clues.onEach { println(it) }
        val idToClue: MutableMap<String, Clue> = clues.associateBy { it.id }.toMutableMap()
        val pos = getShovelPos(idToClue)
        println(pos)
    }

    private fun getShovelPos(idToClue: MutableMap<String, Clue>): Point {
        val currentId = "SHOVEL"
        val current = idToClue[currentId]!!
        val pos = current.execute(idToClue)
        return pos
    }

    override fun solvePartTwo(lines: List<String>) {
        println("Not yet implemented")
    }

    sealed interface Clue {
        fun execute(idToClue: MutableMap<String, Clue>): Point

        val id: String
        val isFound: Boolean

        companion object {
            fun parse(line: String): Clue {
                return when {
                    line.contains("at") -> At.parse(line)
                    line.contains("from") -> Offset.parse(line)
                    line.contains("between") -> Between.parse(line)
                    else -> throw IllegalArgumentException("Unknown clue type: $line")
                }
            }
        }
    }

    data class At(override val id: String, val pos: Point, override val isFound: Boolean = true) : Clue {
        override fun execute(idToClue: MutableMap<String, Clue>): Point = pos

        companion object {
            fun parse(line: String): Clue {
                val (id, coordsStr) = line.split(" is at ")
                val (x, y) = coordsStr.split(",").map { it.toInt() }
                return At(id, Point(x, y))
            }
        }
    }

    data class Offset(
        override val id: String,
        val fromId: String,
        val offset: Point,
        override val isFound: Boolean = false,
    ) : Clue {
        override fun execute(idToClue: MutableMap<String, Clue>): Point {
            val from = idToClue[fromId]!!
            return from.execute(idToClue) + offset
        }

        companion object {
            fun parse(line: String): Clue {
                val (id, pointOtherIdStr) = line.split(" is ")
                val (pointStr, fromId) = pointOtherIdStr.split(" from ")
                val (x, y) = pointStr.split(",").map { it.toInt() }
                return Offset(id, fromId, Point(x, y))
            }
        }
    }

    data class Between(
        override val id: String,
        val fromId: String,
        val toId: String,
        override val isFound: Boolean = false,
    ) : Clue {
        override fun execute(idToClue: MutableMap<String, Clue>): Point {
            val from = idToClue[fromId]!!
            val to = idToClue[toId]!!
            return from.execute(idToClue) + (to.execute(idToClue) - from.execute(idToClue)) / 2
        }

        companion object {
            fun parse(line: String): Clue {
                val (id, fromToIdStr) = line.split(" is between ")
                val (fromId, toId) = fromToIdStr.split(" and ")
                return Between(id, fromId, toId)
            }
        }
    }

    data class Point(val x: Int, val y: Int) {
        override fun toString(): String = "$x,$y"
        operator fun plus(other: Point): Point = Point(x + other.x, y + other.y)
        operator fun minus(other: Point): Point = Point(x - other.x, y - other.y)
        operator fun div(other: Int): Point = Point(x / other, y / other)
    }
}
