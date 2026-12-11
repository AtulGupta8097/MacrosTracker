package app.macrivo.nutrition.domain.use_case.macrostarget

import app.macrivo.nutrition.domain.model.macros.MacroTarget
import app.macrivo.nutrition.domain.repository.MacroTargetRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ObserveCurrentMacroTargetUseCase @Inject constructor(
    private val macroTargetRepository: MacroTargetRepository
) {
    operator fun invoke(): Flow<MacroTarget?> = macroTargetRepository.observeCurrentTarget()
}
