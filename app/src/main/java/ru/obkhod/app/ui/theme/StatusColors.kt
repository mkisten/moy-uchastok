package ru.obkhod.app.ui.theme

import androidx.compose.ui.graphics.Color
import ru.obkhod.app.data.db.Status

/**
 * Статусные цвета: насыщенная полоса (stripe) + лёгкая заливка (tint).
 * Полоса — на белой/тёмной карточке плитки; tint — фон для чипов и акцентов.
 */
data class StatusColors(val stripe: Color, val tint: Color, val dot: Color, val ink: Color)

/** Чернила: тёмные для светлых pastel-фонов, светлые для тёмного фона NONE в тёмной теме. */
val INK_DARK = Color(0xFF101410)
val INK_LIGHT = Color(0xFFE2E3DE)

fun statusColors(status: Status, dark: Boolean): StatusColors = when (status) {
    Status.REFUSED -> StatusColors(
        stripe = Color(0xFFE57373), tint = Color(0xFFFFEBEE), dot = Color(0xFFE57373), ink = INK_DARK,
    )
    Status.ROUGH_REFUSED -> StatusColors(
        stripe = Color(0xFFD32F2F), tint = Color(0xFFFFCDD2), dot = Color(0xFFD32F2F), ink = INK_DARK,
    )
    Status.NO_ONE_HOME -> StatusColors(
        stripe = Color(0xFFFBC02D), tint = Color(0xFFFFF9C4), dot = Color(0xFFF9A825), ink = INK_DARK,
    )
    Status.REPEAT -> StatusColors(
        stripe = Color(0xFF66BB6A), tint = Color(0xFFE8F5E9), dot = Color(0xFF43A047), ink = INK_DARK,
    )
    Status.NON_RESIDENTIAL -> StatusColors(
        stripe = Color(0xFF90A4AE), tint = Color(0xFFECEFF1), dot = Color(0xFF78909C), ink = INK_DARK,
    )
    Status.CHILD -> StatusColors(
        stripe = Color(0xFF64B5F6), tint = Color(0xFFE3F2FD), dot = Color(0xFF1E88E5), ink = INK_DARK,
    )
    Status.NONE -> if (dark) StatusColors(
        stripe = Color(0xFF4A4D4A), tint = Color(0xFF2A2D2A), dot = Color(0xFF6B6E6B), ink = INK_LIGHT,
    ) else StatusColors(
        stripe = Color(0xFFD8DCD6), tint = Color(0xFFF0F2EE), dot = Color(0xFFB9BEB8), ink = INK_DARK,
    )
}
