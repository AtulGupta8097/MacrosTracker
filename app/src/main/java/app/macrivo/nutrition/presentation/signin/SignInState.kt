package app.macrivo.nutrition.presentation.signin

sealed class SignInState {
    object SignOut : SignInState()
    object Loading : SignInState()
}