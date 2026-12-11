package app.macrivo.nutrition.domain.repository

import app.macrivo.nutrition.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {

    fun observeUserProfile(): Flow<UserProfile?>

    suspend fun saveUserProfile(profile: UserProfile)

    suspend fun getUserProfile(): UserProfile?

    suspend fun getUserName(): String?

    suspend fun syncPending()
}
