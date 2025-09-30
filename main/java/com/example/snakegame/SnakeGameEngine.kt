package com.example.snakegame

import java.util.*

class SnakeGameEngine {

    private var snake = mutableListOf<Position>()
    private var food = Position(0, 0)
    private var currentDirection = Direction.RIGHT
    private var score = 0
    private var highScore = 0
    private var gameStatus = GameStatus.NOT_STARTED

    // 🎯 Start a new game (from beginning)
    fun startNewGame(): SnakeGameState {
        snake.clear()
        score = 0
        gameStatus = GameStatus.PLAYING
        currentDirection = Direction.RIGHT

        val startX = GameConfig.GRID_SIZE / 2
        val startY = GameConfig.GRID_SIZE / 2

        for (i in 0 until GameConfig.INITIAL_SNAKE_LENGTH) {
            snake.add(Position(startX - i, startY))
        }

        spawnFood()
        return getCurrentGameState()
    }

    // 🎯 Resume existing game
    fun resumeGame(): SnakeGameState {
        if (gameStatus == GameStatus.PAUSED) {
            gameStatus = GameStatus.PLAYING
        }
        return getCurrentGameState()
    }

    // 🎯 Pause the game
    fun pauseGame(): SnakeGameState {
        if (gameStatus == GameStatus.PLAYING) {
            gameStatus = GameStatus.PAUSED
        }
        return getCurrentGameState()
    }

    // 🎯 Update game (only if playing)
    fun updateGame(): SnakeGameState {
        if (gameStatus != GameStatus.PLAYING) {
            return getCurrentGameState()
        }

        val newHead = snake.first().move(currentDirection)

        if (isGameOver(newHead)) {
            gameStatus = GameStatus.GAME_OVER
            updateHighScore()
            return getCurrentGameState()
        }

        snake.add(0, newHead)

        if (newHead == food) {
            score += GameConfig.FOOD_POINTS
            spawnFood()
        } else {
            snake.removeAt(snake.lastIndex)
        }

        return getCurrentGameState()
    }

    fun changeDirection(newDirection: Direction) {
        if (gameStatus != GameStatus.PLAYING) return
        if (isOppositeDirection(currentDirection, newDirection)) return
        currentDirection = newDirection
    }

    // 🎯 Get current game state for display
    fun getCurrentState(): SnakeGameState {
        return getCurrentGameState()
    }

    // 🎯 Set high score (from shared preferences)
    fun setHighScore(newHighScore: Int) {
        highScore = newHighScore
    }

    private fun spawnFood() {
        val random = Random()
        var newFood: Position

        do {
            newFood = Position(
                random.nextInt(GameConfig.GRID_SIZE),
                random.nextInt(GameConfig.GRID_SIZE)
            )
        } while (snake.contains(newFood))

        food = newFood
    }

    private fun isGameOver(position: Position): Boolean {
        if (position.x < 0 || position.x >= GameConfig.GRID_SIZE ||
            position.y < 0 || position.y >= GameConfig.GRID_SIZE) {
            return true
        }
        return snake.drop(1).any { it == position }
    }

    private fun isOppositeDirection(dir1: Direction, dir2: Direction): Boolean {
        return (dir1 == Direction.UP && dir2 == Direction.DOWN) ||
                (dir1 == Direction.DOWN && dir2 == Direction.UP) ||
                (dir1 == Direction.LEFT && dir2 == Direction.RIGHT) ||
                (dir1 == Direction.RIGHT && dir2 == Direction.LEFT)
    }

    private fun getCurrentGameState(): SnakeGameState {
        return SnakeGameState(
            snake = snake.toList(),
            food = food,
            currentDirection = currentDirection,
            score = score,
            highScore = highScore,
            gameStatus = gameStatus
        )
    }

    private fun updateHighScore() {
        if (score > highScore) {
            highScore = score
        }
    }
}