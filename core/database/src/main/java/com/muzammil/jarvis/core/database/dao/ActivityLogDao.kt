package com.muzammil.jarvis.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.muzammil.jarvis.core.database.entities.ActivityLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs ORDER BY timestampMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int = 100): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE id = :id")
    suspend fun getById(id: Long): ActivityLogEntity?

    @Query(
        """
        SELECT * FROM activity_logs
        WHERE input LIKE '%' || :query || '%'
           OR resultMessage LIKE '%' || :query || '%'
           OR intentId LIKE '%' || :query || '%'
           OR source LIKE '%' || :query || '%'
        ORDER BY timestampMillis DESC
        """,
    )
    fun search(query: String): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ActivityLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ActivityLogEntity>): List<Long>

    @Update
    suspend fun update(entity: ActivityLogEntity)

    @Delete
    suspend fun delete(entity: ActivityLogEntity)

    @Query("DELETE FROM activity_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM activity_logs WHERE timestampMillis < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("DELETE FROM activity_logs")
    suspend fun deleteAll()
}
