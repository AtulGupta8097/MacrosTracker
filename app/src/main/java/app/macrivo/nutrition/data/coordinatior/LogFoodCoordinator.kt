package app.macrivo.nutrition.data.coordinatior

import app.macrivo.nutrition.domain.model.foodlog.LogFoodRequest

interface LogFoodCoordinator {

    suspend fun logFood(foodLog: LogFoodRequest)

    suspend fun updateFoodLogQuantity(id: String, quantity: Float)

    suspend fun deleteFoodLog(id: String)
}