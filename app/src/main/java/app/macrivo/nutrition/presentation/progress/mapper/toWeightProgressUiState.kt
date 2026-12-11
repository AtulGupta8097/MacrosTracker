package app.macrivo.nutrition.presentation.progress.mapper

import app.macrivo.nutrition.core.utils.DateUtils
import app.macrivo.nutrition.domain.model.weight.WeightLog
import app.macrivo.nutrition.presentation.progress.model.WeightChartPointUi
import app.macrivo.nutrition.presentation.progress.model.WeightProgressUiState

fun List<WeightLog>.toWeightProgressUiState(): WeightProgressUiState {
    if (isEmpty()) return WeightProgressUiState()

    val sorted = sortedBy { it.date }
    val points = sorted.map { log ->
        WeightChartPointUi(
            label = DateUtils.formatShortDate(log.date),
            weight = log.weight,
        )
    }

    return WeightProgressUiState(
        hasData = true,
        points = points,
        logCount = points.size,
    )
}