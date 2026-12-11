package app.macrivo.nutrition.data.coordinatior

import androidx.room.withTransaction
import app.macrivo.nutrition.core.utils.todayStartOfDay
import app.macrivo.nutrition.data.local.database.MacrosTrackerDatabase
import app.macrivo.nutrition.domain.model.DailySummary
import app.macrivo.nutrition.domain.model.foodlog.FoodLog
import app.macrivo.nutrition.domain.model.NutritionProgress
import app.macrivo.nutrition.domain.model.foodlog.LogFoodRequest
import app.macrivo.nutrition.domain.model.foodlog.isEditable
import app.macrivo.nutrition.domain.model.foodlog.withQuantity
import app.macrivo.nutrition.domain.model.minus
import app.macrivo.nutrition.domain.model.plus
import app.macrivo.nutrition.domain.repository.DailySummaryRepository
import app.macrivo.nutrition.domain.repository.FoodLogRepository
import app.macrivo.nutrition.domain.repository.MacroTargetRepository
import app.macrivo.nutrition.sync.SyncScheduler
import app.macrivo.nutrition.sync.SyncType
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LogFoodCoordinatorImpl @Inject constructor(
    private val database: MacrosTrackerDatabase,
    private val foodLogRepository: FoodLogRepository,
    private val dailySummaryRepository: DailySummaryRepository,
    private val macroTargetRepository: MacroTargetRepository,
    private val scheduler: SyncScheduler,
) : LogFoodCoordinator {

    override suspend fun logFood(request: LogFoodRequest) {

        val now = System.currentTimeMillis()

        val foodLog = FoodLog(

            id = UUID.randomUUID().toString(),

            date = todayStartOfDay(),

            foodName = request.foodName,

            servingDescription = request.servingDescription,

            quantity = request.quantity,

            nutrition = request.nutrition,

            ingredients = request.ingredients,

            createdAt = now,

            updatedAt = now

        )

        database.withTransaction {

            foodLogRepository.logFood(foodLog)

            val existingSummary = dailySummaryRepository.getForDate(foodLog.date)

            if (existingSummary == null) {

                val newSummary = createSummary(
                    date = foodLog.date,
                    foodLog = foodLog,
                    now = now,
                )

                dailySummaryRepository.insert(newSummary)

            } else {

                val updatedSummary = existingSummary.copy(
                    consumed = existingSummary.consumed + foodLog.nutrition,
                    updatedAt = now,
                )

                dailySummaryRepository.update(updatedSummary)
            }
        }

        scheduler.schedule(SyncType.FOOD_LOG)
        scheduler.schedule(SyncType.DAILY_SUMMARY)
    }

    override suspend fun deleteFoodLog(id: String) {

        val now = System.currentTimeMillis()

        database.withTransaction {

            val foodLog = foodLogRepository.getFoodLog(id)
                ?: return@withTransaction // already removed - deleting twice is a no-op

            check(foodLog.isEditable) { PAST_LOG_MESSAGE }

            foodLogRepository.deleteFoodLog(id)

            dailySummaryRepository.getForDate(foodLog.date)?.let { summary ->
                dailySummaryRepository.update(
                    summary.copy(
                        consumed = summary.consumed - foodLog.nutrition,
                        updatedAt = now,
                    )
                )
            }
        }

        scheduler.schedule(SyncType.FOOD_LOG)
        scheduler.schedule(SyncType.DAILY_SUMMARY)
    }

    override suspend fun updateFoodLogQuantity(id: String, quantity: Float) {

        val now = System.currentTimeMillis()

        database.withTransaction {

            val current = foodLogRepository.getFoodLog(id)
                ?: throw IllegalStateException("This food entry no longer exists.")

            check(current.isEditable) { PAST_LOG_MESSAGE }

            if (current.quantity == quantity) return@withTransaction

            val updated = current.withQuantity(quantity, now)

            foodLogRepository.updateFoodLog(updated)

            // swap the old amount for the new one in the day's totals (clamped at zero by minus)
            dailySummaryRepository.getForDate(current.date)?.let { summary ->
                dailySummaryRepository.update(
                    summary.copy(
                        consumed = summary.consumed - current.nutrition + updated.nutrition,
                        updatedAt = now,
                    )
                )
            }
        }

        scheduler.schedule(SyncType.FOOD_LOG)
        scheduler.schedule(SyncType.DAILY_SUMMARY)
    }

    private suspend fun createSummary(
        date: Long,
        foodLog: FoodLog,
        now: Long,
    ): DailySummary {

        val target = macroTargetRepository.getCurrentTarget()
            ?: throw IllegalStateException(
                "No MacroTarget found. Complete user setup before logging food."
            )

        return DailySummary(
            date = date,
            target = target.targets,
            consumed = NutritionProgress() + foodLog.nutrition,
            createdAt = now,
            updatedAt = now,
        )
    }

    private companion object {
        const val PAST_LOG_MESSAGE = "Only today's foods can be changed."
    }
}
