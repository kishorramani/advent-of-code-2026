fun main() {
    fun part1(input: List<String>): Int {
        val top3Ids = input.groupingBy { it }
            .eachCount().entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key.toInt() }
            .toList()
        return multiplyIds(top3Ids)
    }

    fun part2(input: List<String>): Int {
        val bottom3Ids =
            input.groupingBy { it }
                .eachCount().entries
                .sortedBy { it.value }
                .take(3)
                .map { it.key.toInt() }
                .toList()
        return multiplyIds(bottom3Ids)
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day01_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}

fun multiplyIds(input: List<Int>): Int {
    var finalValue = 1
    input.forEach { id ->
        finalValue *= id
    }
    return finalValue
}
