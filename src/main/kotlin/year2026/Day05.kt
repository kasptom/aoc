package year2026

import aoc.IAocTaskKt

class Day05 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day05.txt"

    override fun solvePartOne(lines: List<String>) {
        println(sumOfNumbers(lines.first(), 3))
    }

    fun sumOfNumbers(line: String, depth: Int): Int {
        val buttons = line.split(" ")
            .map(Button::parse)
        println(buttons)
        val options = mutableSetOf<Int>()
        generateOptions(0, buttons, options, depth)
        return options.sum()
    }

    private fun generateOptions(
        value: Int,
        buttons: List<Button>,
        options: MutableSet<Int>,
        depth: Int,
    ) {
        if (depth == 0) {
            options.add(value)
            return
        }
        for (button in buttons) {
            val newValue = button.process(value)
            if (newValue == -1) {
                continue
            }
            generateOptions(newValue, buttons, options, depth - 1)
        }
    }

    override fun solvePartTwo(lines: List<String>) {
        println(sumOfNumbers(lines.first(), 4))
    }

    data class Button(val label: String, val type: ButtonType, val x: Int? = null, val y: Int? = null) {
        fun process(value: Int): Int {
            return when (type) {
                ButtonType.APPEND -> {
                    if (value == 0) {
                        x!!
                    } else {
                        value * 10 + x!!
                    }
                }
                ButtonType.MUL -> value * x!!
                ButtonType.DIV -> value / x!!
                ButtonType.REPLACE -> value.toString().replace(x.toString(), y.toString()).toInt()
                ButtonType.OCT -> value.toString(8).toInt()
                ButtonType.BACKSPACE -> if (value.toString().length == 1) -1 else value.toString().dropLast(1).toInt()
            }
        }

        companion object {
            fun parse(label: String): Button {
                return when {
                    Regex("\\[\\d]").matches(label) -> Button(
                        label, ButtonType.APPEND, label
                            .replace("[", "")
                            .replace("]", "")
                            .toInt()
                    )

                    label.contains("*") -> Button(
                        label, ButtonType.MUL, label
                            .replace("[", "").replace("]", "")
                            .replace("*", "")
                            .toInt()
                    )

                    label.contains("/") -> Button(
                        label, ButtonType.DIV, label
                            .replace("[", "").replace("]", "")
                            .replace("/", "")
                            .toInt()
                    )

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
