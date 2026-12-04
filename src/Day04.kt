fun main() {
    fun part1(input: List<String>): Int {
        var totalInstructions = 0

        for (barcode in input) {
            val barcodeLength = barcode.length

            for (patternLength in 1..barcodeLength) {
                var isBarcodeValid = true

                for (slot in 0 until patternLength) {
                    var expectedColor: Char? = null

                    for (index in slot until barcodeLength step patternLength) {
                        val currentColor = barcode[index]
                        //ignore ?
                        if (currentColor != '?') {
                            if (expectedColor == null) {
                                expectedColor = currentColor
                            } else if (expectedColor != currentColor) {
                                isBarcodeValid = false
                                break
                            }
                        }
                    }
                    if (!isBarcodeValid) break
                }
                if (isBarcodeValid) {
                    totalInstructions += patternLength
                    break
                }
            }
        }
        return totalInstructions
    }

    fun part2(input: List<String>): Int {
        var totalInstructions = 0

        val input = input.joinToString("") { it }
        val barcodeLength = input.length

        for (patternLength in 1..barcodeLength) {
            var isBarcodeValid = true

            for (slot in 0 until patternLength) {
                var expectedColor: Char? = null

                for (index in slot until barcodeLength step patternLength) {
                    val currentColor = input[index]
                    //ignore ?
                    if (currentColor != '?') {
                        if (expectedColor == null) {
                            expectedColor = currentColor
                        } else if (expectedColor != currentColor) {
                            isBarcodeValid = false
                            break
                        }
                    }
                }
                if (!isBarcodeValid) break
            }
            if (isBarcodeValid) {
                totalInstructions += patternLength
                break
            }
        }
        return totalInstructions
    }

    // Or read a large test input from the `src/Day03_test.txt` file:
    val testInput = readInput("Day04_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day03.txt` file.
    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}
