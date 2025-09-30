package com.example.snakegame

// 🎯 Different states our game can be in
enum class GameStatus {
    NOT_STARTED,    // Show start screen
    PLAYING,        // Game is running
    PAUSED,         // Game is paused
    GAME_OVER       // Game ended
}

data class SnakeGameState(
    val snake: List<Position>,
    val food: Position,
    val currentDirection: Direction,
    val score: Int,
    val highScore: Int = 0,
    val gameStatus: GameStatus = GameStatus.NOT_STARTED
)