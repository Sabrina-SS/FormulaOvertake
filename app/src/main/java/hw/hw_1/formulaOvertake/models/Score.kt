package hw.hw_1.formulaOvertake.models

import hw.hw_1.formulaOvertake.utilities.Constants
import java.util.UUID

data class Score(
    val distanceMeters: Int,
    val coins: Int,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val id: String? = UUID.randomUUID().toString()
) {
    val points: Int
        get() = distanceMeters + coins * Constants.Scores.COIN_VALUE
}