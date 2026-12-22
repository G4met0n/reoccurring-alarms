package com.antigravity.recurringalarms.platform

object AlarmIntents {
    const val ACTION_TRIGGER_ALARM = "com.meatproxy.reoccurringalarms.ACTION_TRIGGER_ALARM"
    const val ACTION_DISMISS_ALARM = "com.meatproxy.reoccurringalarms.ACTION_DISMISS_ALARM"
    const val ACTION_ALARM_DISMISSED = "com.meatproxy.reoccurringalarms.ACTION_ALARM_DISMISSED"

    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_ALARM_LABEL = "extra_alarm_label"
    const val EXTRA_ALARM_CADENCE = "extra_alarm_cadence"
    const val EXTRA_VIBRATE = "extra_vibrate"
    const val EXTRA_SCHEDULED_EPOCH_MILLIS = "extra_scheduled_epoch_millis"
}
