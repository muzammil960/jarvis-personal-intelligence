package com.muzammil.jarvis.core.database

import android.content.Context
import androidx.room.Room
import com.muzammil.jarvis.core.common.Constants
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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): JarvisDatabase {
        return Room.databaseBuilder(
            context,
            JarvisDatabase::class.java,
            Constants.DATABASE_NAME,
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideMemoryDao(db: JarvisDatabase): MemoryDao = db.memoryDao()

    @Provides
    fun provideTaskDao(db: JarvisDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideReminderDao(db: JarvisDatabase): ReminderDao = db.reminderDao()

    @Provides
    fun provideWorkflowDao(db: JarvisDatabase): WorkflowDao = db.workflowDao()

    @Provides
    fun provideWorkflowActionDao(db: JarvisDatabase): WorkflowActionDao = db.workflowActionDao()

    @Provides
    fun provideWorkflowRunDao(db: JarvisDatabase): WorkflowRunDao = db.workflowRunDao()

    @Provides
    fun provideActivityLogDao(db: JarvisDatabase): ActivityLogDao = db.activityLogDao()

    @Provides
    fun provideHabitDao(db: JarvisDatabase): HabitDao = db.habitDao()

    @Provides
    fun provideBusinessNoteDao(db: JarvisDatabase): BusinessNoteDao = db.businessNoteDao()

    @Provides
    fun providePromptTemplateDao(db: JarvisDatabase): PromptTemplateDao = db.promptTemplateDao()
}
