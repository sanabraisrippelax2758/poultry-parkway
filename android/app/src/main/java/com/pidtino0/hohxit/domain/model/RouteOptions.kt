package com.pidtino0.hohxit.domain.model

enum class ControlScheme { BUTTONS, SIDE_TOUCH }

data class RouteOptions(
    val controlScheme: ControlScheme = ControlScheme.BUTTONS,
    val highContrastDecoys: Boolean = false,
    val hintBanner: Boolean = true
)
