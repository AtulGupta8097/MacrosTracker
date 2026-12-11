package app.macrivo.nutrition.presentation.signup
sealed class SignUpState {
    object SignOut : SignUpState()
    object Loading : SignUpState()
}