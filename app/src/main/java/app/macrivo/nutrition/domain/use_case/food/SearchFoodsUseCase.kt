package app.macrivo.nutrition.domain.use_case.food

import app.macrivo.nutrition.core.utils.Resource
import app.macrivo.nutrition.domain.model.FoodItem
import app.macrivo.nutrition.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchFoodsUseCase @Inject constructor(
    private val repository: FoodRepository,
) {
    private val discoveryTerm: String by lazy { DISCOVERY_SEARCH_TERMS.random() }

    operator fun invoke(
        query: String,
        limit: Int,
    ): Flow<Resource<List<FoodItem>>> {
        val normalizedInput = query.trim()

        return repository.searchFoods(
            query = normalizedInput.ifBlank { discoveryTerm },
            limit = limit,
        )
    }

    private companion object {
        val DISCOVERY_SEARCH_TERMS = listOf(
            "chicken",
            "apple",
            "rice",
            "salmon",
            "oatmeal",
            "banana",
            "egg",
            "yogurt",
            "potato",
            "avocado",
            "beans",
            "tofu",
        )
    }
}
