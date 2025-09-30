package com.example.snakegame

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: SnakeGameView
    private lateinit var tvScore: TextView
    private lateinit var tvGameStatus: TextView
    private lateinit var btnStart: Button
    private lateinit var btnPauseResume: Button
    private lateinit var btnNewGame: Button

    private val sharedPreferences by lazy {
        getSharedPreferences("SnakeGame", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupViews()
        setupControls()
        loadHighScore()
        updateUI()
    }

    private fun setupViews() {
        gameView = findViewById(R.id.gameView)
        tvScore = findViewById(R.id.tvScore)
        tvGameStatus = findViewById(R.id.tvGameStatus)
        btnStart = findViewById(R.id.btnStart)
        btnPauseResume = findViewById(R.id.btnPauseResume)
        btnNewGame = findViewById(R.id.btnNewGame)
    }

    private fun setupControls() {
        // 🎯 Game action buttons
        btnStart.setOnClickListener { startGame() }
        btnPauseResume.setOnClickListener { togglePauseResume() }
        btnNewGame.setOnClickListener { newGame() }

        // 🎯 Direction buttons
        findViewById<Button>(R.id.btnUp).setOnClickListener {
            gameView.changeDirection(Direction.UP)
        }

        findViewById<Button>(R.id.btnDown).setOnClickListener {
            gameView.changeDirection(Direction.DOWN)
        }

        findViewById<Button>(R.id.btnLeft).setOnClickListener {
            gameView.changeDirection(Direction.LEFT)
        }

        findViewById<Button>(R.id.btnRight).setOnClickListener {
            gameView.changeDirection(Direction.RIGHT)
        }
    }

    private fun startGame() {
        gameView.startNewGame()
        showGameControls()
        updateUI()

        // 🎯 Start UI update loop
        startUIUpdateLoop()
    }

    private fun newGame() {
        gameView.startNewGame()
        showGameControls()
        updateUI()
    }

    private fun togglePauseResume() {
        val currentState = gameView.getCurrentState()

        when (currentState.gameStatus) {
            GameStatus.PLAYING -> {
                gameView.pauseGame()
                btnPauseResume.text = "RESUME"
            }
            GameStatus.PAUSED -> {
                gameView.resumeGame()
                btnPauseResume.text = "PAUSE"
                startUIUpdateLoop()
            }
            else -> {} // Do nothing for other states
        }
        updateUI()
    }

    private fun showGameControls() {
        // 🎯 Show direction buttons
        findViewById<Button>(R.id.btnUp).visibility = android.view.View.VISIBLE
        findViewById<Button>(R.id.btnDown).visibility = android.view.View.VISIBLE
        findViewById<Button>(R.id.btnLeft).visibility = android.view.View.VISIBLE
        findViewById<Button>(R.id.btnRight).visibility = android.view.View.VISIBLE

        // 🎯 Show game control buttons
        btnStart.visibility = android.view.View.GONE
        btnPauseResume.visibility = android.view.View.VISIBLE
        btnNewGame.visibility = android.view.View.VISIBLE
        btnPauseResume.text = "PAUSE"
    }

    private fun showStartScreen() {
        // 🎯 Hide direction buttons
        findViewById<Button>(R.id.btnUp).visibility = android.view.View.GONE
        findViewById<Button>(R.id.btnDown).visibility = android.view.View.GONE
        findViewById<Button>(R.id.btnLeft).visibility = android.view.View.GONE
        findViewById<Button>(R.id.btnRight).visibility = android.view.View.GONE

        // 🎯 Show only start button
        btnStart.visibility = android.view.View.VISIBLE
        btnPauseResume.visibility = android.view.View.GONE
        btnNewGame.visibility = android.view.View.GONE
    }

    private fun startUIUpdateLoop() {
        // 🎯 Update UI every 100ms
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            updateUI()
            val currentState = gameView.getCurrentState()

            // 🎯 Continue loop if game is active
            if (currentState.gameStatus == GameStatus.PLAYING ||
                currentState.gameStatus == GameStatus.PAUSED) {
                startUIUpdateLoop()
            } else if (currentState.gameStatus == GameStatus.GAME_OVER) {
                // 🎯 Game over - save high score and show start screen
                saveHighScore(currentState.highScore)
                showStartScreen()
                updateUI()
            }
        }, 100)
    }

    private fun updateUI() {
        val currentState = gameView.getCurrentState()

        // 🎯 Update score and status
        tvScore.text = "Score: ${currentState.score}"

        when (currentState.gameStatus) {
            GameStatus.NOT_STARTED -> {
                tvGameStatus.text = "READY TO PLAY"
                tvGameStatus.setTextColor(Color.YELLOW)
            }
            GameStatus.PLAYING -> {
                tvGameStatus.text = "PLAYING"
                tvGameStatus.setTextColor(Color.GREEN)
            }
            GameStatus.PAUSED -> {
                tvGameStatus.text = "PAUSED"
                tvGameStatus.setTextColor(Color.parseColor("#FF9800"))
            }
            GameStatus.GAME_OVER -> {
                tvGameStatus.text = "GAME OVER"
                tvGameStatus.setTextColor(Color.RED)
            }
        }
    }

    private fun loadHighScore() {
        val highScore = sharedPreferences.getInt(GameConfig.HIGH_SCORE_KEY, 0)
        gameView.setHighScore(highScore)
    }

    private fun saveHighScore(highScore: Int) {
        sharedPreferences.edit().putInt(GameConfig.HIGH_SCORE_KEY, highScore).apply()
    }

    override fun onPause() {
        super.onPause()
        val currentState = gameView.getCurrentState()
        if (currentState.gameStatus == GameStatus.PLAYING) {
            gameView.pauseGame()
            updateUI()
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Save high score when app closes
        val currentState = gameView.getCurrentState()
        saveHighScore(currentState.highScore)
    }
}