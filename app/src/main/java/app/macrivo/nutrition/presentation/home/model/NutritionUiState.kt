package app.macrivo.nutrition.presentation.home.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class CaloriesUiModel(
    val targetValue: Int = 0,
    val consumedText: String = "0",
    val targetText: String = "/ 0 kcal",
    val remainingText: String = "0 kcal left",
    val progress: Float = 0f,
)

@Immutable
data class NutrientProgressUiModel(
    val key: String,
    val targetValue: Int = 0,
    val icon: ImageVector,
    val label: String,
    val consumedText: String,
    val targetText: String,
    val remainingText: String,
    val progress: Float,
    val accentColor: Color,
    val referenceKind: NutritionReferenceKind = NutritionReferenceKind.INTAKE_GOAL,
    val guidanceText: String? = null,
)

/** The reference type controls whether progress represents an intake goal, a limit, or tracking only. */
enum class NutritionReferenceKind {
    INTAKE_GOAL,
    DAILY_GUIDANCE_LIMIT,
    TRACKED_ONLY,
}

/** Backward-compatible name used by the existing four macro cards. */
typealias MacroProgressUiModel = NutrientProgressUiModel

@Immutable
data class NutritionUiState(
    val calories: CaloriesUiModel = CaloriesUiModel(),
    val macros: List<NutrientProgressUiModel> = emptyList(),
    val otherNutrients: List<NutrientProgressUiModel> = emptyList(),
    val canEdit: Boolean = false,
)
