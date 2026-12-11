package app.macrivo.nutrition.domain.repository

import app.macrivo.nutrition.domain.model.macros.MacroTarget
import kotlinx.coroutines.flow.Flow

interface MacroTargetRepository {

    suspend fun saveTarget(target: MacroTarget)

    fun observeCurrentTarget(): Flow<MacroTarget?>

    suspend fun getCurrentTarget(): MacroTarget?

    suspend fun syncPending()

    suspend fun fetchAndCacheAll()
}