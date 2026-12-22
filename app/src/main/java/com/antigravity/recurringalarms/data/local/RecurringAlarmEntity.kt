package com.antigravity.recurringalarms.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.antigravity.recurringalarms.domain.model.ActiveHoursMode
import com.antigravity.recurringalarms.domain.model.IntervalUnit
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import com.antigravity.recurringalarms.domain.model.RingMode
import java.time.DayOfWeek

@Entity(tableName = "recurring_alarms")
data class RecurringAlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String,
    val enabled: Boolean,
    val intervalValue: Int,
    val intervalUnit: String,
    val offsetMinutes: Int,
    val ringMode: String,
    val vibrate: Boolean,
    val activeDaysMask: Int,
    val activeHoursMode: String,
    val windowStartMinute: Int,
    val windowEndMinute: Int,
    val selectedHoursMask: Int,
    val skipDuringDndOrSilent: Boolean
)

object AlarmBitmasks {
    fun daysToMask(days: Set<DayOfWeek>): Int {
        var mask = 0
        for (day in days) {
            mask = mask or (1 shl (day.value - 1))
        }
        return mask
    }

    fun maskToDays(mask: Int): Set<DayOfWeek> {
        val result = LinkedHashSet<DayOfWeek>(7)
        for (day in DayOfWeek.entries) {
            if ((mask and (1 shl (day.value - 1))) != 0) {
                result.add(day)
            }
        }
        return result
    }

    fun hoursToMask(hours: Set<Int>): Int {
        var mask = 0
        for (hour in hours) {
            if (hour in 0..23) {
                mask = mask or (1 shl hour)
            }
        }
        return mask
    }

    fun maskToHours(mask: Int): Set<Int> {
        val result = LinkedHashSet<Int>(24)
        for (hour in 0..23) {
            if ((mask and (1 shl hour)) != 0) {
                result.add(hour)
            }
        }
        return result
    }
}

fun RecurringAlarmEntity.toDomain(): RecurringAlarm = RecurringAlarm(
    id = id,
    label = label,
    enabled = enabled,
    intervalValue = intervalValue,
    intervalUnit = runCatching { IntervalUnit.valueOf(intervalUnit) }.getOrDefault(IntervalUnit.HOURS),
    offsetMinutes = offsetMinutes,
    ringMode = runCatching { RingMode.valueOf(ringMode) }.getOrDefault(RingMode.ALARM),
    vibrate = vibrate,
    activeDays = AlarmBitmasks.maskToDays(activeDaysMask),
    activeHoursMode = runCatching { ActiveHoursMode.valueOf(activeHoursMode) }.getOrDefault(ActiveHoursMode.ALL_DAY),
    windowStartMinute = windowStartMinute,
    windowEndMinute = windowEndMinute,
    selectedHours = AlarmBitmasks.maskToHours(selectedHoursMask),
    skipDuringDndOrSilent = skipDuringDndOrSilent
)

fun RecurringAlarm.toEntity(): RecurringAlarmEntity = RecurringAlarmEntity(
    id = id,
    label = label,
    enabled = enabled,
    intervalValue = intervalValue,
    intervalUnit = intervalUnit.name,
    offsetMinutes = offsetMinutes,
    ringMode = ringMode.name,
    vibrate = vibrate,
    activeDaysMask = AlarmBitmasks.daysToMask(activeDays),
    activeHoursMode = activeHoursMode.name,
    windowStartMinute = windowStartMinute,
    windowEndMinute = windowEndMinute,
    selectedHoursMask = AlarmBitmasks.hoursToMask(selectedHours),
    skipDuringDndOrSilent = skipDuringDndOrSilent
)
