package com.example.balance9

class Balance9Game(private val size: Int = 3) {

    val grid = Array(size) { IntArray(size) }

    // which cells are active in this level
    private val active = Array(size) { BooleanArray(size) { true } }

    private fun wrap(v: Int): Int = ((v % 10) + 10) % 10

    fun setActiveCells(indices: List<Int>) {
        // reset all to inactive
        for (r in 0 until size) for (c in 0 until size) active[r][c] = false

        // enable only given indices (0..8)
        for (idx in indices) {
            val r = idx / size
            val c = idx % size
            active[r][c] = true
        }
    }

    fun isCellActive(r: Int, c: Int): Boolean = active[r][c]

    fun initGrid() {
        for (r in 0 until size) {
            for (c in 0 until size) {
                grid[r][c] = if (active[r][c]) (0..9).random() else 0
            }
        }
    }

    fun tapCell(r: Int, c: Int) {
        if (!active[r][c]) return

        grid[r][c] = wrap(grid[r][c] - 1)

        val dirs = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in dirs) {
            val nr = r + dr
            val nc = c + dc
            if (nr in 0 until size && nc in 0 until size && active[nr][nc]) {
                grid[nr][nc] = wrap(grid[nr][nc] + 1)
            }
        }
    }

    fun isBalanced(): Boolean {
        // win check only over active cells
        var target: Int? = null
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (!active[r][c]) continue
                if (target == null) target = grid[r][c]
                if (grid[r][c] != target) return false
            }
        }
        return true
    }
}
