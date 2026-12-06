fun main() {
    fun part1(input: List<String>): Long {
        val buttons = input
            .flatMap { it.trim().split("\\s+".toRegex()) }
            .filter { it.isNotBlank() }

        val allReachableNumbers = mutableSetOf(0L)
        var currentNumbers = setOf(0L)

        repeat(3) {
            val nextNumbers = mutableSetOf<Long>()

            for (number in currentNumbers) {
                for (button in buttons) {
                    val cmd = button.removeSurrounding("[", "]")

                    val result: Long = when {
                        cmd == "oct" -> {
                            number.toString(8).toLong()
                        }

                        cmd == "bksp" -> {
                            number / 10L
                        }

                        cmd.startsWith("*") -> {
                            val multiplier = cmd.substring(1).toLong()
                            number * multiplier
                        }

                        cmd.startsWith("/") -> {
                            val divisor = cmd.substring(1).toLong()
                            number / divisor
                        }

                        cmd.contains("->") -> {
                            val (target, replacement) = cmd.split("->")
                            val replacedText = number.toString().replace(target, replacement)
                            replacedText.toLongOrNull() ?: 0L
                        }

                        else -> {
                            if (number == 0L) {
                                cmd.toLong()
                            } else {
                                (number.toString() + cmd).toLong()
                            }
                        }
                    }

                    nextNumbers.add(result)
                }
            }

            allReachableNumbers.addAll(nextNumbers)
            currentNumbers = nextNumbers
        }

        return allReachableNumbers.sum()
    }

    fun part2(input: List<String>): Long {
        val buttons = input
            .flatMap { it.trim().split("\\s+".toRegex()) }
            .filter { it.isNotBlank() }

        val allReachableNumbers = mutableSetOf(0L)

        val queue = ArrayDeque<Long>()
        queue.add(0L)

        while (queue.isNotEmpty()) {
            val number = queue.removeFirst()

            for (button in buttons) {
                val cmd = button.removeSurrounding("[", "]")

                val result: Long? = when {
                    cmd == "oct" -> {
                        number.toString(8).toLongOrNull()
                    }

                    cmd == "bksp" -> {
                        number / 10L
                    }

                    cmd.startsWith("*") -> {
                        val multiplier = cmd.substring(1).toLong()
                        number * multiplier
                    }

                    cmd.startsWith("/") -> {
                        val divisor = cmd.substring(1).toLong()
                        number / divisor
                    }

                    cmd.contains("->") -> {
                        val (target, replacement) = cmd.split("->")
                        val replacedText = number.toString().replace(target, replacement)
                        replacedText.toLongOrNull() ?: 0L
                    }

                    else -> {
                        val appendedText = if (number == 0L) cmd else number.toString() + cmd
                        appendedText.toLongOrNull()
                    }
                }

                if (result != null && result in 0L..9999L && allReachableNumbers.add(result)) {
                    queue.add(result)
                }
            }
        }

        return allReachableNumbers.sum()
    }

    // Or read a large test input from the `src/Day05_test.txt` file:
    val testInput = readInput("Day05_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day05.txt` file.
    val input = readInput("Day05")
    part1(input).println()
    part2(input).println()
}
