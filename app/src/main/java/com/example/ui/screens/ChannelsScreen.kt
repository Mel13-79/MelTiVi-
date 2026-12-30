@file:OptIn(ExperimentalFoundationApi::class)

package com.example.ui.screens

import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.ExperimentalFoundationApi

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChannelEntity
import com.example.data.local.ChannelGroupEntity
import com.example.data.local.EpgProgramEntity
import com.example.data.local.PlaylistEntity
import com.example.ui.AppUiMode
import com.example.ui.LocalAppUiMode
import com.example.ui.components.ChannelLogo
import com.example.ui.components.PhoneChannelCard
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.LocalInterfaceTransparency
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.focusBorder
import com.example.ui.theme.WarmOrangeSoft
import com.example.ui.util.RussianFormatters
import com.example.ui.viewmodel.ChannelGroupSection
import com.example.ui.viewmodel.ChannelNowNext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.focus.onFocusChanged

/**
 * Экран каналов и избранного с автоматической адаптацией:
 * — TvUi: Leanback-ряды по группам, верхний превью-блок, D-pad фокус и автофокус последнего канала.
 * — PhoneUi: поиск, вкладки/чипы групп, переключатель «Ряды / Сетка», виртуализованная сетка.
 */
@Composable
fun ChannelsScreen(
    activePlaylist: PlaylistEntity?,
    groups: List<ChannelGroupEntity>,
    filteredChannels: List<ChannelEntity>,
    groupedSections: List<ChannelGroupSection>,
    channelNowNextMap: Map<Long, ChannelNowNext>,
    epgProgramsByChannel: Map<Long, List<EpgProgramEntity>>,
    currentTimeMs: Long,
    lastWatchedChannel: ChannelEntity?,
    selectedGroupId: Long?,
    searchQuery: String,
    showSearchBarInTv: Boolean,
    tvFontScale: Float = 1.0f,
    onSelectGroup: (Long?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onChannelClick: (ChannelEntity, List<ChannelEntity>) -> Unit,
    onToggleFavorite: (ChannelEntity) -> Unit,
    onNavigateToPlaylists: () -> Unit,
    firstContentFocusRequester: FocusRequester? = null,
    onCloseSearchBar: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiMode = LocalAppUiMode.current

    if (activePlaylist == null) {
        EmptyChannelsState(
            title = stringResource(R.string.channels_empty_title),
            subtitle = stringResource(R.string.channels_empty_subtitle),
            buttonText = stringResource(R.string.playlists_title),
            onActionClick = onNavigateToPlaylists,
            modifier = modifier
        )
        return
    }

    if (uiMode == AppUiMode.TvUi) {
        TvChannelsContent(
            activePlaylist = activePlaylist,
            groupedSections = groupedSections,
            filteredChannels = filteredChannels,
            channelNowNextMap = channelNowNextMap,
            epgProgramsByChannel = epgProgramsByChannel,
            currentTimeMs = currentTimeMs,
            lastWatchedChannel = lastWatchedChannel,
            searchQuery = searchQuery,
            showSearchBar = showSearchBarInTv,
            tvFontScale = tvFontScale,
            onCloseSearchBar = onCloseSearchBar,
            onSearchQueryChange = onSearchQueryChange,
            onChannelClick = { ch -> onChannelClick(ch, filteredChannels) },
            onToggleFavorite = onToggleFavorite,
            firstContentFocusRequester = firstContentFocusRequester,
            modifier = modifier
        )
    } else {
        PhoneChannelsContent(
            activePlaylist = activePlaylist,
            groups = groups,
            filteredChannels = filteredChannels,
            groupedSections = groupedSections,
            channelNowNextMap = channelNowNextMap,
            currentTimeMs = currentTimeMs,
            lastWatchedChannel = lastWatchedChannel,
            selectedGroupId = selectedGroupId,
            searchQuery = searchQuery,
            onSelectGroup = onSelectGroup,
            onSearchQueryChange = onSearchQueryChange,
            onChannelClick = { ch -> onChannelClick(ch, filteredChannels) },
            onToggleFavorite = onToggleFavorite,
            onNavigateToPlaylists = onNavigateToPlaylists,
            modifier = modifier
        )
    }
}

/**
 * ТВ-режим (Android TV): макет в стиле TiViMate.
 * Левая часть (~45%): Row[Категории(20%) | Каналы(25%)].
 * Правая часть (~55%): Column[Предпросмотр(25% высоты) | EPG-сетка(75% высоты)].
 */
@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun TvChannelsContent(
    activePlaylist: PlaylistEntity,
    groupedSections: List<ChannelGroupSection>,
    filteredChannels: List<ChannelEntity>,
    channelNowNextMap: Map<Long, ChannelNowNext>,
    epgProgramsByChannel: Map<Long, List<EpgProgramEntity>>,
    currentTimeMs: Long,
    lastWatchedChannel: ChannelEntity?,
    searchQuery: String,
    showSearchBar: Boolean,
    tvFontScale: Float = 1.0f,
    onSearchQueryChange: (String) -> Unit,
    onChannelClick: (ChannelEntity) -> Unit,
    onToggleFavorite: (ChannelEntity) -> Unit,
    firstContentFocusRequester: FocusRequester? = null,
    onCloseSearchBar: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    // Прозрачность только для фоновых панелей, текст и иконки остаются непрозрачными
    val panelAlpha = LocalInterfaceTransparency.current

    // Состояние выбранной категории (по умолчанию первая группа)
    var selectedTvGroupId by rememberSaveable(activePlaylist.id) {
        mutableStateOf(groupedSections.firstOrNull()?.groupId ?: -1L)
    }
    // Индекс фокусированного канала в центральном списке
    var focusedChannelIndex by remember(activePlaylist.id) { mutableStateOf(0) }
    val searchFocusRequester = remember { FocusRequester() }
    val firstCategoryFocusRequester = remember { FocusRequester() }
    // На первом элементе контента висит либо внешний приёмник из меню, либо собственный:
    // два FocusRequester на одном элементе не вешаем
    val firstCategoryRequester = firstCategoryFocusRequester
    // Фокус для сетки EPG: вправо из списка каналов переводит курсор сюда
    val epgFocusRequester = remember { FocusRequester() }
    // Requester'ы каналов по id: из EPG по «влево» возвращаемся на текущий канал
    val channelFocusRequesters = remember(activePlaylist.id) { mutableMapOf<Long, FocusRequester>() }
    val categoryLastItemRequester = remember { FocusRequester() }
    val ownFirstChannelRequester = remember { FocusRequester() }
    val channelFirstItemRequester = firstContentFocusRequester ?: ownFirstChannelRequester
    val channelLastItemRequester = remember { FocusRequester() }
    var categoriesVisible by remember { mutableStateOf(false) }
    val categoryRequesters = remember { mutableMapOf<Long, FocusRequester>() }
    var interactionTick by remember { mutableStateOf(0) }
    // Превью: первое ОК запускает видео в углу, повторное ОК на том же канале открывает плеер
    var previewChannelId by rememberSaveable(activePlaylist.id) { mutableStateOf<Long?>(null) }
    val previewChannel: ChannelEntity? = previewChannelId?.let { pid ->
        filteredChannels.firstOrNull { it.id == pid }
            ?: lastWatchedChannel?.takeIf { it.id == pid }
    }
    // Любой вход в полный плеер запоминает канал: после возврата снова играет превью
    val openPlayer: (ChannelEntity) -> Unit = { ch ->
        previewChannelId = ch.id
        onChannelClick(ch)
    }
    val handleChannelClick: (ChannelEntity) -> Unit = { ch ->
        if (previewChannelId == ch.id) openPlayer(ch) else previewChannelId = ch.id
    }
    val scope = rememberCoroutineScope()
    val categoryListState = rememberLazyListState()
    val channelListState = rememberLazyListState()
    var initialScrollDone by rememberSaveable(activePlaylist.id) { mutableStateOf(false) }
    var initialCategoryFocusDone by rememberSaveable(activePlaylist.id) { mutableStateOf(false) }

    // Если поиск активен — фильтруем каналы во всех группах
    val displaySections = if (searchQuery.isNotBlank()) {
        val filtered = filteredChannels
        if (filtered.isEmpty()) emptyList()
        else listOf(ChannelGroupSection(groupId = -1L, groupName = stringResource(R.string.channels_search_results), channels = filtered))
    } else {
        groupedSections
    }

    // Каналы текущей выбранной группы
    val currentGroupChannels = displaySections
        .firstOrNull { it.groupId == selectedTvGroupId }
        ?.channels
        ?: emptyList()

    // Корректируем индекс при смене группы
    LaunchedEffect(selectedTvGroupId, currentGroupChannels.size) {
        if (focusedChannelIndex >= currentGroupChannels.size) {
            focusedChannelIndex = maxOf(0, currentGroupChannels.size - 1)
        }
    }

    // При открытии фокусируем первую категорию, а не канал
    LaunchedEffect(displaySections, showSearchBar) {
        if (showSearchBar || displaySections.isEmpty() || initialCategoryFocusDone) {
            return@LaunchedEffect
        }
        delay(60)
        runCatching { channelFirstItemRequester.requestFocus() }
        initialCategoryFocusDone = true
    }

    // Back в режиме поиска: родитель гасит поле и возвращает фокус на «Поиск» в меню
    BackHandler(enabled = showSearchBar) { onCloseSearchBar() }

    // Канал для предпросмотра: фокусированный в центральном списке
    val spotlightChannel = currentGroupChannels.getOrNull(focusedChannelIndex)
        ?: lastWatchedChannel
        ?: currentGroupChannels.firstOrNull()

    // Часы, расписание канала и граница «Завтра»
    val clockText = remember(currentTimeMs / 60_000L) {
        java.text.SimpleDateFormat("EEE, d MMM, HH:mm", java.util.Locale("ru"))
            .format(java.util.Date(currentTimeMs))
    }
    val tomorrowStartMs = remember(currentTimeMs / 3_600_000L) {
        java.util.Calendar.getInstance().apply {
            timeInMillis = currentTimeMs
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
            add(java.util.Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
    }
    val scheduleProgs = remember(spotlightChannel?.id, epgProgramsByChannel, currentTimeMs / 60_000L) {
        spotlightChannel
            ?.let { epgProgramsByChannel[it.id] }
            ?.filter { it.endTimeMs > currentTimeMs }
            ?.sortedBy { it.startTimeMs }
            ?.take(40)
            ?: emptyList()
    }

    // Скрыть панель категорий и вернуть фокус в список каналов
    val hideCategories: () -> Unit = {
        categoriesVisible = false
        scope.launch {
            delay(100)
            val target = spotlightChannel?.let { channelFocusRequesters[it.id] } ?: channelFirstItemRequester
            runCatching { target.requestFocus() }
        }
    }
    // Показ категорий: фокус на выбранной категории
    LaunchedEffect(categoriesVisible) {
        if (categoriesVisible) {
            delay(100)
            val idx = displaySections.indexOfFirst { it.groupId == selectedTvGroupId }.coerceAtLeast(0)
            runCatching { categoryListState.scrollToItem(idx) }
            delay(50)
            runCatching { (categoryRequesters[selectedTvGroupId] ?: firstCategoryRequester).requestFocus() }
        }
    }
    // 20 секунд без нажатий при активном превью: полный экран
    LaunchedEffect(previewChannelId, interactionTick) {
        val pc = previewChannel
        if (pc != null && !showSearchBar) {
            delay(20_000L)
            openPlayer(pc)
        }
    }
    BackHandler(enabled = categoriesVisible) { hideCategories() }

    // При первом открытии — ставим фокус на последний просмотренный канал
    LaunchedEffect(groupedSections, lastWatchedChannel?.id, showSearchBar) {
        if (showSearchBar) {
            delay(100)
            runCatching { searchFocusRequester.requestFocus() }
            return@LaunchedEffect
        }
        if (!initialScrollDone && groupedSections.isNotEmpty()) {
            val target = lastWatchedChannel
            if (target != null) {
                val sectionIdx = groupedSections.indexOfFirst { sec ->
                    sec.channels.any { it.id == target.id }
                }
                if (sectionIdx >= 0) {
                    selectedTvGroupId = groupedSections[sectionIdx].groupId
                    val channelIdx = groupedSections[sectionIdx].channels.indexOfFirst { it.id == target.id }
                    if (channelIdx >= 0) {
                        channelListState.scrollToItem(channelIdx)
                        focusedChannelIndex = channelIdx
                    }
                }
            } else {
                focusedChannelIndex = 0
                channelListState.scrollToItem(0)
            }
            initialScrollDone = true
        }
    }

    LaunchedEffect(lastWatchedChannel?.id, showSearchBar, activePlaylist.id) {
        if (showSearchBar) {
            delay(150)
            runCatching { searchFocusRequester.requestFocus() }
            return@LaunchedEffect
        }
        val target = lastWatchedChannel
        if (target == null) {
            delay(100)
            runCatching { channelFirstItemRequester.requestFocus() }
            return@LaunchedEffect
        }
        val sectionIdx = displaySections.indexOfFirst { sec ->
            sec.channels.any { it.id == target.id }
        }
        if (sectionIdx < 0) {
            delay(100)
            runCatching { channelFirstItemRequester.requestFocus() }
            return@LaunchedEffect
        }
        selectedTvGroupId = displaySections[sectionIdx].groupId
        val channelIdx = displaySections[sectionIdx].channels.indexOfFirst { it.id == target.id }
        if (channelIdx < 0) {
            delay(100)
            runCatching { channelFirstItemRequester.requestFocus() }
            return@LaunchedEffect
        }
        focusedChannelIndex = channelIdx
        channelListState.scrollToItem(channelIdx)
        delay(250)
        var retries = 0
        while (retries < 10 && channelFocusRequesters[target.id] == null) {
            delay(50)
            retries += 1
        }
        val channelRequester = channelFocusRequesters[target.id]
        if (channelRequester != null) {
            runCatching { channelRequester.requestFocus() }
        } else {
            runCatching { channelFirstItemRequester.requestFocus() }
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) interactionTick++
                false
            },
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        if (categoriesVisible) {
        var panelHadFocus by remember { mutableStateOf(false) }
        // ========== КАТЕГОРИИ (20%) ==========
        Column(
            modifier = Modifier
                .weight(0.20f)
                .onFocusChanged {
                    if (it.hasFocus) panelHadFocus = true
                    else if (panelHadFocus) { panelHadFocus = false; categoriesVisible = false }
                }
                .fillMaxHeight()
                .background(ObsidianSurface.copy(alpha = panelAlpha))
                // Списки начинаются чуть ниже верхней кромки, а не впритык к ней
                .padding(start = 8.dp, end = 8.dp, top = 56.dp, bottom = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.channels_categories_title),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = WarmOrange,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
            )

            LazyColumn(
                state = categoryListState,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    
            ) {
                itemsIndexed(
                    items = displaySections,
                    key = { _, section -> section.groupId }
                ) { index, section ->
                    val groupFocusRequester = remember { FocusRequester() }
                    val isFirstCategory = index == 0
                    val isLastCategory = index == displaySections.lastIndex
                    val effectiveGroupFocusRequester = when {
                        isFirstCategory -> firstCategoryRequester
                        isLastCategory -> categoryLastItemRequester
                        else -> groupFocusRequester
                    }
                    var isFocused by remember { mutableStateOf(false) }
                    SideEffect { categoryRequesters[section.groupId] = effectiveGroupFocusRequester }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(effectiveGroupFocusRequester)
                            .onFocusChanged {
                                isFocused = it.isFocused
                                if (it.isFocused) selectedTvGroupId = section.groupId
                            }
                            .onPreviewKeyEvent { event ->
                                when {
                                    isLastCategory &&
                                        event.type == KeyEventType.KeyDown &&
                                        event.key == Key.DirectionDown -> {
                                        scope.launch {
                                            categoryListState.animateScrollToItem(0)
                                            runCatching { firstCategoryRequester.requestFocus() }
                                        }
                                        true
                                    }
                                    isFirstCategory &&
                                        event.type == KeyEventType.KeyDown &&
                                        event.key == Key.DirectionUp -> {
                                        scope.launch {
                                            categoryListState.animateScrollToItem(displaySections.lastIndex)
                                            runCatching { categoryLastItemRequester.requestFocus() }
                                        }
                                        true
                                    }
                                    event.type == KeyEventType.KeyDown &&
                                        (event.key == Key.DirectionRight || event.key == Key.DirectionCenter || event.key == Key.Enter) -> {
                                        hideCategories()
                                        true
                                    }
                                    else -> false
                                }
                            }
                            .focusable()
                            .focusProperties { left = FocusRequester.Default }
                            .clip(RoundedCornerShape(6.dp))
                            .focusBorder(isFocused, RoundedCornerShape(6.dp))
                            .testTag("group_item_${section.groupId}"),
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent
                    ) {
                        Text(
                            text = section.groupName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = MaterialTheme.typography.titleSmall.fontSize * tvFontScale * 1.4f,
                                color = if (isFocused) WarmOrange else TextSecondary,
                                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
                        )
                    }
                }
            }
        }

        }

        // ========== КАНАЛЫ (30%) ==========
        Column(
            modifier = Modifier
                .weight(0.34f)
                .fillMaxHeight()
                .background(ObsidianSurface.copy(alpha = panelAlpha))
                // Синхронно с категориями: список каналов тоже опускаем
                .padding(start = 4.dp, end = 8.dp, top = 56.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displaySections.firstOrNull { it.groupId == selectedTvGroupId }?.groupName ?: "",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = WarmOrange,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = stringResource(R.string.playlists_channels_count, currentGroupChannels.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = WarmOrange
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.channels_search_clear)
                                )
                            }
                        }
                    },
                    placeholder = { Text(stringResource(R.string.channels_search_hint)) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmOrange,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedContainerColor = CardSurfaceSemi,
                        unfocusedContainerColor = CardSurfaceSemi
                    ),
                    modifier = Modifier
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) {
                                when (event.key) {
                                    Key.DirectionDown -> {
                                        focusManager.moveFocus(FocusDirection.Down)
                                        true
                                    }
                                    Key.DirectionUp -> {
                                        focusManager.moveFocus(FocusDirection.Up)
                                        true
                                    }
                                    Key.DirectionLeft -> {
                                        // Пустое поле + «Влево»: выход из поиска в меню
                                        if (searchQuery.isEmpty()) {
                                            onCloseSearchBar()
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                    else -> false
                                }
                            } else {
                                false
                            }
                        }
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                        .focusRequester(searchFocusRequester)
                        .testTag("tv_search_input")
                )
            }

            if (currentGroupChannels.isEmpty()) {
                EmptyChannelsState(
                    title = if (searchQuery.isNotBlank()) {
                        stringResource(R.string.channels_search_empty, searchQuery)
                    } else {
                        stringResource(R.string.channels_empty_title)
                    },
                    subtitle = "",
                    buttonText = if (searchQuery.isNotBlank()) stringResource(R.string.channels_search_clear) else null,
                    onActionClick = { onSearchQueryChange("") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(start = 12.dp, end = 12.dp)
                )
            } else {
                LazyColumn(
                    state = channelListState,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        
                ) {
                    items(items = currentGroupChannels, key = { it.id }) { channel ->
                        val index = currentGroupChannels.indexOfFirst { it.id == channel.id }
                        val isFocused = index == focusedChannelIndex
                        val perChannelFocusRequester = remember(channel.id) { FocusRequester() }
                        val isFirstChannel = index == 0
                        val isLastChannel = index == currentGroupChannels.lastIndex
                        val effectiveChannelFocusRequester = when {
                            isFirstChannel -> channelFirstItemRequester
                            isLastChannel -> channelLastItemRequester
                            else -> perChannelFocusRequester
                        }
                        var hasFocus by remember { mutableStateOf(false) }
                                var menuOpen by remember { mutableStateOf(false) }
                                var menuOpenedAt by remember { mutableStateOf(0L) }
                                LaunchedEffect(menuOpen) { if (menuOpen) menuOpenedAt = System.currentTimeMillis() }
                                var holdJob by remember { mutableStateOf<Job?>(null) }
                                var longPressFired by remember { mutableStateOf(false) }

                        // Регистрируем requester канала, чтобы из EPG можно было вернуться влево
                        SideEffect {
                            channelFocusRequesters[channel.id] = effectiveChannelFocusRequester
                        }

                        Box {
                            Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(effectiveChannelFocusRequester)
                                .onFocusChanged {
                                    hasFocus = it.isFocused
                                    // Смена фокуса сразу обновляет превью и сетку EPG справа
                                    if (it.isFocused) focusedChannelIndex = index
                                }
                                .onPreviewKeyEvent { event ->
                                    when {
                                        isLastChannel &&
                                            event.type == KeyEventType.KeyDown &&
                                            event.key == Key.DirectionDown -> {
                                            scope.launch {
                                                focusedChannelIndex = 0
                                                channelListState.animateScrollToItem(0)
                                                runCatching { channelFirstItemRequester.requestFocus() }
                                            }
                                            true
                                        }
                                        isFirstChannel &&
                                            event.type == KeyEventType.KeyDown &&
                                            event.key == Key.DirectionUp -> {
                                            scope.launch {
                                                focusedChannelIndex = currentGroupChannels.lastIndex
                                                channelListState.animateScrollToItem(currentGroupChannels.lastIndex)
                                                runCatching { channelLastItemRequester.requestFocus() }
                                            }
                                            true
                                        }
                                        event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft -> {
                                            categoriesVisible = true
                                            true
                                        }
                                        event.type == KeyEventType.KeyDown &&
    (event.key == Key.DirectionCenter || event.key == Key.Enter) &&
    event.nativeKeyEvent.repeatCount > 0 -> true
event.type == KeyEventType.KeyDown &&
                                            (event.key == Key.DirectionCenter || event.key == Key.Enter) -> {
                                            longPressFired = false
                                            holdJob?.cancel()
                                            holdJob = scope.launch {
                                                delay(600)
                                                longPressFired = true
                                                menuOpen = true
                                            }
                                            true
                                        }
                                        event.type == KeyEventType.KeyUp &&
                                            (event.key == Key.DirectionCenter || event.key == Key.Enter) -> {
                                            holdJob?.cancel()
                                            holdJob = null
                                            if (!longPressFired) handleChannelClick(channel)
                                            longPressFired = false
                                            true
                                        }
                                        else -> false
                                    }
                                }
                                .combinedClickable(
                                    onClick = { handleChannelClick(channel) },
                                    onLongClick = { menuOpen = true }
                                )
                                .focusable()
                                // Вправо — в сетку EPG; влево оставляем свободным,
                                // чтобы можно было вернуться в категории
                                .focusProperties { right = FocusRequester.Cancel }
                                .clip(RoundedCornerShape(6.dp))
                                .focusBorder(hasFocus, RoundedCornerShape(6.dp))
                                .testTag("channel_item_${channel.id}"),
                            shape = RoundedCornerShape(6.dp),
                            color = if (!hasFocus && isFocused) {
                                WarmOrangeSoft.copy(alpha = 0.22f)
                            } else {
                                Color.Transparent
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChannelLogo(
                                    channelName = channel.name,
                                    logoUrl = channel.logoUrl,
                                    cornerRadius = 4.dp,
                                    contentPadding = 2.dp,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
Text(
                                    text = channel.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = MaterialTheme.typography.bodyMedium.fontSize * tvFontScale,
                                        color = if (hasFocus) WarmOrange else TextPrimary,
                                        fontWeight = if (hasFocus) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                )
val nowProg = channelNowNextMap[channel.id]?.current
                                    if (nowProg != null) {
                                        Text(
                                            text = nowProg.title,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (hasFocus) WarmOrange else TextSecondary
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val progSpan = (nowProg.endTimeMs - nowProg.startTimeMs).coerceAtLeast(1L)
                                        val progFrac = ((currentTimeMs - nowProg.startTimeMs).toFloat() / progSpan.toFloat()).coerceIn(0f, 1f)
                                        LinearProgressIndicator(
                                            progress = { progFrac },
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                            color = WarmOrange,
                                            trackColor = OutlineSubtle
                                        )
                                    }
}
                                if (channel.isFavorite) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = stringResource(R.string.channels_remove_favorite),
                                        tint = if (hasFocus) WarmOrange else FavoriteGold,
                                        modifier = Modifier
                                            .padding(start = 4.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                        }
var showInfo by remember { mutableStateOf(false) }
val clipboardMgr = androidx.compose.ui.platform.LocalClipboardManager.current
if (showInfo) {
    AlertDialog(
        onDismissRequest = { showInfo = false },
        title = { Text(channel.name) },
        text = {
            Column {
                Text("Сейчас в эфире: " + (channelNowNextMap[channel.id]?.current?.title ?: "нет данных"))
                Text("tvg-id: " + (channel.tvgId?.takeIf { it.isNotBlank() } ?: "нет"))
                Text("Ссылка: " + channel.streamUrl)
            }
        },
        confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Закрыть") } }
    )
}
                            DropdownMenu(
    expanded = menuOpen,
    onDismissRequest = { menuOpen = false },
    modifier = Modifier.onPreviewKeyEvent { ev ->
        (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter) &&
            System.currentTimeMillis() - menuOpenedAt < 1000L
    }
) {
DropdownMenuItem(text = { Text("Смотреть") }, onClick = { menuOpen = false; openPlayer(channel) })
                                DropdownMenuItem(
                                    text = { Text(if (channel.isFavorite) "Убрать из избранного" else "В избранное") },
                                    onClick = {
                                        menuOpen = false
                                        onToggleFavorite(channel)
                                    }
                                )
                            
DropdownMenuItem(text = { Text("Информация о канале") }, onClick = { menuOpen = false; showInfo = true })
DropdownMenuItem(text = { Text("Копировать ссылку потока") }, onClick = { menuOpen = false; clipboardMgr.setText(androidx.compose.ui.text.AnnotatedString(channel.streamUrl)) })
}
                        }
                    }
                }
            }
        }

        // ========== РАСПИСАНИЕ КАНАЛА (пока категории скрыты) ==========
        if (!categoriesVisible) {
            Column(
                modifier = Modifier
                    .weight(0.26f)
                    .fillMaxHeight()
                    .background(ObsidianBg.copy(alpha = panelAlpha))
                    .padding(start = 8.dp, end = 8.dp, top = 56.dp, bottom = 12.dp)
            ) {
                if (spotlightChannel != null) {
                    Text(
                        text = spotlightChannel.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = WarmOrange,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp, bottom = 10.dp)
                    )
                }
                if (scheduleProgs.isEmpty()) {
                    Text(
                        text = stringResource(R.string.guide_no_programs_for_channel),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        itemsIndexed(items = scheduleProgs, key = { _, p -> p.id }) { idx, prog ->
                            val isNow = prog.startTimeMs <= currentTimeMs && prog.endTimeMs > currentTimeMs
                            val showTomorrow = prog.startTimeMs >= tomorrowStartMs &&
                                (idx == 0 || scheduleProgs[idx - 1].startTimeMs < tomorrowStartMs)
                            Column {
                                if (showTomorrow) {
                                    Text(
                                        text = "Завтра",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontSize = MaterialTheme.typography.titleSmall.fontSize * 1.4f,
                                            color = WarmOrange,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = RussianFormatters.formatShortTime(prog.startTimeMs),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = MaterialTheme.typography.bodyMedium.fontSize * 1.4f,
                                            color = if (isNow) WarmOrange else TextSecondary,
                                            fontWeight = if (isNow) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        modifier = Modifier.width(80.dp)
                                    )
                                    Text(
                                        text = prog.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = MaterialTheme.typography.bodyMedium.fontSize * 1.4f,
                                            color = if (isNow) WarmOrange else TextPrimary,
                                            fontWeight = if (isNow) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ========== ПРАВАЯ ЧАСТЬ: ВИДЕО + КАРТОЧКА ПЕРЕДАЧИ ==========
        Column(
            modifier = Modifier
                .weight(0.40f)
                .fillMaxHeight()
                .background(ObsidianBg.copy(alpha = panelAlpha))
                .padding(start = 8.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
        ) {
            Text(
                text = clockText,
                style = MaterialTheme.typography.titleSmall,
                color = TextSecondary,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(bottom = 8.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                if (previewChannel != null) {
                    TvVideoPreviewCorner(previewChannel.streamUrl)
                } else if (spotlightChannel != null) {
                    TvChannelPreview(
                        channel = spotlightChannel,
                        nowNext = channelNowNextMap[spotlightChannel.id],
                        currentTimeMs = currentTimeMs,
                        isLastWatched = spotlightChannel.id == lastWatchedChannel?.id,
                        onWatchClick = { openPlayer(spotlightChannel) },
                        onToggleFavorite = { onToggleFavorite(spotlightChannel) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(CardSurfaceSemi, RoundedCornerShape(12.dp)),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tv,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.channels_select_channel_preview),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            val cardChannel = previewChannel ?: spotlightChannel
            val cur = cardChannel?.let { channelNowNextMap[it.id]?.current }
            if (cur != null) {
                val minsLeft = ((cur.endTimeMs - currentTimeMs) / 60_000L).coerceAtLeast(0L)
                val curFrac = ((currentTimeMs - cur.startTimeMs).toFloat() /
                    (cur.endTimeMs - cur.startTimeMs).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurfaceSemi,
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = cur.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        val descText = cur.description
                        if (!descText.isNullOrBlank()) {
                            Text(
                                text = descText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 10.dp)
                        ) {
                            Text(
                                text = RussianFormatters.formatShortTime(cur.startTimeMs) + " – " +
                                    RussianFormatters.formatShortTime(cur.endTimeMs),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            LinearProgressIndicator(
                                progress = { curFrac },
                                modifier = Modifier.width(90.dp),
                                color = WarmOrange,
                                trackColor = OutlineSubtle
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "$minsLeft мин",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Сетка телепрограмм под превью в стиле TiViMate: под общей шкалой времени идёт
 * вертикальный список ВСЕХ каналов категории, у каждого — своя дорожка передач.
 */
@Composable
private fun TvChannelEpgGrid(
    channels: List<ChannelEntity>,
    epgProgramsByChannel: Map<Long, List<EpgProgramEntity>>,
    spotlightChannelId: Long?,
    currentTimeMs: Long,
    focusRequester: FocusRequester,
    channelRequesterFor: (Long) -> FocusRequester?,
    onProgramClick: (ChannelEntity, EpgProgramEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val panelAlpha = LocalInterfaceTransparency.current
    // Окно сетки: от начала текущего часа, 6 слотов по 30 минут = 3 часа
    val windowStart = (currentTimeMs / HOUR_MS) * HOUR_MS
    val windowSpanMs = EPG_SLOT_COUNT.toLong() * EPG_SLOT_MINUTES * MINUTE_MS
    val windowEnd = windowStart + windowSpanMs
    val listState = rememberLazyListState()

    // Держим выделенный канал в зоне видимости сетки
    val spotlightIndex = channels.indexOfFirst { it.id == spotlightChannelId }
    LaunchedEffect(spotlightChannelId, channels.size) {
        if (spotlightIndex >= 0) {
            runCatching { listState.scrollToItem(spotlightIndex) }
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CardSurfaceSemi)
    ) {
        // --- Шкала времени: подписи каждые 30 минут, со сдвигом под колонку каналов ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface.copy(alpha = panelAlpha))
        ) {
            Spacer(modifier = Modifier.width(EpgChannelColWidth))
            repeat(EPG_SLOT_COUNT) { i ->
                Text(
                    text = RussianFormatters.formatShortTime(
                        windowStart + i.toLong() * EPG_SLOT_MINUTES * MINUTE_MS
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == 0) WarmOrange else TextMuted,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 6.dp, top = 6.dp, bottom = 6.dp)
                )
            }
        }

        if (channels.isEmpty()) {
            EpgGridEmpty(
                text = stringResource(R.string.channels_select_channel_preview),
                focusRequester = focusRequester,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(items = channels, key = { it.id }) { channel ->
                    val isSpotlight = channel.id == spotlightChannelId
                    val channelPrograms = remember(
                        epgProgramsByChannel[channel.id],
                        windowStart,
                        windowEnd
                    ) {
                        epgProgramsByChannel[channel.id]
                            ?.filter { it.endTimeMs > windowStart && it.startTimeMs < windowEnd }
                            ?.sortedBy { it.startTimeMs }
                            ?: emptyList()
                    }

                    EpgChannelRow(
                        channel = channel,
                        programs = channelPrograms,
                        isSpotlight = isSpotlight,
                        windowStart = windowStart,
                        windowSpanMs = windowSpanMs,
                        currentTimeMs = currentTimeMs,
                        // Из списка каналов «вправо» ведёт в передачу выделенного канала
                        entryFocusRequester = if (isSpotlight) focusRequester else null,
                        leftFocusRequester = channelRequesterFor(channel.id),
                        onProgramClick = { program -> onProgramClick(channel, program) }
                    )
                    HorizontalDivider(color = OutlineSubtle.copy(alpha = 0.45f), thickness = 1.dp)
                }
            }
        }
    }
}

/** Строка сетки: название канала слева и дорожка его передач справа. */
@Composable
private fun EpgChannelRow(
    channel: ChannelEntity,
    programs: List<EpgProgramEntity>,
    isSpotlight: Boolean,
    windowStart: Long,
    windowSpanMs: Long,
    currentTimeMs: Long,
    entryFocusRequester: FocusRequester?,
    leftFocusRequester: FocusRequester?,
    onProgramClick: (EpgProgramEntity) -> Unit
) {
    // Если у выделенного канала передач нет, вход справа держим на самой строке,
    // иначе epgFocusRequester ни к чему не привязан и переход «вправо» ломается.
    val rowEntryRequester = if (programs.isEmpty()) entryFocusRequester else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isSpotlight) EpgRowHeight * 2 else EpgRowHeight)
            .then(
                if (rowEntryRequester != null) {
                    Modifier
                        .focusRequester(rowEntryRequester)
                        .focusable()
                        .focusProperties {
                            if (leftFocusRequester != null) left = leftFocusRequester
                        }
                } else {
                    Modifier
                }
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .width(EpgChannelColWidth)
                .fillMaxHeight()
                .padding(start = 6.dp, end = 6.dp)
        ) {
            ChannelLogo(
                channelName = channel.name,
                logoUrl = channel.logoUrl,
                cornerRadius = 6.dp,
                contentPadding = 3.dp,
                modifier = Modifier.size(if (isSpotlight) 36.dp else 26.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = channel.name,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (isSpotlight) WarmOrange else TextSecondary,
                    fontWeight = if (isSpotlight) FontWeight.Bold else FontWeight.Normal
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(OutlineSubtle)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            if (programs.isEmpty()) {
                Text(
                    text = stringResource(R.string.guide_no_programs_for_channel),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                )
            } else {
                EpgTimelineRow(
                    programs = programs,
                    windowStart = windowStart,
                    windowSpanMs = windowSpanMs,
                    currentTimeMs = currentTimeMs,
                    entryFocusRequester = entryFocusRequester,
                    leftFocusRequester = leftFocusRequester,
                    onProgramClick = onProgramClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(top = 3.dp, bottom = 3.dp)
                )
            }
        }
    }
}

/**
 * Передачи одного канала, разложенные по горизонтальной оси времени окна сетки.
 * Ширина блока пропорциональна длительности передачи.
 */
@Composable
private fun EpgTimelineRow(
    programs: List<EpgProgramEntity>,
    windowStart: Long,
    windowSpanMs: Long,
    currentTimeMs: Long,
    entryFocusRequester: FocusRequester?,
    leftFocusRequester: FocusRequester?,
    onProgramClick: (EpgProgramEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val spanDp = maxWidth
        val nowFraction =
            ((currentTimeMs - windowStart).toFloat() / windowSpanMs.toFloat()).coerceIn(0f, 1f)
        val windowEnd = windowStart + windowSpanMs

        programs.forEachIndexed { index, program ->
            val clippedStart = maxOf(program.startTimeMs, windowStart)
            val clippedEnd = minOf(program.endTimeMs, windowEnd)
            if (clippedEnd <= clippedStart) return@forEachIndexed

            val startFraction = (clippedStart - windowStart).toFloat() / windowSpanMs.toFloat()
            val widthFraction = (clippedEnd - clippedStart).toFloat() / windowSpanMs.toFloat()

            val isNow = program.startTimeMs <= currentTimeMs && program.endTimeMs > currentTimeMs
            val isPast = program.endTimeMs <= currentTimeMs
            var focused by remember(program.id) { mutableStateOf(false) }
            val programFocusRequester = remember(program.id) { FocusRequester() }
            // Первая передача выделенного канала принимает фокус при входе справа
            val requester = if (index == 0 && entryFocusRequester != null) {
                entryFocusRequester
            } else {
                programFocusRequester
            }

            Surface(
                onClick = { onProgramClick(program) },
                shape = RoundedCornerShape(6.dp),
                color = when {
                    focused -> WarmOrange.copy(alpha = 0.2f)
                    isNow -> WarmOrangeSoft.copy(alpha = 0.32f)
                    else -> ObsidianSurface.copy(alpha = 0.6f)
                },
                border = when {
                    focused -> BorderStroke(2.dp, WarmOrange)
                    isNow -> BorderStroke(1.dp, WarmOrange.copy(alpha = 0.55f))
                    else -> null
                },
                modifier = Modifier
                    .offset(x = spanDp * startFraction)
                    // Короткая передача не должна схлопнуться в ноль
                    .width(((spanDp * widthFraction) - 2.dp).coerceAtLeast(2.dp))
                    .fillMaxHeight()
                    .focusRequester(requester)
                    .onFocusChanged { focused = it.isFocused }
                    .focusProperties {
                        if (leftFocusRequester != null) left = leftFocusRequester
                    }
                    .testTag("epg_program_${program.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Text(
                        text = RussianFormatters.formatShortTime(program.startTimeMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmOrange,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = program.title,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = when {
                                focused -> WarmOrange
                                isPast -> TextMuted
                                else -> TextPrimary
                            },
                            fontWeight = if (isNow) FontWeight.Bold else FontWeight.Normal
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // --- Вертикальная линия текущего времени ---
        Box(
            modifier = Modifier
                .offset(x = spanDp * nowFraction)
                .width(2.dp)
                .fillMaxHeight()
                .background(WarmOrange.copy(alpha = 0.9f))
        )
    }
}

/** Заглушка внутри сетки EPG; принимает фокус, чтобы вправо из каналов работало. */
@Composable
private fun EpgGridEmpty(
    text: String,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    leftFocusRequester: FocusRequester? = null
) {
    Box(
        modifier = modifier
            .focusRequester(focusRequester)
            .focusable()
            .focusProperties {
                if (leftFocusRequester != null) left = leftFocusRequester
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp)
        )
    }
}

/** Колонка названий каналов внутри сетки EPG. */
private val EpgChannelColWidth = 108.dp

/** Высота одной строки-канала в сетке EPG. */
private val EpgRowHeight = 46.dp

/** Длительность одного слота шкалы времени, минут. */
private const val EPG_SLOT_MINUTES = 30
private const val EPG_SLOT_COUNT = 6
private const val MINUTE_MS = 60_000L
private const val HOUR_MS = 3_600_000L

/** Фон карточки с учётом настройки прозрачности интерфейса. */
private val CardSurfaceSemi: Color
    @Composable @ReadOnlyComposable
    get() = CardSurface.copy(alpha = LocalInterfaceTransparency.current)

@Composable
private fun TvChannelPreview(
    channel: ChannelEntity,
    nowNext: ChannelNowNext?,
    currentTimeMs: Long,
    isLastWatched: Boolean,
    onWatchClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        WarmOrangeSoft.copy(alpha = 0.15f),
                        CardSurfaceSemi,
                        ObsidianSurface.copy(alpha = LocalInterfaceTransparency.current)
                    )
                )
            ),
        shape = RoundedCornerShape(12.dp),
        color = CardSurfaceSemi,
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        ChannelLogo(
                            channelName = channel.name,
                            logoUrl = channel.logoUrl,
                            cornerRadius = 10.dp,
                            contentPadding = 6.dp,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = channel.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isLastWatched) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(WarmOrange)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.channels_last_watched_badge),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = ObsidianBg,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = channel.groupName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (channel.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(
                                    if (channel.isFavorite) R.string.channels_remove_favorite
                                    else R.string.channels_add_favorite
                                ),
                                tint = if (channel.isFavorite) FavoriteGold else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Button(
                            onClick = onWatchClick,
                            contentPadding = PaddingValues(start = 12.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmOrange,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.channels_watch_action),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Название текущей передачи и время её показа
                val current = nowNext?.current
                if (current != null) {
                    Column {
                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${RussianFormatters.formatShortTime(current.startTimeMs)} – " +
                                RussianFormatters.formatShortTime(current.endTimeMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmAmber
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val duration = (current.endTimeMs - current.startTimeMs).coerceAtLeast(1L)
                        val progress = ((currentTimeMs - current.startTimeMs).toFloat() /
                            duration.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            color = WarmOrange,
                            trackColor = OutlineSubtle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                        val description = current.description?.takeIf { it.isNotBlank() }
                        if (description != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.guide_no_programs_for_channel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}



/**
 * Телефонный тач-режим: строка поиска, чипы групп, быстрый запуск последнего канала и сетка/ряды каналов.
 */
@Composable
private fun PhoneChannelsContent(
    activePlaylist: PlaylistEntity,
    groups: List<ChannelGroupEntity>,
    filteredChannels: List<ChannelEntity>,
    groupedSections: List<ChannelGroupSection>,
    channelNowNextMap: Map<Long, ChannelNowNext>,
    currentTimeMs: Long,
    lastWatchedChannel: ChannelEntity?,
    selectedGroupId: Long?,
    searchQuery: String,
    onSelectGroup: (Long?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onChannelClick: (ChannelEntity) -> Unit,
    onToggleFavorite: (ChannelEntity) -> Unit,
    onNavigateToPlaylists: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var showRowsMode by rememberSaveable { mutableStateOf(false) }
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    var hasScrolledToLast by rememberSaveable(activePlaylist.id) { mutableStateOf(false) }

    // При старте на сохранённом плейлисте прокручиваем к последнему открытому каналу
    LaunchedEffect(filteredChannels, lastWatchedChannel?.id, showRowsMode) {
        if (!hasScrolledToLast && lastWatchedChannel != null) {
            if (!showRowsMode) {
                val idx = filteredChannels.indexOfFirst { it.id == lastWatchedChannel.id }
                if (idx >= 0) {
                    gridState.scrollToItem(idx)
                    hasScrolledToLast = true
                }
            } else {
                val secIdx = groupedSections.indexOfFirst { sec ->
                    sec.channels.any { it.id == lastWatchedChannel.id }
                }
                if (secIdx >= 0) {
                    listState.scrollToItem(secIdx)
                    hasScrolledToLast = true
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        // Шапка с названием активного плейлиста и переключателем вида (Сетка / Ряды)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.channels_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onNavigateToPlaylists)
                        .padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlaylistPlay,
                        contentDescription = null,
                        tint = WarmOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${activePlaylist.name} · ${
                            stringResource(R.string.playlists_channels_count, activePlaylist.channelCount)
                        }",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (selectedGroupId == null && searchQuery.isBlank()) {
                IconButton(
                    onClick = { showRowsMode = !showRowsMode },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_channels_view_mode")
                ) {
                    Icon(
                        imageVector = if (showRowsMode) Icons.Filled.GridView else Icons.Filled.ViewStream,
                        contentDescription = stringResource(
                            if (showRowsMode) R.string.channels_view_grid else R.string.channels_view_rows
                        ),
                        tint = WarmOrange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Поле поиска по названию канала
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = WarmOrange
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.channels_search_clear),
                            tint = TextSecondary
                        )
                    }
                }
            },
            placeholder = { Text(stringResource(R.string.channels_search_hint)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WarmOrange,
                unfocusedBorderColor = OutlineSubtle,
                focusedContainerColor = CardSurfaceSemi,
                unfocusedContainerColor = CardSurfaceSemi
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("phone_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Вкладки/чипы групп
        if (groups.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "all_groups") {
                    FilterChip(
                        selected = selectedGroupId == null,
                        onClick = { onSelectGroup(null) },
                        label = { Text(stringResource(R.string.channels_all_groups)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmOrange,
                            selectedLabelColor = ObsidianBg,
                            containerColor = CardSurfaceSemi,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedGroupId == null,
                            borderColor = OutlineSubtle
                        ),
                        modifier = Modifier.testTag("group_chip_all")
                    )
                }
                items(
                    items = groups,
                    key = { it.id }
                ) { group ->
                    val isSelected = selectedGroupId == group.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectGroup(group.id) },
                        label = {
                            Text("${group.name} (${RussianFormatters.formatNumber(group.channelCount)})")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmOrange,
                            selectedLabelColor = ObsidianBg,
                            containerColor = CardSurfaceSemi,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = OutlineSubtle
                        ),
                        modifier = Modifier.testTag("group_chip_${group.id}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Плашка «Продолжить просмотр» для последнего открытого канала
        if (lastWatchedChannel != null && searchQuery.isBlank()) {
            Surface(
                onClick = { onChannelClick(lastWatchedChannel) },
                shape = RoundedCornerShape(14.dp),
                color = CardSurfaceElevated.copy(alpha = LocalInterfaceTransparency.current),
                border = BorderStroke(1.dp, WarmOrange.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("continue_watching_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        ChannelLogo(
                            channelName = lastWatchedChannel.name,
                            logoUrl = lastWatchedChannel.logoUrl,
                            cornerRadius = 8.dp,
                            contentPadding = 4.dp,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.channels_continue_watching, lastWatchedChannel.name),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val lastNowNext = channelNowNextMap[lastWatchedChannel.id]
                            if (lastNowNext?.current != null) {
                                Text(
                                    text = stringResource(R.string.channels_now_playing, lastNowNext.current.title),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmOrange,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = lastWatchedChannel.groupName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmOrange
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.channels_watch_action),
                        tint = WarmOrange,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (filteredChannels.isEmpty()) {
            EmptyChannelsState(
                title = if (searchQuery.isNotBlank()) {
                    stringResource(R.string.channels_search_empty, searchQuery)
                } else {
                    stringResource(R.string.channels_empty_title)
                },
                subtitle = "",
                buttonText = if (searchQuery.isNotBlank()) stringResource(R.string.channels_search_clear) else null,
                onActionClick = { onSearchQueryChange("") }
            )
        } else if (showRowsMode && selectedGroupId == null && searchQuery.isBlank()) {
            // Режим горизонтальных рядов по группам на телефоне
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = groupedSections,
                    key = { it.groupId }
                ) { section ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = section.groupName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = RussianFormatters.formatNumber(section.channels.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmOrange
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = section.channels,
                                key = { it.id }
                            ) { channel ->
                                PhoneChannelCard(
                                    channel = channel,
                                    isLastWatched = channel.id == lastWatchedChannel?.id,
                                    nowNext = channelNowNextMap[channel.id],
                                    currentTimeMs = currentTimeMs,
                                    onClick = { onChannelClick(channel) },
                                    onToggleFavorite = { onToggleFavorite(channel) },
                                    modifier = Modifier.width(164.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Виртуализованная сетка каналов (рассчитана на тысячи позиций)
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(minSize = 154.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = filteredChannels,
                    key = { it.id }
                ) { channel ->
                    PhoneChannelCard(
                        channel = channel,
                        isLastWatched = channel.id == lastWatchedChannel?.id,
                        nowNext = channelNowNextMap[channel.id],
                        currentTimeMs = currentTimeMs,
                        onClick = { onChannelClick(channel) },
                        onToggleFavorite = { onToggleFavorite(channel) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyChannelsState(
    title: String,
    subtitle: String,
    buttonText: String?,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconIsStar: Boolean = false
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(0.85f)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(WarmOrangeSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (iconIsStar) Icons.Filled.Star else Icons.Filled.Tv,
                    contentDescription = null,
                    tint = if (iconIsStar) FavoriteGold else WarmOrange,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
            if (buttonText != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmOrange,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(buttonText, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
