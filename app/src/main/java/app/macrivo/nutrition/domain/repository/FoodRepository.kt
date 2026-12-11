package app.macrivo.nutrition.domain.repository

import app.macrivo.nutrition.core.utils.Resource
import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.model.FoodItem
import kotlinx.coroutines.flow.Flow

interface FoodRepository {

    fun searchFoods(
        query: String,
        limit: Int = 20,
    ): Flow<Resource<List<FoodItem>>>

    suspend fun getFoodDetail(
        foodId: String,
    ): Result<FoodDetail>

    suspend fun getFoodDetailByBarcode(
        barcode: String,
    ): Result<FoodDetail>
}