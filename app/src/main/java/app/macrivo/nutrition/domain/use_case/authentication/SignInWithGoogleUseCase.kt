package app.macrivo.nutrition.domain.use_case.authentication

import app.macrivo.nutrition.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(idToken: String) = authRepository.signInWithGoogle(idToken)
}
