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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmOrange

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
private const val ABOUT_INDEX = 8

/**
 * Экран «Настройки» в стиле TiviMate: список разделов, пока с заглушками.
 * «Плейлисты» и «О программе» открывают готовые вкладки приложения.
 */
@Composable
fun SettingsScreen(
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
            Text(
                text = "Раздел в разработке",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }
    }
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
