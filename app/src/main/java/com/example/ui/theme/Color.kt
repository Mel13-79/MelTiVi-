package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.repository.ThemeMode

/**
 * Полный набор цветов интерфейса для одной темы.
 * Экраны обращаются к цветам по прежним именам ([ObsidianBg], [WarmOrange] и т.д.),
 * поэтому смена темы не требует правок в экранах.
 */
data class MelTiViPalette(
    val background: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val accent: Color,
    val accentPressed: Color,
    val accentSoft: Color,
    val accentLight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val outline: Color,
    val favorite: Color,
    val error: Color,
    val live: Color
)

// --- Бирюзовая (по умолчанию) ---
private val TealPalette = MelTiViPalette(
    background = Color(0xFF04121A),
    surface = Color(0xFF081E2A),
    card = Color(0xFF0D2A38),
    cardElevated = Color(0xFF143A4B),
    accent = Color(0xFF4FC3E0),
    accentPressed = Color(0xFF3AA5C2),
    accentSoft = Color(0x334FC3E0),
    accentLight = Color(0xFF8FDDF0),
    textPrimary = Color(0xFFE6F7FA),
    textSecondary = Color(0xFF9CC9D6),
    textMuted = Color(0xFF5F8A98),
    outline = Color(0xFF1B4A5C),
    favorite = Color(0xFFFFC145),
    error = Color(0xFFFF5C5C),
    live = Color(0xFF3DDB85)
)

// --- Тёмная: нейтральные графитовые оттенки ---
private val DarkPalette = MelTiViPalette(
    background = Color(0xFF121212),
    surface = Color(0xFF181818),
    card = Color(0xFF1E1E1E),
    cardElevated = Color(0xFF2A2A2A),
    accent = Color(0xFF7FD8F0),
    accentPressed = Color(0xFF5FBED6),
    accentSoft = Color(0x337FD8F0),
    accentLight = Color(0xFFA8E7F7),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB8B8B8),
    textMuted = Color(0xFF808080),
    outline = Color(0xFF333333),
    favorite = Color(0xFFFFC145),
    error = Color(0xFFFF6B6B),
    live = Color(0xFF4ADE80)
)

// --- Светлая: светлый фон, тёмный текст ---
private val LightPalette = MelTiViPalette(
    background = Color(0xFFF5F5F5),
    surface = Color(0xFFFAFAFA),
    card = Color(0xFFFFFFFF),
    cardElevated = Color(0xFFFFFFFF),
    accent = Color(0xFF0B6B85),
    accentPressed = Color(0xFF08566A),
    accentSoft = Color(0x33157D9A),
    accentLight = Color(0xFF0B6B85),
    textPrimary = Color(0xFF121212),
    textSecondary = Color(0xFF5A5A5A),
    textMuted = Color(0xFF8A8A8A),
    outline = Color(0xFFD6D6D6),
    favorite = Color(0xFFC98A00),
    error = Color(0xFFB3261E),
    live = Color(0xFF1B8A4B)
)

/**
 * Текущая палитра, выставляемая [MelTiViTheme] в зависимости от выбранной темы.
 * По умолчанию бирюзовая, чтобы превью и тесты работали без обёртки темой.
 */
val LocalMelTiViPalette = compositionLocalOf { TealPalette }

/**
 * Прозрачность фоновых поверхностей интерфейса (0.2f .. 1.0f).
 * Применяется только к фонам панелей и карточек: текст и иконки остаются непрозрачными.
 */
val LocalInterfaceTransparency = compositionLocalOf { 1f }

val palette: MelTiViPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalMelTiViPalette.current

// Основные цвета текущей темы MelTiVi (обратная совместимость имён).
val ObsidianBg: Color
    @Composable @ReadOnlyComposable get() = palette.background

val ObsidianSurface: Color
    @Composable @ReadOnlyComposable get() = palette.surface

val CardSurface: Color
    @Composable @ReadOnlyComposable get() = palette.card

val CardSurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = palette.cardElevated

val WarmOrange: Color
    @Composable @ReadOnlyComposable get() = palette.accent

val WarmOrangePressed: Color
    @Composable @ReadOnlyComposable get() = palette.accentPressed

val WarmOrangeSoft: Color
    @Composable @ReadOnlyComposable get() = palette.accentSoft

val WarmAmber: Color
    @Composable @ReadOnlyComposable get() = palette.accentLight

val TextPrimary: Color
    @Composable @ReadOnlyComposable get() = palette.textPrimary

val TextSecondary: Color
    @Composable @ReadOnlyComposable get() = palette.textSecondary

val TextMuted: Color
    @Composable @ReadOnlyComposable get() = palette.textMuted

val OutlineSubtle: Color
    @Composable @ReadOnlyComposable get() = palette.outline

val FavoriteGold: Color
    @Composable @ReadOnlyComposable get() = palette.favorite

val ErrorRed: Color
    @Composable @ReadOnlyComposable get() = palette.error

val LiveGreen: Color
    @Composable @ReadOnlyComposable get() = palette.live

/** Палитра для конкретного режима темы. */
internal fun paletteFor(mode: ThemeMode): MelTiViPalette = when (mode) {
    ThemeMode.TEAL -> TealPalette
    ThemeMode.DARK -> DarkPalette
    ThemeMode.LIGHT -> LightPalette
}
