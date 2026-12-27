package hw.hw_1.formulaOvertake.logic

import hw.hw_1.formulaOvertake.utilities.Constants

class GameManager(private val lifeCount: Int = Constants.GameLogic.LIVES) {

    private val obstacles = Array(Constants.GameLogic.ROWS) {
        BooleanArray(Constants.GameLogic.COLS)
    }

    var playerLane: Int = Constants.GameLogic.COLS / 2
        private set

    var lives: Int = lifeCount
        private set

    private var createCar: Boolean = true

    fun hasObstacle(row: Int, col: Int): Boolean = obstacles[row][col]

    fun movePlayer(direction: Int): Boolean {
        playerLane = (playerLane + direction).coerceIn(0, Constants.GameLogic.COLS - 1)
        return checkCollision()
    }

    fun advanceObstacles(): Boolean {
        for (row in obstacles.lastIndex downTo 1) {
            for (col in 0 until Constants.GameLogic.COLS) {
                obstacles[row][col] = obstacles[row - 1][col]
            }
        }

        for (col in 0 until Constants.GameLogic.COLS) {
            obstacles[0][col] = false
        }
        if (createCar) {
            val lane = (0 until Constants.GameLogic.COLS).random()
            obstacles[0][lane] = true
        }
        createCar = !createCar

        return checkCollision()
    }

    private fun checkCollision(): Boolean {
        val lastRow = obstacles.lastIndex
        if (!obstacles[lastRow][playerLane]) return false

        obstacles[lastRow][playerLane] = false
        lives--
        if (lives == 0) resetGame()
        return true
    }

    private fun resetGame() {
        for (row in obstacles.indices) {
            for (col in 0 until Constants.GameLogic.COLS) {
                obstacles[row][col] = false
            }
        }
        lives = lifeCount
        playerLane = Constants.GameLogic.COLS / 2
        createCar = true
    }
}
