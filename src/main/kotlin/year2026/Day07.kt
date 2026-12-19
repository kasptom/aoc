package year2026

import aoc.IAocTaskKt
import java.math.BigInteger

class Day07 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day07.txt"

    override fun solvePartOne(lines: List<String>) {
        val clues = lines.map { Clue.parse(it) }
//        clues.onEach { println(it) }
        val idToClue: MutableMap<String, Clue> = clues.associateBy { it.id }.toMutableMap()
        val pos = getPos(idToClue)
        println(pos)
    }

    private fun getPos(idToClue: MutableMap<String, Clue>, currentId: String = "SHOVEL"): Point {
        val current = idToClue[currentId]!!
        val pos = current.execute(idToClue)
        return pos
    }

    override fun solvePartTwo(lines: List<String>) {
        val clues = lines.map { Clue.parse(it) }
        val pos = solveSystem(clues, "X")
        println(pos)
    }

    private class Equation(val coef: MutableMap<String, Frac>, var cx: Frac, var cy: Frac) {
        fun subtract(f: Frac, other: Equation) { // this -= f * other
            for ((k, v) in other.coef) {
                val nv = (coef[k] ?: Frac.ZERO) - f * v
                if (nv.isZero()) coef.remove(k) else coef[k] = nv
            }
            cx -= f * other.cx
            cy -= f * other.cy
        }
    }

    private fun Clue.toEquation(): Equation = when (this) {
        is At -> Equation(mutableMapOf(id to Frac.ONE), Frac.of(pos.x), Frac.of(pos.y))
        // id - from = offset
        is Offset -> Equation(mutableMapOf(id to Frac.ONE, fromId to Frac.of(-1)), Frac.of(offset.x), Frac.of(offset.y))
        // 2*id - from - to = 0
        is Between -> Equation(mutableMapOf(id to Frac.of(2), fromId to Frac.of(-1), toId to Frac.of(-1)), Frac.ZERO, Frac.ZERO)
    }

    // Gaussian elimination (kept in reduced form), then read off the target's row
    private fun solveSystem(clues: List<Clue>, target: String): Point? {
        val pivots = LinkedHashMap<String, Equation>()
        for (clue in clues) {
            val eq = clue.toEquation()
            for ((pv, pe) in pivots) eq.coef[pv]?.let { eq.subtract(it, pe) }
            if (eq.coef.isEmpty()) continue // redundant clue
            val pv = eq.coef.keys.first()
            val f = eq.coef[pv]!!
            for (k in eq.coef.keys.toList()) eq.coef[k] = eq.coef[k]!! / f
            eq.cx /= f
            eq.cy /= f
            for (other in pivots.values) other.coef[pv]?.let { other.subtract(it, eq) }
            pivots[pv] = eq
        }
        val row = pivots.values.firstOrNull { it.coef.size == 1 && target in it.coef } ?: return null
        return Point(row.cx.toInt(), row.cy.toInt())
    }

    private data class Frac(val n: BigInteger, val d: BigInteger = BigInteger.ONE) {
        operator fun plus(o: Frac) = of(n * o.d + o.n * d, d * o.d)
        operator fun minus(o: Frac) = of(n * o.d - o.n * d, d * o.d)
        operator fun times(o: Frac) = of(n * o.n, d * o.d)
        operator fun div(o: Frac) = of(n * o.d, d * o.n)
        fun isZero() = n.signum() == 0
        fun toInt(): Int = (n / d).toInt()

        companion object {
            val ZERO = Frac(BigInteger.ZERO)
            val ONE = Frac(BigInteger.ONE)
            fun of(v: Int) = Frac(BigInteger.valueOf(v.toLong()))
            fun of(n: BigInteger, d: BigInteger): Frac {
                val g = n.gcd(d).takeIf { it.signum() != 0 } ?: BigInteger.ONE
                val sign = if (d.signum() < 0) -BigInteger.ONE else BigInteger.ONE
                return Frac(n / g * sign, d / g * sign)
            }
        }
    }

    sealed interface Clue {
        fun execute(idToClue: MutableMap<String, Clue>): Point
        fun log() {} // = println("executing: $this")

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
        override fun execute(idToClue: MutableMap<String, Clue>): Point {
            log()
            return pos
        }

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
            log()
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
            log()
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
