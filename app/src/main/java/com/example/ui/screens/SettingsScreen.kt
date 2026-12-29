package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlaybackPreferences
import com.example.data.repository.ThemeMode
import com.example.data.repository.ThemeSettingsRepository
import com.example.data.repository.ThemeSettings
import com.example.ui.AppUiMode
import com.example.ui.LocalAppUiMode
import com.example.ui.theme.CardSurface
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.focusBorder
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

private const val GENERAL_INDEX = 0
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
    epgRefreshIntervalHours: Int = PlaybackPreferences.DEFAULT_EPG_REFRESH_INTERVAL_HOURS,
    onEpgRefreshIntervalChange: (Int) -> Unit = {},
    epgDiagnostics: String = "",
    onLoadEpgDiagnostics: () -> Unit = {},
    tvFontScale: Float = PlaybackPreferences.DEFAULT_TV_FONT_SCALE,
    onTvFontScaleChange: (Float) -> Unit = {},
    onOpenPlaylists: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenAbout: () -> Unit,
    lastIndex: Int,
    onLastIndexChange: (Int) -> Unit,
    firstContentFocusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    val uiMode = LocalAppUiMode.current
    var opened by rememberSaveable { mutableIntStateOf(-1) }
    val itemRequesters = remember { List(SettingsSections.size) { FocusRequester() } }
    // Куда ставить курсор в списке: последний открытый раздел или самый верхний
    val focusIndex = if (lastIndex in itemRequesters.indices) lastIndex else 0
    // Первый элемент открытого подраздела (например, кнопка темы в «Внешнем виде»)
    val submenuFocusRequester = remember { FocusRequester() }

    // На пункте списка висит либо внешний приёмник из меню, либо собственный
    fun listRequesterAt(index: Int): FocusRequester =
        if (index == focusIndex && firstContentFocusRequester != null) {
            firstContentFocusRequester
        } else {
            itemRequesters[index]
        }

    val firstItemRequester = listRequesterAt(0)
    val lastItemRequester = listRequesterAt(SettingsSections.lastIndex)
    val settingsListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Вход на экран и возврат из подраздела (opened снова -1): курсор на пункт списка.
    // После возврата LazyColumn собирается заново, поэтому пробуем несколько раз,
    // пока элемент не появится в композиции.
    LaunchedEffect(opened, uiMode) {
        if (uiMode != AppUiMode.TvUi || opened >= 0) return@LaunchedEffect
        repeat(6) {
            delay(60)
            if (runCatching { listRequesterAt(focusIndex).requestFocus() }.isSuccess) {
                return@LaunchedEffect
            }
        }
    }

    // Вход в подраздел: курсор сразу на его первый элемент
    LaunchedEffect(opened, uiMode) {
        if (uiMode == AppUiMode.TvUi && (opened == APPEARANCE_INDEX || opened == GENERAL_INDEX || opened == GUIDE_INDEX)) {
            delay(80)
            runCatching { submenuFocusRequester.requestFocus() }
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
                state = settingsListState,
                modifier = Modifier.widthIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(SettingsSections) { index, title ->
                    SettingsItem(
                        title = title,
                        focusRequester = listRequesterAt(index),
                        onKeyEvent = { event ->
                            when {
                                index == SettingsSections.lastIndex &&
                                    event.type == KeyEventType.KeyDown &&
                                    event.key == Key.DirectionDown -> {
                                    scope.launch {
                                        settingsListState.animateScrollToItem(0)
                                        runCatching { firstItemRequester.requestFocus() }
                                    }
                                    true
                                }
                                index == 0 &&
                                    event.type == KeyEventType.KeyDown &&
                                    event.key == Key.DirectionUp -> {
                                    scope.launch {
                                        settingsListState.animateScrollToItem(SettingsSections.lastIndex)
                                        runCatching { lastItemRequester.requestFocus() }
                                    }
                                    true
                                }
                                else -> false
                            }
                        }
                    ) {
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
                    onTransparencyChange = onTransparencyChange,
                    tvFontScale = tvFontScale,
                    onTvFontScaleChange = onTvFontScaleChange,
                    firstFocusRequester = submenuFocusRequester
                )
            } else if (opened == GENERAL_INDEX) {
                GeneralSettings(
                    epgRefreshIntervalHours = epgRefreshIntervalHours,
                    onEpgRefreshIntervalChange = onEpgRefreshIntervalChange,
                    firstFocusRequester = submenuFocusRequester
                )
            } else if (opened == GUIDE_INDEX) {
                GuideSettings(epgDiagnostics = epgDiagnostics, onLoadEpgDiagnostics = onLoadEpgDiagnostics, firstFocusRequester = submenuFocusRequester)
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
 * Настройки раздела «Общие»: интервал автоматического обновления телепрограммы.
 */
@Composable
private fun GeneralSettings(
    epgRefreshIntervalHours: Int,
    onEpgRefreshIntervalChange: (Int) -> Unit,
    firstFocusRequester: FocusRequester
) {
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Автообновление телепрограммы",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Как часто скачивать свежий телегид в фоне. Ручное обновление кнопкой «Обновить» доступно всегда.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                0 to "Отключено",
                2 to "2 часа",
                6 to "6 часов",
                8 to "8 часов",
                12 to "12 часов",
                24 to "24 часа"
            ).forEachIndexed { index, (hours, label) ->
                ThemeModeButton(
                    label = label,
                    selected = epgRefreshIntervalHours == hours,
                    onClick = { onEpgRefreshIntervalChange(hours) },
                    modifier = if (index == 0) Modifier.focusRequester(firstFocusRequester) else Modifier
                )
            }
        }
    }
}

@Composable
private fun GuideSettings(
    epgDiagnostics: String,
    onLoadEpgDiagnostics: () -> Unit,
    firstFocusRequester: FocusRequester
): Unit = Column(Modifier.widthIn(max = 560.dp).verticalScroll(rememberScrollState())) {
    Text("Диагностика базы EPG", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = if (epgDiagnostics.isNotBlank()) epgDiagnostics else "Данные ещё не собраны",
        style = MaterialTheme.typography.bodyMedium,
        color = if (epgDiagnostics.isNotBlank()) TextPrimary else TextSecondary
    )
    Spacer(modifier = Modifier.height(10.dp))
    ThemeModeButton(label = "Проверить EPG", selected = false, onClick = onLoadEpgDiagnostics, modifier = Modifier.focusRequester(firstFocusRequester))
}


/**
 * Настройки раздела «Внешний вид»: выбор темы и прозрачность интерфейса.
 */
@Composable
private fun AppearanceSettings(
    settings: ThemeSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onTransparencyChange: (Float) -> Unit,
    tvFontScale: Float,
    onTvFontScaleChange: (Float) -> Unit,
    firstFocusRequester: FocusRequester
) {
    // Локальное значение, чтобы ползунок не «дёргался», пока DataStore сохраняет Float
    var sliderValue by remember(settings.transparency) { mutableStateOf(settings.transparency) }
    val themeRequesters = remember { List(ThemeMode.entries.size) { FocusRequester() } }
    val fontScaleRequesters = remember { List(4) { FocusRequester() } }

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
            ThemeMode.entries.forEachIndexed { index, mode ->
                val effectiveRequester =
                    if (index == 0) firstFocusRequester else themeRequesters[index]
                ThemeModeButton(
                    label = mode.displayName(),
                    selected = settings.themeMode == mode,
                    onClick = {
                        onThemeModeChange(mode)
                        runCatching { effectiveRequester.requestFocus() }
                    },
                    modifier = Modifier.focusRequester(effectiveRequester)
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

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Размер шрифта (ТВ)",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                0.85f to "Мелкий",
                1.0f to "Средний",
                1.15f to "Крупный",
                1.3f to "Очень крупный"
            ).forEachIndexed { index, (scale, label) ->
                ThemeModeButton(
                    label = label,
                    selected = tvFontScale == scale,
                    onClick = {
                        onTvFontScaleChange(scale)
                        runCatching { fontScaleRequesters[index].requestFocus() }
                    },
                    modifier = Modifier.focusRequester(fontScaleRequesters[index])
                )
            }
        }
    }
}

@Composable
private fun ThemeModeButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    // Один тип кнопки всегда: прежняя смена Button <-> OutlinedButton по selected
    // пересоздавала узел фокуса после клика, и фокус улетал в главное меню.
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.onFocusChanged { focused = it.isFocused },
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (focused) WarmOrange.copy(alpha = 0.25f) else Color.Transparent,
            contentColor = when {
                focused -> WarmOrange
                selected -> WarmOrange
                else -> TextSecondary
            }
        ),
        border = BorderStroke(
            if (focused) 2.dp else 1.dp,
            when {
                focused -> WarmOrange
                selected -> WarmOrange
                else -> OutlineSubtle
            }
        )
    ) {
        Text(
            text = label,
            fontWeight = if (focused || selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

private fun ThemeMode.displayName(): String = when (this) {
    ThemeMode.TEAL -> "Бирюзовая"
    ThemeMode.DARK -> "Темная"
    ThemeMode.LIGHT -> "Светлая"
}

@Composable
private fun SettingsItem(
    title: String,
    focusRequester: FocusRequester? = null,
    onKeyEvent: ((KeyEvent) -> Boolean)? = null,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .focusBorder(focused, RoundedCornerShape(12.dp))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .then(if (onKeyEvent != null) Modifier.onPreviewKeyEvent(onKeyEvent) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (focused) WarmOrange else TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}
