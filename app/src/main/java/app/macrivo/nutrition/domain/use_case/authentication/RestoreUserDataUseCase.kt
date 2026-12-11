package app.macrivo.nutrition.domain.use_case.authentication

import app.macrivo.nutrition.domain.repository.CustomFoodRepository
import app.macrivo.nutrition.domain.repository.DailySummaryRepository
import app.macrivo.nutrition.domain.repository.FoodLogRepository
import app.macrivo.nutrition.domain.repository.MacroTargetRepository
import app.macrivo.nutrition.domain.repository.MyMealRepository
import app.macrivo.nutrition.domain.repository.SavedFoodRepository
import app.macrivo.nutrition.domain.repository.UserProfileRepository
import app.macrivo.nutrition.domain.repository.WeightRepository
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class RestoreUserDataUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val macroTargetRepository: MacroTargetRepository,
    private val foodLogRepository: FoodLogRepository,
    private val dailySummaryRepository: DailySummaryRepository,
    private val customFoodRepository: CustomFoodRepository,
    private val myMealRepository: MyMealRepository,
    private val weightRepository: WeightRepository,
    private val savedFoodRepository: SavedFoodRepository,
) {
    suspend operator fun invoke() = coroutineScope {
        
        // UserProfileRepository doesn't catch internally like the others,
        launch {
            runCatching { userProfileRepository.getUserProfile() }
        }
        launch { macroTargetRepository.fetchAndCacheAll() }
        launch { foodLogRepository.fetchAndCacheAll() }
        launch { dailySummaryRepository.fetchAndCacheAll() }
        launch { customFoodRepository.fetchAndCacheAll() }
        launch { myMealRepository.fetchAndCacheAll() }
        launch { weightRepository.fetchAndCacheAll() }
        launch { savedFoodRepository.fetchAndCacheAll() }
    }
}
