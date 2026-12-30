package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.local.ChannelEntity
import com.example.data.local.PlaylistEntity
import com.example.ui.components.PlaylistSettingsDialog
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.AboutScreen
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TvGuideScreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalInterfaceTransparency
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.meltiviBackdrop
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.focusBorder
import com.example.ui.theme.WarmOrangeSoft
import com.example.ui.viewmodel.MelTiViViewModel
import kotlinx.serialization.Serializable

@Serializable
private object SplashRoute

@Serializable
private object MainRoute

@Serializable
private object PlayerRoute

private enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.nav_home, Icons.Filled.Tv, Icons.Outlined.Tv, "nav_home"),
    MOVIES(R.string.nav_movies, Icons.Filled.Movie, Icons.Outlined.Movie, "nav_movies"),
    SERIES(R.string.nav_series, Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_series"),
    PLAYLISTS(R.string.nav_playlists, Icons.Filled.PlaylistPlay, Icons.Outlined.PlaylistPlay, "nav_playlists"),
    GUIDE(R.string.nav_guide, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_guide"),
    SETTINGS(R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings"),
    ABOUT(R.string.nav_about, Icons.Filled.Info, Icons.Outlined.Info, "nav_about")
}

/** Какой пункт меню подсвечивать: скрытые вкладки относятся к «Настройкам». */
private fun MainTab.menuTab(): MainTab = when (this) {
    MainTab.GUIDE, MainTab.PLAYLISTS, MainTab.ABOUT -> MainTab.SETTINGS
    else -> this
}

/**
 * Корневой навигационный контейнер MelTiVi, объединяющий общий ViewModel,
 * вкладку «Телегид» и два режима UI (TvUi / PhoneUi).
 */
@Composable
fun MelTiViApp(
    uiMode: AppUiMode,
    viewModel: MelTiViViewModel = viewModel()
) {
    val navController = rememberNavController()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val activePlaylist by viewModel.activePlaylist.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val allChannels by viewModel.allChannels.collectAsStateWithLifecycle()

    val guideChannels = remember(allChannels, groups) {
        val hiddenGroupIds = groups.filter { !it.isVisible }.map { it.id }.toSet()
        allChannels.filter { it.groupId !in hiddenGroupIds }
    }
    val filteredChannels by viewModel.filteredChannels.collectAsStateWithLifecycle()
    val groupedSections by viewModel.groupedSections.collectAsStateWithLifecycle()
    val epgProgramsByChannel by viewModel.epgProgramsByChannel.collectAsStateWithLifecycle()
    val epgSizeText by viewModel.epgSizeText.collectAsStateWithLifecycle()
    val channelNowNextMap by viewModel.channelNowNextMap.collectAsStateWithLifecycle()
    val currentTimeMs by viewModel.currentTimeMs.collectAsStateWithLifecycle()
    val lastWatchedChannel by viewModel.lastWatchedChannel.collectAsStateWithLifecycle()
    val selectedGroupId by viewModel.selectedGroupId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isAddingPlaylist by viewModel.isAddingPlaylist.collectAsStateWithLifecycle()
    val refreshingPlaylistId by viewModel.refreshingPlaylistId.collectAsStateWithLifecycle()
    val isRefreshingEpg by viewModel.isRefreshingEpg.collectAsStateWithLifecycle()
    val epgLoadProgress by viewModel.epgLoadProgress.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val infoMessage by viewModel.infoMessage.collectAsStateWithLifecycle()
    val currentPlayingChannel by viewModel.currentPlayingChannel.collectAsStateWithLifecycle()
    val themeSettings by viewModel.themeSettings.collectAsStateWithLifecycle()
    val epgRefreshIntervalHours by viewModel.epgRefreshIntervalHours.collectAsStateWithLifecycle()
    val tvFontScale by viewModel.tvFontScale.collectAsStateWithLifecycle()
    val epgDiagnostics by viewModel.epgDiagnostics.collectAsStateWithLifecycle()

    CompositionLocalProvider(
        LocalAppUiMode provides uiMode,
        LocalInterfaceTransparency provides themeSettings.transparency
    ) {
        var playerOpen by remember { mutableStateOf(false) }

        NavHost(
            navController = navController,
            startDestination = SplashRoute
        ) {
            composable<SplashRoute> {
                SplashScreen(
                    onFinished = {
                        navController.navigate(MainRoute) {
                            popUpTo(SplashRoute) { inclusive = true }
                        }
                    }
                )
            }

            composable<MainRoute> {
                val snackbarHostState = remember { SnackbarHostState() }
                var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
                var settingsIndex by rememberSaveable { mutableIntStateOf(-1) }
                var initialTabResolved by rememberSaveable { mutableStateOf(false) }
                var settingsTargetPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }
                var showSearchInTv by remember { mutableStateOf(false) }
                val searchMenuFocusRequester = remember { FocusRequester() }

                // Если сохранённых плейлистов ещё нет, открываем сразу вкладку «Плейлисты»
                LaunchedEffect(playlists) {
                    if (!initialTabResolved) {
                        if (playlists.isEmpty()) {
                            selectedTab = MainTab.PLAYLISTS
                        } else {
                            selectedTab = MainTab.HOME
                            initialTabResolved = true
                        }
                    }
                }

                // Показываем уведомления и ошибки загрузки
                LaunchedEffect(infoMessage) {
                    infoMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearInfo()
                    }
                }
                LaunchedEffect(errorMessage, selectedTab) {
                    if (errorMessage != null && !isAddingPlaylist) {
                        snackbarHostState.showSnackbar(errorMessage!!)
                        viewModel.clearError()
                    }
                }

                // Нажатие Back на второстепенных вкладках возвращает на «Общие»
                BackHandler(enabled = selectedTab != MainTab.HOME && playlists.isNotEmpty() && !playerOpen) {
                    selectedTab = if (selectedTab == MainTab.GUIDE || selectedTab == MainTab.PLAYLISTS || selectedTab == MainTab.ABOUT) MainTab.SETTINGS else MainTab.HOME
                }

                val openChannelInPlayer: (ChannelEntity, List<ChannelEntity>) -> Unit = { ch, queue ->
                    viewModel.openChannel(ch, queue)
                    navController.navigate(PlayerRoute)
                }

                // Первый элемент контента: экран сам вешает этот приёмник на свой первый элемент,
                // чтобы «вправо» из меню попадало предсказуемо
                val contentFocusRequester = remember { FocusRequester() }

                val renderMainContent: @Composable () -> Unit = {
                    when (selectedTab) {
                        MainTab.HOME -> {
                            ChannelsScreen(
                                activePlaylist = activePlaylist,
                                groups = groups,
                                filteredChannels = filteredChannels,
                                groupedSections = groupedSections,
                                channelNowNextMap = channelNowNextMap,
                                epgProgramsByChannel = epgProgramsByChannel,
                                currentTimeMs = currentTimeMs,
                                lastWatchedChannel = lastWatchedChannel,
                                selectedGroupId = selectedGroupId,
                                searchQuery = searchQuery,
                                showSearchBarInTv = showSearchInTv,
                                tvFontScale = tvFontScale,
                                onCloseSearchBar = {
                                    showSearchInTv = false
                                    runCatching { searchMenuFocusRequester.requestFocus() }
                                },
                                onSelectGroup = viewModel::selectGroup,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onChannelClick = openChannelInPlayer,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onNavigateToPlaylists = { selectedTab = MainTab.PLAYLISTS },
                                firstContentFocusRequester = contentFocusRequester
                            )
                        }
                        MainTab.GUIDE -> {
                            TvGuideScreen(
                                activePlaylist = activePlaylist,
                                channels = guideChannels,
                                epgProgramsByChannel = epgProgramsByChannel,
                                currentTimeMs = currentTimeMs,
                                isRefreshingEpg = isRefreshingEpg,
                                epgLoadProgress = epgLoadProgress,
                                epgUpdatedAt = activePlaylist?.epgUpdatedAt,
                                epgSizeText = epgSizeText,
                                onRefreshEpg = { viewModel.refreshEpg() },
                                onOpenPlaylistSettings = { playlist ->
                                    settingsTargetPlaylist = playlist
                                },
                                onNavigateToPlaylists = { selectedTab = MainTab.PLAYLISTS },
                                firstContentFocusRequester = contentFocusRequester,
                                onWatchChannel = { channel ->
                                    openChannelInPlayer(channel, guideChannels)
                                },
                                onToggleFavorite = viewModel::toggleFavorite
                            )
                        }
                        MainTab.PLAYLISTS -> {
                            PlaylistsScreen(
                                playlists = playlists,
                                activePlaylistId = activePlaylist?.id,
                                isAddingPlaylist = isAddingPlaylist,
                                refreshingPlaylistId = refreshingPlaylistId,
                                errorMessage = errorMessage,
                                onAddPlaylist = { name, url, epgUrl, onSuccess ->
                                    viewModel.addPlaylist(name, url, epgUrl) {
                                        onSuccess()
                                        selectedTab = MainTab.HOME
                                    }
                                },
                                onSelectPlaylist = { id ->
                                    viewModel.selectPlaylist(id)
                                    selectedTab = MainTab.HOME
                                },
                                onRefreshPlaylist = viewModel::refreshPlaylist,
                                onUpdatePlaylistSettings = { id, name, url, epgUrl, loadEpgNow, onSuccess ->
                                    viewModel.updatePlaylistSettings(id, name, url, epgUrl, loadEpgNow, onSuccess)
                                },
                                onDeletePlaylist = viewModel::deletePlaylist,
                                onClearError = viewModel::clearError,
                                groups = groups,
                                onToggleGroupVisible = { id, visible -> viewModel.setGroupVisible(id, visible) },
                                firstContentFocusRequester = contentFocusRequester
                            )
                        }
                        MainTab.MOVIES, MainTab.SERIES -> {
                            Text(
                                text = stringResource(selectedTab.labelRes) + ": раздел в разработке",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp)
                            )
                        }
                        MainTab.SETTINGS -> {
                            SettingsScreen(
                                themeSettings = themeSettings,
                                onThemeModeChange = viewModel::updateThemeMode,
                                onTransparencyChange = viewModel::updateTransparency,
                                epgRefreshIntervalHours = epgRefreshIntervalHours,
                                onEpgRefreshIntervalChange = viewModel::updateEpgRefreshIntervalHours,
                                epgDiagnostics = epgDiagnostics,
                                onLoadEpgDiagnostics = { viewModel.loadEpgDiagnostics() },
                                tvFontScale = tvFontScale,
                                onTvFontScaleChange = viewModel::updateTvFontScale,
                                onOpenPlaylists = { selectedTab = MainTab.PLAYLISTS },
                                onOpenGuide = { selectedTab = MainTab.GUIDE },
                                lastIndex = settingsIndex,
                                onLastIndexChange = { settingsIndex = it },
                                onOpenAbout = { selectedTab = MainTab.ABOUT },
                                firstContentFocusRequester = contentFocusRequester,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        MainTab.ABOUT -> {
                            AboutScreen(
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                if (uiMode == AppUiMode.TvUi) {
                    // ТВ-режим: левая боковая панель навигации (Leanback-стиль)
                    val menuRequesters = remember {
                        mapOf(
                            MainTab.HOME to FocusRequester(),
                            MainTab.MOVIES to FocusRequester(),
                            MainTab.SERIES to FocusRequester(),
                            MainTab.SETTINGS to FocusRequester()
                        )
                    }
                    var menuHasFocus by remember { mutableStateOf(false) }
                    // Back из содержимого возвращает курсор в левое меню на пункт текущего раздела
                    BackHandler(enabled = !menuHasFocus && selectedTab.menuTab() == selectedTab && !playerOpen) {
                        runCatching { menuRequesters[selectedTab.menuTab()]?.requestFocus() }
                    }
                    Scaffold(
                        // Полупрозрачный фон темы: под ним чёрное окно Activity, поэтому артефактов нет.
                        // contentColor задан явно: для цвета с alpha M3 не находит пару в схеме
                        // и берёт LocalContentColor, а он по умолчанию чёрный.
                        containerColor = ObsidianBg.copy(alpha = themeSettings.transparency),
                        contentColor = TextPrimary,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = CardSurface,
                                    contentColor = TextPrimary,
                                    actionColor = WarmOrange
                                )
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .meltiviBackdrop(alpha = themeSettings.transparency)
                                .padding(innerPadding)
                        ) {
                            TvNavigationRail(
                                selectedTab = selectedTab,
                                transparency = themeSettings.transparency,
                                contentFocusRequester = contentFocusRequester,
                                searchMenuFocusRequester = searchMenuFocusRequester,
                                onShowSearchBarChange = { showSearchInTv = it },
                                onTabSelected = { tab ->
                                    settingsIndex = -1
                                    selectedTab = tab
                                },
                                requesters = menuRequesters,
                                onMenuFocusChange = { menuHasFocus = it },
                                menuHasFocus = menuHasFocus
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                renderMainContent()
                            }
                        }
                    }
                } else {
                    // Телефонный режим: нижняя панель навигации Material 3
                    val phoneTabs = listOf(MainTab.HOME, MainTab.MOVIES, MainTab.SERIES, MainTab.SETTINGS)
                    Scaffold(
                        // Полупрозрачный фон темы: под ним чёрное окно Activity, поэтому артефактов нет.
                        // contentColor задан явно: для цвета с alpha M3 не находит пару в схеме
                        // и берёт LocalContentColor, а он по умолчанию чёрный.
                        containerColor = ObsidianBg.copy(alpha = themeSettings.transparency),
                        contentColor = TextPrimary,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = CardSurface,
                                    contentColor = TextPrimary,
                                    actionColor = WarmOrange
                                )
                            }
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = ObsidianSurface.copy(alpha = themeSettings.transparency),
                                tonalElevation = 4.dp
                            ) {
                                phoneTabs.forEach { tab ->
                                    val isSelected = selectedTab.menuTab() == tab
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { selectedTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = WarmOrange,
                                            selectedTextColor = WarmOrange,
                                            indicatorColor = WarmOrangeSoft,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .meltiviBackdrop(alpha = themeSettings.transparency)
                                .padding(innerPadding)
                        ) {
                            renderMainContent()
                        }
                    }
                }

                // Диалог настройки XMLTV-ссылки, открытый прямо из экрана «Телегид»
                settingsTargetPlaylist?.let { target ->
                    PlaylistSettingsDialog(
                        playlist = target,
                        onDismiss = { settingsTargetPlaylist = null },
                        onSave = { newName, newUrl, newEpgUrl, loadEpgNow ->
                            viewModel.updatePlaylistSettings(
                                playlistId = target.id,
                                name = newName,
                                url = newUrl,
                                epgUrl = newEpgUrl,
                                loadEpgNow = loadEpgNow
                            ) {
                                settingsTargetPlaylist = null
                            }
                        }
                    )
                }
            }

            composable<PlayerRoute> {
                val activeChannel = currentPlayingChannel
                DisposableEffect(activeChannel) {
                    playerOpen = activeChannel != null
                    onDispose { playerOpen = false }
                }
                if (activeChannel != null) {
                    PlayerScreen(
                        channel = activeChannel,
                        nowNext = channelNowNextMap[activeChannel.id],
                        currentTimeMs = currentTimeMs,
                        onSwitchChannel = { delta -> viewModel.switchChannelRelative(delta) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                }
            }
        }
    }
}

@Composable
private fun TvNavigationRail(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    requesters: Map<MainTab, FocusRequester>,
    onMenuFocusChange: (Boolean) -> Unit,
    menuHasFocus: Boolean,
    searchMenuFocusRequester: FocusRequester,
    transparency: Float = 1f,
    contentFocusRequester: FocusRequester? = null,
    onShowSearchBarChange: (Boolean) -> Unit = {}
) {
    val current = selectedTab.menuTab()
    val firstItemRequester = searchMenuFocusRequester
    val lastItemRequester = requesters[MainTab.SETTINGS]
    val isCollapsed = !menuHasFocus
    val menuWidth by animateDpAsState(
        targetValue = if (menuHasFocus) 200.dp else 0.dp,
        animationSpec = tween(durationMillis = 300),
        label = "tv_menu_width"
    )
    val menuPadding by animateDpAsState(
        targetValue = if (menuHasFocus) 12.dp else 0.dp,
        animationSpec = tween(durationMillis = 300),
        label = "tv_menu_padding"
    )
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(menuWidth)
            .onFocusChanged { onMenuFocusChange(it.hasFocus) }
            .background(ObsidianSurface.copy(alpha = transparency))
            .padding(horizontal = menuPadding, vertical = 20.dp)
    ) {
        AnimatedVisibility(visible = !isCollapsed) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary)) { append("Mel") }
                    withStyle(SpanStyle(color = WarmOrange)) { append("TiVi") }
                },
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 24.dp)
            )
        }
        TvMenuItem(
            icon = Icons.Filled.Search,
            label = "Поиск",
            selected = false,
            tag = "nav_search",
            focusRequester = firstItemRequester,
            wrapUpRequester = lastItemRequester,
            rightFocusRequester = contentFocusRequester,
            isCollapsed = isCollapsed
        ) { onShowSearchBarChange(true); onTabSelected(MainTab.HOME) }
        listOf(MainTab.HOME, MainTab.MOVIES, MainTab.SERIES).forEach { tab ->
            TvMenuItem(
                icon = if (current == tab) tab.selectedIcon else tab.unselectedIcon,
                label = stringResource(tab.labelRes),
                selected = current == tab,
                tag = tab.testTag,
                focusRequester = requesters[tab],
                rightFocusRequester = contentFocusRequester,
                isCollapsed = isCollapsed
            ) { onShowSearchBarChange(false); onTabSelected(tab) }
        }
        Spacer(modifier = Modifier.weight(1f))
        TvMenuItem(
            icon = if (current == MainTab.SETTINGS) MainTab.SETTINGS.selectedIcon else MainTab.SETTINGS.unselectedIcon,
            label = stringResource(MainTab.SETTINGS.labelRes),
            selected = current == MainTab.SETTINGS,
            tag = MainTab.SETTINGS.testTag,
            focusRequester = requesters[MainTab.SETTINGS],
            wrapDownRequester = firstItemRequester,
            rightFocusRequester = contentFocusRequester,
            isCollapsed = isCollapsed
        ) { onShowSearchBarChange(false); onTabSelected(MainTab.SETTINGS) }
    }
}

/** Пункт левого меню в стиле TiviMate: значок и название в ряд, заливка при фокусе пульта. */
@Composable
private fun TvMenuItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    tag: String,
    focusRequester: FocusRequester? = null,
    wrapUpRequester: FocusRequester? = null,
    wrapDownRequester: FocusRequester? = null,
    rightFocusRequester: FocusRequester? = null,
    isCollapsed: Boolean = false,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val contentColor = when {
        focused -> WarmOrange
        selected -> WarmOrange
        else -> TextSecondary
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected && !focused) WarmOrangeSoft else Color.Transparent)
            .focusBorder(focused, RoundedCornerShape(12.dp))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            // «Вправо» уводит фокус на первый элемент контента. Если экран не отдал
            // свой первый элемент (или он ещё не в композиции), срабатывает обычный
            // геометрический поиск. KeyUp тоже перехватываем, иначе Compose сдвинет
            // фокус повторно собственной обработкой.
            .onPreviewKeyEvent { event ->
                val target = rightFocusRequester
                val upWrapTarget = wrapUpRequester
                val downWrapTarget = wrapDownRequester
                when {
                    upWrapTarget != null &&
                        event.type == KeyEventType.KeyDown &&
                        event.key == Key.DirectionUp -> {
                        runCatching { upWrapTarget.requestFocus() }
                        true
                    }
                    downWrapTarget != null &&
                        event.type == KeyEventType.KeyDown &&
                        event.key == Key.DirectionDown -> {
                        runCatching { downWrapTarget.requestFocus() }
                        true
                    }
                    target == null || event.key != Key.DirectionRight -> false
                    event.type == KeyEventType.KeyDown -> {
                        val moved = runCatching { target.requestFocus() }.isSuccess
                        if (!moved) {
                            runCatching { focusManager.moveFocus(FocusDirection.Right) }
                        }
                        true
                    }
                    event.type == KeyEventType.KeyUp -> true
                    else -> false
                }
            }
            .focusProperties {
                if (rightFocusRequester != null) right = rightFocusRequester
            }
            .clickable(onClick = onClick)
            .padding(horizontal = if (isCollapsed) 8.dp else 16.dp, vertical = 14.dp)
            .testTag(tag),
        horizontalArrangement = if (isCollapsed) Arrangement.Center else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        if (!isCollapsed) {
            Spacer(modifier = Modifier.width(14.dp))
        }
        AnimatedVisibility(visible = !isCollapsed) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
