package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.limit.DailyLimit

/**
 * What [draft], an edited copy of [saved], may be saved as while [saved] is locked because its time
 * has run out today: the same limit, with any apps and days the draft adds, and a time that can
 * only go down.
 */
fun onlyStricter(saved: DailyLimit, draft: DailyLimit): DailyLimit = saved.copy(
    apps = saved.apps + draft.apps,
    days = saved.days + draft.days,
    minutes = minOf(saved.minutes, draft.minutes)
)
