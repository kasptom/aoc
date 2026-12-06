package year2026

import aoc.IAocTaskKt

class Day06 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day06_test.txt"

    override fun solvePartOne(lines: List<String>) {
        val nodeToNeighs = mutableMapOf<Int, MutableSet<Int>>()
        for (line in lines) {
            val (nodeStr, neighsStr) = line.split("-")
            val node = nodeStr.toInt()
            val neighs = neighsStr.split(",").map { it.toInt() }
            nodeToNeighs.putIfAbsent(node, neighs.toMutableSet())
            for (neigh in neighs) {
                nodeToNeighs.putIfAbsent(neigh, mutableSetOf(node))
                nodeToNeighs[neigh]!!.add(node)
            }
        }
        println(nodeToNeighs.size)
        val start = nodeToNeighs.keys.first()
        val startPos = NodePoint(0, 0, start)
        val posToNode = mutableMapOf<Point, Int>()

        val queue = sortedSetOf(startPos)
        val visited = mutableMapOf<Int, NodePoint>()
        while (queue.isNotEmpty()) {
            val nodePoint = queue.removeFirst()
            var idx = 0
            for (neigh in nodeToNeighs[nodePoint.node]!!) {
                if (neigh == start) continue
                if (neigh in visited) continue

                val nextNodePoint = NodePoint(nodePoint.x + DX[idx], nodePoint.y + DY[idx], neigh)
                idx++
                visited[neigh] = nextNodePoint
                posToNode[nodePoint.point()] = neigh
                queue.add(nextNodePoint)
            }
        }
        val minPoint = posToNode.keys.minOf { it }
        val maxPoint = posToNode.keys.maxOf { it }
        println(minPoint)
        println(maxPoint)
        val midPoint = Point((minPoint.x + maxPoint.x) / 2, (minPoint.y + maxPoint.y) / 2)
        println(posToNode[midPoint])
    }

    data class NodePoint(val x: Int, val y: Int, val node: Int) : Comparable<NodePoint> {
        override fun compareTo(other: NodePoint): Int {
            if (x != other.x) return x.compareTo(other.x)
            if (y != other.y) return y.compareTo(other.y)
            return node.compareTo(other.node)
        }

        fun point(): Point = Point(x, y)
    }

    data class Point(val x: Int, val y: Int) : Comparable<Point> {
        override fun compareTo(other: Point): Int {
            if (x != other.x) return x.compareTo(other.x)
            return y.compareTo(other.y)
        }
    }

    override fun solvePartTwo(lines: List<String>) {
        println("todo")
    }

    companion object {
        val DX = listOf(0, 1, 0, -1)
        val DY = listOf(-1, 0, 1, 0)
    }
}