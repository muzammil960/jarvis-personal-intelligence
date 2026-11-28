package com.muzammil.jarvis.feature.memory

import com.muzammil.jarvis.core.database.dao.MemoryDao
import com.muzammil.jarvis.core.database.entities.MemoryEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@Singleton
class MemoryRepository @Inject constructor(
    private val memoryDao: MemoryDao,
) {
    fun observeAll(): Flow<List<MemoryEntity>> = memoryDao.observeAll()

    fun observeFavorites(): Flow<List<MemoryEntity>> = memoryDao.observeFavorites()

    fun observeByCategory(category: String): Flow<List<MemoryEntity>> =
        memoryDao.observeByCategory(category)

    fun observeById(id: Long): Flow<MemoryEntity?> = memoryDao.observeById(id)

    suspend fun getById(id: Long): MemoryEntity? = memoryDao.getById(id)

    fun search(query: String): Flow<List<MemoryEntity>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return memoryDao.observeAll()
        val ftsQuery = trimmed
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { token ->
                val cleaned = token.replace(Regex("[^A-Za-z0-9_\\-]"), "")
                if (cleaned.isEmpty()) return@joinToString ""
                "$cleaned*"
            }
            .trim()
        if (ftsQuery.isEmpty()) return flowOf(emptyList())
        return memoryDao.search(ftsQuery)
    }

    suspend fun searchOnce(query: String): List<MemoryEntity> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val ftsQuery = trimmed
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { token ->
                val cleaned = token.replace(Regex("[^A-Za-z0-9_\\-]"), "")
                if (cleaned.isEmpty()) return@joinToString ""
                "$cleaned*"
            }
            .trim()
        if (ftsQuery.isEmpty()) return emptyList()
        return memoryDao.searchOnce(ftsQuery)
    }

    suspend fun create(
        title: String,
        content: String,
        category: String = "general",
        tags: String = "",
        favorite: Boolean = false,
    ): Long {
        val now = System.currentTimeMillis()
        return memoryDao.insert(
            MemoryEntity(
                title = title.trim(),
                content = content.trim(),
                category = category.trim().ifBlank { "general" },
                tags = tags.trim(),
                favorite = favorite,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun update(entity: MemoryEntity) {
        memoryDao.update(entity.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleFavorite(id: Long) {
        val current = memoryDao.getById(id) ?: return
        memoryDao.update(
            current.copy(
                favorite = !current.favorite,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun delete(id: Long) {
        memoryDao.deleteById(id)
    }

    suspend fun delete(entity: MemoryEntity) {
        memoryDao.delete(entity)
    }
}
