package year2026

import aoc.IAocTaskKt
import java.math.BigInteger

class Day11 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day11.txt"

    override fun solvePartOne(lines: List<String>) {
        val acc = 2026.toBigInteger()
        val instructions = lines.map {
            println("parsing: $it")
            Instruction.parse(it)
        }
        instructions.onEach { println(it) }

        var result = acc

        for (instruction in instructions) {
            if (instruction.condition.evaluate(result)) {
                result = instruction.operation.execute(result)
            }
        }
        println(result)
    }

    override fun solvePartTwo(lines: List<String>) {
        val instructions = lines.map { Instruction.parse(it) }
        val target = 2026.toBigInteger()
        var targets = listOf(Range(target, target))
        for (instruction in instructions.reversed()) {
            targets = merge(targets.flatMap { preimages(instruction, it) })
        }
        println(targets.sumOf { it.size() })
    }

    private fun preimages(instruction: Instruction, output: Range): List<Range> {
        val condition = instruction.condition
        val a = instruction.operation.inverse(output.lo)
        val b = instruction.operation.inverse(output.hi)
        val input = Range(a.min(b), a.max(b))
        return listOfNotNull(input.intersect(condition.trueRange()), output.intersect(condition.falseRange()))
    }

    private fun merge(ranges: List<Range>): List<Range> {
        val sorted = ranges.sortedBy { it.lo }
        val result = mutableListOf<Range>()
        for (range in sorted) {
            val last = result.lastOrNull()
            if (last != null && range.lo <= last.hi + BigInteger.ONE) {
                result[result.lastIndex] = Range(last.lo, last.hi.max(range.hi))
            } else {
                result.add(range)
            }
        }
        return result
    }

    data class Instruction(val operation: Operation, val condition: Condition) {
        override fun toString(): String {
            return "$operation ? $condition"
        }

        companion object {
            fun parse(line: String): Instruction {
                val (_, rhsStr) = line.split(" = ")
                val (operation, condition) = if (!rhsStr.contains(" if ")) {
                    val operation = Operation.parse(rhsStr)
                    val condition = Ok(0.toBigInteger())
                    operation to condition
                } else {
                    val (operationStr, conditionStr) = rhsStr.split(" if ")
                    val operation = Operation.parse(operationStr)
                    val condition = Condition.parse(conditionStr)
                    operation to condition
                }
                return Instruction(operation, condition)
            }
        }
    }

    sealed interface Operation {
        val nonAcc: BigInteger
        fun execute(acc: BigInteger): BigInteger
        fun inverse(result: BigInteger): BigInteger

        companion object {
            fun parse(rhsStr: String): Operation {
                val (x, y) = rhsStr.split(" + ", " - ")
                return if (rhsStr.contains(" - ")) {
                    if (rhsStr.startsWith("acc")) {
                        SubtractFromAcc(y.toBigInteger())
                    } else {
                        SubtractWithAcc(x.toBigInteger())
                    }
                } else {
                    if (rhsStr.startsWith("acc")) {
                        Add(y.toBigInteger())
                    } else {
                        Add(x.toBigInteger())
                    }
                }
            }
        }
    }

    sealed interface Condition {
        val value: BigInteger
        fun evaluate(acc: BigInteger): Boolean
        fun trueRange(): Range?
        fun falseRange(): Range?

        companion object {
            fun parse(conditionStr: String): Condition {
                val (_, rhs) = conditionStr.split(" < ", " > ")
                return when {
                    conditionStr.contains(" < ") -> Lt(rhs.toBigInteger())
                    conditionStr.contains(" > ") -> Gt(rhs.toBigInteger())
                    else -> throw IllegalArgumentException("Invalid condition: $conditionStr")
                }
            }
        }
    }

    data class Lt(override val value: BigInteger) : Condition {
        override fun evaluate(acc: BigInteger): Boolean {
            return acc < value
        }

        override fun trueRange() = Range(MIN, value - BigInteger.ONE)
        override fun falseRange() = Range(value, MAX)

        override fun toString(): String = "acc < $value"
    }

    data class Gt(override val value: BigInteger) : Condition {
        override fun evaluate(acc: BigInteger): Boolean {
            return acc > value
        }

        override fun trueRange() = Range(value + BigInteger.ONE, MAX)
        override fun falseRange() = Range(MIN, value)

        override fun toString(): String = "acc > $value"
    }

    data class Ok(override val value: BigInteger) : Condition {
        override fun evaluate(acc: BigInteger) = true

        override fun trueRange() = Range(MIN, MAX)
        override fun falseRange(): Range? = null

        override fun toString(): String = "ok"
    }

    data class SubtractFromAcc(override val nonAcc: BigInteger) : Operation {
        override fun execute(acc: BigInteger) = acc - nonAcc

        override fun inverse(result: BigInteger): BigInteger = result + nonAcc

        override fun toString(): String = "acc - $nonAcc"
    }

    data class SubtractWithAcc(override val nonAcc: BigInteger) : Operation {
        override fun execute(acc: BigInteger): BigInteger = nonAcc - acc

        override fun inverse(result: BigInteger): BigInteger = nonAcc - result

        override fun toString(): String = "$nonAcc - acc"
    }

    data class Add(override val nonAcc: BigInteger) : Operation {
        override fun execute(acc: BigInteger): BigInteger = acc + nonAcc

        override fun inverse(result: BigInteger): BigInteger = result - nonAcc

        override fun toString(): String = "acc + $nonAcc"
    }

    data class Range(val lo: BigInteger, val hi: BigInteger) {
        fun size(): BigInteger = hi - lo + BigInteger.ONE

        fun intersect(other: Range?): Range? {
            if (other == null) return null
            val newLo = lo.max(other.lo)
            val newHi = hi.min(other.hi)
            return if (newLo <= newHi) Range(newLo, newHi) else null
        }
    }

    companion object {
        private val MAX = BigInteger.TEN.pow(40)
        private val MIN = MAX.negate()
    }
}
