package com.example.snakegame

import android.content.Context
import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import java.util.*
import androidx.core.graphics.toColorInt

class SnakeGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val gameEngine = SnakeGameEngine()
    private var gameState = gameEngine.getCurrentState()

    private val handler = Handler(Looper.getMainLooper())
    private var gameLoopRunning = false

    private val cellSize: Float
        get() = width / GameConfig.GRID_SIZE.toFloat()

    // 🎯 Different paints for different states
    private val snakePaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL
    }

    private val foodPaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint().apply {
        color = Color.GRAY
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 48f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val smallTextPaint = Paint().apply {
        color = Color.WHITE
        textSize = 24f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT
    }

    private val gameLoop = object : Runnable {
        override fun run() {
            if (gameLoopRunning && gameState.gameStatus == GameStatus.PLAYING) {
                gameState = gameEngine.updateGame()
                invalidate()

                // 🎯 Only continue loop if still playing
                if (gameState.gameStatus == GameStatus.PLAYING) {
                    handler.postDelayed(this, GameConfig.MOVE_DELAY)
                } else {
                    gameLoopRunning = false
                }
            }
        }
    }

    // 🎯 Start new game (fresh start)
    fun startNewGame() {
        gameState = gameEngine.startNewGame()
        startGameLoop()
        invalidate()
    }

    // 🎯 Resume paused game
    fun resumeGame() {
        gameState = gameEngine.resumeGame()
        startGameLoop()
        invalidate()
    }

    // 🎯 Pause current game
    fun pauseGame() {
        gameState = gameEngine.pauseGame()
        stopGameLoop()
        invalidate()
    }

    // 🎯 Get current state for UI updates
    fun getCurrentState(): SnakeGameState {
        return gameState
    }

    // 🎯 Set high score from activity
    fun setHighScore(highScore: Int) {
        gameEngine.setHighScore(highScore)
    }

    private fun startGameLoop() {
        if (!gameLoopRunning && gameState.gameStatus == GameStatus.PLAYING) {
            gameLoopRunning = true
            handler.post(gameLoop)
        }
    }

    private fun stopGameLoop() {
        gameLoopRunning = false
        handler.removeCallbacks(gameLoop)
    }

    fun changeDirection(direction: Direction) {
        gameEngine.changeDirection(direction)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 🎯 Draw background
        canvas.drawColor(Color.BLACK)

        when (gameState.gameStatus) {
            GameStatus.NOT_STARTED -> drawStartScreen(canvas)
            GameStatus.PLAYING -> drawGame(canvas)
            GameStatus.PAUSED -> {
                drawGame(canvas)
                drawPauseScreen(canvas)
            }
            GameStatus.GAME_OVER -> {
                drawGame(canvas)
                drawGameOverScreen(canvas)
            }
        }
    }

    private fun drawGame(canvas: Canvas) {
        drawGrid(canvas)
        drawSnake(canvas)
        drawFood(canvas)
        drawScore(canvas)
    }

    private fun drawStartScreen(canvas: Canvas) {
        // 🎯 Start screen background
        canvas.drawColor("#2D5016".toColorInt())

        // 🎯 Game title
        textPaint.color = Color.YELLOW
        canvas.drawText("SNAKE GAME", width / 2f, height / 2f - 100, textPaint)

        // 🎯 Instructions
        smallTextPaint.color = Color.WHITE
        canvas.drawText("Tap START to begin", width / 2f, height / 2f, smallTextPaint)
        canvas.drawText("Use arrow buttons to control", width / 2f, height / 2f + 50, smallTextPaint)

        // 🎯 High score
        canvas.drawText("High Score: ${gameState.highScore}", width / 2f, height / 2f + 120, smallTextPaint)
    }

    private fun drawPauseScreen(canvas: Canvas) {
        // 🎯 Semi-transparent overlay
        val overlayPaint = Paint().apply {
            color = Color.argb(150, 0, 0, 0)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)

        // 🎯 Pause text
        textPaint.color = Color.YELLOW
        canvas.drawText("PAUSED", width / 2f, height / 2f - 30, textPaint)

        smallTextPaint.color = Color.WHITE
        canvas.drawText("Tap RESUME to continue", width / 2f, height / 2f + 30, smallTextPaint)
    }

    private fun drawGameOverScreen(canvas: Canvas) {
        // 🎯 Semi-transparent overlay
        val overlayPaint = Paint().apply {
            color = Color.argb(150, 0, 0, 0)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)

        // 🎯 Game over text
        textPaint.color = Color.RED
        canvas.drawText("GAME OVER", width / 2f, height / 2f - 60, textPaint)

        // 🎯 Score
        smallTextPaint.color = Color.WHITE
        canvas.drawText("Score: ${gameState.score}", width / 2f, height / 2f, smallTextPaint)
        canvas.drawText("High Score: ${gameState.highScore}", width / 2f, height / 2f + 40, smallTextPaint)
        canvas.drawText("Tap NEW GAME to play again", width / 2f, height / 2f + 100, smallTextPaint)
    }

    private fun drawScore(canvas: Canvas) {
        smallTextPaint.color = Color.WHITE
        canvas.drawText("Score: ${gameState.score}", width / 2f, 50f, smallTextPaint)
    }

    private fun drawGrid(canvas: Canvas) {
        for (i in 0..GameConfig.GRID_SIZE) {
            canvas.drawLine(i * cellSize, 0f, i * cellSize, height.toFloat(), gridPaint)
            canvas.drawLine(0f, i * cellSize, width.toFloat(), i * cellSize, gridPaint)
        }
    }

    private fun drawSnake(canvas: Canvas) {
        gameState.snake.forEach { position ->
            canvas.drawRect(
                position.x * cellSize,
                position.y * cellSize,
                (position.x + 1) * cellSize,
                (position.y + 1) * cellSize,
                snakePaint
            )
        }
    }

    private fun drawFood(canvas: Canvas) {
        canvas.drawCircle(
            (gameState.food.x + 0.5f) * cellSize,
            (gameState.food.y + 0.5f) * cellSize,
            cellSize / 2,
            foodPaint
        )
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        invalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopGameLoop()
    }
}