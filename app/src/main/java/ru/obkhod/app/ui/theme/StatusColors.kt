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
    // Отказ и грубый отказ — ЯРКО-КРАСНАЯ плитка во всех темах, номер белым;
    // грубый отказ дополнительно помечен пиктограммой недовольного лица на плитке.
    Status.REFUSED -> StatusColors(
        stripe = Color(0xFFB71C1C), tint = Color(0xFFE53935), dot = Color(0xFFD32F2F), ink = INK_LIGHT,
    )
    Status.ROUGH_REFUSED -> StatusColors(
        // Ярко-бордовый — явно отличается от обычного красного «Отказа»
        stripe = Color(0xFF7F0000), tint = Color(0xFFB71C1C), dot = Color(0xFFB71C1C), ink = INK_LIGHT,
    )
    Status.NO_ONE_HOME -> StatusColors(
        stripe = Color(0xFFF9A825), tint = Color(0xFFFFF176), dot = Color(0xFFF9A825), ink = INK_DARK,
    )
    Status.REPEAT -> StatusColors(
        stripe = Color(0xFF43A047), tint = Color(0xFFA5D6A7), dot = Color(0xFF43A047), ink = INK_DARK,
    )
    Status.NON_RESIDENTIAL -> StatusColors(
        stripe = Color(0xFF78909C), tint = Color(0xFFB0BEC5), dot = Color(0xFF78909C), ink = INK_DARK,
    )
    Status.CHILD -> StatusColors(
        stripe = Color(0xFF42A5F5), tint = Color(0xFF90CAF9), dot = Color(0xFF1E88E5), ink = INK_DARK,
    )
    Status.NONE -> if (dark) StatusColors(
        stripe = Color(0xFF4A4D4A), tint = Color(0xFF2A2D2A), dot = Color(0xFF6B6E6B), ink = INK_LIGHT,
    ) else StatusColors(
        stripe = Color(0xFFD8DCD6), tint = Color(0xFFF0F2EE), dot = Color(0xFFB9BEB8), ink = INK_DARK,
    )
}
