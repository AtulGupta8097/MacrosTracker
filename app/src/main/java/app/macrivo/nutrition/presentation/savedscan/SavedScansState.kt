package app.macrivo.nutrition.presentation.savedscan

import androidx.compose.runtime.Immutable
import app.macrivo.nutrition.domain.calculator.ToastState
import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.model.Serving

// CHANGED: new.
@Immutable
data class SavedScansState(
    val savedFoods: List<FoodDetail> = emptyList(),
    val isLoading: Boolean = true,
    val destination: SavedScansDestination = SavedScansDestination.List,
    val selectedFood: FoodDetail? = null,
    val selectedServing: Serving? = null,
    val quantity: Float = 1f,
    val isLogging: Boolean = false,
    val toast: ToastState = ToastState(),
)
