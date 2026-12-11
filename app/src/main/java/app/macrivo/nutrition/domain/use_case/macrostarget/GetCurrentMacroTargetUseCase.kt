package app.macrivo.nutrition.domain.use_case.macrostarget

import app.macrivo.nutrition.domain.model.macros.MacroTarget
import app.macrivo.nutrition.domain.repository.MacroTargetRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetCurrentMacroTargetUseCase @Inject constructor(
    private val macroTargetRepository: MacroTargetRepository
) {
    suspend operator fun invoke(): MacroTarget? =
        macroTargetRepository.getCurrentTarget()
}
