import java.util.PriorityQueue

fun main() {
    fun getRegions(input: List<String>): List<List<String>> {
        val regions = mutableListOf<List<String>>()
        var curr = mutableListOf<String>()
        for (rawLine in input) {
            val line = rawLine.trim()
            if (line.isEmpty()) {
                if (curr.isNotEmpty()) { regions.add(curr); curr = mutableListOf() }
                continue
            }
            if (curr.size > 1 && curr.last().all { it == '#' } && line.all { it == '#' }) {
                regions.add(curr)
                curr = mutableListOf()
            }
            curr.add(line)
        }
        if (curr.isNotEmpty()) regions.add(curr)
        return regions
    }

    fun part1(input: List<String>): String {
        val regions = getRegions(input)
        println("Part 1 - Total Regions found: ${regions.size}")
        var ans = 1L

        for ((idx, grid) in regions.withIndex()) {
            val robots = mutableListOf<Pair<Int, Int>>()
            val shelters = mutableListOf<Pair<Int, Int>>()
            grid.forEachIndexed { r, row ->
                row.forEachIndexed { c, ch ->
                    if (ch == '@') robots.add(r to c)
                    if (ch == 'S') shelters.add(r to c)
                }
            }

            val n = robots.size
            val cost = Array(n) { i ->
                val dMap = mutableMapOf(robots[i] to 0)
                val q = ArrayDeque<Pair<Int, Int>>().apply { add(robots[i]) }
                while (q.isNotEmpty()) {
                    val (r, c) = q.removeFirst()
                    val step = dMap[r to c]!! + 1
                    for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in grid.indices && nc in grid[0].indices &&
                            grid[nr][nc] != '#' && (nr to nc) !in dMap
                        ) {
                            dMap[nr to nc] = step
                            q.add(nr to nc)
                        }
                    }
                }
                IntArray(n) { j -> dMap[shelters[j]] ?: 1_000_000 }
            }

            val u = IntArray(n + 1); val v = IntArray(n + 1)
            val p = IntArray(n + 1); val way = IntArray(n + 1)
            for (i in 1..n) {
                p[0] = i; var j0 = 0
                val minv = IntArray(n + 1) { Int.MAX_VALUE }
                val used = BooleanArray(n + 1)
                do {
                    used[j0] = true
                    val i0 = p[j0]; var delta = Int.MAX_VALUE; var j1 = 0
                    for (j in 1..n) {
                        if (!used[j]) {
                            val cur = cost[i0 - 1][j - 1] - u[i0] - v[j]
                            if (cur < minv[j]) { minv[j] = cur; way[j] = j0 }
                            if (minv[j] < delta) { delta = minv[j]; j1 = j }
                        }
                    }
                    for (j in 0..n) {
                        if (used[j]) { u[p[j]] += delta; v[j] -= delta }
                        else minv[j] -= delta
                    }
                    j0 = j1
                } while (p[j0] != 0)
                do {
                    val j1 = way[j0]; p[j0] = p[j1]; j0 = j1
                } while (j0 != 0)
            }
            val regionSteps = -v[0]
            println("  Region ${idx + 1} (Robots: $n) -> Steps: $regionSteps")
            ans *= regionSteps
        }
        return ans.toString()
    }

    fun part2(input: List<String>): String {
        val regions = getRegions(input)
        var ans = 1L

        for ((idx, grid) in regions.withIndex()) {
            val rows = grid.size
            val cols = grid[0].length
            val startRobots = mutableListOf<Int>()
            val shelters = mutableListOf<Int>()
            val isWall = BooleanArray(rows * cols)
            val isShelter = BooleanArray(rows * cols)

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val pos = r * cols + c
                    when (grid[r][c]) {
                        '#' -> isWall[pos] = true
                        '@' -> startRobots.add(pos)
                        'S' -> { shelters.add(pos); isShelter[pos] = true }
                    }
                }
            }

            val distFromShelter = Array(shelters.size) { sIdx ->
                val dist = IntArray(rows * cols) { 1_000_000 }
                val q = ArrayDeque<Int>().apply { add(shelters[sIdx]) }
                dist[shelters[sIdx]] = 0
                while (q.isNotEmpty()) {
                    val curr = q.removeFirst()
                    val r = curr / cols; val c = curr % cols
                    for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                        val nr = r + dr; val nc = c + dc
                        val next = nr * cols + nc
                        if (nr in 0 until rows && nc in 0 until cols && !isWall[next] && dist[next] > dist[curr] + 1) {
                            dist[next] = dist[curr] + 1
                            q.add(next)
                        }
                    }
                }
                dist
            }

            fun heuristic(robots: List<Int>): Int {
                var maxMinDist = 0
                for (rPos in robots) {
                    var minD = Int.MAX_VALUE
                    for (sIdx in shelters.indices) {
                        val d = distFromShelter[sIdx][rPos]
                        if (d < minD) minD = d
                    }
                    if (minD > maxMinDist) maxMinDist = minD
                }
                return maxMinDist
            }

            val initial = startRobots.sorted()
            data class Node(val f: Int, val g: Int, val robots: List<Int>)
            val pq = PriorityQueue<Node>(compareBy { it.f })
            val visited = HashMap<List<Int>, Int>()

            pq.add(Node(heuristic(initial), 0, initial))
            visited[initial] = 0
            val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

            while (pq.isNotEmpty()) {
                val (_, g, curr) = pq.poll()
                if ((visited[curr] ?: Int.MAX_VALUE) < g) continue

                if (curr.all { isShelter[it] }) {
                    println("  Part 2 Region ${idx + 1} -> Steps: $g")
                    ans *= g
                    break
                }

                for ((dr, dc) in dirs) {
                    val ordered = curr.sortedByDescending { (it / cols) * dr + (it % cols) * dc }
                    val occupied = curr.toHashSet()
                    val next = IntArray(curr.size)

                    for (i in ordered.indices) {
                        val pos = ordered[i]
                        val nr = pos / cols + dr
                        val nc = pos % cols + dc
                        val nPos = nr * cols + nc

                        if (nr in 0 until rows && nc in 0 until cols && !isWall[nPos] && nPos !in occupied) {
                            occupied.remove(pos)
                            occupied.add(nPos)
                            next[i] = nPos
                        } else {
                            next[i] = pos
                        }
                    }

                    val nextList = next.sorted()
                    val nextG = g + 1
                    if (nextG < (visited[nextList] ?: Int.MAX_VALUE)) {
                        visited[nextList] = nextG
                        pq.add(Node(nextG + heuristic(nextList), nextG, nextList))
                    }
                }
            }
        }
        return ans.toString()
    }

    // Or read a large test input from the `src/Day10_test.txt` file:
    val testInput = readInput("Day10_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day10.txt` file.
    val input = readInput("Day10")
    part1(input).println()
    part2(input).println()
}