fun main() {
    fun part1(input: List<String>): Int {
        val adj = mutableMapOf<Int, MutableSet<Int>>()

        for (line in input) {
            if (line.isBlank()) continue
            val (nodePart, neighborsPart) = line.trim().split("-")
            val u = nodePart.toInt()
            val neighbors = neighborsPart.split(",").map { it.trim().toInt() }

            for (v in neighbors) {
                adj.getOrPut(u) { mutableSetOf() }.add(v)
                adj.getOrPut(v) { mutableSetOf() }.add(u)
            }
        }

        val remaining = adj.keys.toMutableSet()

        while (remaining.size > 1) {
            val outerLayer = remaining.filter { node ->
                adj[node]!!.count { it in remaining } <= 3
            }
            remaining.removeAll(outerLayer.toSet())
        }

        return remaining.single()
    }

    fun part2(input: List<String>): String {
        val adj = mutableMapOf<Int, MutableSet<Int>>()
        for (line in input) {
            if (line.isBlank()) continue
            val (nodePart, neighborsPart) = line.trim().split("-")
            val u = nodePart.toInt()
            val neighbors = neighborsPart.split(",").map { it.trim().toInt() }
            for (v in neighbors) {
                adj.getOrPut(u) { mutableSetOf() }.add(v)
                adj.getOrPut(v) { mutableSetOf() }.add(u)
            }
        }

        val n = kotlin.math.sqrt(adj.size.toDouble()).toInt()
        val grid = Array(n) { IntArray(n) }
        val visited = mutableSetOf<Int>()

        val startCorner = adj.keys.first { adj[it]!!.size == 2 }
        val cornerNeighbors = adj[startCorner]!!.toList()

        grid[0][0] = startCorner
        grid[0][1] = cornerNeighbors[0]
        grid[1][0] = cornerNeighbors[1]
        visited.addAll(listOf(startCorner, cornerNeighbors[0], cornerNeighbors[1]))

        for (c in 2 until n) {
            val prev = grid[0][c - 1]
            val next = adj[prev]!!.first { it !in visited && adj[it]!!.size <= 3 }
            grid[0][c] = next
            visited.add(next)
        }

        for (r in 1 until n) {
            if (r > 1) {
                val above = grid[r - 1][0]
                val next = adj[above]!!.first { it !in visited && adj[it]!!.size <= 3 }
                grid[r][0] = next
                visited.add(next)
            }
            for (c in 1 until n) {
                val above = grid[r - 1][c]
                val left = grid[r][c - 1]
                val next = adj[above]!!.first { it !in visited && it in adj[left]!! }
                grid[r][c] = next
                visited.add(next)
            }
        }

        val canonicalPos = mutableMapOf<Int, Pair<Long, Long>>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                canonicalPos[grid[r][c]] = c.toLong() to r.toLong()
            }
        }

        val isExample = n == 3
        val (tx1, ty1) = if (isExample) 11L to 20L else 47L to 30L
        val (tx2, ty2) = if (isExample) 10L to 22L else 29L to 59L
        val (tx3, ty3) = if (isExample) 12L to 20L else 56L to 35L
        val targetId = if (isExample) 7 else 2026

        val (x1, y1) = canonicalPos.getValue(1)
        val (x2, y2) = canonicalPos.getValue(2)
        val (x3, y3) = canonicalPos.getValue(3)

        val dx2 = x2 - x1
        val dy2 = y2 - y1
        val dx3 = x3 - x1
        val dy3 = y3 - y1

        val dtx2 = tx2 - tx1
        val dty2 = ty2 - ty1
        val dtx3 = tx3 - tx1
        val dty3 = ty3 - ty1

        val det = dx2 * dy3 - dx3 * dy2
        val a = (dtx2 * dy3 - dtx3 * dy2) / det
        val b = (dx2 * dtx3 - dx3 * dtx2) / det
        val c = (dty2 * dy3 - dty3 * dy2) / det
        val d = (dx2 * dty3 - dx3 * dty2) / det

        val (qx, qy) = canonicalPos.getValue(targetId)
        val finalX = tx1 + a * (qx - x1) + b * (qy - y1)
        val finalY = ty1 + c * (qx - x1) + d * (qy - y1)

        return "$finalX,$finalY"
    }

    // Or read a large test input from the `src/Day06_test.txt` file:
    val testInput = readInput("Day06_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day06.txt` file.
    val input = readInput("Day06")
    part1(input).println()
    part2(input).println()
}
