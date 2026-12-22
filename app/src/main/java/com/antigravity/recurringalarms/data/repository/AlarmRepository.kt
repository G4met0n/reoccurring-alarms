package com.antigravity.recurringalarms.data.repository

import com.antigravity.recurringalarms.data.local.RecurringAlarmDao
import com.antigravity.recurringalarms.data.local.toDomain
import com.antigravity.recurringalarms.data.local.toEntity
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import com.antigravity.recurringalarms.domain.scheduler.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.ZonedDateTime

class AlarmRepository(
    private val dao: RecurringAlarmDao,
    private val scheduler: AlarmScheduler
) {
    fun observeAlarms(): Flow<List<RecurringAlarm>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun getById(id: Long): RecurringAlarm? = dao.getById(id)?.toDomain()

    suspend fun save(alarm: RecurringAlarm): RecurringAlarm {
        val insertedOrUpdatedId = dao.upsert(alarm.toEntity())
        val effectiveId = if (alarm.id > 0L) alarm.id else insertedOrUpdatedId
        val saved = alarm.copy(id = effectiveId)
        if (saved.enabled) {
            scheduler.schedule(saved)
        } else {
            scheduler.cancel(saved.id)
        }
        return saved
    }

    suspend fun setEnabled(id: Long, enabled: Boolean) {
        dao.setEnabled(id, enabled)
        if (enabled) {
            dao.getById(id)?.toDomain()?.let { scheduler.schedule(it) }
        } else {
            scheduler.cancel(id)
        }
    }

    suspend fun delete(id: Long) {
        scheduler.cancel(id)
        dao.deleteById(id)
    }

    suspend fun rescheduleAllEnabled(now: ZonedDateTime = ZonedDateTime.now()) {
        val enabledAlarms = dao.getEnabledAlarms().map { it.toDomain() }
        for (alarm in enabledAlarms) {
            scheduler.schedule(alarm, now)
        }
    }
}
