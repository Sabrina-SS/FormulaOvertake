package hw.hw_1.formulaOvertake

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import hw.hw_1.formulaOvertake.logic.GameManager
import hw.hw_1.formulaOvertake.utilities.Constants

class MainActivity : AppCompatActivity() {
    private lateinit var gameManager: GameManager
    private lateinit var main_BTN_left: MaterialButton
    private lateinit var main_BTN_right: MaterialButton
    private lateinit var main_IMG_hearts: Array<AppCompatImageView>
    private lateinit var main_IMG_player: Array<AppCompatImageView>
    private lateinit var main_IMG_obstacles: Array<Array<AppCompatImageView>>

    private val handler = Handler(Looper.getMainLooper())
    private var crashToast: Toast? = null

    private val runnable = object : Runnable {
        override fun run() {
            val crashed = gameManager.advanceObstacles()
            refreshUI()
            if (crashed) showCrashToast()
            handler.postDelayed(this, Constants.Timer.DELAY)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViews()
        gameManager = GameManager(main_IMG_hearts.size)
        initViews()
    }

    override fun onStart() {
        super.onStart()
        startTicking()
    }

    override fun onStop() {
        stopTicking()
        crashToast?.cancel()
        super.onStop()
    }

    private fun startTicking() {
        // Prevent duplicate timers when returning to this screen.
        handler.removeCallbacks(runnable)
        handler.postDelayed(runnable, Constants.Timer.DELAY)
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
        val crashed = gameManager.movePlayer(direction)
        refreshUI()
        if (crashed) showCrashToast()
    }

    private fun refreshUI() {
        for (row in main_IMG_obstacles.indices) {
            for (col in main_IMG_obstacles[row].indices) {
                main_IMG_obstacles[row][col].visibility =
                    if (gameManager.hasObstacle(row, col)) View.VISIBLE
                    else
                        View.INVISIBLE
            }
        }
        main_IMG_player.forEachIndexed { index, car ->
            car.visibility = if (index == gameManager.playerLane) View.VISIBLE
            else
                View.INVISIBLE

        }
        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameManager.lives) View.VISIBLE
            else
                View.INVISIBLE
        }
    }

    private fun showCrashToast() {
        val message = if (gameManager.lives == main_IMG_hearts.size)
            R.string.crash_restart
        else
            R.string.crash
        crashToast?.cancel()
        crashToast = Toast.makeText(this, message, Toast.LENGTH_SHORT)
        crashToast?.show()
    }

    private fun findViews() {
        main_BTN_left = findViewById(R.id.main_BTN_left)
        main_BTN_right = findViewById(R.id.main_BTN_right)
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_IMG_player = arrayOf(
            findViewById(R.id.main_IMG_player0),
            findViewById(R.id.main_IMG_player1),
            findViewById(R.id.main_IMG_player2)
        )
        main_IMG_obstacles = arrayOf(
            arrayOf(findViewById(R.id.main_IMG_car00), findViewById(R.id.main_IMG_car01), findViewById(R.id.main_IMG_car02)),
            arrayOf(findViewById(R.id.main_IMG_car10), findViewById(R.id.main_IMG_car11), findViewById(R.id.main_IMG_car12)),
            arrayOf(findViewById(R.id.main_IMG_car20), findViewById(R.id.main_IMG_car21), findViewById(R.id.main_IMG_car22)),
            arrayOf(findViewById(R.id.main_IMG_car30), findViewById(R.id.main_IMG_car31), findViewById(R.id.main_IMG_car32)),
            arrayOf(findViewById(R.id.main_IMG_car40), findViewById(R.id.main_IMG_car41), findViewById(R.id.main_IMG_car42)),
            arrayOf(findViewById(R.id.main_IMG_car50), findViewById(R.id.main_IMG_car51), findViewById(R.id.main_IMG_car52))
        )
    }
}
