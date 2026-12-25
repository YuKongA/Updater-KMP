@file:OptIn(ExperimentalScrollBarApi::class)

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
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
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopupAnchor
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.TextStyles
import top.yukonga.miuix.kmp.utils.Platform
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.platform
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import ui.AboutDialog
import ui.AboutIconButton
import ui.BasicViews
import ui.DeviceListDialog
import ui.LoginCardView
import ui.LoginDialog
import ui.components.AppSymbols
import ui.components.AutoCompletePopupHost
import ui.components.AutoCompletePopupState
import ui.components.LocalPageBackdrop
import ui.components.SearchHistoryPopupHost
import ui.components.SearchHistoryPopupState
import ui.components.overScrollTopAppBar
import ui.components.rememberBlurBackdrop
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
import utils.isWeb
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
        val pageBackdrop = rememberBlurBackdrop()
        val surfaceColor = MiuixTheme.colorScheme.surface

        var showAboutDialog by rememberSaveable { mutableStateOf(false) }
        var showDeviceSettingsDialog by rememberSaveable { mutableStateOf(false) }
        var menuExpanded by remember { mutableStateOf(false) }
        val menuAnchor = rememberGlassPopupAnchor()
        val autoCompleteState = remember { AutoCompletePopupState() }
        val searchHistoryState = remember { SearchHistoryPopupState() }

        val density = LocalDensity.current
        val isMobile = platform() == Platform.Android || platform() == Platform.IOS
        var containerWidth by remember { mutableStateOf(if (isMobile) 0.dp else 1280.dp) }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .scrollEndHaptic()
                .onSizeChanged { size ->
                    containerWidth = with(density) { size.width.toDp() }
                },
            containerColor = surfaceColor,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            CompositionLocalProvider(LocalPageBackdrop provides pageBackdrop) {
                AboutDialog(
                    show = showAboutDialog,
                    onDismissRequest = { showAboutDialog = false },
                )
                DeviceListDialog(
                    show = showDeviceSettingsDialog,
                    source = deviceListUi.source,
                    version = deviceListUi.version,
                    updateState = deviceListUi.updateState,
                    onSourceChange = { deviceListViewModel.setSource(it) },
                    onRefresh = { deviceListViewModel.refresh() },
                    onDismissRequest = { showDeviceSettingsDialog = false },
                )
                if (!isWeb()) {
                    LoginDialog(
                        show = loginUi.showLoginDialog,
                        loginState = loginUi.loginState,
                        accountState = loginViewModel.accountState,
                        passwordState = loginViewModel.passwordState,
                        ticketState = loginViewModel.ticketState,
                        global = loginUi.isGlobal,
                        savePassword = loginUi.savePasswordEnabled,
                        showTicketInput = loginUi.showTicketInput,
                        availableTwoFactorOptions = loginUi.availableTwoFactorOptions,
                        isVerifying = loginUi.isVerifying,
                        isVerificationRequested = loginUi.isVerificationRequested,
                        isLoggingIn = loginUi.isLoggingIn,
                        onEvent = { loginViewModel.onLoginEvent(it) },
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (pageBackdrop != null) Modifier.layerBackdrop(pageBackdrop) else Modifier),
                    ) {
                        if (containerWidth < 768.dp) {
                            PortraitAppView(
                                scrollBehavior = scrollBehavior,
                                focusManager = focusManager,
                                isDarkTheme = isDarkTheme,
                                loginUi = loginUi,
                                queryUi = queryUi,
                                loginViewModel = loginViewModel,
                                romQueryViewModel = romQueryViewModel,
                                menuExpanded = menuExpanded,
                                menuAnchor = menuAnchor,
                                autoCompleteState = autoCompleteState,
                                searchHistoryState = searchHistoryState,
                                onShowAbout = { showAboutDialog = true },
                                onMenuExpandedChange = { menuExpanded = it },
                            )
                        } else {
                            LandscapeAppView(
                                scrollBehavior = scrollBehavior,
                                focusManager = focusManager,
                                isDarkTheme = isDarkTheme,
                                loginUi = loginUi,
                                queryUi = queryUi,
                                loginViewModel = loginViewModel,
                                romQueryViewModel = romQueryViewModel,
                                menuExpanded = menuExpanded,
                                menuAnchor = menuAnchor,
                                autoCompleteState = autoCompleteState,
                                searchHistoryState = searchHistoryState,
                                onShowAbout = { showAboutDialog = true },
                                onMenuExpandedChange = { menuExpanded = it },
                            )
                        }
                    }

                    MenuPopup(
                        show = menuExpanded,
                        anchor = menuAnchor,
                        backdrop = pageBackdrop,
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
                        backdrop = pageBackdrop,
                    )
                    SearchHistoryPopupHost(
                        state = searchHistoryState,
                        backdrop = pageBackdrop,
                        searchHistory = queryUi.searchHistory,
                        selectedIndex = queryUi.searchHistorySelected,
                        onSelect = { index, entry ->
                            romQueryViewModel.loadSearchHistory(entry)
                            romQueryViewModel.updateSearchHistorySelected(index)
                        },
                    )
                }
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
    GlassIconButton(
        onClick = {
            focusManager.clearFocus()
            onExpandedChange(!expanded)
        },
        modifier = Modifier.glassPopupAnchor(
            anchor = anchor,
            cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
        ),
    ) {
        Icon(
            imageVector = AppSymbols.Settings,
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
    backdrop: Backdrop?,
    searchHistory: List<DataHelper.SearchHistoryEntry>,
    advancedOptions: Boolean,
    onDismissRequest: () -> Unit,
    onToggleAdvancedOptions: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onShowDeviceSettings: () -> Unit,
) {
    val entry = DropdownEntry(
        items = listOfNotNull(
            DropdownItem(
                text = stringResource(Res.string.advanced_options),
                selected = advancedOptions,
                onClick = onToggleAdvancedOptions,
            ),
            DropdownItem(
                text = stringResource(Res.string.device_list_settings),
                onClick = onShowDeviceSettings,
            ),
            if (searchHistory.isNotEmpty()) {
                DropdownItem(
                    text = stringResource(Res.string.clear_search_history),
                    onClick = onClearSearchHistory,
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
                imageVector = AppSymbols.Settings,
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
    focusManager: FocusManager,
    onReadCurrentDevice: () -> Unit,
) {
    GlassIconButton(
        onClick = {
            focusManager.clearFocus()
            onReadCurrentDevice()
        },
    ) {
        Icon(
            imageVector = AppSymbols.SearchDevice,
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
) = item(key = "loginCard") {
    LoginCardView(
        loginUi = loginUi,
        isDarkTheme = isDarkTheme,
        onShowLoginDialog = { loginViewModel.showLoginDialog() },
    )
}

private fun LazyListScope.basicViewsItem(
    queryUi: RomQueryUiState,
    romQueryViewModel: RomQueryViewModel,
    autoCompleteState: AutoCompletePopupState,
    searchHistoryState: SearchHistoryPopupState,
    dropdownBackdrop: Backdrop?,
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
        onDeviceNameChange = { romQueryViewModel.updateDeviceName(it) },
        onCodeNameChange = { romQueryViewModel.updateCodeName(it) },
        onAndroidVersionChange = { romQueryViewModel.updateAndroidVersion(it) },
        onDeviceRegionChange = { romQueryViewModel.updateDeviceRegion(it) },
        onDeviceCarrierChange = { romQueryViewModel.updateDeviceCarrier(it) },
        onSystemVersionChange = { romQueryViewModel.updateSystemVersion(it) },
        onRustVersionChange = { romQueryViewModel.updateRustVersion(it) },
        onSubmit = { romQueryViewModel.fetchRomInfo() },
        autoCompleteState = autoCompleteState,
        searchHistoryState = searchHistoryState,
        dropdownBackdrop = dropdownBackdrop,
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
    loginViewModel: LoginViewModel,
    romQueryViewModel: RomQueryViewModel,
    menuExpanded: Boolean,
    menuAnchor: GlassPopupAnchor,
    autoCompleteState: AutoCompletePopupState,
    searchHistoryState: SearchHistoryPopupState,
    onShowAbout: () -> Unit,
    onMenuExpandedChange: (Boolean) -> Unit,
) {
    val topBarBackdrop = rememberBlurBackdrop()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            GlassTopAppBar(
                title = stringResource(Res.string.app_name),
                backdrop = topBarBackdrop,
                scrollBehavior = scrollBehavior,
                expandable = true,
                progressiveBlur = topBarBackdrop != null,
                navigationIcon = {
                    AboutIconButton(onClick = onShowAbout)
                },
                actions = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (queryUi.currentDeviceInfo != null) {
                            FillFormCurrentDeviceAction(
                                focusManager = focusManager,
                                onReadCurrentDevice = { romQueryViewModel.fillWithCurrent() },
                            )
                        }
                        MenuButton(
                            expanded = menuExpanded,
                            anchor = menuAnchor,
                            focusManager = focusManager,
                            onExpandedChange = onMenuExpandedChange,
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (topBarBackdrop != null) Modifier.layerBackdrop(topBarBackdrop) else Modifier),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollTopAppBar(scrollBehavior)
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .imePadding(),
                contentPadding = paddingValues,
                overscrollEffect = null,
            ) {
                loginCardItem(loginUi, isDarkTheme, loginViewModel)
                basicViewsItem(queryUi, romQueryViewModel, autoCompleteState, searchHistoryState, topBarBackdrop)
                resultCardItems(
                    queryUi = queryUi,
                    romQueryViewModel = romQueryViewModel,
                    outerHorizontalPadding = 12.dp,
                )
                bottomInsetSpacerItem()
            }
        }
    }
}

@Composable
private fun LandscapeAppView(
    scrollBehavior: ScrollBehavior,
    focusManager: FocusManager,
    isDarkTheme: Boolean,
    loginUi: LoginUiState,
    queryUi: RomQueryUiState,
    loginViewModel: LoginViewModel,
    romQueryViewModel: RomQueryViewModel,
    menuExpanded: Boolean,
    menuAnchor: GlassPopupAnchor,
    autoCompleteState: AutoCompletePopupState,
    searchHistoryState: SearchHistoryPopupState,
    onShowAbout: () -> Unit,
    onMenuExpandedChange: (Boolean) -> Unit,
) {
    val topBarBackdrop = rememberBlurBackdrop()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        popupHost = {},
    ) { scaffoldPaddingValues ->
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Start))
        ) {
            Scaffold(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    GlassTopAppBar(
                        title = stringResource(Res.string.app_name),
                        modifier = Modifier.fillMaxWidth(),
                        backdrop = topBarBackdrop,
                        scrollBehavior = scrollBehavior,
                        expandable = false,
                        progressiveBlur = topBarBackdrop != null,
                        defaultWindowInsetsPadding = false,
                        navigationIcon = {
                            AboutIconButton(onClick = onShowAbout)
                        },
                        actions = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (queryUi.currentDeviceInfo != null) {
                                    FillFormCurrentDeviceAction(
                                        focusManager = focusManager,
                                        onReadCurrentDevice = { romQueryViewModel.fillWithCurrent() },
                                    )
                                }
                                MenuButton(
                                    expanded = menuExpanded,
                                    anchor = menuAnchor,
                                    focusManager = focusManager,
                                    onExpandedChange = onMenuExpandedChange,
                                )
                            }
                        },
                    )
                },
            ) { leftPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (topBarBackdrop != null) Modifier.layerBackdrop(topBarBackdrop) else Modifier),
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .overScrollTopAppBar(scrollBehavior)
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .imePadding(),
                        contentPadding = leftPadding,
                        overscrollEffect = null,
                    ) {
                        loginCardItem(loginUi, isDarkTheme, loginViewModel)
                        basicViewsItem(
                            queryUi,
                            romQueryViewModel,
                            autoCompleteState,
                            searchHistoryState,
                            topBarBackdrop,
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
}
