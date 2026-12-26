package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlaylistEntity
import com.example.ui.AppUiMode
import com.example.ui.LocalAppUiMode
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val EPG_QUICK_PICK_COMPRESSED_URL =
    "https://raw.githubusercontent.com/Lorax121/epg_v2/main/data/epg.xml.gz"
private const val EPG_QUICK_PICK_ALTERNATIVE_URL =
    "https://raw.githubusercontent.com/Lorax121/epg_v2/main/data/epg2.xml.gz"

private fun focusNow(requester: FocusRequester) {
    runCatching { requester.requestFocus() }
}

/**
 * Явная навигация пультом по фиксированным целям. KeyDown и KeyUp гасятся вместе,
 * чтобы стрелка не доходила до фоновых элементов и не срабатывала повторно.
 */
private fun dpadKeys(
    onUp: (() -> Unit)? = null,
    onDown: (() -> Unit)? = null,
    onLeft: (() -> Unit)? = null,
    onRight: (() -> Unit)? = null,
    onEnter: (() -> Unit)? = null,
    passThroughArrows: Boolean = false
): (KeyEvent) -> Boolean = { event ->
    val isArrow = event.key == Key.DirectionUp || event.key == Key.DirectionDown ||
        event.key == Key.DirectionLeft || event.key == Key.DirectionRight
    val isEnter = event.key == Key.Enter || event.key == Key.DirectionCenter || event.key == Key.NumPadEnter
    if (isArrow && !passThroughArrows) {
        if (event.type == KeyEventType.KeyDown) {
            when (event.key) {
                Key.DirectionUp -> onUp?.invoke()
                Key.DirectionDown -> onDown?.invoke()
                Key.DirectionLeft -> onLeft?.invoke()
                Key.DirectionRight -> onRight?.invoke()
            }
        }
        true
    } else if (isEnter && onEnter != null) {
        if (event.type == KeyEventType.KeyDown) onEnter()
        true
    } else {
        false
    }
}

/**
 * Оверлей внутри главного окна приложения вместо отдельного окна Dialog.
 * Окно ввода одно — системный фокус не теряется при открытии/закрытии клавиатуры.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverlayDialog(
    onDismissRequest: () -> Unit,
    containerColor: Color,
    shape: Shape,
    title: @Composable () -> Unit,
    icon: (@Composable () -> Unit)? = null,
    text: @Composable (ColumnScope.() -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null,
    dismissOnBack: Boolean = true
) {
    if (dismissOnBack) {
        BackHandler(onBack = onDismissRequest)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismissRequest
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 680.dp)
                .padding(24.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = shape,
            color = containerColor
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    icon?.invoke()
                    Box(modifier = Modifier.weight(1f)) { title() }
                }

                if (text != null) {
                    text()
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dismissButton?.invoke()
                    confirmButton()
                }
            }
        }
    }
}

/** Строка предустановленных ссылок EPG над полем ввода: чип подставляет URL в поле. */
@Composable
private fun EpgQuickPickRow(
    onPick: (String) -> Unit,
    enabled: Boolean = true,
    chip1Modifier: Modifier = Modifier,
    chip2Modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.epg_quick_pick_label),
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary
        )
        AssistChip(
            onClick = { onPick(EPG_QUICK_PICK_COMPRESSED_URL) },
            enabled = enabled,
            label = { Text(stringResource(R.string.epg_quick_pick_compressed)) },
            modifier = chip1Modifier.testTag("epg_quick_pick_compressed_chip")
        )
        AssistChip(
            onClick = { onPick(EPG_QUICK_PICK_ALTERNATIVE_URL) },
            enabled = enabled,
            label = { Text(stringResource(R.string.epg_quick_pick_alternative)) },
            modifier = chip2Modifier.testTag("epg_quick_pick_alternative_chip")
        )
    }
}

/**
 * Диалог добавления нового IPTV-плейлиста по URL в формате M3U (и необязательной ссылки XMLTV).
 * Поддерживает как сенсорный ввод, так и навигацию с пульта ТВ.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPlaylistDialog(
    isLoading: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String, epgUrl: String?) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    var epgUrl by rememberSaveable { mutableStateOf("") }
    val nameFocusRequester = remember { FocusRequester() }
    val urlFocusRequester = remember { FocusRequester() }
    val chip1FocusRequester = remember { FocusRequester() }
    val chip2FocusRequester = remember { FocusRequester() }
    val epgFocusRequester = remember { FocusRequester() }
    val saveButtonFocusRequester = remember { FocusRequester() }
    val cancelFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val keyboardScope = rememberCoroutineScope()
    val isTv = LocalAppUiMode.current == AppUiMode.TvUi
    val imeVisible = WindowInsets.isImeVisible
    var editField by remember { mutableStateOf(-1) }

    val openKeyboard: (Int, FocusRequester) -> Unit = { index, requester ->
        editField = index
        keyboardScope.launch {
            delay(80)
            focusNow(requester)
            keyboardController?.show()
        }
    }

    LaunchedEffect(imeVisible) {
        if (!imeVisible) editField = -1
    }

    OverlayDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        dismissOnBack = !isLoading,
        containerColor = CardSurface,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Filled.PlaylistAdd,
                contentDescription = null,
                tint = WarmOrange,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.dialog_add_playlist_title),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    enabled = !isLoading,
                    singleLine = true,
                    readOnly = isTv && editField != 0,
                    label = { Text(stringResource(R.string.dialog_playlist_name_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_playlist_name_hint)) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusNow(urlFocusRequester) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(nameFocusRequester) },
                                onDown = { focusNow(urlFocusRequester) },
                                onEnter = if (isTv) ({ openKeyboard(0, nameFocusRequester) }) else null,
                                passThroughArrows = !isTv || editField == 0
                            )
                        )
                        .focusRequester(nameFocusRequester)
                        .testTag("playlist_name_input")
                )

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    enabled = !isLoading,
                    singleLine = true,
                    readOnly = isTv && editField != 1,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = null,
                            tint = WarmOrange
                        )
                    },
                    label = { Text(stringResource(R.string.dialog_playlist_url_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_playlist_url_hint)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onNext = { focusNow(epgFocusRequester) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(nameFocusRequester) },
                                onDown = { focusNow(epgFocusRequester) },
                                onEnter = if (isTv) ({ openKeyboard(1, urlFocusRequester) }) else null,
                                passThroughArrows = !isTv || editField == 1
                            )
                        )
                        .focusRequester(urlFocusRequester)
                        .testTag("playlist_url_input")
                )

                EpgQuickPickRow(
                    onPick = { epgUrl = it },
                    enabled = !isLoading,
                    chip1Modifier = Modifier
                        .focusRequester(chip1FocusRequester)
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(urlFocusRequester) },
                                onDown = { focusNow(epgFocusRequester) },
                                onLeft = { focusNow(chip1FocusRequester) },
                                onRight = { focusNow(chip2FocusRequester) }
                            )
                        ),
                    chip2Modifier = Modifier
                        .focusRequester(chip2FocusRequester)
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(urlFocusRequester) },
                                onDown = { focusNow(epgFocusRequester) },
                                onLeft = { focusNow(chip1FocusRequester) },
                                onRight = { focusNow(chip2FocusRequester) }
                            )
                        )
                )

                OutlinedTextField(
                    value = epgUrl,
                    onValueChange = { epgUrl = it },
                    enabled = !isLoading,
                    singleLine = true,
                    readOnly = isTv && editField != 2,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = WarmOrange
                        )
                    },
                    label = { Text(stringResource(R.string.dialog_epg_url_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_epg_url_hint)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            editField = -1
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(urlFocusRequester) },
                                onDown = { focusNow(saveButtonFocusRequester) },
                                onEnter = if (isTv) ({ openKeyboard(2, epgFocusRequester) }) else null,
                                passThroughArrows = !isTv || editField == 2
                            )
                        )
                        .focusRequester(epgFocusRequester)
                        .testTag("playlist_epg_url_input")
                )

                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            color = WarmOrange,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.playlists_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, url, epgUrl.ifBlank { null }) },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmOrange,
                    contentColor = ObsidianBg
                ),
                modifier = Modifier
                    .focusRequester(saveButtonFocusRequester)
                    .onPreviewKeyEvent(
                        dpadKeys(
                            onUp = { focusNow(epgFocusRequester) },
                            onDown = { focusNow(saveButtonFocusRequester) },
                            onLeft = { focusNow(cancelFocusRequester) },
                            onRight = { focusNow(saveButtonFocusRequester) }
                        )
                    )
                    .testTag("confirm_add_playlist_button")
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isLoading,
                modifier = Modifier
                    .focusRequester(cancelFocusRequester)
                    .onPreviewKeyEvent(
                        dpadKeys(
                            onUp = { focusNow(epgFocusRequester) },
                            onDown = { focusNow(cancelFocusRequester) },
                            onLeft = { focusNow(cancelFocusRequester) },
                            onRight = { focusNow(saveButtonFocusRequester) }
                        )
                    )
                    .testTag("cancel_add_playlist_button")
            ) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )

    if (isTv) {
        LaunchedEffect(Unit) {
            delay(100)
            focusNow(urlFocusRequester)
        }
    }
}

/**
 * Диалог настроек плейлиста: изменение названия и ссылки на телегид XMLTV (.xml или .xml.gz).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaylistSettingsDialog(
    playlist: PlaylistEntity,
    onDismiss: () -> Unit,
    onSave: (name: String, url: String, epgUrl: String?, loadEpgNow: Boolean) -> Unit
) {
    var name by rememberSaveable(playlist.id) { mutableStateOf(playlist.name) }
    var url by rememberSaveable(playlist.id) { mutableStateOf(playlist.url.orEmpty()) }
    var epgUrl by rememberSaveable(playlist.id) { mutableStateOf(playlist.epgUrl.orEmpty()) }
    val nameFocusRequester = remember { FocusRequester() }
    val urlFocusRequester = remember { FocusRequester() }
    val chip1FocusRequester = remember { FocusRequester() }
    val chip2FocusRequester = remember { FocusRequester() }
    val epgFocusRequester = remember { FocusRequester() }
    val saveButtonFocusRequester = remember { FocusRequester() }
    val cancelFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val keyboardScope = rememberCoroutineScope()
    val isTv = LocalAppUiMode.current == AppUiMode.TvUi
    val imeVisible = WindowInsets.isImeVisible
    var editField by remember { mutableStateOf(-1) }

    val openKeyboard: (Int, FocusRequester) -> Unit = { index, requester ->
        editField = index
        keyboardScope.launch {
            delay(80)
            focusNow(requester)
            keyboardController?.show()
        }
    }

    LaunchedEffect(imeVisible) {
        if (!imeVisible) editField = -1
    }

    OverlayDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                tint = WarmOrange,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.dialog_playlist_settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    readOnly = isTv && editField != 0,
                    label = { Text(stringResource(R.string.dialog_playlist_name_label)) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusNow(urlFocusRequester) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(nameFocusRequester) },
                                onDown = { focusNow(urlFocusRequester) },
                                onEnter = if (isTv) ({ openKeyboard(0, nameFocusRequester) }) else null,
                                passThroughArrows = !isTv || editField == 0
                            )
                        )
                        .focusRequester(nameFocusRequester)
                        .testTag("settings_playlist_name_input")
                )

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    singleLine = true,
                    readOnly = isTv && editField != 1,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = null,
                            tint = WarmOrange
                        )
                    },
                    label = { Text(stringResource(R.string.dialog_playlist_url_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_playlist_url_hint)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onNext = { focusNow(epgFocusRequester) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(nameFocusRequester) },
                                onDown = { focusNow(epgFocusRequester) },
                                onEnter = if (isTv) ({ openKeyboard(1, urlFocusRequester) }) else null,
                                passThroughArrows = !isTv || editField == 1
                            )
                        )
                        .focusRequester(urlFocusRequester)
                        .testTag("settings_playlist_url_input")
                )

                EpgQuickPickRow(
                    onPick = { epgUrl = it },
                    chip1Modifier = Modifier
                        .focusRequester(chip1FocusRequester)
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(urlFocusRequester) },
                                onDown = { focusNow(epgFocusRequester) },
                                onLeft = { focusNow(chip1FocusRequester) },
                                onRight = { focusNow(chip2FocusRequester) }
                            )
                        ),
                    chip2Modifier = Modifier
                        .focusRequester(chip2FocusRequester)
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(urlFocusRequester) },
                                onDown = { focusNow(epgFocusRequester) },
                                onLeft = { focusNow(chip1FocusRequester) },
                                onRight = { focusNow(chip2FocusRequester) }
                            )
                        )
                )

                OutlinedTextField(
                    value = epgUrl,
                    onValueChange = { epgUrl = it },
                    singleLine = true,
                    readOnly = isTv && editField != 2,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = WarmOrange
                        )
                    },
                    label = { Text(stringResource(R.string.dialog_epg_url_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_epg_url_hint)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            editField = -1
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(urlFocusRequester) },
                                onDown = { focusNow(saveButtonFocusRequester) },
                                onEnter = if (isTv) ({ openKeyboard(2, epgFocusRequester) }) else null,
                                passThroughArrows = !isTv || editField == 2
                            )
                        )
                        .focusRequester(epgFocusRequester)
                        .testTag("settings_epg_url_input")
                )
            }
        },
        confirmButton = {
            if (epgUrl.isNotBlank()) {
                Button(
                    onClick = { onSave(name, url, epgUrl.trim(), true) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmOrange,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .focusRequester(saveButtonFocusRequester)
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(epgFocusRequester) },
                                onDown = { focusNow(saveButtonFocusRequester) },
                                onLeft = { focusNow(cancelFocusRequester) },
                                onRight = { focusNow(saveButtonFocusRequester) }
                            )
                        )
                        .testTag("save_and_refresh_epg_button")
                ) {
                    Text(stringResource(R.string.dialog_save_and_load_epg))
                }
            } else {
                Button(
                    onClick = { onSave(name, url, null, false) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmOrange,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .focusRequester(saveButtonFocusRequester)
                        .onPreviewKeyEvent(
                            dpadKeys(
                                onUp = { focusNow(epgFocusRequester) },
                                onDown = { focusNow(saveButtonFocusRequester) },
                                onLeft = { focusNow(cancelFocusRequester) },
                                onRight = { focusNow(saveButtonFocusRequester) }
                            )
                        )
                        .testTag("save_settings_button")
                ) {
                    Text(stringResource(R.string.dialog_save_settings))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .focusRequester(cancelFocusRequester)
                    .onPreviewKeyEvent(
                        dpadKeys(
                            onUp = { focusNow(epgFocusRequester) },
                            onDown = { focusNow(cancelFocusRequester) },
                            onLeft = { focusNow(cancelFocusRequester) },
                            onRight = { focusNow(saveButtonFocusRequester) }
                        )
                    )
                    .testTag("cancel_settings_button")
            ) {
                Text(stringResource(R.string.dialog_cancel), color = TextSecondary)
            }
        }
    )

    if (isTv) {
        LaunchedEffect(Unit) {
            delay(100)
            focusNow(epgFocusRequester)
        }
    }
}

/**
 * Диалог подтверждения удаления плейлиста.
 */
@Composable
fun DeletePlaylistDialog(
    playlist: PlaylistEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val cancelFocusRequester = remember { FocusRequester() }
    val confirmFocusRequester = remember { FocusRequester() }

    OverlayDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.dialog_delete_title),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(R.string.dialog_delete_message, playlist.name),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed,
                    contentColor = TextPrimary
                ),
                modifier = Modifier
                    .focusRequester(confirmFocusRequester)
                    .onPreviewKeyEvent(
                        dpadKeys(
                            onLeft = { focusNow(cancelFocusRequester) },
                            onRight = { focusNow(confirmFocusRequester) }
                        )
                    )
                    .testTag("confirm_delete_playlist_button")
            ) {
                Text(stringResource(R.string.dialog_delete_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .focusRequester(cancelFocusRequester)
                    .onPreviewKeyEvent(
                        dpadKeys(
                            onLeft = { focusNow(cancelFocusRequester) },
                            onRight = { focusNow(confirmFocusRequester) }
                        )
                    )
                    .testTag("cancel_delete_playlist_button")
            ) {
                Text(stringResource(R.string.dialog_cancel), color = TextSecondary)
            }
        }
    )

    LaunchedEffect(Unit) {
        delay(100)
        focusNow(cancelFocusRequester)
    }
}
