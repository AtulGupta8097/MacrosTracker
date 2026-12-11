package app.macrivo.nutrition.presentation.home.mapper

import app.macrivo.nutrition.domain.model.health.BmiStatus
import app.macrivo.nutrition.domain.model.macros.MacroTarget
import app.macrivo.nutrition.presentation.home.model.HealthMetricsUiState

fun MacroTarget?.toHealthMetricsUiState(): HealthMetricsUiState {

    if (this == null) {
        return HealthMetricsUiState()
    }

    return HealthMetricsUiState(
        bmiText = "%.1f".format(bmi),
        bmiStatus = BmiStatus.fromBmi(bmi),
        tdeeText = tdee.toString(),
        bmrText = bmr.toString(),
    )
}
