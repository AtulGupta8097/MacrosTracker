package app.macrivo.nutrition.domain.use_case.foodlog

import app.macrivo.nutrition.core.utils.Resource
import app.macrivo.nutrition.data.coordinatior.LogFoodCoordinator
import javax.inject.Inject

// CHANGED: new file.
class DeleteFoodLogUseCase @Inject constructor(
    private val coordinator: LogFoodCoordinator
) {

    suspend operator fun invoke(id: String): Resource<Unit> =
        try {
            coordinator.deleteFoodLog(id)
            Resource.Success(Unit)
        } catch (e: IllegalStateException) {
            Resource.Error(e.message ?: "Unable to remove this food.")
        } catch (e: Exception) {
            Resource.Error("Unable to remove this food. Please try again.")
        }
}
