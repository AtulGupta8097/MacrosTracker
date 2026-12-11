package app.macrivo.nutrition.presentation.home

import androidx.compose.runtime.Immutable
import app.macrivo.nutrition.domain.model.health.BmiStatus

@Immutable
data class HealthMetricsUiState(
    val bmi: Float? = null,
    val bmiStatus: BmiStatus = BmiStatus.UNKNOWN,
    val tdee: Int? = null,
    val bmr: Int? = null,
)