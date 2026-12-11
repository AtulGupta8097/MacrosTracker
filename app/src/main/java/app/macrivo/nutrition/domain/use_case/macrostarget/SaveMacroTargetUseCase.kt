package app.macrivo.nutrition.domain.use_case.macrostarget

import app.macrivo.nutrition.core.utils.DateUtils
import app.macrivo.nutrition.domain.model.macros.MacroTarget
import app.macrivo.nutrition.domain.repository.DailySummaryRepository
import app.macrivo.nutrition.domain.repository.MacroTargetRepository
import app.macrivo.nutrition.sync.SyncScheduler
import app.macrivo.nutrition.sync.SyncType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaveMacroTargetUseCase @Inject constructor(
    private val macroTargetRepository: MacroTargetRepository,
    private val dailySummaryRepository: DailySummaryRepository,
    private val scheduler: SyncScheduler,
) {
    suspend operator fun invoke(target: MacroTarget) {
        macroTargetRepository.saveTarget(target)

        val today = DateUtils.today()
        dailySummaryRepository.getForDate(today)?.let { summary ->
            dailySummaryRepository.update(
                summary.copy(target = target.targets, updatedAt = System.currentTimeMillis())
            )
            scheduler.schedule(SyncType.DAILY_SUMMARY)
        }
    }
}
