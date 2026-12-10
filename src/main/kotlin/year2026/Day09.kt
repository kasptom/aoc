package year2026

import aoc.IAocTaskKt

class Day09 : IAocTaskKt {
    override fun getFileName(): String = "aoc2026/day09.txt"

    enum class Pipe(val char: Char, val north: Boolean, val south: Boolean, val east: Boolean, val west: Boolean, val cost: Int) {
        VERTICAL('|', true, true, false, false, 2),
        HORIZONTAL('-', false, false, true, true, 3),
        L('L', true, false, true, false, 11),
        J('J', true, false, false, true, 13),
        SEVEN('7', false, true, false, true, 7),
        F('F', false, true, true, false, 5);

        companion object {
            fun fromChar(c: Char): Pipe? = Pipe.entries.find { it.char == c }
        }

        fun connectsTo(dr: Int, dc: Int): Boolean {
            return when {
                dr == -1 && dc == 0 -> north
                dr == 1 && dc == 0 -> south
                dr == 0 && dc == 1 -> east
                dr == 0 && dc == -1 -> west
                else -> false
            }
        }
    }

    override fun solvePartOne(lines: List<String>) {
        val grid = deduceGrid(lines)
        var totalCost = 0L
        for (r in grid.indices) {
            for (c in grid[r].indices) {
                val pipe = Pipe.fromChar(grid[r][c]) ?: continue
                val positionFactor = 1L + r + 1000L * c
                totalCost += pipe.cost.toLong() * positionFactor
            }
        }
        println(totalCost)
    }

    private fun deduceGrid(lines: List<String>): Array<CharArray> {
        val rows = lines.size
        val cols = lines[0].length
        val grid = Array(rows) { r -> lines[r].toCharArray() }
        val possible = Array(rows) { r ->
            Array(cols) { c ->
                if (grid[r][c] == '.') {
                    Pipe.entries.toTypedArray().toMutableSet()
                } else if (grid[r][c] == '#') {
                    mutableSetOf()
                } else {
                    val p = Pipe.fromChar(grid[r][c])
                    if (p != null) mutableSetOf(p) else mutableSetOf()
                }
            }
        }

        var changed = true
        while (changed) {
            changed = false
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (grid[r][c] == '#') continue
                    val currentPossible = possible[r][c]
                    if (currentPossible.size <= 1 && grid[r][c] != '.') continue

                    val toRemove = mutableSetOf<Pipe>()
                    for (pipe in currentPossible) {
                        val directions = listOf(-1 to 0, 1 to 0, 0 to 1, 0 to -1)
                        for ((dr, dc) in directions) {
                            val nr = r + dr
                            val nc = c + dc
                            val pipeConnects = pipe.connectsTo(dr, dc)

                            if (pipeConnects) {
                                if (nr !in 0 until rows || nc !in 0 until cols) {
                                    toRemove.add(pipe)
                                    break
                                }
                                val neighborPossible = possible[nr][nc]
                                if (neighborPossible.isEmpty() || neighborPossible.none { it.connectsTo(-dr, -dc) }) {
                                    toRemove.add(pipe)
                                    break
                                }
                            } else {
                                if (nr in 0 until rows && nc in 0 until cols) {
                                    val neighborPossible = possible[nr][nc]
                                    if (neighborPossible.isNotEmpty() && neighborPossible.all { it.connectsTo(-dr, -dc) }) {
                                        toRemove.add(pipe)
                                        break
                                    }
                                }
                            }
                        }
                    }

                    if (toRemove.isNotEmpty()) {
                        if (currentPossible.removeAll(toRemove)) {
                            changed = true
                            if (currentPossible.size == 1) {
                                grid[r][c] = currentPossible.first().char
                            }
                        }
                    }
                }
            }
        }
        return grid
    }

    override fun solvePartTwo(lines: List<String>) {
        val rows = lines.size
        val cols = lines[0].length
        val totalNonHash = lines.sumOf { line -> line.count { it != '#' } }
        val pipes = Pipe.entries.toTypedArray()

        val initialPossible = IntArray(rows * cols) { i ->
            val r = i / cols
            val c = i % cols
            when (lines[r][c]) {
                '#' -> 0
                '.' -> 63
                else -> {
                    val p = Pipe.fromChar(lines[r][c])
                    if (p != null) 1 shl p.ordinal else 0
                }
            }
        }

        val connectsN = 13
        val connectsS = 49
        val connectsE = 38
        val connectsW = 26

        fun getPipeDirsMask(pIdx: Int): Int {
            val p = pipes[pIdx]
            var m = 0
            if (p.north) m = m or 1
            if (p.south) m = m or 2
            if (p.east) m = m or 4
            if (p.west) m = m or 8
            return m
        }
        
        val pipeDirsMasks = IntArray(6) { getPipeDirsMask(it) }

        fun canConnectBack(mask: Int, dr: Int, dc: Int): Boolean {
            val m = when {
                dr == -1 -> connectsS
                dr == 1 -> connectsN
                dc == 1 -> connectsW
                dc == -1 -> connectsE
                else -> 0
            }
            return (mask and m) != 0
        }

        fun mustConnectBack(mask: Int, dr: Int, dc: Int): Boolean {
            val m = when {
                dr == -1 -> connectsS
                dr == 1 -> connectsN
                dc == 1 -> connectsW
                dc == -1 -> connectsE
                else -> 0
            }
            return (mask and m) == mask
        }

        fun propagate(possible: IntArray): Boolean {
            var changed = true
            while (changed) {
                changed = false
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        val mask = possible[idx]
                        if (mask == 0) continue

                        val directions = listOf(-1 to 0, 1 to 0, 0 to 1, 0 to -1)
                        var canConnectMask = 0
                        var mustConnectMask = 0
                        for (i in directions.indices) {
                            val (dr, dc) = directions[i]
                            val nr = r + dr
                            val nc = c + dc
                            if (nr in 0 until rows && nc in 0 until cols) {
                                val nMask = possible[nr * cols + nc]
                                if (nMask != 0) {
                                    if (canConnectBack(nMask, dr, dc)) canConnectMask = canConnectMask or (1 shl i)
                                    if (mustConnectBack(nMask, dr, dc)) mustConnectMask = mustConnectMask or (1 shl i)
                                }
                            }
                        }

                        if (Integer.bitCount(canConnectMask) < 2) return false
                        if (Integer.bitCount(mustConnectMask) > 2) return false

                        var newMask = 0
                        for (i in 0 until 6) {
                            if ((mask and (1 shl i)) == 0) continue
                            val pMask = pipeDirsMasks[i]
                            
                            // Pipe connections must be a subset of canConnect and superset of mustConnect
                            if ((pMask and canConnectMask) != pMask) continue
                            if ((pMask and mustConnectMask) != mustConnectMask) continue
                            
                            newMask = newMask or (1 shl i)
                        }

                        if (newMask == 0) return false
                        if (newMask != mask) {
                            possible[idx] = newMask
                            changed = true
                        }
                    }
                }
            }
            return true
        }

        fun hasPrematureCycle(possible: IntArray): Boolean {
            val uf = IntArray(rows * cols) { it }
            val sz = IntArray(rows * cols) { 1 }
            fun find(i: Int): Int {
                var curr = i
                while (uf[curr] != curr) {
                    uf[curr] = uf[uf[curr]]
                    curr = uf[curr]
                }
                return curr
            }
            
            val closed = BooleanArray(rows * cols)
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val idx = r * cols + c
                    val mask = possible[idx]
                    if (Integer.bitCount(mask) != 1) continue
                    val pIdx = Integer.numberOfTrailingZeros(mask)
                    val pMask = pipeDirsMasks[pIdx]
                    
                    // Check South (bit 1) and East (bit 2)
                    if ((pMask and 2) != 0) { // South
                        val nr = r + 1
                        if (nr < rows) {
                            val nIdx = nr * cols + c
                            val nMask = possible[nIdx]
                            if (Integer.bitCount(nMask) == 1 && (pipeDirsMasks[Integer.numberOfTrailingZeros(nMask)] and 1) != 0) {
                                val rootA = find(idx)
                                val rootB = find(nIdx)
                                if (rootA == rootB) closed[rootA] = true
                                else {
                                    uf[rootA] = rootB
                                    sz[rootB] += sz[rootA]
                                    closed[rootB] = closed[rootB] || closed[rootA]
                                }
                            }
                        }
                    }
                    if ((pMask and 4) != 0) { // East
                        val nc = c + 1
                        if (nc < cols) {
                            val nIdx = r * cols + nc
                            val nMask = possible[nIdx]
                            if (Integer.bitCount(nMask) == 1 && (pipeDirsMasks[Integer.numberOfTrailingZeros(nMask)] and 8) != 0) {
                                val rootA = find(idx)
                                val rootB = find(nIdx)
                                if (rootA == rootB) closed[rootA] = true
                                else {
                                    uf[rootA] = rootB
                                    sz[rootB] += sz[rootA]
                                    closed[rootB] = closed[rootB] || closed[rootA]
                                }
                            }
                        }
                    }
                }
            }
            
            for (i in 0 until rows * cols) {
                if (uf[i] == i && closed[i]) {
                    if (sz[i] < totalNonHash) return true
                }
            }
            return false
        }

        fun backtrack(possible: IntArray): IntArray? {
            if (!propagate(possible)) return null
            if (hasPrematureCycle(possible)) return null

            var bestIdx = -1
            var minOptions = 7
            for (i in possible.indices) {
                val mask = possible[i]
                if (mask == 0) continue
                val count = Integer.bitCount(mask)
                if (count > 1) {
                    // Heuristic: pick dot with fixed neighbor
                    var hasFixedNeighbor = false
                    val r = i / cols
                    val c = i % cols
                    val directions = listOf(-1 to 0, 1 to 0, 0 to 1, 0 to -1)
                    for ((dr, dc) in directions) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0 until rows && nc in 0 until cols) {
                            val nMask = possible[nr * cols + nc]
                            if (nMask != 0 && Integer.bitCount(nMask) == 1) {
                                hasFixedNeighbor = true; break
                            }
                        }
                    }
                    
                    val priority = if (hasFixedNeighbor) count else count + 10
                    if (priority < minOptions) {
                        minOptions = priority
                        bestIdx = i
                    }
                }
            }

            if (bestIdx == -1) {
                // Check if it's one single loop
                return possible
            }

            val mask = possible[bestIdx]
            for (i in 0 until 6) {
                if ((mask and (1 shl i)) != 0) {
                    val nextPossible = possible.copyOf()
                    nextPossible[bestIdx] = 1 shl i
                    val res = backtrack(nextPossible)
                    if (res != null) return res
                }
            }
            return null
        }

        val resultPossible = backtrack(initialPossible)
        if (resultPossible != null) {
            var totalCost = 0L
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val idx = r * cols + c
                    val mask = resultPossible[idx]
                    if (mask == 0) continue
                    val pIdx = Integer.numberOfTrailingZeros(mask)
                    val pipe = pipes[pIdx]
                    val positionFactor = 1L + r + 1000L * c
                    totalCost += pipe.cost.toLong() * positionFactor
                }
            }
            println(totalCost)
        }
    }
}