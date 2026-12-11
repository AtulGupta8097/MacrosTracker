package app.macrivo.nutrition.domain.use_case.authentication

import app.macrivo.nutrition.domain.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository

) {
    suspend operator fun invoke(email: String, password: String) = authRepository.signIn(email, password)
}