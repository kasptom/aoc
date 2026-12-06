package year2026

import aoc.IAocTaskKt

class Day06 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day06.txt"

    override fun solvePartOne(lines: List<String>) {
        val nodeToNeighs = mutableMapOf<Int, MutableSet<Int>>()
        for (line in lines) {
            val (nodeStr, neighsStr) = line.split("-")
            val node = nodeStr.toInt()
            val neighs = neighsStr.split(",").map { it.toInt() }
            nodeToNeighs.getOrPut(node) { mutableSetOf() }.addAll(neighs)
            for (neigh in neighs) {
                nodeToNeighs.getOrPut(neigh) { mutableSetOf() }.add(node)
            }
        }
        println(nodeToNeighs.size)
        val corner = nodeToNeighs.entries.first { it.value.size == 2 }.key

        val dist = mutableMapOf(corner to 0)
        val bfs = ArrayDeque(listOf(corner))
        while (bfs.isNotEmpty()) {
            val n = bfs.removeFirst()
            for (m in nodeToNeighs[n]!!) {
                if (m !in dist) { dist[m] = dist[n]!! + 1; bfs.addLast(m) }
            }
        }

        val pos = mutableMapOf<Int, Point>()
        pos[corner] = Point(0, 0)
        val (a0, a1) = nodeToNeighs[corner]!!.toList()
        pos[a0] = Point(1, 0)
        pos[a1] = Point(0, 1)

        for (n in dist.keys.sortedBy { dist[it] }) {
            if (n in pos) continue
            val parents = nodeToNeighs[n]!!.filter { dist[it] == dist[n]!! - 1 }
            pos[n] = if (parents.size == 2) {
                val a = pos[parents[0]]!!
                val b = pos[parents[1]]!!
                Point(maxOf(a.x, b.x), maxOf(a.y, b.y))
            } else {
                val a = pos[parents[0]]!!
                if (a.y == 0) Point(a.x + 1, 0) else Point(0, a.y + 1)
            }
        }

        val posToNode = pos.entries.associate { (node, p) -> p to node }
        val maxX = pos.values.maxOf { it.x }
        val maxY = pos.values.maxOf { it.y }
        println(posToNode[Point(maxX / 2, maxY / 2)])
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