package app.macrivo.nutrition.domain.session

interface SessionManager {

    fun requireUserId(): String

    fun currentUserId(): String?

    fun currentUserName(): String?

    fun currentUserEmail(): String?

    fun signOut()
}