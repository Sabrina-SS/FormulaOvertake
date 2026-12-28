package hw.hw_1.formulaOvertake

import android.app.Application
import hw.hw_1.formulaOvertake.utilities.ScoreManager

class FormulaOvertakeApp : Application() {

    override fun onCreate() {
        super.onCreate()

        ScoreManager.init(this)
    }
}