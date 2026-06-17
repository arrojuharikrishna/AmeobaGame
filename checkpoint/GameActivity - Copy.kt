package com.example.amoeba

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class GameActivity : AppCompatActivity() {

    private lateinit var gameView: GameView
    private lateinit var tvPlayer1Score: TextView
    private lateinit var tvPlayer2Score: TextView
    private lateinit var tvTurnIndicator: TextView
    private lateinit var tvLastAmoeba: TextView
    private lateinit var btnReset: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = buildLayout()
        setContentView(root)

        updateTurnIndicator(1)
    }

    private fun buildLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FAFAFA"))
        }

        // â”€â”€ Top score bar â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        val scoreBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(24, 16, 24, 8)
            setBackgroundColor(Color.parseColor("#FFFFFF"))
            elevation = 4f
        }

        tvPlayer1Score = TextView(this).apply {
            text = "ðŸ”µ P1: 0"
            textSize = 16f
            setTextColor(Color.parseColor("#1976D2"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        tvTurnIndicator = TextView(this).apply {
            text = "Turn: P1"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#555555"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        tvPlayer2Score = TextView(this).apply {
            text = "P2: 0 ðŸ”´"
            textSize = 16f
            setTextColor(Color.parseColor("#D32F2F"))
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        scoreBar.addView(tvPlayer1Score)
        scoreBar.addView(tvTurnIndicator)
        scoreBar.addView(tvPlayer2Score)
        root.addView(scoreBar)

        // â”€â”€ Amoeba detection toast strip â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        tvLastAmoeba = TextView(this).apply {
            text = ""
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#FFFFFF"))
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setPadding(16, 8, 16, 8)
            visibility = View.GONE
        }
        root.addView(tvLastAmoeba)

        // â”€â”€ Game board â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        gameView = GameView(this) { event ->
            when (event) {
                is GameView.GameEvent.AmoebaMade -> {
                    val (s1, s2) = gameView.getScores()
                    tvPlayer1Score.text = "ðŸ”µ P1: $s1"
                    tvPlayer2Score.text = "P2: $s2 ðŸ”´"
                    showAmoebaStrip("âœ¨ ${event.shapeName} by P${event.player}! +${event.points} pts")
                }
                is GameView.GameEvent.TurnChanged -> {
                    updateTurnIndicator(event.player)
                }
                is GameView.GameEvent.GameOver -> {
                    showGameOverDialog()
                }
            }
        }

        val boardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        root.addView(gameView, boardParams)

        // â”€â”€ Bottom controls â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(24, 12, 24, 24)
            setBackgroundColor(Color.parseColor("#FFFFFF"))
        }

        btnReset = Button(this).apply {
            text = "ðŸ”„ New Game"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#01696f"))
            setPadding(32, 16, 32, 16)
            setOnClickListener {
                gameView.resetGame()
                tvPlayer1Score.text = "ðŸ”µ P1: 0"
                tvPlayer2Score.text = "P2: 0 ðŸ”´"
                tvLastAmoeba.visibility = View.GONE
                updateTurnIndicator(1)
            }
        }

        val legendBtn = Button(this).apply {
            text = "ðŸ“– Shapes"
            setTextColor(Color.parseColor("#01696f"))
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(32, 16, 32, 16)
            setOnClickListener { showShapesLegend() }
        }

        bottomBar.addView(legendBtn)
        bottomBar.addView(btnReset)
        root.addView(bottomBar)

        return root
    }

    private fun updateTurnIndicator(player: Int) {
        val color = if (player == 1) "#1976D2" else "#D32F2F"
        val emoji = if (player == 1) "ðŸ”µ" else "ðŸ”´"
        tvTurnIndicator.text = "$emoji P$player's Turn"
        tvTurnIndicator.setTextColor(Color.parseColor(color))
    }

    private fun showAmoebaStrip(message: String) {
        tvLastAmoeba.text = message
        tvLastAmoeba.visibility = View.VISIBLE
        tvLastAmoeba.postDelayed({ tvLastAmoeba.visibility = View.GONE }, 2500)
    }

    private fun showGameOverDialog() {
        val (s1, s2) = gameView.getScores()
        val result = when {
            s1 > s2 -> "ðŸ”µ Player 1 Wins!\n$s1 pts vs $s2 pts"
            s2 > s1 -> "ðŸ”´ Player 2 Wins!\n$s2 pts vs $s1 pts"
            else    -> "ðŸ¤ It's a Draw!\nBoth scored $s1 pts"
        }

        AlertDialog.Builder(this)
            .setTitle("Game Over!")
            .setMessage(result)
            .setPositiveButton("New Game") { _, _ ->
                gameView.resetGame()
                tvPlayer1Score.text = "ðŸ”µ P1: 0"
                tvPlayer2Score.text = "P2: 0 ðŸ”´"
                tvLastAmoeba.visibility = View.GONE
                updateTurnIndicator(1)
            }
            .setNegativeButton("Exit") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun showShapesLegend() {
        val msg = AmoebaCatalog.shapes.joinToString("\n") {
            val pts = when (it.name) {
                "Plus" -> 7; "Line-4" -> 5; "U-Shape" -> 5; "C-Shape" -> 5
                "T-Shape" -> 4; "Square" -> 4; "S-Shape" -> 4; "Z-Shape" -> 4
                else -> 3
            }
            "â€¢ ${it.name} â€” $pts pts"
        }
        AlertDialog.Builder(this)
            .setTitle("Amoeba Shapes & Points")
            .setMessage(msg)
            .setPositiveButton("Got it", null)
            .show()
    }
}