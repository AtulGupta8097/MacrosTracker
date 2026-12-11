package app.macrivo.nutrition.domain.use_case.dailysummary

import app.macrivo.nutrition.domain.model.DailySummary
import app.macrivo.nutrition.domain.repository.DailySummaryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ObserveDailySummaryForDateUseCase @Inject constructor(
    private val dailySummaryRepository: DailySummaryRepository
) {
    operator fun invoke(date: Long): Flow<DailySummary?> =
        dailySummaryRepository.observeForDate(date)
}
