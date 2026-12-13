package com.plewciozaur34.focustoad.settings

/**
 * Whether it is night at [now]. All three are in minutes after midnight. Night includes the minute
 * it starts and not the minute it ends, and may run over midnight. If it starts and ends at the
 * same time, it is always day.
 */
fun isNight(now: Int, nightStart: Int, nightEnd: Int): Boolean =
    if (nightStart <= nightEnd) {
        now >= nightStart && now < nightEnd
    } else {
        now >= nightStart || now < nightEnd
    }
