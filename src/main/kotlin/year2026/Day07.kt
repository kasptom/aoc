package year2026

import aoc.IAocTaskKt

class Day07 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day07_test.txt"

    override fun solvePartOne(lines: List<String>) {
        val clues = lines.map { Clue.parse(it) }
        clues.onEach { println(it) }
    }

    override fun solvePartTwo(lines: List<String>) {
        println("Not yet implemented")
    }

    sealed interface Clue {
        val isComplete: Boolean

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
    data class At(val id: String, val pos: Point, override val isComplete: Boolean = false) : Clue {
        companion object {
            fun parse(line: String): Clue {
                val (id, coordsStr) = line.split(" is at ")
                val (x, y) = coordsStr.split(",").map { it.toInt() }
                return At(id, Point(x, y))
            }
        }
    }

    data class Offset(val id: String, val fromId: String, val offset: Point, override val isComplete: Boolean = false) : Clue {
        companion object {
            fun parse(line: String): Clue {
                val (id, pointOtherIdStr) = line.split(" is ")
                val (pointStr, fromId) = pointOtherIdStr.split(" from ")
                val (x, y) = pointStr.split(",").map { it.toInt() }
                return Offset(id, fromId, Point(x, y))
            }
        }
    }
    data class Between(val id: String, val fromId: String, val toId: String, override val isComplete: Boolean = false) : Clue {
        companion object {
            fun parse(line: String): Clue {
                val (id, fromToIdStr) = line.split(" is between ")
                val (fromId, toId) = fromToIdStr.split(" and ")
                return Between(id, fromId, toId)
            }
        }
    }

    data class Point(val x: Int, val y: Int)
}
