package hw.hw_1.formulaOvertake

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import hw.hw_1.formulaOvertake.logic.GameMode
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MenuActivity : AppCompatActivity() {

    private lateinit var menu_BTN_slow: MaterialButton
    private lateinit var menu_BTN_fast: MaterialButton
    private lateinit var menu_BTN_sensor: MaterialButton
    private lateinit var menu_BTN_scores: MaterialButton

    private var selectedGameMode: GameMode? = null
    private var locationPermissionRequested = false

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {
            selectedGameMode?.let { mode ->
                selectedGameMode = null
                startGame(mode)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        selectedGameMode = savedInstanceState
            ?.getString(GameMode.EXTRA_MODE)
            ?.let { GameMode.fromName(it) }

        locationPermissionRequested =
            savedInstanceState?.getBoolean("locationPermissionRequested") ?: false

        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.menu)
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
        initViews()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putString(
            GameMode.EXTRA_MODE,
            selectedGameMode?.name
        )

        outState.putBoolean(
            "locationPermissionRequested",
            locationPermissionRequested
        )
    }

    private fun findViews() {
        menu_BTN_slow = findViewById(R.id.menu_BTN_slow)
        menu_BTN_fast = findViewById(R.id.menu_BTN_fast)
        menu_BTN_sensor = findViewById(R.id.menu_BTN_sensor)
        menu_BTN_scores = findViewById(R.id.menu_BTN_scores)
    }

    private fun initViews() {

        menu_BTN_slow.setOnClickListener {
            requestLocationAndStartGame(GameMode.BUTTONS_SLOW)
        }

        menu_BTN_fast.setOnClickListener {
            requestLocationAndStartGame(GameMode.BUTTONS_FAST)
        }

        menu_BTN_sensor.setOnClickListener {
            requestLocationAndStartGame(GameMode.SENSOR)
        }

        menu_BTN_scores.setOnClickListener {
            val intent = Intent(
                this,
                LeaderboardActivity::class.java
            )

            startActivity(intent)
        }
    }

    private fun hasLocationPermission(): Boolean {

        val fineLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarseLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        return fineLocation == PackageManager.PERMISSION_GRANTED ||
                coarseLocation == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationAndStartGame(mode: GameMode) {

        if (hasLocationPermission() || locationPermissionRequested) {
            startGame(mode)
            return
        }

        selectedGameMode = mode
        locationPermissionRequested = true

        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun startGame(mode: GameMode) {
        val intent = Intent(this, MainActivity::class.java)

        intent.putExtra(GameMode.EXTRA_MODE, mode.name)

        startActivity(intent)
    }
}