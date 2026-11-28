
package com.muzammil.jarvis.feature.automation

import com.muzammil.jarvis.core.database.dao.WorkflowActionDao
import com.muzammil.jarvis.core.database.dao.WorkflowDao
import com.muzammil.jarvis.core.database.dao.WorkflowRunDao
import com.muzammil.jarvis.core.database.entities.WorkflowActionEntity
import com.muzammil.jarvis.core.database.entities.WorkflowEntity
import com.muzammil.jarvis.core.database.entities.WorkflowRunEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

@Singleton
class WorkflowRepository @Inject constructor(
    private val workflowDao: WorkflowDao,
    private val actionDao: WorkflowActionDao,
    private val runDao: WorkflowRunDao,
) {
    fun observeWorkflows(): Flow<List<WorkflowEntity>> = workflowDao.observeAll()

    fun observeRuns(): Flow<List<WorkflowRunEntity>> = runDao.observeAll()

    fun observeRuns(workflowId: Long): Flow<List<WorkflowRunEntity>> =
        runDao.observeByWorkflow(workflowId)

    fun observeDetail(workflowId: Long): Flow<WorkflowDetail?> =
        combine(
            workflowDao.observeById(workflowId),
            actionDao.observeByWorkflow(workflowId),
        ) { workflow, actions ->
            workflow?.let { WorkflowDetail(it, actions) }
        }

    suspend fun getDetail(workflowId: Long): WorkflowDetail? {
        val workflow = workflowDao.getById(workflowId) ?: return null
        return WorkflowDetail(workflow, actionDao.getByWorkflow(workflowId))
    }

    suspend fun createWorkflow(
        name: String,
        triggerPhrase: String = "",
        actions: List<Pair<WorkflowActionType, ActionPayload>> = emptyList(),
    ): Long {
        val now = System.currentTimeMillis()
        val id = workflowDao.insert(
            WorkflowEntity(
                name = name.trim(),
                triggerPhrase = triggerPhrase.trim(),
                enabled = true,
                createdAt = now,
                updatedAt = now,
            ),
        )
        if (actions.isNotEmpty()) {
            actionDao.insertAll(
                actions.mapIndexed { index, (type, payload) ->
                    WorkflowActionEntity(
                        workflowId = id,
                        orderIndex = index,
                        actionType = type.id,
                        payloadJson = WorkflowJson.encode(payload),
                    )
                },
            )
        }
        return id
    }

    suspend fun updateWorkflow(entity: WorkflowEntity) {
        workflowDao.update(entity.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun setEnabled(id: Long, enabled: Boolean) {
        workflowDao.setEnabled(id, enabled)
    }

    suspend fun deleteWorkflow(id: Long) {
        workflowDao.deleteById(id)
    }

    suspend fun duplicate(id: Long): Long? {
        val detail = getDetail(id) ?: return null
        return createWorkflow(
            name = "${detail.workflow.name} (copy)",
            triggerPhrase = detail.workflow.triggerPhrase,
            actions = detail.actions.mapNotNull { action ->
                val type = WorkflowActionType.fromId(action.actionType) ?: return@mapNotNull null
                type to WorkflowJson.decode(action.payloadJson)
            },
        )
    }

    suspend fun replaceActions(workflowId: Long, actions: List<WorkflowActionEntity>) {
        actionDao.deleteByWorkflow(workflowId)
        actionDao.insertAll(
            actions.mapIndexed { index, action ->
                action.copy(id = 0, workflowId = workflowId, orderIndex = index)
            },
        )
        workflowDao.getById(workflowId)?.let { updateWorkflow(it) }
    }

    suspend fun addAction(workflowId: Long, type: WorkflowActionType, payload: ActionPayload) {
        val existing = actionDao.getByWorkflow(workflowId)
        actionDao.insert(
            WorkflowActionEntity(
                workflowId = workflowId,
                orderIndex = existing.size,
                actionType = type.id,
                payloadJson = WorkflowJson.encode(payload),
            ),
        )
        workflowDao.getById(workflowId)?.let { updateWorkflow(it) }
    }

    suspend fun recordRun(run: WorkflowRunEntity): Long = runDao.insert(run)

    suspend fun updateRun(run: WorkflowRunEntity) = runDao.update(run)
}
