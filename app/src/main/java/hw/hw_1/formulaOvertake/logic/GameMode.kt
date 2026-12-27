package hw.hw_1.formulaOvertake.logic

enum class GameMode(val delayMs: Long) {

    BUTTONS_SLOW(600L),
    BUTTONS_FAST(300L),
    SENSOR(450L);

    companion object {

        const val EXTRA_MODE = "game_mode"

        fun fromName(name: String?): GameMode =
            entries.firstOrNull {
                it.name == name
            } ?: BUTTONS_SLOW
    }
}