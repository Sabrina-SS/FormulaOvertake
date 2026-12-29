package hw.hw_1.formulaOvertake.utilities

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import hw.hw_1.formulaOvertake.models.Score

class ScoreManager private constructor(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(
            Constants.Scores.PREFS_NAME,
            Context.MODE_PRIVATE
        )

    private val gson = Gson()

    companion object {

        @Volatile
        private var instance: ScoreManager? = null

        fun init(context: Context): ScoreManager {
            return instance ?: synchronized(this) {
                instance ?: ScoreManager(context).also {
                    instance = it
                }
            }
        }

        fun getInstance(): ScoreManager {
            return checkNotNull(instance) {
                "ScoreManager must be initialized first"
            }
        }
    }

    fun getScores(): List<Score> {
        val json = sharedPreferences.getString(
            Constants.Scores.SCORES_KEY,
            null
        ) ?: return emptyList()

        return gson.fromJson(
            json,
            Array<Score>::class.java
        ).toList()
    }

    fun addScore(score: Score): Boolean {

        val scores = getScores().toMutableList()

        scores.add(score)

        val topScores = scores
            .sortedByDescending { it.points }
            .take(Constants.Scores.MAX_SCORES)

        if (score !in topScores)
            return false
        saveScores(topScores)
        return true
    }

    fun updateScoreLocation(
        scoreId: String,
        latitude: Double,
        longitude: Double
    ) {
        val scores = getScores().toMutableList()

        val index = scores.indexOfFirst {
            it.id == scoreId
        }
        if (index == -1)
            return

        scores[index] = scores[index].copy(
            latitude = latitude,
            longitude = longitude
        )
        saveScores(scores)
    }

    private fun saveScores(scores: List<Score>) {
        val json = gson.toJson(scores)

        sharedPreferences.edit()
            .putString(Constants.Scores.SCORES_KEY, json)
            .apply()
    }
}