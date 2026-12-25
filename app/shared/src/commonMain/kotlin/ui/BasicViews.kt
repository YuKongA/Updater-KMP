package ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import data.DataHelper
import data.DeviceInfoHelper
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.components.AutoCompleteTextField
import ui.components.AutoCompletePopupState
import ui.components.SearchHistoryPopupState
import ui.components.rememberSyncedTextFieldState
import updater.app.shared.generated.resources.Res
import updater.app.shared.generated.resources.android_version
import updater.app.shared.generated.resources.carrier_code
import updater.app.shared.generated.resources.code_name
import updater.app.shared.generated.resources.device_name
import updater.app.shared.generated.resources.region_code
import updater.app.shared.generated.resources.rust_runtime
import updater.app.shared.generated.resources.search_history
import updater.app.shared.generated.resources.submit
import updater.app.shared.generated.resources.system_version

@Composable
private fun SearchHistoryView(
    searchHistory: List<DataHelper.SearchHistoryEntry>,
    searchHistorySelected: Int,
    popupState: SearchHistoryPopupState,
    onHistorySelect: (Int, DataHelper.SearchHistoryEntry) -> Unit
) {
    AnimatedVisibility(
        visible = searchHistory.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        val focusManager = LocalFocusManager.current
        val hapticFeedback = LocalHapticFeedback.current
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(top = 12.dp)
        ) {
            BasicComponent(
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    popupState.anchorBounds = coordinates.boundsInWindow()
                },
                title = stringResource(Res.string.search_history),
                onClick = {
                    focusManager.clearFocus()
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    popupState.expanded = true
                },
                holdDownState = popupState.expanded,
                endActions = {
                    DropdownArrowEndAction(
                        actionColor = MiuixTheme.colorScheme.onSurfaceVariantActions,
                    )
                },
            )
        }
    }
}

@Composable
fun BasicViews(
    deviceName: String,
    codeName: String,
    androidVersion: String,
    deviceRegion: String,
    deviceCarrier: String,
    systemVersion: String,
    rustVersion: String,
    advancedOptions: Boolean,
    deviceNames: List<String>,
    codeNames: List<String>,
    searchHistory: List<DataHelper.SearchHistoryEntry>,
    searchHistorySelected: Int,
    onDeviceNameChange: (String) -> Unit,
    onCodeNameChange: (String) -> Unit,
    onAndroidVersionChange: (String) -> Unit,
    onDeviceRegionChange: (String) -> Unit,
    onDeviceCarrierChange: (String) -> Unit,
    onSystemVersionChange: (String) -> Unit,
    onRustVersionChange: (String) -> Unit,
    onSearchHistorySelectedChange: (Int) -> Unit,
    onHistorySelect: (DataHelper.SearchHistoryEntry) -> Unit,
    onSubmit: () -> Unit,
    backdrop: Backdrop,
    autoCompleteState: AutoCompletePopupState,
    searchHistoryState: SearchHistoryPopupState,
) {
    val androidVersionSelected = remember(androidVersion) {
        DeviceInfoHelper.androidVersions.indexOf(androidVersion).takeIf { it >= 0 } ?: 0
    }
    val regionSelected = remember(deviceRegion) {
        DeviceInfoHelper.regionNames.indexOf(deviceRegion).takeIf { it >= 0 } ?: 0
    }
    val carrierSelected = remember(deviceCarrier) {
        DeviceInfoHelper.carrierNames.indexOf(deviceCarrier).takeIf { it >= 0 } ?: 0
    }

    val focusManager = LocalFocusManager.current
    val systemVersionState = rememberSyncedTextFieldState(systemVersion, onSystemVersionChange)
    val rustVersionState = rememberSyncedTextFieldState(rustVersion, onRustVersionChange)

    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AutoCompleteTextField(
            text = deviceName,
            items = deviceNames,
            onValueChange = onDeviceNameChange,
            label = stringResource(Res.string.device_name),
            popupState = autoCompleteState,
        )
        AnimatedVisibility(
            visible = advancedOptions,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            AutoCompleteTextField(
                text = codeName,
                items = codeNames,
                onValueChange = onCodeNameChange,
                label = stringResource(Res.string.code_name),
                popupState = autoCompleteState,
            )
        }
        TextField(
            state = systemVersionState,
            insideMargin = DpSize(16.dp, 20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            label = stringResource(Res.string.system_version),
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = KeyboardActionHandler {
                focusManager.clearFocus()
                onSubmit()
            }
        )
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
        ) {
            GlassDropdownPreference(
                title = stringResource(Res.string.android_version),
                items = DeviceInfoHelper.androidVersions,
                selectedIndex = androidVersionSelected,
                onSelectedIndexChange = { index ->
                    onAndroidVersionChange(DeviceInfoHelper.androidVersions[index])
                },
                backdrop = backdrop,
                sizing = GlassPopupSizing(maxHeight = 280.dp),
                onExpandedChange = { expanded -> if (expanded) focusManager.clearFocus() },
            )
            GlassDropdownPreference(
                title = stringResource(Res.string.region_code),
                items = DeviceInfoHelper.regionNames,
                selectedIndex = regionSelected,
                onSelectedIndexChange = { index ->
                    onDeviceRegionChange(DeviceInfoHelper.regionNames[index])
                },
                backdrop = backdrop,
                sizing = GlassPopupSizing(maxHeight = 280.dp),
                onExpandedChange = { expanded -> if (expanded) focusManager.clearFocus() },
            )
            AnimatedVisibility(
                visible = advancedOptions,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                GlassDropdownPreference(
                    title = stringResource(Res.string.carrier_code),
                    items = DeviceInfoHelper.carrierNames,
                    selectedIndex = carrierSelected,
                    onSelectedIndexChange = { index ->
                        onDeviceCarrierChange(DeviceInfoHelper.carrierNames[index])
                    },
                    backdrop = backdrop,
                    sizing = GlassPopupSizing(maxHeight = 280.dp),
                    onExpandedChange = { expanded -> if (expanded) focusManager.clearFocus() },
                )
            }
        }
        AnimatedVisibility(
            visible = advancedOptions,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            TextField(
                state = rustVersionState,
                insideMargin = DpSize(16.dp, 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(top = 12.dp),
                label = stringResource(Res.string.rust_runtime),
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = KeyboardActionHandler {
                    focusManager.clearFocus()
                }
            )
        }
        SearchHistoryView(
            searchHistory = searchHistory,
            searchHistorySelected = searchHistorySelected,
            popupState = searchHistoryState,
            onHistorySelect = { index, entry ->
                onHistorySelect(entry)
                onSearchHistorySelectedChange(index)
            }
        )
        TextButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .padding(horizontal = 12.dp),
            colors = ButtonDefaults.textButtonColorsPrimary(),
            onClick = {
                focusManager.clearFocus()
                onSubmit()
            },
            text = stringResource(Res.string.submit)
        )
    }
}
