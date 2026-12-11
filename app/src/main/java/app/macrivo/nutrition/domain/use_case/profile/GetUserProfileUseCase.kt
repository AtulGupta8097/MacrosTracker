package app.macrivo.nutrition.domain.use_case.profile

import app.macrivo.nutrition.domain.model.UserProfile
import app.macrivo.nutrition.domain.repository.UserProfileRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository
) {
    suspend operator fun invoke(): UserProfile? {
        return repository.getUserProfile()
    }
}
