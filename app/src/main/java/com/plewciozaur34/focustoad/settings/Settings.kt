package com.plewciozaur34.focustoad.settings

/** The emergency break lengths that can be picked, in minutes. */
val BREAK_CHOICES = listOf(5, 10, 15, 30)

private const val MINUTES_PER_DAY = 24 * 60

/** What is set on the settings screen. Times are in minutes after midnight. */
data class Settings(
    val nightStart: Int = 21 * 60,
    val nightEnd: Int = 7 * 60,
    val breakMinutes: Int = 10
)

/** Builds [Settings] from saved values. A missing or impossible value falls back to the default. */
fun settingsFrom(nightStart: Int?, nightEnd: Int?, breakMinutes: Int?): Settings {
    val defaults = Settings()
    return Settings(
        nightStart = nightStart?.takeIf { it in 0 until MINUTES_PER_DAY } ?: defaults.nightStart,
        nightEnd = nightEnd?.takeIf { it in 0 until MINUTES_PER_DAY } ?: defaults.nightEnd,
        breakMinutes = breakMinutes?.takeIf { it in BREAK_CHOICES } ?: defaults.breakMinutes
    )
}
