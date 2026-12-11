package app.macrivo.nutrition.domain.use_case.authentication

import app.macrivo.nutrition.data.datastore.AppPrefManager
import app.macrivo.nutrition.data.local.database.MacrosTrackerDatabase
import app.macrivo.nutrition.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject


class DeleteAccountUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val database: MacrosTrackerDatabase,
    private val appPrefManager: AppPrefManager,
) {
    suspend operator fun invoke(): Flow<Result<Unit>> =
        authRepository.deleteAccount().map { result ->
            if (result.isSuccess) {
                withContext(Dispatchers.IO) {
                    database.clearAllTables()
                }
                appPrefManager.setLoggedIn(false)
                appPrefManager.setUserSetup(false)
            }
            result
        }
}
