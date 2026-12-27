package hw.hw_1.formulaOvertake.logic

import hw.hw_1.formulaOvertake.utilities.Constants.GameLogic

class GameManager(private val lifeCount: Int = GameLogic.LIVES) {

    private val road = Array(GameLogic.ROWS) {
        Array(GameLogic.COLS) {
            RoadItem.EMPTY
        }
    }

    var playerLane: Int = GameLogic.COLS / 2
        private set

    var lives: Int = lifeCount
        private set

    var coins = 0
        private set

    private var ticks = 0

    val distanceMeters: Int
        get() = ticks * GameLogic.METERS_PER_TICK

    fun itemAt(row: Int, col: Int): RoadItem = road[row][col]

    fun movePlayer(direction: Int): Boolean {
        playerLane = (playerLane + direction).coerceIn(0, GameLogic.COLS - 1)
        return checkPlayerCell()
    }

    fun advanceRoad(): Boolean {

        for (row in road.lastIndex downTo 1) {
            road[row - 1].copyInto(road[row])
        }

        ticks++

        val firstRow = road.first()
        firstRow.fill(RoadItem.EMPTY)

        if (ticks % 2 == 1) {
            firstRow[firstRow.indices.random()] = RoadItem.CAR
        }

        if (ticks % GameLogic.COIN_INTERVAL == 0) {

            val freeLanes = firstRow.indices.filter {
                firstRow[it] == RoadItem.EMPTY
            }

            firstRow[freeLanes.random()] = RoadItem.COIN
        }

        return checkPlayerCell()
    }

    private fun checkPlayerCell(): Boolean {

        val lastRow = road.last()
        val item = lastRow[playerLane]

        lastRow[playerLane] = RoadItem.EMPTY

        when (item) {

            RoadItem.EMPTY -> return false

            RoadItem.COIN -> {
                coins++
                return false
            }

            RoadItem.CAR -> {
                lives--

                if (lives == 0)
                    resetGame()

                return true
            }
        }
    }

    private fun resetGame() {
        for (row in road.indices) {
            for (col in road[row].indices) {
                road[row][col] = RoadItem.EMPTY
            }
        }
        lives = lifeCount
        playerLane = GameLogic.COLS / 2
        coins = 0
        ticks = 0
    }
}
