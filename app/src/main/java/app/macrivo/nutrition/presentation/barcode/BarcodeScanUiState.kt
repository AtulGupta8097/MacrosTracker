package app.macrivo.nutrition.presentation.barcode

import androidx.compose.runtime.Immutable
import app.macrivo.nutrition.core.ads.RewardedAdState
import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.model.NutritionInfo
import app.macrivo.nutrition.domain.model.Serving
import app.macrivo.nutrition.domain.model.scale

@Immutable
data class BarcodeScanUiState(
    val status: BarcodeScanStatus = BarcodeScanStatus.INITIALIZING,

    val hasFlash: Boolean = false,
    val isTorchEnabled: Boolean = false,
    val isFrontCamera: Boolean = false,
    val zoomRatio: Float = 1f,
    val minZoomRatio: Float = 1f,
    val maxZoomRatio: Float = 1f,

    val scannedBarcode: String? = null,
    val food: FoodDetail? = null,
    val selectedServing: Serving? = null,
    val quantity: Float = 1f,
    val errorMessage: String? = null,

    // CHANGED: 1 scan = 1 rewarded ad. Scanning only works while [isUnlocked] is true.
    // CHANGED: bookmark state for the shared FoodDetailScreen
    val isFoodSaved: Boolean = false,
    val isUnlocked: Boolean = false,
    val ad: RewardedAdState = RewardedAdState.Idle,
) {
    val scaledNutrition: NutritionInfo?
        get() = selectedServing?.nutrition?.scale(quantity)
}
