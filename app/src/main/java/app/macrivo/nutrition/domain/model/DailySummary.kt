package app.macrivo.nutrition.domain.model

data class DailySummary(
    val date: Long,
    val target: NutritionTargets,
    val consumed: NutritionProgress,
    val createdAt: Long,
    val updatedAt: Long
)