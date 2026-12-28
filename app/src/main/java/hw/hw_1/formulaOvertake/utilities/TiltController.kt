package hw.hw_1.formulaOvertake.utilities

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import hw.hw_1.formulaOvertake.logic.GameMode

class TiltController(
    context: Context,
    private val move: (Int) -> Unit
) : SensorEventListener {

    private val manager =
        context.getSystemService(SensorManager::class.java)

    private val sensor =
        manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastMove = 0L
    private var neutralY: Float? = null

    var delayMs = GameMode.SENSOR.delayMs
        private set

    fun start(): Boolean {
        neutralY = null
        lastMove = 0L
        delayMs = GameMode.SENSOR.delayMs

        val accelerometer = sensor ?: return false

        return manager?.registerListener(
            this,
            accelerometer,
            SensorManager.SENSOR_DELAY_GAME
        ) == true
    }

    fun stop() {
        manager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {

        val x = event.values[0]
        val y = event.values[1]

        val baseline = neutralY ?: y.also {
            neutralY = it
        }

        delayMs = when {
            y < baseline - 2f -> GameMode.BUTTONS_FAST.delayMs
            y > baseline + 2f -> GameMode.BUTTONS_SLOW.delayMs
            else -> GameMode.SENSOR.delayMs
        }

        if (event.timestamp - lastMove < 280_000_000L)
            return

        val direction = when {
            x > 2.2f -> -1
            x < -2.2f -> 1
            else -> return
        }

        lastMove = event.timestamp
        move(direction)
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) = Unit
}