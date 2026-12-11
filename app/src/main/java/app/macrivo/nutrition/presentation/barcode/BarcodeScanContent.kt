package app.macrivo.nutrition.presentation.barcode

import androidx.camera.view.LifecycleCameraController
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleOwner
import app.macrivo.nutrition.core.permission.PermissionStatus
import app.macrivo.nutrition.domain.model.Serving
import app.macrivo.nutrition.presentation.barcode.components.BarcodeCameraPreview
import app.macrivo.nutrition.presentation.barcode.components.BarcodePermissionContent
import app.macrivo.nutrition.presentation.barcode.components.BarcodeScannerOverlay
import app.macrivo.nutrition.presentation.barcode.components.BarcodeScannerTopBar
import app.macrivo.nutrition.presentation.barcode.components.CameraControls
import app.macrivo.nutrition.presentation.barcode.components.CameraUnavailableContent
import app.macrivo.nutrition.presentation.barcode.components.ProductFoundContent
import app.macrivo.nutrition.presentation.barcode.components.ScannerErrorContent
import app.macrivo.nutrition.presentation.barcode.components.ScanUnlockCard
import app.macrivo.nutrition.presentation.barcode.components.ScannerLoadingOverlay
import app.macrivo.nutrition.presentation.foodbrowse.FoodDetailScreen
import app.macrivo.nutrition.presentation.foodbrowse.FoodDetailUiEvent
import app.macrivo.nutrition.presentation.foodbrowse.FoodDetailUiState
import app.macrivo.nutrition.presentation.ui.theme.spacing

@Immutable
class BarcodeScanActions(
    val onBack: () -> Unit,
    val onCameraReady: (LifecycleCameraController, LifecycleOwner) -> Unit,
    val onCameraDisposed: () -> Unit,
    val onPreviewStreaming: () -> Unit,
    val onRetryCamera: () -> Unit,
    val onToggleTorch: () -> Unit,
    val onSwitchCamera: () -> Unit,
    val onZoomClick: () -> Unit,
    val onRequestPermission: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onViewNutrition: () -> Unit,
    val onScanAnother: () -> Unit,
    val onRetryLookup: () -> Unit,
    val onServingSelected: (Serving) -> Unit,
    val onQuantityChanged: (Float) -> Unit,
    val onSaveToggle: () -> Unit,
    val onLogFood: () -> Unit,
    val onInfo: () -> Unit,
    val onWatchAd: () -> Unit,
    val onRetryAd: () -> Unit,
)

@Composable
fun BarcodeScanContent(
    state: BarcodeScanUiState,
    permissionStatus: PermissionStatus,
    actions: BarcodeScanActions,
    modifier: Modifier = Modifier,
) {
    val food = state.food
    val serving = state.selectedServing
    val nutrition = state.scaledNutrition
    val isDetailsStage = state.status == BarcodeScanStatus.FOOD_DETAILS ||
        state.status == BarcodeScanStatus.LOGGING ||
        state.status == BarcodeScanStatus.ADDED

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BarcodeScannerTopBar(
                title = "Scan Barcode",
                subtitle = "Point your camera at a product barcode",
                onBack = actions.onBack,
                onInfo = actions.onInfo
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.sm)
                    .padding(bottom = MaterialTheme.spacing.sm)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                when {
                    permissionStatus != PermissionStatus.GRANTED -> BarcodePermissionContent(
                        status = permissionStatus,
                        onRequestPermission = actions.onRequestPermission,
                        onOpenSettings = actions.onOpenSettings
                    )

                    state.status == BarcodeScanStatus.CAMERA_UNAVAILABLE -> CameraUnavailableContent(
                        onRetry = actions.onRetryCamera
                    )

                    else -> ScannerStage(state = state, actions = actions)
                }
            }
        }

        if (state.status == BarcodeScanStatus.PRODUCT_FOUND && food != null && nutrition != null) {
            ProductFoundContent(
                foodName = food.name,
                brand = food.brand,
                foodId = food.id,
                nutrition = nutrition,
                onViewNutrition = actions.onViewNutrition,
                onScanAnother = actions.onScanAnother,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // CHANGED: the shared FoodDetailScreen (same one as food browse) replaces the barcode-only detail UI
        if (isDetailsStage && food != null && serving != null && nutrition != null) {
            val detailState = remember(food, serving, state.quantity, nutrition, state.isFoodSaved) {
                FoodDetailUiState.Success(
                    foodName = food.name,
                    foodBrand = food.brand,
                    servings = food.servings,
                    selectedServing = serving,
                    quantity = state.quantity,
                    scaledNutrition = nutrition,
                    isSaved = state.isFoodSaved,
                )
            }

            FoodDetailScreen(
                uiState = detailState,
                onEvent = { event ->
                    when (event) {
                        FoodDetailUiEvent.Back -> actions.onBack()
                        is FoodDetailUiEvent.ServingSelected -> actions.onServingSelected(event.serving)
                        is FoodDetailUiEvent.QuantityChanged -> actions.onQuantityChanged(event.quantity)
                        FoodDetailUiEvent.SaveToggled -> actions.onSaveToggle()
                        FoodDetailUiEvent.LogClicked -> actions.onLogFood()
                        FoodDetailUiEvent.SaveChangesClicked,
                        FoodDetailUiEvent.DeleteConfirmed -> Unit // only used for foods logged today
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            )
        }
    }
}

@Composable
private fun ScannerStage(
    state: BarcodeScanUiState,
    actions: BarcodeScanActions,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        BarcodeCameraPreview(
            onCameraReady = actions.onCameraReady,
            onCameraDisposed = actions.onCameraDisposed,
            onPreviewStreaming = actions.onPreviewStreaming,
            modifier = Modifier.fillMaxSize()
        )

        val isCameraActive = state.status == BarcodeScanStatus.INITIALIZING ||
            state.status == BarcodeScanStatus.SCANNING

        if (!isCameraActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
            )
        }

        BarcodeScannerOverlay(status = state.status, isUnlocked = state.isUnlocked) // CHANGED

        // CHANGED: no scan without an earned reward: show the unlock card instead of letting the camera scan
        if (!state.isUnlocked &&
            (state.status == BarcodeScanStatus.INITIALIZING || state.status == BarcodeScanStatus.SCANNING)
        ) {
            ScanUnlockCard(
                adState = state.ad,
                onWatchAd = actions.onWatchAd,
                onRetry = actions.onRetryAd,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(MaterialTheme.spacing.md)
            )
        }

        CameraControls(
            enabled = state.status == BarcodeScanStatus.SCANNING,
            hasFlash = state.hasFlash,
            isTorchEnabled = state.isTorchEnabled,
            zoomRatio = state.zoomRatio,
            minZoomRatio = state.minZoomRatio,
            maxZoomRatio = state.maxZoomRatio,
            onToggleTorch = actions.onToggleTorch,
            onSwitchCamera = actions.onSwitchCamera,
            onZoomClick = actions.onZoomClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(MaterialTheme.spacing.md)
        )

        val bottomModifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(MaterialTheme.spacing.md)

        when (state.status) {
            BarcodeScanStatus.FETCHING_PRODUCT -> ScannerLoadingOverlay(
                barcode = state.scannedBarcode.orEmpty(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = MaterialTheme.spacing.lg)
            )

            BarcodeScanStatus.NOT_FOUND -> ScannerErrorContent(
                title = "Product not found",
                message = "We couldn't find a match for barcode ${state.scannedBarcode.orEmpty()}.",
                onScanAnother = actions.onScanAnother,
                modifier = bottomModifier
            )

            BarcodeScanStatus.ERROR -> ScannerErrorContent(
                title = "Something went wrong",
                message = state.errorMessage ?: "Please try again.",
                onScanAnother = actions.onScanAnother,
                onRetry = actions.onRetryLookup,
                modifier = bottomModifier
            )

            else -> Unit
        }
    }
}
