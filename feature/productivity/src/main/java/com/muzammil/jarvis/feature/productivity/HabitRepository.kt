
package com.muzammil.jarvis.feature.productivity

import com.muzammil.jarvis.core.database.dao.HabitDao
import com.muzammil.jarvis.core.database.entities.HabitEntity
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao,
) {
    fun observeHabits(): Flow<List<HabitEntity>> = habitDao.observeAll()

    suspend fun add(name: String): Long {
        return habitDao.insert(HabitEntity(name = name.trim()))
    }

    suspend fun delete(id: Long) = habitDao.deleteById(id)

    suspend fun completeToday(id: Long) {
        val habit = habitDao.getById(id) ?: return
        val now = System.currentTimeMillis()
        val last = habit.lastCompletedAt
        val dayMs = TimeUnit.DAYS.toMillis(1)
        val alreadyToday = last != null && now - last < dayMs &&
            java.util.Calendar.getInstance().apply { timeInMillis = now }.get(java.util.Calendar.DAY_OF_YEAR) ==
            java.util.Calendar.getInstance().apply { timeInMillis = last }.get(java.util.Calendar.DAY_OF_YEAR)
        if (alreadyToday) return

        val yesterday = last != null && now - last < dayMs * 2 &&
            run {
                val calNow = java.util.Calendar.getInstance()
                val calLast = java.util.Calendar.getInstance().apply { timeInMillis = last }
                calNow.add(java.util.Calendar.DAY_OF_YEAR, -1)
                calNow.get(java.util.Calendar.DAY_OF_YEAR) == calLast.get(java.util.Calendar.DAY_OF_YEAR) &&
                    calNow.get(java.util.Calendar.YEAR) == calLast.get(java.util.Calendar.YEAR)
            }
        val streak = if (yesterday) habit.streak + 1 else 1
        habitDao.updateStreak(id, streak, now)
    }
}
