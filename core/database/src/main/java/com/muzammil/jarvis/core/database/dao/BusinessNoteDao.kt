package com.muzammil.jarvis.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.muzammil.jarvis.core.database.entities.BusinessNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessNoteDao {
    @Query("SELECT * FROM business_notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BusinessNoteEntity>>

    @Query("SELECT * FROM business_notes WHERE kind = :kind ORDER BY createdAt DESC")
    fun observeByKind(kind: String): Flow<List<BusinessNoteEntity>>

    @Query("SELECT * FROM business_notes WHERE id = :id")
    fun observeById(id: Long): Flow<BusinessNoteEntity?>

    @Query("SELECT * FROM business_notes WHERE id = :id")
    suspend fun getById(id: Long): BusinessNoteEntity?

    @Query(
        """
        SELECT * FROM business_notes
        WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
        """,
    )
    fun search(query: String): Flow<List<BusinessNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BusinessNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<BusinessNoteEntity>): List<Long>

    @Update
    suspend fun update(entity: BusinessNoteEntity)

    @Delete
    suspend fun delete(entity: BusinessNoteEntity)

    @Query("DELETE FROM business_notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM business_notes")
    suspend fun deleteAll()
}
