package app.macrivo.nutrition.presentation.home.mapper

import app.macrivo.nutrition.core.utils.DateUtils
import app.macrivo.nutrition.domain.model.streak.StreakStats
import app.macrivo.nutrition.presentation.home.model.StreakDayUiModel
import app.macrivo.nutrition.presentation.home.model.StreakWeekUiState

fun buildStreakWeekUiState(
    streakStats: StreakStats,
    loggedDates: List<Long>,
    currentWeekDays: List<Long>,
    today: Long,
): StreakWeekUiState {

    val loggedSet = loggedDates.toSet()

    val days = currentWeekDays.map { date ->
        StreakDayUiModel(
            weekdayLabel = DateUtils.formatWeekdayLabel(date),
            dayNumber = DateUtils.formatDayOfMonth(date),
            isLogged = date in loggedSet,
            isToday = DateUtils.isSameDay(date, today),
            isFuture = DateUtils.isFutureDate(date),
        )
    }

    return StreakWeekUiState(
        currentStreakCount = streakStats.currentStreak,
        currentStreakText = streakStats.currentStreak.toString(),
        days = days,
    )
}
