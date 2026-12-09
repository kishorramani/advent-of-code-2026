fun main() {
    fun part1(input: List<String>): String {
        val grid = input.filter { it.isNotEmpty() }.map { it.toCharArray() }
        val rows = grid.size
        val cols = grid[0].size

        val pipeDirs = mapOf(
            '|' to setOf(0, 2),
            '-' to setOf(1, 3),
            'F' to setOf(1, 2),
            '7' to setOf(2, 3),
            'L' to setOf(0, 1),
            'J' to setOf(0, 3)
        )

        val baseTimes = mapOf(
            '|' to 2L,
            '-' to 3L,
            'F' to 5L,
            '7' to 7L,
            'L' to 11L,
            'J' to 13L
        )

        val dr = intArrayOf(-1, 0, 1, 0)
        val dc = intArrayOf(0, 1, 0, -1)
        val oppDir = intArrayOf(2, 3, 0, 1)

        var changed = true
        while (changed) {
            changed = false
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (grid[r][c] == '.') {
                        val mustConnect = mutableSetOf<Int>()
                        val cannotConnect = mutableSetOf<Int>()

                        for (d in 0..3) {
                            val nr = r + dr[d]
                            val nc = c + dc[d]

                            if (nr !in 0 until rows || nc !in 0 until cols || grid[nr][nc] == '#') {
                                cannotConnect.add(d)
                            } else {
                                val neighbor = grid[nr][nc]
                                if (neighbor in pipeDirs) {
                                    if (oppDir[d] in pipeDirs[neighbor]!!) {
                                        mustConnect.add(d)
                                    } else {
                                        cannotConnect.add(d)
                                    }
                                }
                            }
                        }

                        val possibleShapes = pipeDirs.filter { (_, dirs) ->
                            dirs.containsAll(mustConnect) && dirs.none { it in cannotConnect }
                        }.keys

                        if (possibleShapes.size == 1) {
                            grid[r][c] = possibleShapes.first()
                            changed = true
                        }
                    }
                }
            }
        }

        var totalTime = 0L
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val baseTime = baseTimes[grid[r][c]]
                if (baseTime != null) {
                    val positionFactor = 1L + r + (1000L * c)
                    totalTime += baseTime * positionFactor
                }
            }
        }

        return totalTime.toString()
    }

    fun part2(input: List<String>): String {
        val initialGrid = input.filter { it.isNotEmpty() }.map { it.toCharArray() }.toTypedArray()
        val rows = initialGrid.size
        val cols = initialGrid[0].size

        val pipeDirs = mapOf(
            '|' to setOf(0, 2),
            '-' to setOf(1, 3),
            'F' to setOf(1, 2),
            '7' to setOf(2, 3),
            'L' to setOf(0, 1),
            'J' to setOf(0, 3)
        )

        val baseTimes = mapOf(
            '|' to 2L,
            '-' to 3L,
            'F' to 5L,
            '7' to 7L,
            'L' to 11L,
            'J' to 13L
        )

        val dr = intArrayOf(-1, 0, 1, 0)
        val dc = intArrayOf(0, 1, 0, -1)
        val oppDir = intArrayOf(2, 3, 0, 1)

        val totalTraceTiles = initialGrid.sumOf { row -> row.count { it != '#' } }

        fun copyGrid(g: Array<CharArray>): Array<CharArray> = Array(rows) { g[it].clone() }

        fun propagate(g: Array<CharArray>): Boolean {
            var changed = true
            while (changed) {
                changed = false
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        if (g[r][c] == '.') {
                            val mustConnect = mutableSetOf<Int>()
                            val cannotConnect = mutableSetOf<Int>()

                            for (d in 0..3) {
                                val nr = r + dr[d]
                                val nc = c + dc[d]
                                if (nr !in 0 until rows || nc !in 0 until cols || g[nr][nc] == '#') {
                                    cannotConnect.add(d)
                                } else if (g[nr][nc] in pipeDirs) {
                                    if (oppDir[d] in pipeDirs[g[nr][nc]]!!) {
                                        mustConnect.add(d)
                                    } else {
                                        cannotConnect.add(d)
                                    }
                                }
                            }

                            val possibleShapes = pipeDirs.filter { (_, dirs) ->
                                dirs.containsAll(mustConnect) && dirs.none { it in cannotConnect }
                            }.keys

                            if (possibleShapes.isEmpty()) return false
                            if (possibleShapes.size == 1) {
                                g[r][c] = possibleShapes.first()
                                changed = true
                            }
                        }
                    }
                }
            }
            return true
        }

        fun hasPrematureLoop(g: Array<CharArray>): Boolean {
            val visited = Array(rows) { BooleanArray(cols) }
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (g[r][c] in pipeDirs && !visited[r][c]) {
                        var count = 0
                        var isClosed = true
                        val queue = ArrayDeque<Pair<Int, Int>>()
                        queue.add(r to c)
                        visited[r][c] = true

                        while (queue.isNotEmpty()) {
                            val (cr, cc) = queue.removeFirst()
                            count++
                            val dirs = pipeDirs[g[cr][cc]]!!
                            for (d in dirs) {
                                val nr = cr + dr[d]
                                val nc = cc + dc[d]
                                if (nr !in 0 until rows || nc !in 0 until cols || g[nr][nc] == '#') {
                                    return true
                                }
                                if (g[nr][nc] == '.') {
                                    isClosed = false
                                } else {
                                    if (oppDir[d] !in pipeDirs[g[nr][nc]]!!) return true
                                    if (!visited[nr][nc]) {
                                        visited[nr][nc] = true
                                        queue.add(nr to nc)
                                    }
                                }
                            }
                        }
                        if (isClosed && count != totalTraceTiles) return true
                    }
                }
            }
            return false
        }

        fun solve(g: Array<CharArray>): Array<CharArray>? {
            if (!propagate(g)) return null
            if (hasPrematureLoop(g)) return null

            var bestR = -1
            var bestC = -1
            var bestShapes: Set<Char>? = null

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (g[r][c] == '.') {
                        val mustConnect = mutableSetOf<Int>()
                        val cannotConnect = mutableSetOf<Int>()
                        for (d in 0..3) {
                            val nr = r + dr[d]
                            val nc = c + dc[d]
                            if (nr !in 0 until rows || nc !in 0 until cols || g[nr][nc] == '#') {
                                cannotConnect.add(d)
                            } else if (g[nr][nc] in pipeDirs) {
                                if (oppDir[d] in pipeDirs[g[nr][nc]]!!) mustConnect.add(d) else cannotConnect.add(d)
                            }
                        }
                        val valid = pipeDirs.filter { (_, dirs) ->
                            dirs.containsAll(mustConnect) && dirs.none { it in cannotConnect }
                        }.keys

                        if (bestShapes == null || valid.size < bestShapes.size) {
                            bestR = r
                            bestC = c
                            bestShapes = valid
                        }
                    }
                }
            }

            if (bestShapes == null) return g

            for (shape in bestShapes) {
                val nextGrid = copyGrid(g)
                nextGrid[bestR][bestC] = shape
                val result = solve(nextGrid)
                if (result != null) return result
            }

            return null
        }

        val solvedGrid = solve(initialGrid) ?: error("No solution found")

        var totalTime = 0L
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val baseTime = baseTimes[solvedGrid[r][c]]
                if (baseTime != null) {
                    val positionFactor = 1L + r + (1000L * c)
                    totalTime += baseTime * positionFactor
                }
            }
        }

        return totalTime.toString()
    }

    // Or read a large test input from the `src/Day09_test.txt` file:
    val testInput = readInput("Day09_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day09.txt` file.
    val input = readInput("Day09")
    part1(input).println()
    part2(input).println()
}
