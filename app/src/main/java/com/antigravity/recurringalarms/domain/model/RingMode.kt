package com.antigravity.recurringalarms.domain.model

enum class RingMode {
    ALARM,
    NOTIFICATION,
    SILENT
}

enum class IntervalUnit {
    MINUTES,
    HOURS
}

enum class ActiveHoursMode {
    ALL_DAY,
    TIME_WINDOW,
    SELECTED_HOURS
}
