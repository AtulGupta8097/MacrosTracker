package app.macrivo.nutrition.data.remote.dto.firebase

import app.macrivo.nutrition.domain.model.NutritionProgress
import app.macrivo.nutrition.domain.model.NutritionTargets

data class DailySummaryDto(

    val date: Long = 0L,

    val target: NutritionTargets = NutritionTargets(),

    val consumed: NutritionProgress = NutritionProgress(),

    val createdAt: Long = 0L,

    val updatedAt: Long = 0L
)