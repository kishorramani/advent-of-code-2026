import kotlin.math.sqrt

fun main() {
    fun part1(input: List<String>): String {
        val seed = input[0].substringAfter("Seed: ").trim()
        val start = input[1].substringAfter("Password start: ").trim().toInt()
        val length = input[2].substringAfter("Password length: ").trim().toInt()

        val sb = StringBuilder(seed)
        val targetLength = start + length - 1
        var step = 1

        while (sb.length < targetLength) {
            val startIndex = step - 1
            val endIndex = startIndex + step

            val chunk = sb.substring(startIndex, endIndex).reversed()
            sb.append(chunk)

            step++
        }

        return sb.substring(start - 1, start - 1 + length)
    }

    fun part2(input: List<String>): String {
        val seed = input[0].substringAfter("Seed: ").trim()
        val start = input[1].substringAfter("Password start: ").trim().toLong() + 100_000_000_000_000L
        val length = input[2].substringAfter("Password length:").trim().toInt()
        val l = seed.length.toLong()

        val result = StringBuilder()

        for (i in 0 until length) {
            var p = start + i

            while (p > l) {
                val diff = p - l
                var n = ((-1.0 + sqrt(1.0 + 8.0 * diff)) / 2.0).toLong()
                while (n * (n + 1) / 2 < diff) {
                    n++
                }

                val prevLen = l + (n - 1) * n / 2
                val k = p - prevLen
                p = 2 * n - k
            }

            result.append(seed[(p - 1).toInt()])
        }

        return result.toString()
    }

    // Or read a large test input from the `src/Day08_test.txt` file:
    val testInput = readInput("Day08_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day08.txt` file.
    val input = readInput("Day08")
    part1(input).println()
    part2(input).println()
}
