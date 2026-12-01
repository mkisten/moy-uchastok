package ru.obkhod.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp

// ===== Светлая тема: тёплый off-white + глубокий зелёный =====
private val LightColors = lightColorScheme(
    primary = Color(0xFF2D6A4F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F3E3),
    onPrimaryContainer = Color(0xFF0B2B1F),
    secondary = Color(0xFF4B635B),
    tertiary = Color(0xFF3D6373),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191C1A),
    surfaceVariant = Color(0xFFF0F2EE),
    onSurfaceVariant = Color(0xFF5B635D),
    background = Color(0xFFFAFAF7),
    onBackground = Color(0xFF191C1A),
    outline = Color(0xFFDDE1DC),
    error = Color(0xFFD32F2F),
)

// ===== Тёмная тема: угольно-тёплый фон =====
private val DarkColors = darkColorScheme(
    primary = Color(0xFF7DDAB6),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF1E4A3A),
    onPrimaryContainer = Color(0xFFB9F0D4),
    secondary = Color(0xFFA8C5BA),
    tertiary = Color(0xFF9FC4D6),
    surface = Color(0xFF1E211E),
    onSurface = Color(0xFFE2E3DE),
    surfaceVariant = Color(0xFF2A2D2A),
    onSurfaceVariant = Color(0xFFA8ABA5),
    background = Color(0xFF121412),
    onBackground = Color(0xFFE2E3DE),
    outline = Color(0xFF3A3D3A),
    error = Color(0xFFEF5350),
)

/**
 * Типографика: заголовки плотные, номера плиток с табулярными цифрами,
 * заголовки секций — мелкий капс с разрядкой.
 */
private val AppTypography = Typography().let { base ->
    base.copy(
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
        titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        bodyMedium = base.bodyMedium.copy(lineHeight = 20.sp),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = base.labelMedium.copy(fontWeight = FontWeight.Medium),
        labelSmall = base.labelSmall.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp),
    )
}

// ===== Тема для слабовидящих: чистый белый фон, чёрный текст, тёмно-синие акценты =====
private val HighContrastColors = lightColorScheme(
    primary = Color(0xFF0D47A1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBBDEFB),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFF37474F),
    tertiary = Color(0xFF0D47A1),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF212121),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    outline = Color(0xFF000000),
    error = Color(0xFFD32F2F),
)

/** Признак темы для слабовидящих: утолщённые полосы/рамки плиток и другие усиления контраста. */
val LocalHighContrast = staticCompositionLocalOf { false }

/** Множитель масштаба интерфейса в теме для слабовидящих. */
const val HIGH_CONTRAST_SCALE = 1.3f

@Composable
fun ObkhodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Динамический цвет Material You (Android 12+) — палитра от обоев устройства
    dynamicColor: Boolean = true,
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        // Тема для слабовидящих: фиксированная контрастная палитра, динамический цвет отключён
        highContrast -> HighContrastColors
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    // В теме для слабовидящих весь интерфейс масштабируется на 30% через LocalDensity:
    // все sp/dp по всему приложению растут автоматически, экраны править не нужно.
    val base = LocalDensity.current
    val scaled = if (highContrast) {
        Density(base.density * HIGH_CONTRAST_SCALE, base.fontScale * HIGH_CONTRAST_SCALE)
    } else base
    CompositionLocalProvider(LocalHighContrast provides highContrast) {
        androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides scaled) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = AppTypography,
                content = content,
            )
        }
    }
}
