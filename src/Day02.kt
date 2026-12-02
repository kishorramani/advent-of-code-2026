fun main() {
    fun part1(input: String): Int {
        val pattern = "roygbv"
        var currentIndex = 0
        var totalDistance = 0

        for (character in input.toCharArray()) {
            val characterIndex = pattern.indexOf(character)

            var distance = (characterIndex - currentIndex + 6) % 6
            if (distance == 0) {
                distance = 6
            }
            totalDistance += distance
            currentIndex = characterIndex
        }
        return totalDistance
    }

    fun part2(input: String): Int {
        val pattern = "roygbv"
        val counts = IntArray(6)
        for (character in input) {
            val index = pattern.indexOf(character)
            if (index != -1) {
                counts[index]++
            }
        }

        var currentIndex = 0
        var totalDistance = 0
        val totalSteps = counts.sum()

        repeat(totalSteps) {
            for (distance in 6 downTo 1) {
                val targetIndex = (currentIndex + distance) % 6

                if (counts[targetIndex] > 0) {
                    counts[targetIndex]--
                    totalDistance += distance
                    currentIndex = targetIndex
                    break
                }
            }
        }
        return totalDistance
    }

    // Or read a large test input from the `src/Day02_test.txt` file:
    val testInput = readTextInput("Day02_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day02.txt` file.
    val input = readTextInput("Day02")
    part1(input).println()
    part2(input).println()
}
