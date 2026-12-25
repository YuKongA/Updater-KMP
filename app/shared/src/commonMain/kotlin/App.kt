@file:OptIn(ExperimentalScrollBarApi::class)

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import data.DataHelper
import kotlinx.coroutines.flow.merge
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopupAnchor
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.SearchDevice
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.TextStyles
import top.yukonga.miuix.kmp.utils.Platform
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.platform
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import ui.AboutDialog
import ui.BasicViews
import ui.DeviceListDialog
import ui.LoginCardView
import ui.components.AutoCompletePopupHost
import ui.components.AutoCompletePopupState
import ui.components.SearchHistoryPopupHost
import ui.components.SearchHistoryPopupState
import ui.infoCardItems
import ui.xmsCardItems
import updater.app.shared.generated.resources.Res
import updater.app.shared.generated.resources.advanced_options
import updater.app.shared.generated.resources.app_name
import updater.app.shared.generated.resources.clear_search_history
import updater.app.shared.generated.resources.device_list_settings
import updater.app.shared.generated.resources.icon
import utils.MessageUtils
import utils.MessageUtils.Companion.Snackbar
import viewmodel.DeviceListUiState
import viewmodel.DeviceListViewModel
import viewmodel.LoginUiState
import viewmodel.LoginViewModel
import viewmodel.RomQueryUiState
import viewmodel.RomQueryViewModel
import viewmodel.UiEvent

@Composable
fun App(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    textStyles: TextStyles = MiuixTheme.textStyles,
    loginViewModel: LoginViewModel = koinViewModel(),
    romQueryViewModel: RomQueryViewModel = koinViewModel(),
    deviceListViewModel: DeviceListViewModel = koinViewModel(),
) {
    AppTheme(
        isDarkTheme = isDarkTheme,
        textStyles = textStyles,
    ) {
        val loginUi by loginViewModel.uiState.collectAsStateWithLifecycle()
        val queryUi by romQueryViewModel.uiState.collectAsStateWithLifecycle()
        val deviceListUi by deviceListViewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(loginViewModel, romQueryViewModel) {
            merge(loginViewModel.uiEvent, romQueryViewModel.uiEvent).collect { event ->
                when (event) {
                    is UiEvent.ShowMessage -> MessageUtils.showMessage(getString(event.resource), event.duration)
                }
            }
        }

        val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())
        val focusManager = LocalFocusManager.current

        val density = LocalDensity.current
        val isMobile = platform() == Platform.Android || platform() == Platform.IOS
        var containerWidth by remember { mutableStateOf(if (isMobile) 0.dp else 1280.dp) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .scrollEndHaptic()
                .onSizeChanged { size ->
                    containerWidth = with(density) { size.width.toDp() }
                }
        ) {
            if (containerWidth < 768.dp) {
                PortraitAppView(
                    scrollBehavior = scrollBehavior,
                    focusManager = focusManager,
                    isDarkTheme = isDarkTheme,
                    loginUi = loginUi,
                    queryUi = queryUi,
                    deviceListUi = deviceListUi,
                    loginViewModel = loginViewModel,
                    romQueryViewModel = romQueryViewModel,
                    deviceListViewModel = deviceListViewModel,
                )
            } else {
                LandscapeAppView(
                    scrollBehavior = scrollBehavior,
                    focusManager = focusManager,
                    isDarkTheme = isDarkTheme,
                    loginUi = loginUi,
                    queryUi = queryUi,
                    deviceListUi = deviceListUi,
                    loginViewModel = loginViewModel,
                    romQueryViewModel = romQueryViewModel,
                    deviceListViewModel = deviceListViewModel,
                )
            }
        }
        Snackbar()
    }
}

@Composable
private fun MenuButton(
    expanded: Boolean,
    anchor: GlassPopupAnchor,
    focusManager: FocusManager,
    onExpandedChange: (Boolean) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    GlassIconButton(
        onClick = {
            focusManager.clearFocus()
            if (!expanded) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
            }
            onExpandedChange(!expanded)
        },
        modifier = Modifier.glassPopupAnchor(
            anchor = anchor,
            cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
            floating = true,
        ),
    ) {
        Icon(
            imageVector = MiuixIcons.Symbol.Settings.toImageVector(),
            tint = MiuixTheme.colorScheme.onSurface,
            contentDescription = "Menu",
            modifier = Modifier
                .size(28.dp)
                .glassPopupAnchorContent(anchor),
        )
    }
}

@Composable
private fun BoxScope.MenuPopup(
    show: Boolean,
    anchor: GlassPopupAnchor,
    backdrop: Backdrop,
    searchHistory: List<DataHelper.SearchHistoryEntry>,
    advancedOptions: Boolean,
    onDismissRequest: () -> Unit,
    onToggleAdvancedOptions: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onShowDeviceSettings: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val entry = DropdownEntry(
        items = listOfNotNull(
            DropdownItem(
                text = stringResource(Res.string.advanced_options),
                selected = advancedOptions,
                onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                    onToggleAdvancedOptions()
                },
            ),
            DropdownItem(
                text = stringResource(Res.string.device_list_settings),
                onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                    onShowDeviceSettings()
                },
            ),
            if (searchHistory.isNotEmpty()) {
                DropdownItem(
                    text = stringResource(Res.string.clear_search_history),
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                        onClearSearchHistory()
                    },
                )
            } else {
                null
            },
        )
    )
    GlassIconDropdownMenu(
        show = show,
        onDismissRequest = onDismissRequest,
        anchor = anchor,
        anchorContent = {
            Icon(
                imageVector = MiuixIcons.Symbol.Settings.toImageVector(),
                tint = MiuixTheme.colorScheme.onSurface,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
        },
        entries = listOf(entry),
        backdrop = backdrop,
        collapseOnSelection = true,
    )
}

@Composable
private fun FillFormCurrentDeviceAction(
    backdrop: Backdrop,
    focusManager: FocusManager,
    onReadCurrentDevice: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    GlassIconButton(
        onClick = {
            focusManager.clearFocus()
            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
            onReadCurrentDevice()
        },
        backdrop = backdrop,
    ) {
        Icon(
            imageVector = MiuixIcons.Symbol.SearchDevice.toImageVector(),
            tint = MiuixTheme.colorScheme.onSurface,
            contentDescription = "Fill from current device",
            modifier = Modifier.size(28.dp),
        )
    }
}

private fun LazyListScope.loginCardItem(
    loginUi: LoginUiState,
    isDarkTheme: Boolean,
    loginViewModel: LoginViewModel,
    backdrop: Backdrop,
) = item(key = "loginCard") {
    LoginCardView(
        loginUi = loginUi,
        isDarkTheme = isDarkTheme,
        accountState = loginViewModel.accountState,
        passwordState = loginViewModel.passwordState,
        ticketState = loginViewModel.ticketState,
        onShowLoginDialog = { loginViewModel.showLoginDialog() },
        onLoginEvent = { loginViewModel.onLoginEvent(it) },
        backdrop = backdrop,
    )
}

private fun LazyListScope.basicViewsItem(
    queryUi: RomQueryUiState,
    romQueryViewModel: RomQueryViewModel,
    backdrop: Backdrop,
    autoCompleteState: AutoCompletePopupState,
    searchHistoryState: SearchHistoryPopupState,
) = item(key = "basicViews") {
    BasicViews(
        deviceName = queryUi.deviceName,
        codeName = queryUi.codeName,
        androidVersion = queryUi.androidVersion,
        deviceRegion = queryUi.deviceRegion,
        deviceCarrier = queryUi.deviceCarrier,
        systemVersion = queryUi.systemVersion,
        rustVersion = queryUi.rustVersion,
        advancedOptions = queryUi.advancedOptions,
        deviceNames = queryUi.deviceNames,
        codeNames = queryUi.codeNames,
        searchHistory = queryUi.searchHistory,
        searchHistorySelected = queryUi.searchHistorySelected,
        onDeviceNameChange = { romQueryViewModel.updateDeviceName(it) },
        onCodeNameChange = { romQueryViewModel.updateCodeName(it) },
        onAndroidVersionChange = { romQueryViewModel.updateAndroidVersion(it) },
        onDeviceRegionChange = { romQueryViewModel.updateDeviceRegion(it) },
        onDeviceCarrierChange = { romQueryViewModel.updateDeviceCarrier(it) },
        onSystemVersionChange = { romQueryViewModel.updateSystemVersion(it) },
        onRustVersionChange = { romQueryViewModel.updateRustVersion(it) },
        onSearchHistorySelectedChange = { romQueryViewModel.updateSearchHistorySelected(it) },
        onHistorySelect = { romQueryViewModel.loadSearchHistory(it) },
        onSubmit = { romQueryViewModel.fetchRomInfo() },
        backdrop = backdrop,
        autoCompleteState = autoCompleteState,
        searchHistoryState = searchHistoryState,
    )
}

private fun LazyListScope.resultCardItems(
    queryUi: RomQueryUiState,
    romQueryViewModel: RomQueryViewModel,
    outerHorizontalPadding: Dp,
    leadingSpacing: Dp = 0.dp,
) {
    if (leadingSpacing > 0.dp) {
        item(key = "resultsTopSpacer") { Spacer(Modifier.height(leadingSpacing)) }
    }
    infoCardItems(
        keyPrefix = "curRom",
        romInfo = queryUi.curRomInfo,
        iconInfo = queryUi.curIconInfo,
        imageInfo = queryUi.curImageInfo,
        outerHorizontalPadding = outerHorizontalPadding,
        bottomSpacing = 12.dp,
        onCopySuccess = romQueryViewModel::notifyCopySuccess,
        onDownloadStart = romQueryViewModel::notifyDownloadStart,
    )
    infoCardItems(
        keyPrefix = "incRom",
        romInfo = queryUi.incRomInfo,
        iconInfo = queryUi.incIconInfo,
        imageInfo = queryUi.incImageInfo,
        outerHorizontalPadding = outerHorizontalPadding,
        bottomSpacing = 12.dp,
        onCopySuccess = romQueryViewModel::notifyCopySuccess,
        onDownloadStart = romQueryViewModel::notifyDownloadStart,
    )
    xmsCardItems(
        keyPrefix = "xms",
        xmsInfo = queryUi.xmsInfo,
        outerHorizontalPadding = outerHorizontalPadding,
        bottomSpacing = 12.dp,
        onCopySuccess = romQueryViewModel::notifyCopySuccess,
        onDownloadStart = romQueryViewModel::notifyDownloadStart,
    )
}

private fun LazyListScope.bottomInsetSpacerItem() = item(key = "bottomSpacer") {
    Spacer(
        Modifier.height(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                    WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()
        )
    )
}

@Composable
private fun PortraitAppView(
    scrollBehavior: ScrollBehavior,
    focusManager: FocusManager,
    isDarkTheme: Boolean,
    loginUi: LoginUiState,
    queryUi: RomQueryUiState,
    deviceListUi: DeviceListUiState,
    loginViewModel: LoginViewModel,
    romQueryViewModel: RomQueryViewModel,
    deviceListViewModel: DeviceListViewModel,
) {
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }
    var showDeviceSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var menuExpanded by rememberSaveable { mutableStateOf(false) }
    val menuAnchor = rememberGlassPopupAnchor()
    val autoCompleteState = remember { AutoCompletePopupState() }
    val searchHistoryState = remember { SearchHistoryPopupState() }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val backdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = surfaceColor,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                GlassTopAppBar(
                    title = stringResource(Res.string.app_name),
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    expandable = true,
                    progressiveBlur = true,
                    navigationIcon = {
                        AboutDialog(
                            show = showAboutDialog,
                            onShow = { showAboutDialog = true },
                            onDismissRequest = { showAboutDialog = false },
                            backdrop = backdrop,
                        )
                    },
                    actions = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (queryUi.currentDeviceInfo != null) {
                                FillFormCurrentDeviceAction(
                                    backdrop = backdrop,
                                    focusManager = focusManager,
                                    onReadCurrentDevice = { romQueryViewModel.fillWithCurrent() },
                                )
                            }
                            MenuButton(
                                expanded = menuExpanded,
                                anchor = menuAnchor,
                                focusManager = focusManager,
                                onExpandedChange = { menuExpanded = it },
                            )
                        }
                    },
                )
            },
        ) { paddingValues ->
            DeviceListDialog(
                show = showDeviceSettingsDialog,
                source = deviceListUi.source,
                version = deviceListUi.version,
                updateState = deviceListUi.updateState,
                onSourceChange = { deviceListViewModel.setSource(it) },
                onRefresh = { deviceListViewModel.refresh() },
                onDismissRequest = { showDeviceSettingsDialog = false },
                backdrop = backdrop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(surfaceColor),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .overScrollVertical()
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .imePadding(),
                    contentPadding = paddingValues,
                    overscrollEffect = null,
                ) {
                    loginCardItem(loginUi, isDarkTheme, loginViewModel, backdrop)
                    basicViewsItem(queryUi, romQueryViewModel, backdrop, autoCompleteState, searchHistoryState)
                    resultCardItems(
                        queryUi = queryUi,
                        romQueryViewModel = romQueryViewModel,
                        outerHorizontalPadding = 12.dp,
                    )
                    bottomInsetSpacerItem()
                }
            }
        }
        MenuPopup(
            show = menuExpanded,
            anchor = menuAnchor,
            backdrop = backdrop,
            searchHistory = queryUi.searchHistory,
            advancedOptions = queryUi.advancedOptions,
            onDismissRequest = { menuExpanded = false },
            onToggleAdvancedOptions = { romQueryViewModel.toggleAdvancedOptions() },
            onClearSearchHistory = { romQueryViewModel.clearSearchHistory() },
            onShowDeviceSettings = {
                deviceListViewModel.resetUpdateState()
                showDeviceSettingsDialog = true
            },
        )
        AutoCompletePopupHost(
            state = autoCompleteState,
            backdrop = backdrop,
        )
        SearchHistoryPopupHost(
            state = searchHistoryState,
            backdrop = backdrop,
            searchHistory = queryUi.searchHistory,
            selectedIndex = queryUi.searchHistorySelected,
            onSelect = { index, entry ->
                romQueryViewModel.loadSearchHistory(entry)
                romQueryViewModel.updateSearchHistorySelected(index)
            },
        )
    }
}

@Composable
private fun LandscapeAppView(
    scrollBehavior: ScrollBehavior,
    focusManager: FocusManager,
    isDarkTheme: Boolean,
    loginUi: LoginUiState,
    queryUi: RomQueryUiState,
    deviceListUi: DeviceListUiState,
    loginViewModel: LoginViewModel,
    romQueryViewModel: RomQueryViewModel,
    deviceListViewModel: DeviceListViewModel,
) {
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }
    var showDeviceSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var menuExpanded by rememberSaveable { mutableStateOf(false) }
    val menuAnchor = rememberGlassPopupAnchor()
    val autoCompleteState = remember { AutoCompletePopupState() }
    val searchHistoryState = remember { SearchHistoryPopupState() }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val backdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = surfaceColor,
        ) { scaffoldPaddingValues ->
            DeviceListDialog(
                show = showDeviceSettingsDialog,
                source = deviceListUi.source,
                version = deviceListUi.version,
                updateState = deviceListUi.updateState,
                onSourceChange = { deviceListViewModel.setSource(it) },
                onRefresh = { deviceListViewModel.refresh() },
                onDismissRequest = { showDeviceSettingsDialog = false },
                backdrop = backdrop,
            )
            Row(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Start))
            ) {
                Scaffold(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight(),
                    containerColor = surfaceColor,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        GlassTopAppBar(
                            title = stringResource(Res.string.app_name),
                            modifier = Modifier.fillMaxWidth(),
                            backdrop = backdrop,
                            scrollBehavior = scrollBehavior,
                            expandable = true,
                            progressiveBlur = true,
                            defaultWindowInsetsPadding = false,
                            navigationIcon = {
                                AboutDialog(
                                    show = showAboutDialog,
                                    onShow = { showAboutDialog = true },
                                    onDismissRequest = { showAboutDialog = false },
                                    backdrop = backdrop,
                                )
                            },
                            actions = {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (queryUi.currentDeviceInfo != null) {
                                        FillFormCurrentDeviceAction(
                                            backdrop = backdrop,
                                            focusManager = focusManager,
                                            onReadCurrentDevice = { romQueryViewModel.fillWithCurrent() },
                                        )
                                    }
                                    MenuButton(
                                        expanded = menuExpanded,
                                        anchor = menuAnchor,
                                        focusManager = focusManager,
                                        onExpandedChange = { menuExpanded = it },
                                    )
                                }
                            },
                        )
                    },
                ) { leftPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(backdrop)
                            .background(surfaceColor),
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .overScrollVertical()
                                .nestedScroll(scrollBehavior.nestedScrollConnection)
                                .imePadding(),
                            contentPadding = leftPadding,
                            overscrollEffect = null,
                        ) {
                            loginCardItem(loginUi, isDarkTheme, loginViewModel, backdrop)
                            basicViewsItem(
                                queryUi,
                                romQueryViewModel,
                                backdrop,
                                autoCompleteState,
                                searchHistoryState,
                            )
                            bottomInsetSpacerItem()
                        }
                    }
                }
                VerticalDivider(
                    thickness = 1.dp,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f - 0.42f)
                ) {
                    if (queryUi.curRomInfo.version.isEmpty() && queryUi.incRomInfo.version.isEmpty()) {
                        Image(
                            painter = painterResource(Res.drawable.icon),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(128.dp),
                        )
                    }
                    val lazyListState = rememberLazyListState()
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 12.dp)
                            .overScrollVertical(),
                        contentPadding = PaddingValues(
                            top = scaffoldPaddingValues.calculateTopPadding(),
                            bottom = scaffoldPaddingValues.calculateBottomPadding(),
                            end = scaffoldPaddingValues.calculateEndPadding(LocalLayoutDirection.current)
                        ),
                        overscrollEffect = null
                    ) {
                        resultCardItems(
                            queryUi = queryUi,
                            romQueryViewModel = romQueryViewModel,
                            outerHorizontalPadding = 0.dp,
                            leadingSpacing = 12.dp,
                        )
                        bottomInsetSpacerItem()
                    }
                    VerticalScrollBar(
                        adapter = rememberScrollBarAdapter(lazyListState),
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                        trackPadding = PaddingValues(
                            top = scaffoldPaddingValues.calculateTopPadding(),
                            bottom = scaffoldPaddingValues.calculateBottomPadding()
                        )
                    )
                }
            }
        }
        MenuPopup(
            show = menuExpanded,
            anchor = menuAnchor,
            backdrop = backdrop,
            searchHistory = queryUi.searchHistory,
            advancedOptions = queryUi.advancedOptions,
            onDismissRequest = { menuExpanded = false },
            onToggleAdvancedOptions = { romQueryViewModel.toggleAdvancedOptions() },
            onClearSearchHistory = { romQueryViewModel.clearSearchHistory() },
            onShowDeviceSettings = {
                deviceListViewModel.resetUpdateState()
                showDeviceSettingsDialog = true
            },
        )
        AutoCompletePopupHost(
            state = autoCompleteState,
            backdrop = backdrop,
        )
        SearchHistoryPopupHost(
            state = searchHistoryState,
            backdrop = backdrop,
            searchHistory = queryUi.searchHistory,
            selectedIndex = queryUi.searchHistorySelected,
            onSelect = { index, entry ->
                romQueryViewModel.loadSearchHistory(entry)
                romQueryViewModel.updateSearchHistorySelected(index)
            },
        )
    }
}
