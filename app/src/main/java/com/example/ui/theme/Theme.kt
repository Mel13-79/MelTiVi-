package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.example.data.repository.ThemeMode

/** Бирюзовая тема: текущая кинематографичная палитра MelTiVi. */
private val TealColorScheme = darkColorScheme(
    primary = paletteFor(ThemeMode.TEAL).accent,
    onPrimary = paletteFor(ThemeMode.TEAL).background,
    primaryContainer = paletteFor(ThemeMode.TEAL).accentSoft,
    onPrimaryContainer = paletteFor(ThemeMode.TEAL).accentLight,
    secondary = paletteFor(ThemeMode.TEAL).accentLight,
    onSecondary = paletteFor(ThemeMode.TEAL).background,
    secondaryContainer = paletteFor(ThemeMode.TEAL).cardElevated,
    onSecondaryContainer = paletteFor(ThemeMode.TEAL).textPrimary,
    background = paletteFor(ThemeMode.TEAL).background,
    onBackground = paletteFor(ThemeMode.TEAL).textPrimary,
    surface = paletteFor(ThemeMode.TEAL).surface,
    onSurface = paletteFor(ThemeMode.TEAL).textPrimary,
    surfaceVariant = paletteFor(ThemeMode.TEAL).card,
    onSurfaceVariant = paletteFor(ThemeMode.TEAL).textSecondary,
    surfaceContainerLowest = paletteFor(ThemeMode.TEAL).background,
    surfaceContainerLow = paletteFor(ThemeMode.TEAL).surface,
    surfaceContainer = paletteFor(ThemeMode.TEAL).card,
    surfaceContainerHigh = paletteFor(ThemeMode.TEAL).cardElevated,
    outline = paletteFor(ThemeMode.TEAL).outline,
    outlineVariant = paletteFor(ThemeMode.TEAL).outline,
    error = paletteFor(ThemeMode.TEAL).error,
    onError = Color.White
)

/** Тёмная тема: нейтральный графит, фон #121212, карточки #1E1E1E, белый текст. */
private val DarkColorScheme = darkColorScheme(
    primary = paletteFor(ThemeMode.DARK).accent,
    onPrimary = Color(0xFF101010),
    primaryContainer = paletteFor(ThemeMode.DARK).cardElevated,
    onPrimaryContainer = paletteFor(ThemeMode.DARK).textPrimary,
    secondary = paletteFor(ThemeMode.DARK).accentLight,
    onSecondary = Color(0xFF101010),
    secondaryContainer = paletteFor(ThemeMode.DARK).cardElevated,
    onSecondaryContainer = paletteFor(ThemeMode.DARK).textPrimary,
    background = paletteFor(ThemeMode.DARK).background,
    onBackground = paletteFor(ThemeMode.DARK).textPrimary,
    surface = paletteFor(ThemeMode.DARK).surface,
    onSurface = paletteFor(ThemeMode.DARK).textPrimary,
    surfaceVariant = paletteFor(ThemeMode.DARK).card,
    onSurfaceVariant = paletteFor(ThemeMode.DARK).textSecondary,
    surfaceContainerLowest = paletteFor(ThemeMode.DARK).background,
    surfaceContainerLow = paletteFor(ThemeMode.DARK).surface,
    surfaceContainer = paletteFor(ThemeMode.DARK).card,
    surfaceContainerHigh = paletteFor(ThemeMode.DARK).cardElevated,
    outline = paletteFor(ThemeMode.DARK).outline,
    outlineVariant = paletteFor(ThemeMode.DARK).outline,
    error = paletteFor(ThemeMode.DARK).error,
    onError = Color.White
)

/** Светлая тема: фон #F5F5F5, карточки #FFFFFF, чёрный текст. */
private val LightColorScheme = lightColorScheme(
    primary = paletteFor(ThemeMode.LIGHT).accent,
    onPrimary = Color.White,
    primaryContainer = paletteFor(ThemeMode.LIGHT).accentSoft,
    onPrimaryContainer = paletteFor(ThemeMode.LIGHT).textPrimary,
    secondary = paletteFor(ThemeMode.LIGHT).accent,
    onSecondary = Color.White,
    secondaryContainer = paletteFor(ThemeMode.LIGHT).card,
    onSecondaryContainer = paletteFor(ThemeMode.LIGHT).textPrimary,
    background = paletteFor(ThemeMode.LIGHT).background,
    onBackground = paletteFor(ThemeMode.LIGHT).textPrimary,
    surface = paletteFor(ThemeMode.LIGHT).surface,
    onSurface = paletteFor(ThemeMode.LIGHT).textPrimary,
    surfaceVariant = paletteFor(ThemeMode.LIGHT).card,
    onSurfaceVariant = paletteFor(ThemeMode.LIGHT).textSecondary,
    surfaceContainerLowest = paletteFor(ThemeMode.LIGHT).card,
    surfaceContainerLow = paletteFor(ThemeMode.LIGHT).surface,
    surfaceContainer = paletteFor(ThemeMode.LIGHT).card,
    surfaceContainerHigh = paletteFor(ThemeMode.LIGHT).card,
    outline = paletteFor(ThemeMode.LIGHT).outline,
    outlineVariant = paletteFor(ThemeMode.LIGHT).outline,
    error = paletteFor(ThemeMode.LIGHT).error,
    onError = Color.White
)

private fun colorSchemeFor(mode: ThemeMode) = when (mode) {
    ThemeMode.TEAL -> TealColorScheme
    ThemeMode.DARK -> DarkColorScheme
    ThemeMode.LIGHT -> LightColorScheme
}

/**
 * Тема приложения MelTiVi.
 *
 * @param themeMode выбранная пользователем тема: бирюзовая (по умолчанию), тёмная или светлая.
 *                  Она меняет и [MaterialTheme.colorScheme], и цвета интерфейса из пакета `theme`
 *                  ([ObsidianBg], [WarmOrange] и т.д.), которые используют экраны.
 */
@Composable
fun MelTiViTheme(
    themeMode: ThemeMode = ThemeMode.TEAL,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = colorSchemeFor(themeMode),
        typography = MelTiViTypography
    ) {
        CompositionLocalProvider(LocalMelTiViPalette provides paletteFor(themeMode)) {
            content()
        }
    }
}
