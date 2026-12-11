package app.macrivo.nutrition.domain.use_case.food

import app.macrivo.nutrition.core.utils.Resource
import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetFoodByIdUseCase @Inject constructor(
    private val foodRepository: FoodRepository
) {
    operator fun invoke(foodId: String): Flow<Resource<FoodDetail>> = flow{
        emit(Resource.Loading())
        val result = foodRepository.getFoodDetail(foodId)
        result.fold(
            onSuccess = { food ->
                emit(Resource.Success(food))
            },
            onFailure = { e ->
                emit(Resource.Error(e.message ?: "Unknown error"))
            }
        )

    }
}