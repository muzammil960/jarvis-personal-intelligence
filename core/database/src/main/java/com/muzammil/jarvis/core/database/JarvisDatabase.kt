package com.muzammil.jarvis.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.muzammil.jarvis.core.database.dao.ActivityLogDao
import com.muzammil.jarvis.core.database.dao.BusinessNoteDao
import com.muzammil.jarvis.core.database.dao.HabitDao
import com.muzammil.jarvis.core.database.dao.MemoryDao
import com.muzammil.jarvis.core.database.dao.PromptTemplateDao
import com.muzammil.jarvis.core.database.dao.ReminderDao
import com.muzammil.jarvis.core.database.dao.TaskDao
import com.muzammil.jarvis.core.database.dao.WorkflowActionDao
import com.muzammil.jarvis.core.database.dao.WorkflowDao
import com.muzammil.jarvis.core.database.dao.WorkflowRunDao
import com.muzammil.jarvis.core.database.entities.ActivityLogEntity
import com.muzammil.jarvis.core.database.entities.BusinessNoteEntity
import com.muzammil.jarvis.core.database.entities.HabitEntity
import com.muzammil.jarvis.core.database.entities.MemoryEntity
import com.muzammil.jarvis.core.database.entities.MemoryFtsEntity
import com.muzammil.jarvis.core.database.entities.PromptTemplateEntity
import com.muzammil.jarvis.core.database.entities.ReminderEntity
import com.muzammil.jarvis.core.database.entities.TaskEntity
import com.muzammil.jarvis.core.database.entities.WorkflowActionEntity
import com.muzammil.jarvis.core.database.entities.WorkflowEntity
import com.muzammil.jarvis.core.database.entities.WorkflowRunEntity

@Database(
    entities = [
        MemoryEntity::class,
        MemoryFtsEntity::class,
        TaskEntity::class,
        ReminderEntity::class,
        WorkflowEntity::class,
        WorkflowActionEntity::class,
        WorkflowRunEntity::class,
        ActivityLogEntity::class,
        HabitEntity::class,
        BusinessNoteEntity::class,
        PromptTemplateEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class JarvisDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
    abstract fun taskDao(): TaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun workflowDao(): WorkflowDao
    abstract fun workflowActionDao(): WorkflowActionDao
    abstract fun workflowRunDao(): WorkflowRunDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun habitDao(): HabitDao
    abstract fun businessNoteDao(): BusinessNoteDao
    abstract fun promptTemplateDao(): PromptTemplateDao
}
