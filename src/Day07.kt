import kotlin.math.abs
import kotlin.math.roundToLong

data class Point(val x: Long, val y: Long)

sealed interface Rule {
    data class Exact(val point: Point) : Rule
    data class Offset(val dx: Long, val dy: Long, val target: String) : Rule
    data class Between(val first: String, val second: String) : Rule
}

fun main() {
    fun part1(input: List<String>): String {
        val rules = mutableMapOf<String, Rule>()

        val exactRegex = Regex("""^([A-Z]+) is at (-?\d+),(-?\d+)$""")
        val offsetRegex = Regex("""^([A-Z]+) is ([+-]?\d+),([+-]?\d+) from ([A-Z]+)$""")
        val betweenRegex = Regex("""^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$""")

        for (line in input) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue

            exactRegex.matchEntire(trimmed)?.let { match ->
                val (name, x, y) = match.destructured
                rules[name] = Rule.Exact(Point(x.toLong(), y.toLong()))
                continue
            }

            offsetRegex.matchEntire(trimmed)?.let { match ->
                val (name, dx, dy, target) = match.destructured
                rules[name] = Rule.Offset(dx.toLong(), dy.toLong(), target)
                continue
            }

            betweenRegex.matchEntire(trimmed)?.let { match ->
                val (name, first, second) = match.destructured
                rules[name] = Rule.Between(first, second)
            }
        }

        val memo = mutableMapOf<String, Point>()

        fun resolve(name: String): Point {
            memo[name]?.let { return it }

            val rule = rules[name] ?: error("Unknown location: $name")
            val point = when (rule) {
                is Rule.Exact -> rule.point
                is Rule.Offset -> {
                    val base = resolve(rule.target)
                    Point(base.x + rule.dx, base.y + rule.dy)
                }

                is Rule.Between -> {
                    val p1 = resolve(rule.first)
                    val p2 = resolve(rule.second)
                    Point((p1.x + p2.x) / 2, (p1.y + p2.y) / 2)
                }
            }

            memo[name] = point
            return point
        }

        val shovel = resolve("SHOVEL")
        return "${shovel.x},${shovel.y}"
    }

    //AI solution
    fun part2(input: List<String>): String {
        data class Equation(
            val terms: Map<Int, Double>, // Variable ID -> Multiplier (coefficient)
            val rightSideX: Double,
            val rightSideY: Double
        )

        // Step 1: Give every location name a unique number (0, 1, 2, ...)
        val nameToId = mutableMapOf<String, Int>()
        fun getId(name: String): Int = nameToId.getOrPut(name) { nameToId.size }

        // Step 2: Convert each text line into a math Equation
        val equations = mutableListOf<Equation>()
        for (line in input) {
            val words = line.trim().split(Regex("""\s+"""))
            if (words.size < 4) continue

            when {
                // Format: "A is at 123,456" -> 1*A = (123, 456)
                words.size == 4 && words[2] == "at" -> {
                    val id = getId(words[0])
                    val (x, y) = words[3].split(",").map { it.toDouble() }
                    equations.add(Equation(mapOf(id to 1.0), x, y))
                }

                // Format: "B is +5,-3 from A" -> 1*B - 1*A = (5, -3)
                words.size == 5 && words[3] == "from" -> {
                    val bId = getId(words[0])
                    val aId = getId(words[4])
                    val (dx, dy) = words[2].split(",").map { it.toDouble() }
                    if (bId != aId) {
                        equations.add(Equation(mapOf(bId to 1.0, aId to -1.0), dx, dy))
                    }
                }

                // Format: "C is between A and B" -> 2*C - 1*A - 1*B = (0, 0)
                words.size == 6 && words[2] == "between" -> {
                    val cId = getId(words[0])
                    val aId = getId(words[3])
                    val bId = getId(words[5])

                    val terms = mutableMapOf<Int, Double>()
                    terms[cId] = (terms[cId] ?: 0.0) + 2.0
                    terms[aId] = (terms[aId] ?: 0.0) - 1.0
                    terms[bId] = (terms[bId] ?: 0.0) - 1.0
                    equations.add(Equation(terms, 0.0, 0.0))
                }
            }
        }

        // Step 3: Build a 2D table (matrix) to solve all equations together
        // Columns: [var_0, var_1, ..., var_N-1, X_value, Y_value]
        val totalVars = nameToId.size
        val totalRows = equations.size
        val xCol = totalVars
        val yCol = totalVars + 1
        val totalCols = totalVars + 2
        val matrix = Array(totalRows) { DoubleArray(totalCols) }

        for ((rowIndex, eq) in equations.withIndex()) {
            for ((varId, multiplier) in eq.terms) {
                matrix[rowIndex][varId] = multiplier
            }
            matrix[rowIndex][xCol] = eq.rightSideX
            matrix[rowIndex][yCol] = eq.rightSideY
        }

        // Step 4: Simplify the table using Gaussian Elimination
        // Goal: isolate each variable on its own row like [0, 0, 1, 0, ..., x, y]
        val zeroThreshold = 1e-7 // Treats tiny floating-point noise as 0
        var currentRow = 0
        val pivotColumnForRow = IntArray(totalRows) { -1 }

        for (col in 0 until totalVars) {
            if (currentRow >= totalRows) break

            // 1. Find the row with the largest value in this column
            var bestRow = currentRow
            for (row in currentRow + 1 until totalRows) {
                if (abs(matrix[row][col]) > abs(matrix[bestRow][col])) {
                    bestRow = row
                }
            }

            // If this column is all zeros, skip it
            if (abs(matrix[bestRow][col]) < zeroThreshold) continue

            // 2. Move the best row up to `currentRow`
            val temp = matrix[currentRow]
            matrix[currentRow] = matrix[bestRow]
            matrix[bestRow] = temp

            // 3. Divide the whole row so this variable's multiplier becomes 1.0
            val pivotValue = matrix[currentRow][col]
            for (c in col until totalCols) {
                matrix[currentRow][c] /= pivotValue
            }

            // 4. Subtract this row from all OTHER rows so this variable becomes 0 everywhere else
            for (row in 0 until totalRows) {
                if (row == currentRow) continue
                val factor = matrix[row][col]
                if (abs(factor) > zeroThreshold) {
                    for (c in col until totalCols) {
                        matrix[row][c] -= factor * matrix[currentRow][c]
                    }
                }
            }

            pivotColumnForRow[currentRow] = col
            currentRow++
        }

        // Step 5: Find the row where location "X" is completely isolated and read its coordinates
        val targetId = nameToId["X"] ?: return "Location 'X' not found"

        for (row in 0 until currentRow) {
            if (pivotColumnForRow[row] == targetId) {
                val hasOtherUnknowns = (0 until totalVars).any { c ->
                    c != targetId && abs(matrix[row][c]) > zeroThreshold
                }
                if (!hasOtherUnknowns) {
                    val x = matrix[row][xCol].roundToLong()
                    val y = matrix[row][yCol].roundToLong()
                    return "$x,$y"
                }
            }
        }

        return "Location 'X' could not be solved"
    }

    // Or read a large test input from the `src/Day07_test.txt` file:
    val testInput = readInput("Day07_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day06.txt` file.
    val input = readInput("Day07")
    part1(input).println()
    part2(input).println()
}
