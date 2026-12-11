package app.macrivo.nutrition.domain.calculator

import app.macrivo.nutrition.domain.model.CustomToastProperty
import app.macrivo.nutrition.presentation.commoncomponent.SuccessToast

data class ToastState(
    val visible: Boolean = false,
    val message: String = "",
    val type: CustomToastProperty = SuccessToast(),
    val duration: Long = 3000L
)