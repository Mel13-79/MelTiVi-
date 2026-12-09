package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.ThemeMode
import com.example.data.repository.ThemeSettingsRepository
import com.example.data.repository.ThemeSettings
import com.example.ui.theme.CardSurface
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmOrange
import kotlin.math.roundToInt

private val SettingsSections = listOf(
    "Общие",
    "Плейлисты",
    "Телепрограмма",
    "Внешний вид",
    "Воспроизведение",
    "Пульт управления",
    "Родительский контроль",
    "Прочие",
    "О программе"
)

private const val PLAYLISTS_INDEX = 1
private const val GUIDE_INDEX = 2
private const val APPEARANCE_INDEX = 3
private const val ABOUT_INDEX = 8

/**
 * Экран «Настройки» в стиле TiviMate: список разделов, пока с заглушками.
 * «Плейлисты» и «О программе» открывают готовые вкладки приложения.
 */
@Composable
fun SettingsScreen(
    themeSettings: ThemeSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenAbout: () -> Unit,
    lastIndex: Int,
    onLastIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var opened by rememberSaveable { mutableIntStateOf(-1) }
    val itemRequesters = remember { List(SettingsSections.size) { FocusRequester() } }

    // Курсор возвращается на раздел, из которого вышли
    LaunchedEffect(opened) {
        if (opened < 0 && lastIndex in itemRequesters.indices) {
            delay(80)
            runCatching { itemRequesters[lastIndex].requestFocus() }
        }
    }

    BackHandler(enabled = opened >= 0) { opened = -1 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Text(
            text = "Настройки",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (opened < 0) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(SettingsSections) { index, title ->
                    SettingsItem(title = title, focusRequester = itemRequesters[index]) {
                        onLastIndexChange(index)
                        when (index) {
                            PLAYLISTS_INDEX -> onOpenPlaylists()
                            GUIDE_INDEX -> onOpenGuide()
                            ABOUT_INDEX -> onOpenAbout()
                            else -> opened = index
                        }
                    }
                }
            }
        } else {
            Text(
                text = SettingsSections[opened],
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (opened == APPEARANCE_INDEX) {
                AppearanceSettings(
                    settings = themeSettings,
                    onThemeModeChange = onThemeModeChange,
                    onTransparencyChange = onTransparencyChange
                )
            } else {
                Text(
                    text = "Раздел в разработке",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        }
    }
}

/**
 * Настройки раздела «Внешний вид»: выбор темы и прозрачность интерфейса.
 */
@Composable
private fun AppearanceSettings(
    settings: ThemeSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onTransparencyChange: (Float) -> Unit
) {
    // Локальное значение, чтобы ползунок не «дёргался», пока DataStore сохраняет Float
    var sliderValue by remember(settings.transparency) { mutableStateOf(settings.transparency) }

    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Тема оформления",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeMode.entries.forEach { mode ->
                ThemeModeButton(
                    label = mode.displayName(),
                    selected = settings.themeMode == mode,
                    onClick = { onThemeModeChange(mode) }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Прозрачность интерфейса",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${(sliderValue * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleMedium,
                color = WarmOrange,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))

        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onTransparencyChange(sliderValue) },
            valueRange = ThemeSettingsRepository.MIN_TRANSPARENCY..ThemeSettingsRepository.MAX_TRANSPARENCY,
            colors = SliderDefaults.colors(
                thumbColor = WarmOrange,
                activeTrackColor = WarmOrange,
                inactiveTrackColor = OutlineSubtle
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Крайнее левое положение — максимальная прозрачность, правое — полностью непрозрачный интерфейс.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun ThemeModeButton(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WarmOrange,
                contentColor = ObsidianBg
            )
        ) {
            Text(text = label, fontWeight = FontWeight.Bold)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardSurface,
                contentColor = TextPrimary
            )
        ) {
            Text(text = label)
        }
    }
}

private fun ThemeMode.displayName(): String = when (this) {
    ThemeMode.TEAL -> "Бирюзовая"
    ThemeMode.DARK -> "Темная"
    ThemeMode.LIGHT -> "Светлая"
}

@Composable
private fun SettingsItem(title: String, focusRequester: FocusRequester? = null, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (focused) WarmOrange else Color.Transparent)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (focused) ObsidianBg else TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}
