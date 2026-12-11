package app.macrivo.nutrition.domain.repository

import app.macrivo.nutrition.domain.model.foodlog.FoodLog
import kotlinx.coroutines.flow.Flow

interface FoodLogRepository {

    suspend fun logFood(foodLog: FoodLog)

    suspend fun getFoodLog(id: String): FoodLog?

    suspend fun updateFoodLog(foodLog: FoodLog)

    suspend fun deleteFoodLog(id: String)

    fun observeFoodLogsForDate(date: Long): Flow<List<FoodLog>>

    fun observeLoggedDates(): Flow<List<Long>>

    fun observeMealCountsBetweenDates(startDate: Long, endDate: Long): Flow<Map<Long, Int>>

    suspend fun syncPending()

    suspend fun fetchAndCacheAll()
}