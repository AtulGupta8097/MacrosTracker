package app.macrivo.nutrition.domain.use_case.food

import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.repository.SavedFoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSavedFoodsUseCase @Inject constructor(
    private val savedFoodRepository: SavedFoodRepository
) {
    operator fun invoke(): Flow<List<FoodDetail>> =
        savedFoodRepository.observeAll()
}
