package app.macrivo.nutrition.domain.use_case.authentication

import androidx.work.WorkManager
import app.macrivo.nutrition.data.datastore.AppPrefManager
import app.macrivo.nutrition.data.local.database.MacrosTrackerDatabase
import app.macrivo.nutrition.data.repository.RemoteUserDataEraser
import app.macrivo.nutrition.domain.model.auth.LinkedProviders
import app.macrivo.nutrition.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed interface DeleteReauth {
    data class Password(val password: String) : DeleteReauth
    data class Google(val idToken: String) : DeleteReauth
}

//  "delete the Auth user, then clear Room". Now:
//   1. re-authenticate (Firebase refuses delete() for a stale login)
//   2. stop background sync so nothing is re-uploaded
//   3. delete all Firestore data of the user
//   4. clear local data (Room + prefs)
//   5. delete the Firebase Auth user
// If a step fails the flow stops with that error; the user can simply try again.
class DeleteAccountUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val remoteUserDataEraser: RemoteUserDataEraser,
    private val database: MacrosTrackerDatabase,
    private val appPrefManager: AppPrefManager,
    private val workManager: WorkManager,
) {

    fun linkedProviders(): LinkedProviders = authRepository.getLinkedProviders()

    operator fun invoke(reauth: DeleteReauth): Flow<Result<Unit>> = flow {
        emit(
            try {
                when (reauth) {
                    is DeleteReauth.Password ->
                        authRepository.reauthenticateWithPassword(reauth.password).getOrThrow()
                    is DeleteReauth.Google ->
                        authRepository.reauthenticateWithGoogle(reauth.idToken).getOrThrow()
                }

                workManager.cancelAllWork()

                withContext(Dispatchers.IO) { remoteUserDataEraser.deleteAll() }

                withContext(Dispatchers.IO) { database.clearAllTables() }
                appPrefManager.clearUserState()

                authRepository.deleteAccount().first().getOrThrow()

                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        )
    }
}
