package com.muzammil.jarvis.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.muzammil.jarvis.core.database.entities.WorkflowRunEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkflowRunDao {
    @Query("SELECT * FROM workflow_runs ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<WorkflowRunEntity>>

    @Query("SELECT * FROM workflow_runs WHERE workflowId = :workflowId ORDER BY startedAt DESC")
    fun observeByWorkflow(workflowId: Long): Flow<List<WorkflowRunEntity>>

    @Query("SELECT * FROM workflow_runs WHERE id = :id")
    suspend fun getById(id: Long): WorkflowRunEntity?

    @Query(
        """
        SELECT * FROM workflow_runs
        WHERE message LIKE '%' || :query || '%'
        ORDER BY startedAt DESC
        """,
    )
    fun search(query: String): Flow<List<WorkflowRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WorkflowRunEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<WorkflowRunEntity>): List<Long>

    @Update
    suspend fun update(entity: WorkflowRunEntity)

    @Delete
    suspend fun delete(entity: WorkflowRunEntity)

    @Query("DELETE FROM workflow_runs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM workflow_runs WHERE workflowId = :workflowId")
    suspend fun deleteByWorkflow(workflowId: Long)

    @Query("DELETE FROM workflow_runs")
    suspend fun deleteAll()
}
