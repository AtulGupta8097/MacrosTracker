package app.macrivo.nutrition.sync

import app.macrivo.nutrition.domain.repository.CustomFoodRepository
import app.macrivo.nutrition.domain.repository.DailySummaryRepository
import app.macrivo.nutrition.domain.repository.FoodLogRepository
import app.macrivo.nutrition.domain.repository.MacroTargetRepository
import app.macrivo.nutrition.domain.repository.MyMealRepository
import app.macrivo.nutrition.domain.repository.SavedFoodRepository
import app.macrivo.nutrition.domain.repository.UserProfileRepository
import app.macrivo.nutrition.domain.repository.WeightRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManagerImpl @Inject constructor(
    private val foodLogRepository: FoodLogRepository,
    private val customFoodRepository: CustomFoodRepository,
    private val myMealRepository: MyMealRepository,
    private val macroTargetRepository: MacroTargetRepository,
    private val dailySummaryRepository: DailySummaryRepository,
    private val userProfileRepository: UserProfileRepository,
    private val weightRepository: WeightRepository,
    private val savedFoodRepository: SavedFoodRepository,

    ) : SyncManager {

    override suspend fun sync(syncType: SyncType) {
        when (syncType) {
            SyncType.FOOD_LOG -> foodLogRepository.syncPending()
            SyncType.CUSTOM_FOOD -> customFoodRepository.syncPending()
            SyncType.MY_MEAL -> myMealRepository.syncPending()
            SyncType.MACRO_TARGET -> macroTargetRepository.syncPending()
            SyncType.DAILY_SUMMARY -> dailySummaryRepository.syncPending()
            SyncType.USER_PROFILE -> userProfileRepository.syncPending()
            SyncType.WEIGHT_LOG -> weightRepository.syncPending()
            SyncType.SAVED_FOOD -> savedFoodRepository.syncPending()

        }
    }
}
