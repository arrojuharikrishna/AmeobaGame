package com.example.amoeba

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GameActivity : AppCompatActivity(), BoardView.Listener {

    private lateinit var boardView: BoardView

    private var cardsShownForPlayer: Int = BoardEngine.PLAYER_1
    private lateinit var tvTurn: TextView
    private lateinit var tvScore: TextView
    private lateinit var btnConfirm: Button
    private lateinit var btnCancel: Button
    private lateinit var rvCards: RecyclerView
    private lateinit var cardAdapter: AmoebaCardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)



        boardView = findViewById(R.id.boardView)
        tvTurn = findViewById(R.id.tvTurn)
        tvScore = findViewById(R.id.tvScore)
        btnConfirm = findViewById(R.id.btnConfirm)
        btnCancel = findViewById(R.id.btnCancel)
        rvCards = findViewById(R.id.rvCards)

        boardView.listener = this

        cardAdapter = AmoebaCardAdapter(
            items = emptyList(),
            playerColor = Color.BLUE
        ) { cardId ->
            Log.d("CLAIM_UI", "Activity received claim callback for $cardId")
            val success = boardView.claimAmoeba(cardsShownForPlayer, cardId)
            Log.d("CLAIM_UI", "Engine returned $success")
            if (success) {
                val claimed = boardView.engine.lastClaimedAmoeba
                if (claimed != null) {
                    val loc = IntArray(2)
                    tvScore.getLocationOnScreen(loc)

                    val boardLoc = IntArray(2)
                    boardView.getLocationOnScreen(boardLoc)

                    val targetX = loc[0] - boardLoc[0] + tvScore.width * 0.5f
                    val targetY = loc[1] - boardLoc[1] + tvScore.height * 0.5f

                    boardView.animateClaimToScore(claimed, targetX, targetY) {
                        refreshUi()
                        maybeShowWinner()
                    }
                } else {
                    refreshUi()
                    maybeShowWinner()
                }
            } else {
                Toast.makeText(this, "No matching amoeba to claim", Toast.LENGTH_SHORT).show()
            }
        }

        rvCards.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvCards.adapter = cardAdapter

        btnConfirm.setOnClickListener {
            val success = boardView.engine.confirmMove()
            if (!success) {
                Toast.makeText(this, "Make a move first", Toast.LENGTH_SHORT).show()
            }
            refreshUi()
            maybeShowWinner()
        }

        btnCancel.setOnClickListener {
            boardView.cancelMove()
            refreshUi()
        }

        refreshUi()
    }

    private fun refreshUi() {
        val engine = boardView.engine

        val p1 = engine.currentPlayer == BoardEngine.PLAYER_1
        tvTurn.text = if (p1) "Player 1 (Blue)'s Turn" else "Player 2 (Red)'s Turn"

        tvScore.text =
            "Blue: ${engine.scores[BoardEngine.PLAYER_1]} Red: ${engine.scores[BoardEngine.PLAYER_2]}"
        Log.d("CONFIRM_DEBUG", "isPreviewing=${engine.isPreviewing} tileCommittedThisTurn=${engine.tileCommittedThisTurn}")
        btnConfirm.isEnabled = engine.isPreviewing || engine.tileCommittedThisTurn

        val player = engine.currentPlayer
        cardsShownForPlayer = player
        val cards = engine.playerCards[player].orEmpty().filter { !it.claimed }
        val color = if (player == BoardEngine.PLAYER_1) {
            Color.parseColor("#1E90FF")
        } else {
            Color.parseColor("#DC143C")
        }
        cardAdapter.update(cards, color)
    }

    private fun maybeShowWinner() {
        val engine = boardView.engine
        if (!engine.gameFinished) return

        val msg = if (engine.winner == BoardEngine.PLAYER_1) {
            "Player 1 wins the game."
        } else {
            "Player 2 wins the game."
        }

        AlertDialog.Builder(this)
            .setTitle("Game Over")
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onPreviewStateChanged(isPreviewing: Boolean) {
        refreshUi()
    }

    override fun onBoardStateChanged() {
        refreshUi()
    }
}