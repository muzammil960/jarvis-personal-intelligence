
package com.muzammil.jarvis.feature.business

import com.muzammil.jarvis.core.database.dao.BusinessNoteDao
import com.muzammil.jarvis.core.database.dao.PromptTemplateDao
import com.muzammil.jarvis.core.database.entities.BusinessNoteEntity
import com.muzammil.jarvis.core.database.entities.PromptTemplateEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

data class BusinessShortcut(
    val title: String,
    val url: String,
)

@Singleton
class BusinessRepository @Inject constructor(
    private val noteDao: BusinessNoteDao,
    private val templateDao: PromptTemplateDao,
) {
    val shortcuts: List<BusinessShortcut> = listOf(
        BusinessShortcut("Etsy", "https://www.etsy.com"),
        BusinessShortcut("Pinterest", "https://www.pinterest.com"),
        BusinessShortcut("Facebook", "https://www.facebook.com"),
    )

    fun observeNotes(): Flow<List<BusinessNoteEntity>> = noteDao.observeAll()
    fun observeTemplates(): Flow<List<PromptTemplateEntity>> = templateDao.observeAll()

    suspend fun addNote(title: String, content: String, kind: String = "note") =
        noteDao.insert(BusinessNoteEntity(title = title.trim(), content = content.trim(), kind = kind))

    suspend fun deleteNote(id: Long) = noteDao.deleteById(id)

    suspend fun addTemplate(title: String, content: String, tags: String = "") =
        templateDao.insert(
            PromptTemplateEntity(
                title = title.trim(),
                content = content.trim(),
                tags = tags.trim(),
            ),
        )

    suspend fun deleteTemplate(id: Long) = templateDao.deleteById(id)
}
