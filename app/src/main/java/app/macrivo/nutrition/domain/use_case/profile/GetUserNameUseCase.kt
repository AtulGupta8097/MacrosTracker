package app.macrivo.nutrition.domain.use_case.profile

import app.macrivo.nutrition.domain.repository.UserProfileRepository
import javax.inject.Inject

class GetUserNameUseCase @Inject constructor(
    private val repository: UserProfileRepository
) {
    suspend operator fun invoke(): String? {
        return repository.getUserName()
    }
}
