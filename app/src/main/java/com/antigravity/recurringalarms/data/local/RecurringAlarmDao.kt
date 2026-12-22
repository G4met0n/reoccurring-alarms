package com.antigravity.recurringalarms.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringAlarmDao {
    @Query("SELECT * FROM recurring_alarms ORDER BY id ASC")
    fun observeAll(): Flow<List<RecurringAlarmEntity>>

    @Query("SELECT * FROM recurring_alarms WHERE enabled = 1")
    suspend fun getEnabledAlarms(): List<RecurringAlarmEntity>

    @Query("SELECT * FROM recurring_alarms WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RecurringAlarmEntity?

    @Upsert
    suspend fun upsert(entity: RecurringAlarmEntity): Long

    @Query("UPDATE recurring_alarms SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM recurring_alarms WHERE id = :id")
    suspend fun deleteById(id: Long)
}
