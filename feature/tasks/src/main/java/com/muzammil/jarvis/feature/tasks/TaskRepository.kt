package com.muzammil.jarvis.feature.tasks

import com.muzammil.jarvis.core.database.dao.TaskDao
import com.muzammil.jarvis.core.database.entities.TaskEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
) {
    fun observeAll(): Flow<List<TaskEntity>> = taskDao.observeAll()

    fun observeOpen(): Flow<List<TaskEntity>> = taskDao.observeOpen()

    fun observeById(id: Long): Flow<TaskEntity?> = taskDao.observeById(id)

    suspend fun getById(id: Long): TaskEntity? = taskDao.getById(id)

    fun search(query: String): Flow<List<TaskEntity>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) taskDao.observeAll() else taskDao.search(trimmed)
    }

    suspend fun create(
        title: String,
        notes: String = "",
        priority: Int = 1,
        dueAt: Long? = null,
    ): Long {
        val now = System.currentTimeMillis()
        return taskDao.insert(
            TaskEntity(
                title = title.trim(),
                notes = notes.trim(),
                priority = priority.coerceIn(0, 3),
                completed = false,
                dueAt = dueAt,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun update(entity: TaskEntity) {
        taskDao.update(entity.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun setCompleted(id: Long, completed: Boolean) {
        taskDao.setCompleted(id, completed)
    }

    suspend fun toggleCompleted(id: Long) {
        val current = taskDao.getById(id) ?: return
        taskDao.setCompleted(id, !current.completed)
    }

    suspend fun delete(id: Long) {
        taskDao.deleteById(id)
    }

    suspend fun delete(entity: TaskEntity) {
        taskDao.delete(entity)
    }
}
