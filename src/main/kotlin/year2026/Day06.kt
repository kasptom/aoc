package year2026

import aoc.IAocTaskKt

class Day06 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day06.txt"

    override fun solvePartOne(lines: List<String>) {
        val nodeToPos = createNodeToPos(lines)

        val posToNode = nodeToPos.entries.associate { (node, p) -> p to node }
        val maxX = nodeToPos.values.maxOf { it.x }
        val maxY = nodeToPos.values.maxOf { it.y }
        println(posToNode[Point(maxX / 2, maxY / 2)])
    }

    private fun createNodeToPos(lines: List<String>): MutableMap<Int, Point> {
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
                if (m !in dist) {
                    dist[m] = dist[n]!! + 1; bfs.addLast(m)
                }
            }
        }

        val nodeToPos = mutableMapOf<Int, Point>()
        nodeToPos[corner] = Point(0, 0)
        val (a0, a1) = nodeToNeighs[corner]!!.toList()
        nodeToPos[a0] = Point(1, 0)
        nodeToPos[a1] = Point(0, 1)

        for (n in dist.keys.sortedBy { dist[it] }) {
            if (n in nodeToPos) continue
            val parents = nodeToNeighs[n]!!.filter { dist[it] == dist[n]!! - 1 }
            nodeToPos[n] = if (parents.size == 2) {
                val a = nodeToPos[parents[0]]!!
                val b = nodeToPos[parents[1]]!!
                Point(maxOf(a.x, b.x), maxOf(a.y, b.y))
            } else {
                val a = nodeToPos[parents[0]]!!
                if (a.y == 0) Point(a.x + 1, 0) else Point(0, a.y + 1)
            }
        }
        return nodeToPos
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

        override fun toString() = "$x,$y"
    }

    override fun solvePartTwo(lines: List<String>) {
        val anchors = if (lines.size > 7) mapOf(
            1 to Point(47, 30),
            2 to Point(29, 59),
            3 to Point(56, 35),
        ) else mapOf(
            1 to Point(11, 20),
            2 to Point(10, 22),
            3 to Point(12, 20),
        )

        val posToNode = createNodeToPos(lines)

        fun transform(p: Point, swap: Boolean, sx: Int, sy: Int): Point {
            val (a, b) = if (swap) p.y to p.x else p.x to p.y
            return Point(sx * a, sy * b)
        }

        var final: Map<Int, Point>? = null
        for (swap in listOf(false, true)) {
            for (sx in listOf(1, -1)) {
                for (sy in listOf(1, -1)) {
                    val t1 = transform(posToNode[1]!!, swap, sx, sy)
                    val dx = anchors[1]!!.x - t1.x
                    val dy = anchors[1]!!.y - t1.y

                    val placed = posToNode.mapValues { (_, p) ->
                        val t = transform(p, swap, sx, sy)
                        Point(t.x + dx, t.y + dy)
                    }
                    if (anchors.all { (id, target) -> placed[id] == target }) {
                        final = placed
                    }
                }
            }
        }

        println(final!![if (lines.size > 7) 2026 else 7])
    }
}