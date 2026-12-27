package hw.hw_1.formulaOvertake.utilities

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import hw.hw_1.formulaOvertake.R

class SoundManager(context: Context) {

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(
                    AudioAttributes.CONTENT_TYPE_SONIFICATION
                )
                .build()
        )
        .build()

    private val loaded = mutableSetOf<Int>()

    private val crashId: Int
    private val coinId: Int

    init {
        soundPool.setOnLoadCompleteListener { _, id, status ->
            if (status == 0)
                loaded.add(id)
        }

        crashId = soundPool.load(context, R.raw.crash, 1)
        coinId = soundPool.load(context, R.raw.coin_pickup, 1)
    }

    fun playCrash() = play(crashId, 0.85f)

    fun playCoin() = play(coinId, 0.7f)

    private fun play(id: Int, volume: Float) {
        if (id in loaded) {
            soundPool.play(id, volume, volume, 1, 0, 1f)
        }
    }

    fun release() {
        soundPool.setOnLoadCompleteListener(null)
        soundPool.release()
        loaded.clear()
    }
}