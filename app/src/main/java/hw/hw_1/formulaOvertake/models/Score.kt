package hw.hw_1.formulaOvertake.models

import hw.hw_1.formulaOvertake.utilities.Constants

data class Score(
    val distanceMeters: Int,
    val coins: Int,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val points: Int
        get() = distanceMeters + coins * Constants.Scores.COIN_VALUE
}