package com.muzammil.jarvis.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.muzammil.jarvis.core.database.entities.WorkflowActionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkflowActionDao {
    @Query("SELECT * FROM workflow_actions WHERE workflowId = :workflowId ORDER BY orderIndex ASC")
    fun observeByWorkflow(workflowId: Long): Flow<List<WorkflowActionEntity>>

    @Query("SELECT * FROM workflow_actions WHERE workflowId = :workflowId ORDER BY orderIndex ASC")
    suspend fun getByWorkflow(workflowId: Long): List<WorkflowActionEntity>

    @Query("SELECT * FROM workflow_actions WHERE id = :id")
    suspend fun getById(id: Long): WorkflowActionEntity?

    @Query(
        """
        SELECT * FROM workflow_actions
        WHERE actionType LIKE '%' || :query || '%' OR payloadJson LIKE '%' || :query || '%'
        ORDER BY orderIndex ASC
        """,
    )
    fun search(query: String): Flow<List<WorkflowActionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WorkflowActionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<WorkflowActionEntity>): List<Long>

    @Update
    suspend fun update(entity: WorkflowActionEntity)

    @Delete
    suspend fun delete(entity: WorkflowActionEntity)

    @Query("DELETE FROM workflow_actions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM workflow_actions WHERE workflowId = :workflowId")
    suspend fun deleteByWorkflow(workflowId: Long)

    @Query("DELETE FROM workflow_actions")
    suspend fun deleteAll()
}
