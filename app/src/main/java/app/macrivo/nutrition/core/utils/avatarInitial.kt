package app.macrivo.nutrition.core.utils

fun String.avatarInitial(): String =
    trim()
        .firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: "?"
