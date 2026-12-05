package year2026

import aoc.IAocTaskKt

class Day05 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day05_test.txt"

    override fun solvePartOne(lines: List<String>) {
        println(sumOfNumbers(lines.first()))
    }

    fun sumOfNumbers(line: String): Int {
        val buttons = line.split(" ")
            .map(Button::parse)
        println(buttons)
        return 0
    }

    override fun solvePartTwo(lines: List<String>) {
        println("part 2")
    }

    data class Button(val label: String, val type: ButtonType, val x: Int? = null, val y: Int? = null) {
        companion object {
            fun parse(label: String): Button {
                return when {
                    Regex("\\[\\d]").matches(label) -> Button(label, ButtonType.APPEND, label
                        .replace("[", "")
                        .replace("]", "")
                        .toInt())
                    label.contains("*") -> Button(label, ButtonType.MUL, label
                        .replace("[", "").replace("]", "")
                        .replace("*", "")
                        .toInt())
                    label.contains("/") -> Button(label, ButtonType.DIV, label
                        .replace("[", "").replace("]", "")
                        .replace("/", "")
                        .toInt())
                    label.contains("->") -> {
                        val (x, y) = label
                            .replace("[", "").replace("]", "")
                            .split("->")
                            .map(String::toInt)
                        Button(label, ButtonType.REPLACE, x, y)
                    }
                    label == "[oct]" -> Button(label, ButtonType.OCT)
                    label == "[bksp]" -> Button(label, ButtonType.BACKSPACE)
                    else -> throw IllegalStateException("unknown button type: $label")
                }
            }
        }
    }

    enum class ButtonType {
        APPEND,
        MUL,
        DIV,
        REPLACE,
        OCT,
        BACKSPACE
    }
}
