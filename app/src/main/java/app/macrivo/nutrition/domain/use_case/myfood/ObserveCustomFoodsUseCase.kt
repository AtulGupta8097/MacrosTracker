package app.macrivo.nutrition.domain.use_case.myfood

import app.macrivo.nutrition.domain.model.myfood.CustomFood
import app.macrivo.nutrition.domain.repository.CustomFoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCustomFoodsUseCase @Inject constructor(
    private val repository: CustomFoodRepository,
) {
    operator fun invoke(): Flow<List<CustomFood>> = repository.observeAll()
}
