package com.example.balance9

import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    // indices:
    // 0 1 2
    // 3 4 5
    // 6 7 8
    private val levels: List<List<Int>> = listOf(


        listOf(3, 4, 5),                 // 3 tiles (middle row)

        listOf(1, 3, 4, 5, 7),            // plus shape
        listOf(0, 1, 2, 4, 7, 8),         // 6 tiles
        listOf(0, 1, 2, 4, 6, 7, 8),      // 7 tiles
        listOf(0, 1, 2, 3, 4, 5, 7, 8),   // 8 tiles
        listOf(0, 1, 2, 3, 4, 5, 6, 7, 8) // 9 tiles
    )

    private fun setTilesEnabled(enabled: Boolean) {
        for (r in 0..2) for (c in 0..2) {
            cells[r][c].isEnabled = enabled && game.isCellActive(r, c)
        }
    }



    private var levelIndex = 0
    private val game = Balance9Game(3)
    private lateinit var cells: Array<Array<Button>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_Balance9)

        setContentView(R.layout.activity_main)
        val root = findViewById<android.view.View>(R.id.root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(16, 16, 16, bars.bottom + 16)  // keeps your 16dp + adds safe bottom
            insets
        }
        // Grid buttons
        cells = arrayOf(
            arrayOf(findViewById(R.id.b00), findViewById(R.id.b01), findViewById(R.id.b02)),
            arrayOf(findViewById(R.id.b10), findViewById(R.id.b11), findViewById(R.id.b12)),
            arrayOf(findViewById(R.id.b20), findViewById(R.id.b21), findViewById(R.id.b22))
        )


        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            val dp16 = (16 * resources.displayMetrics.density).toInt()

            v.setPadding(
                dp16,          // left
                dp16,          // top
                dp16,          // right
                bars.bottom + dp16  // bottom safe area
            )
            insets
        }

        // Tile click listeners
        for (r in 0..2) {
            for (c in 0..2) {
                cells[r][c].setOnClickListener {
                    game.tapCell(r, c)
                    refresh()

                    if (game.isBalanced()) {

                        setTilesEnabled(false)

                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({

                            // If NOT full 9-tile mastery yet
                            if (levelIndex < levels.lastIndex) {

                                AlertDialog.Builder(this)
                                    .setTitle("Balanced")
                                    .setMessage(
                                        "You can continue with the next pattern,\n" +
                                                "or stay and practice this one."
                                    )
                                    .setCancelable(false)
                                    .setNegativeButton("PRACTICE MORE") { _, _ ->
                                        // 🔒 Locked for now (future monetization hook)
                                        AlertDialog.Builder(this)
                                            .setTitle("Practice Locked")
                                            .setMessage(
                                                "Practice mode will be available soon."
                                            )
                                            .setPositiveButton("OK") { _, _ ->
                                                setTilesEnabled(true)
                                            }
                                            .show()
                                    }
                                    .setPositiveButton("NEXT PATTERN") { _, _ ->
                                        loadLevel(levelIndex + 1)
                                    }
                                    .show()

                            } else {
                                // Full 9-tile mastery → handled by Balance Mastered dialog
                                showBalanceMasteredDialog()
                            }

                        }, 400)
                    }



                }
            }
        }

        // HOW TO PLAY
        findViewById<Button>(R.id.btnHelp).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("About the Game")
                .setMessage(
                    "BALANCE-9 is a thinking puzzle.\n\n" +
                            "Your goal is NOT to reach a specific number.\n" +
                            "Your goal is to remove differences between tiles.\n\n" +
                            "You win when all ACTIVE tiles show the same number.\n" +
                            "That number can be anything.\n\n" +
                            "Tap a tile:\n" +
                            "• tapped tile −1\n" +
                            "• up/down/left/right neighbors +1\n" +
                            "• numbers wrap 0–9\n\n" +
                            "Colors:\n" +
                            "• Red  = higher\n" +
                            "• Blue = lower\n" +
                            "• Grey = balanced\n\n" +
                            "Levels:\n" +
                            "You start with fewer tiles and unlock more."
                )
                .setPositiveButton("OK", null)
                .show()
        }

        // RESET
        findViewById<Button>(R.id.btnReset).setOnClickListener { loadLevel(0) }

        // SOLUTION (placeholder)
        findViewById<Button>(R.id.btnSolve).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Solution")
                .setMessage("Solution is disabled in Level Mode for now.\nUse EXAMPLE ▶ to learn patterns.")
                .setPositiveButton("OK", null)
                .show()
        }

        // EXAMPLE
        findViewById<Button>(R.id.btnExample).setOnClickListener {
            loadLevel(levelIndex)
            playExample()
        }

        // Start game
        loadLevel(0)

        // Apply mint controls (guaranteed)
        applyMintButtons()
    }

    // ✅ IMPORTANT: function belongs HERE (class level), not inside onCreate()
    private fun applyMintButtons() {
        val mint = ColorStateList.valueOf(0xFF9FE7C3.toInt())  // mint
        val text = 0xFF064E3B.toInt()                          // deep green

        val ids = intArrayOf(R.id.btnExample, R.id.btnHelp, R.id.btnSolve, R.id.btnReset)
        for (id in ids) {
            val b = findViewById<Button>(id)
            b.backgroundTintList = mint
            b.setTextColor(text)
        }
    }

    private fun showBalanceMasteredDialog() {
        AlertDialog.Builder(this)
            .setTitle("Balance Mastered")
            .setMessage(
                "You did not solve the board.\n\n" +
                        "You removed imbalance.\n\n" +
                        "When nothing stood higher or lower,\n" +
                        "balance appeared.\n\n" +
                        "You have mastered the idea of balance.\n\n" +
                        "Balance does not finish.\n" +
                        "It resets."
            )
            .setCancelable(false)
            .setPositiveButton("CONTINUE") { _, _ ->
                loadLevel(levels.lastIndex)
                setTilesEnabled(true)
            }
            .show()
    }

    private fun loadLevel(i: Int) {
        levelIndex = i.coerceIn(0, levels.lastIndex)
        game.setActiveCells(levels[levelIndex])
        game.initGrid()
        refresh()
        setTilesEnabled(true)

    }

    private fun computeAvgActive(): Int {
        var sum = 0
        var count = 0
        for (r in 0..2) {
            for (c in 0..2) {
                if (!game.isCellActive(r, c)) continue
                sum += game.grid[r][c]
                count++
            }
        }
        if (count == 0) return 0
        return Math.round(sum / count.toFloat())
    }

    private fun playExample() {
        Thread {
            repeat(6) {
                val move = findRedBlueNeighbor()
                runOnUiThread {
                    game.tapCell(move.first, move.second)
                    refresh()
                }
                Thread.sleep(800)
            }
        }.start()
    }

    private fun findRedBlueNeighbor(): Pair<Int, Int> {
        val avg = computeAvgActive()
        val dirs = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

        for (r in 0..2) {
            for (c in 0..2) {
                if (!game.isCellActive(r, c)) continue
                val v = game.grid[r][c]
                if (v > avg) {
                    for ((dr, dc) in dirs) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0..2 && nc in 0..2 && game.isCellActive(nr, nc)) {
                            if (game.grid[nr][nc] < avg) return r to c
                        }
                    }
                }
            }
        }
        return 1 to 1
    }

    private fun refresh() {
        val avg = computeAvgActive()

        for (r in 0..2) {
            for (c in 0..2) {

                val isActive = game.isCellActive(r, c)


                cells[r][c].alpha = if (isActive) 1.0f else 0.18f

                if (!isActive) {
                    cells[r][c].text = ""
                    val neutral = ContextCompat.getColor(this, R.color.neutralGrey)
                    cells[r][c].backgroundTintList = ColorStateList.valueOf(neutral)
                    continue
                }

                val v = game.grid[r][c]
                val d = v - avg

                val label = when {
                    d > 0 -> "$v\n(+$d)"
                    d < 0 -> "$v\n($d)"
                    else  -> "$v\n(0)"
                }

                cells[r][c].text = label
                cells[r][c].setTextColor(ContextCompat.getColor(this, android.R.color.black))
                cells[r][c].setTypeface(null, android.graphics.Typeface.BOLD)
                cells[r][c].textSize = 20f
                cells[r][c].setLineSpacing(0f, 0.9f)

                val color = when {
                    d > 0 -> ContextCompat.getColor(this, R.color.highRed)
                    d < 0 -> ContextCompat.getColor(this, R.color.lowBlue)
                    else -> ContextCompat.getColor(this, R.color.neutralGrey)
                }

                cells[r][c].backgroundTintList = ColorStateList.valueOf(color)
            }
        }
    }
}
