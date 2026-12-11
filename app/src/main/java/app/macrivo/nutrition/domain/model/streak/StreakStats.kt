package app.macrivo.nutrition.domain.model.streak

data class StreakStats(
    val currentStreak: Int,
    val longestStreak: Int,
    val loggedDaysInRange: Int,
    val consistencyPercentage: Int,
    val range: StreakRange,
)
