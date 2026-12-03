fun main() {
    fun part1(input: List<String>): Int {
        if (input.isEmpty()) return 0
        val row = input.size
        val column = input[0].length
        println("row: $row, column: $column")
        var squareCount = 0

        for (r in 0 until row) {
            for (c in 0 until column) {
                if (input[r][c] == '#') {
                    val maxD = minOf(row - r, column - c)
                    for (d in 1 until maxD) {
                        if (input[r][c + d] == '#' &&     //top-right
                            input[r + d][c] == '#' &&     //bottom-left
                            input[r + d][c + d] == '#'    //bottom-right
                        ) {
                            squareCount++
                        }
                    }
                }
            }
        }
        return squareCount
    }

    fun part2(input: List<String>): Int {
        if (input.isEmpty()) return 0
        val row = input.size
        val column = input[0].length
        println("row: $row, column: $column")
        var squareCount = 0

        val trees = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until row) {
            for (c in 0 until column) {
                if (input[r][c] == '#') {
                    trees.add(r to c)
                }
            }
        }
        val treeSet = trees.toHashSet()

        for (i in trees.indices) {
            val (r1, c1) = trees[i]
            for (j in trees.indices) {
                if (i == j) continue

                val (r2, c2) = trees[j]
                val dr = r2 - r1    //row distance
                val dc = c2 - c1    //column distance

                //Find D and C location by rotating 90 degree
                val d = (r1 - dc) to (c1 + dr)
                val c = (r2 - dc) to (c2 + dr)

                if (d in treeSet && c in treeSet) {
                    squareCount++
                }
            }
        }
        return squareCount / 4
    }

    // Or read a large test input from the `src/Day03_test.txt` file:
    val testInput = readInput("Day03_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day03.txt` file.
    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
