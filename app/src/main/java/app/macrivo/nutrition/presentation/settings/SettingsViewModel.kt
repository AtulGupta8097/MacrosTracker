package app.macrivo.nutrition.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.macrivo.nutrition.data.datastore.AppPrefManager
import app.macrivo.nutrition.domain.model.ActivityLevel
import app.macrivo.nutrition.domain.model.Gender
import app.macrivo.nutrition.domain.model.Goal
import app.macrivo.nutrition.domain.model.ThemeMode
import app.macrivo.nutrition.domain.model.UserProfile
import app.macrivo.nutrition.domain.session.SessionManager
import app.macrivo.nutrition.domain.use_case.authentication.DeleteAccountUseCase
import app.macrivo.nutrition.domain.use_case.authentication.DeleteReauth
import app.macrivo.nutrition.domain.model.auth.AuthException
import app.macrivo.nutrition.domain.model.auth.LinkedProviders
import app.macrivo.nutrition.domain.use_case.authentication.SendPasswordResetEmailUseCase
import app.macrivo.nutrition.domain.use_case.authentication.SignOutUseCase
import app.macrivo.nutrition.domain.use_case.profile.ObserveUserProfileUseCase
import app.macrivo.nutrition.domain.use_case.profile.SaveUserProfileUseCase
import app.macrivo.nutrition.presentation.auth.toUserMessage
import app.macrivo.nutrition.presentation.settings.mapper.toProfileSummaryUiState
import app.macrivo.nutrition.presentation.settings.model.SettingsUiState
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val observeUserProfileUseCase: ObserveUserProfileUseCase,
    private val saveUserProfileUseCase: SaveUserProfileUseCase,
    private val sendPasswordResetEmailUseCase: SendPasswordResetEmailUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val appPrefManager: AppPrefManager,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state = _state.asStateFlow()

    // CHANGED: true while account deletion runs (the screen shows a blocking progress dialog)
    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount = _isDeletingAccount.asStateFlow()

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events = _events.asSharedFlow()


    private var latestProfile: UserProfile? = null

    init {
        observeSettingsState()
    }

    private fun observeSettingsState() {
        combine(
            observeUserProfileUseCase(),
            appPrefManager.themeMode,
        ) { profile, themeMode ->

            latestProfile = profile

            SettingsUiState(
                isLoading = false,
                profile = profile.toProfileSummaryUiState(sessionManager.currentUserEmail()),
                themeMode = themeMode,
            )
        }
            .onEach { newState -> _state.value = newState }
            .launchIn(viewModelScope)
    }

    fun onThemeSelected(mode: ThemeMode) {
        viewModelScope.launch {
            appPrefManager.setThemeMode(mode)
        }
    }

    fun onProfileDetailsSaved(name: String, heightCm: Float, age: Int, gender: Gender) =
        updateProfile {
            it.copy(name = name, height = heightCm, age = age, gender = gender)
        }

    fun onWeightSaved(weightKg: Float) =
        updateProfile { it.copy(weight = weightKg) }

    fun onTargetWeightSaved(targetWeightKg: Float) =
        updateProfile { it.copy(targetWeight = targetWeightKg) }

    fun onGoalSelected(goal: Goal) =
        updateProfile { it.copy(goal = goal) }

    fun onActivityLevelSelected(activityLevel: ActivityLevel) =
        updateProfile { it.copy(activityLevel = activityLevel) }

    private fun updateProfile(transform: (UserProfile) -> UserProfile) {
        val current = latestProfile ?: return
        viewModelScope.launch {
            saveUserProfileUseCase(transform(current))
        }
    }

    fun onChangePasswordRequested() {
        val email = sessionManager.currentUserEmail()

        if (email.isNullOrBlank()) {
            viewModelScope.launch {
                _events.emit(SettingsEvent.Error("No email on file for this account"))
            }
            return
        }

        viewModelScope.launch {
            sendPasswordResetEmailUseCase(email).collect { result ->
                result
                    .onSuccess {
                        _events.emit(SettingsEvent.Message("Password reset link sent to $email"))
                    }
                    .onFailure {
                        _events.emit(
                            SettingsEvent.Error(it.toUserMessage())
                        )
                    }
            }
        }
    }

    // CHANGED: which sign-in method(s) the account has, so the screen can ask for the right proof
    fun linkedProviders(): LinkedProviders = deleteAccountUseCase.linkedProviders()

    // CHANGED: deletion now needs a fresh re-authentication (password or Google token)
    fun onDeleteAccountConfirmed(reauth: DeleteReauth) {
        if (_isDeletingAccount.value) return
        _isDeletingAccount.value = true

        viewModelScope.launch {
            deleteAccountUseCase(reauth).collect { result ->
                _isDeletingAccount.value = false
                result
                    .onSuccess {
                        _events.emit(SettingsEvent.AccountDeleted)
                    }
                    .onFailure { error ->
                        val message = if (error is FirebaseAuthRecentLoginRequiredException) {
                            "Please sign in again before deleting your account"
                        } else {
                            if (error is AuthException) {
                                error.toUserMessage(
                                    invalidCredentialsMessage = "Incorrect password. Please try again.",
                                )
                            } else {
                                // Firestore / network failure while erasing the data
                                "Couldn't delete your data. Check your connection and try again."
                            }
                        }
                        _events.emit(SettingsEvent.Error(message))
                    }
            }
        }
    }

    fun onSignOutConfirmed() {
        viewModelScope.launch {
            signOutUseCase()
            _events.emit(SettingsEvent.SignedOut)
        }
    }
}
