package com.localreading.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.localreading.app.data.local.database.entity.CheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckInDao {
    @Query("SELECT * FROM check_ins ORDER BY date DESC")
    fun getAllCheckIns(): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM check_ins WHERE date = :date")
    suspend fun getCheckInByDate(date: String): CheckInEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: CheckInEntity)

    @Query("SELECT COUNT(*) FROM check_ins")
    suspend fun getTotalCheckInCount(): Int

    @Query("SELECT * FROM check_ins ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentCheckIns(limit: Int): List<CheckInEntity>
}
