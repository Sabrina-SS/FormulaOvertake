package hw.hw_1.formulaOvertake

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import hw.hw_1.formulaOvertake.logic.GameManager
import hw.hw_1.formulaOvertake.logic.GameMode
import hw.hw_1.formulaOvertake.logic.RoadItem
import hw.hw_1.formulaOvertake.models.Score
import hw.hw_1.formulaOvertake.utilities.Constants
import hw.hw_1.formulaOvertake.utilities.LocationHelper
import hw.hw_1.formulaOvertake.utilities.ScoreManager
import hw.hw_1.formulaOvertake.utilities.SoundManager
import hw.hw_1.formulaOvertake.utilities.TiltController

class MainActivity : AppCompatActivity() {
    private lateinit var gameManager: GameManager
    private lateinit var gameMode: GameMode
    private lateinit var locationHelper: LocationHelper
    private var tiltController: TiltController? = null
    private var soundManager: SoundManager? = null

    private val delayMs: Long
        get() = tiltController?.delayMs ?: gameMode.delayMs
    private lateinit var main_BTN_left: MaterialButton
    private lateinit var main_BTN_right: MaterialButton
    private lateinit var main_IMG_hearts: Array<AppCompatImageView>
    private lateinit var main_IMG_player: Array<AppCompatImageView>
    private lateinit var main_IMG_cells: Array<Array<AppCompatImageView>>

    private lateinit var main_LBL_coins: TextView
    private lateinit var main_LBL_distance: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var crashToast: Toast? = null

    private val runnable = object : Runnable {
        override fun run() {
            val previousCoins = gameManager.coins
            val crashed = gameManager.advanceRoad()
            handleGameUpdate(crashed, previousCoins)
            if (!gameManager.isGameOver) {
                handler.postDelayed(this, delayMs)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main))
        { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        findViews()
        gameManager = GameManager(main_IMG_hearts.size)
        locationHelper = LocationHelper(applicationContext)

        gameMode = GameMode.fromName(
            intent.getStringExtra(GameMode.EXTRA_MODE)
        )

        if (gameMode == GameMode.SENSOR) {
            tiltController = TiltController(applicationContext, ::movePlayer)
        }
        initViews()
    }

    override fun onStart() {
        super.onStart()
        soundManager = SoundManager(applicationContext)
    }

    override fun onResume() {
        super.onResume()

        if (tiltController?.start() == false) {
            tiltController = null
            gameMode = GameMode.BUTTONS_SLOW
            Toast.makeText(this, R.string.no_sensor, Toast.LENGTH_LONG).show()
        }

        main_BTN_left.visibility =
            if (gameMode == GameMode.SENSOR)
                View.INVISIBLE
            else
                View.VISIBLE

        main_BTN_right.visibility =
            if (gameMode == GameMode.SENSOR)
                View.INVISIBLE
            else
                View.VISIBLE

        startTicking()
    }

    override fun onPause() {
        stopTicking()
        tiltController?.stop()

        super.onPause()
    }

    override fun onStop() {
        soundManager?.release()
        soundManager = null

        crashToast?.cancel()
        super.onStop()
    }

    private fun startTicking() {
        handler.removeCallbacks(runnable)
        handler.postDelayed(runnable, delayMs)
    }

    private fun stopTicking() {
        handler.removeCallbacks(runnable)
    }

    private fun initViews() {
        main_BTN_left.setOnClickListener { movePlayer(-1) }
        main_BTN_right.setOnClickListener { movePlayer(1) }
        refreshUI()
    }

    private fun movePlayer(direction: Int) {
        if (gameManager.isGameOver)
            return

        val previousCoins = gameManager.coins
        val crashed = gameManager.movePlayer(direction)
        handleGameUpdate(crashed, previousCoins)
    }

    private fun handleGameUpdate(
        crashed: Boolean,
        previousCoins: Int
    ) {
        if (crashed) {
            soundManager?.playCrash()

            if (gameManager.isGameOver) {
                gameOver()
                return
            }
            showCrashToast()

        } else if (gameManager.coins > previousCoins) {
            soundManager?.playCoin()
        }
        refreshUI()
    }

    private fun gameOver() {
        stopTicking()
        tiltController?.stop()

        saveScore()

        val intent = Intent(
            this,
            LeaderboardActivity::class.java
        )

        startActivity(intent)
        finish()
    }

    private fun saveScore() {

        val score = Score(
            distanceMeters = gameManager.distanceMeters,
            coins = gameManager.coins
        )

        val scoreManager = ScoreManager.getInstance()

        val isTopScore = scoreManager.addScore(score)

        if (!isTopScore)
            return

        val scoreId = score.id ?: return

        locationHelper.getCurrentLocation { location ->

            if (location != null) {
                scoreManager.updateScoreLocation(
                    scoreId,
                    location.latitude,
                    location.longitude
                )
            }
        }
    }

    private fun refreshUI() {

        main_LBL_coins.text =
            getString(R.string.coins_count, gameManager.coins)

        main_LBL_distance.text =
            getString(R.string.distance_meters, gameManager.distanceMeters)

        for (row in main_IMG_cells.indices) {
            for (col in main_IMG_cells[row].indices) {

                val cell = main_IMG_cells[row][col]
                val item = gameManager.itemAt(row, col)

                when (item) {

                    RoadItem.EMPTY -> {
                        cell.visibility = View.INVISIBLE
                    }

                    RoadItem.CAR -> {
                        cell.setImageResource(R.drawable.car_opponent)
                        cell.contentDescription =
                            getString(R.string.opponent_car)
                        cell.visibility = View.VISIBLE
                    }

                    RoadItem.COIN -> {
                        cell.setImageResource(R.drawable.coin)
                        cell.contentDescription =
                            getString(R.string.coin)
                        cell.visibility = View.VISIBLE
                    }
                }
            }
        }
        main_IMG_player.forEachIndexed { index, car ->
            car.visibility =
                if (index == gameManager.playerLane)
                    View.VISIBLE
                else
                    View.INVISIBLE
        }
        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility =
                if (index < gameManager.lives)
                    View.VISIBLE
                else
                    View.INVISIBLE
        }
    }

    private fun showCrashToast() {
        crashToast?.cancel()

        crashToast = Toast.makeText(
            this,
            R.string.crash,
            Toast.LENGTH_SHORT
        )
        crashToast?.show()
    }

    @SuppressLint("DiscouragedApi")
    private fun findImageByName(
        name: String
    ): AppCompatImageView {

        val id = resources.getIdentifier(name, "id", packageName)

        check(id != 0) {
            "Unknown image ID: $name"
        }

        return checkNotNull(
            findViewById(id)
        ) {
            "Image missing from activity_main: $name"
        }
    }

    private fun findViews() {
        main_BTN_left = findViewById(R.id.main_BTN_left)
        main_BTN_right = findViewById(R.id.main_BTN_right)
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_LBL_coins = findViewById(R.id.main_LBL_coins)
        main_LBL_distance = findViewById(R.id.main_LBL_distance)
        main_IMG_player = Array(Constants.GameLogic.COLS) { lane ->
            findImageByName("main_IMG_player$lane")
        }

        main_IMG_cells = Array(Constants.GameLogic.ROWS) { row ->
            Array(Constants.GameLogic.COLS) { lane ->
                findImageByName("main_IMG_cell$row$lane")
            }
        }
    }
}
