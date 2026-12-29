package hw.hw_1.formulaOvertake

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import hw.hw_1.formulaOvertake.fragments.MapFragment
import hw.hw_1.formulaOvertake.fragments.ScoresFragment
import hw.hw_1.formulaOvertake.interfaces.Callback_ScoreClicked
import hw.hw_1.formulaOvertake.models.Score

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var leaderboard_BTN_back: AppCompatImageButton

    private lateinit var scoresFragment: ScoresFragment
    private lateinit var mapFragment: MapFragment

    private val callbackScoreClicked =
        object : Callback_ScoreClicked {

            override fun scoreClicked(score: Score) {
                mapFragment.showLocation(score)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_leaderboard)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.leaderboard)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        findViews()
        initFragments(savedInstanceState)
        initViews()
    }

    private fun findViews() {
        leaderboard_BTN_back =
            findViewById(R.id.leaderboard_BTN_back)
    }

    private fun initViews() {
        leaderboard_BTN_back.setOnClickListener {
            finish()
        }
    }

    private fun initFragments(savedInstanceState: Bundle?) {

        if (savedInstanceState == null) {

            scoresFragment = ScoresFragment()
            mapFragment = MapFragment()

            supportFragmentManager
                .beginTransaction()
                .add(
                    R.id.leaderboard_FRAME_scores,
                    scoresFragment
                )
                .add(
                    R.id.leaderboard_FRAME_map,
                    mapFragment
                )
                .commitNow()

        } else {

            scoresFragment =
                supportFragmentManager.findFragmentById(
                    R.id.leaderboard_FRAME_scores
                ) as ScoresFragment

            mapFragment =
                supportFragmentManager.findFragmentById(
                    R.id.leaderboard_FRAME_map
                ) as MapFragment
        }

        scoresFragment.callback = callbackScoreClicked
    }

    override fun onDestroy() {
        scoresFragment.callback = null
        super.onDestroy()
    }
}