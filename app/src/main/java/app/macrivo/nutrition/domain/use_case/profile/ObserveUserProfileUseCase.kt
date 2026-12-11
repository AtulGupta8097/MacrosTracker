package app.macrivo.nutrition.domain.use_case.profile

import app.macrivo.nutrition.domain.model.UserProfile
import app.macrivo.nutrition.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository,
) {
    operator fun invoke(): Flow<UserProfile?> = repository.observeUserProfile()
}
