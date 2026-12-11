package app.macrivo.nutrition.presentation.foodbrowse

import androidx.compose.runtime.Immutable
import app.macrivo.nutrition.domain.calculator.ToastState
import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.model.FoodItem
import app.macrivo.nutrition.domain.model.Serving

@Immutable
data class FoodBrowseState(
    val foods: List<FoodItem> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = false,
    val loadMoreError: String? = null,
    val error: String? = null,
    val query: String = "",
    val isLogging: Boolean = false,
    val toast: ToastState = ToastState(),
    val destination: FoodBrowseDestination = FoodBrowseDestination.List,
    val selectedFood: FoodDetail? = null,
    val isDetailLoading: Boolean = false,
    val detailError: String? = null,
    val selectedServing: Serving? = null,
    val quantity: Float = 1f,
    val isManuallySelected: Boolean = false,
)