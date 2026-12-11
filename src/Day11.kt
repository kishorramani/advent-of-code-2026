fun main() {
    fun part1(input: List<String>): String {
        var acc = 2026L

        for (line in input) {
            if (line.isBlank()) continue

            val parts = line.trim().split(" if ")
            val instruction = parts[0]
            val condition = parts.getOrNull(1)

            val shouldExecute = if (condition == null) {
                true
            } else {
                val condTokens = condition.split(" ") // દા.ત. ["acc", "<", "460"]
                val operator = condTokens[1]
                val limit = condTokens[2].toLong()
                when (operator) {
                    "<" -> acc < limit
                    ">" -> acc > limit
                    else -> false
                }
            }

            if (shouldExecute) {
                val expr = instruction.substringAfter("acc = ")
                acc = if (expr.startsWith("acc + ")) {
                    val x = expr.substringAfter("acc + ").toLong()
                    acc + x
                } else {
                    val x = expr.substringBefore(" - acc").toLong()
                    x - acc
                }
            }
        }

        return acc.toString()
    }

    fun part2(input: List<String>): String {
        var possibleRanges = listOf(2026L..2026L)

        for (line in input.asReversed()) {
            if (line.isBlank()) continue

            val parts = line.trim().split(" if ")
            val instruction = parts[0]
            val condition = parts.getOrNull(1)

            val expr = instruction.substringAfter("acc = ")
            val isAdd = expr.startsWith("acc + ")
            val x = if (isAdd) {
                expr.substringAfter("acc + ").toLong()
            } else {
                expr.substringBefore(" - acc").toLong()
            }

            val condTokens = condition?.split(" ")
            val op = condTokens?.get(1)
            val limit = condTokens?.get(2)?.toLong()

            val nextRanges = mutableListOf<LongRange>()

            for (range in possibleRanges) {
                val prevIfExecuted = if (isAdd) {
                    (range.first - x)..(range.last - x)
                } else {
                    (x - range.last)..(x - range.first)
                }

                val validExecuted = when (op) {
                    null -> prevIfExecuted
                    "<" -> maxOf(prevIfExecuted.first, Long.MIN_VALUE)..minOf(prevIfExecuted.last, limit!! - 1)
                    ">" -> maxOf(prevIfExecuted.first, limit!! + 1)..minOf(prevIfExecuted.last, Long.MAX_VALUE)
                    else -> LongRange.EMPTY
                }
                if (!validExecuted.isEmpty()) {
                    nextRanges.add(validExecuted)
                }

                if (op != null) {
                    val validSkipped = when (op) {
                        "<" -> maxOf(range.first, limit!!)..minOf(range.last, Long.MAX_VALUE)
                        ">" -> maxOf(range.first, Long.MIN_VALUE)..minOf(range.last, limit!!)
                        else -> LongRange.EMPTY
                    }
                    if (!validSkipped.isEmpty()) {
                        nextRanges.add(validSkipped)
                    }
                }
            }

            if (nextRanges.isNotEmpty()) {
                val sorted = nextRanges.sortedBy { it.first }
                val merged = mutableListOf(sorted[0])
                for (i in 1 until sorted.size) {
                    val last = merged.last()
                    val curr = sorted[i]
                    if (curr.first <= last.last + 1) {
                        merged[merged.lastIndex] = last.first..maxOf(last.last, curr.last)
                    } else {
                        merged.add(curr)
                    }
                }
                possibleRanges = merged
            } else {
                possibleRanges = emptyList()
            }
        }

        val totalValidIds = possibleRanges.sumOf { it.last - it.first + 1 }
        return totalValidIds.toString()
    }

    // Or read a large test input from the `src/Day11_test.txt` file:
    val testInput = readInput("Day11_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day11.txt` file.
    val input = readInput("Day11")
    part1(input).println()
    part2(input).println()
}