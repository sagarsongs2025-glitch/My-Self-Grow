package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BrandHeaderBar
import com.example.ui.components.DateSelectorBar
import com.example.ui.components.PinLockOverlay
import com.example.ui.screens.DiaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TrackScreen
import com.example.ui.strings.stringsFor
import com.example.ui.theme.ForestDark
import com.example.ui.theme.MyBetterSelfTheme
import com.example.ui.viewmodel.JournalViewModel
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.ToastEvent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ForestDark.toArgb()),
            navigationBarStyle = SystemBarStyle.auto(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
        )
        setContent {
            val vm: JournalViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val strings = remember(state.settings.isHindi) { stringsFor(state.settings.isHindi) }
            val snackbarHostState = remember { SnackbarHostState() }
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                        vm.flushPendingSave()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            LaunchedEffect(strings) {
                vm.toastEvents.collect { event ->
                    val message = when (event) {
                        ToastEvent.Saved -> strings.savedToast
                        ToastEvent.Deleted -> strings.deletedToast
                        ToastEvent.Cleared -> strings.clearedToast
                        ToastEvent.Restored -> strings.restoredToast
                        ToastEvent.InvalidJson -> strings.invalidJsonToast
                        ToastEvent.Exported -> strings.exportedToast
                        ToastEvent.PinFourDigits -> strings.pinFourDigitsToast
                        ToastEvent.PinSet -> strings.pinSetToast
                        ToastEvent.PinCleared -> strings.pinClearedToast
                        ToastEvent.NotificationDenied -> strings.notificationDenied
                    }
                    snackbarHostState.showSnackbar(message)
                }
            }

            // Navigate back to Home tab before exiting the app
            BackHandler(enabled = !state.isLocked && state.activeTab != MainTab.HOME) {
                vm.switchTab(MainTab.HOME)
            }

            MyBetterSelfTheme(
                themeMode = state.settings.themeMode,
                isHindi = state.settings.isHindi,
            ) {
                if (!state.isInitialized) {
                    Box(modifier = Modifier.fillMaxSize().background(ForestDark))
                } else if (state.isLocked) {
                    PinLockOverlay(
                        strings = strings,
                        onUnlock = { pin -> vm.attemptUnlock(pin) },
                    )
                } else {
                    MainAppShell(
                        state = state,
                        strings = strings,
                        snackbarHostState = snackbarHostState,
                        vm = vm,
                    )
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
private fun MainAppShell(
    state: com.example.ui.viewmodel.MainUiState,
    strings: com.example.ui.strings.AppStrings,
    snackbarHostState: SnackbarHostState,
    vm: JournalViewModel,
) {
    val destinations = remember(strings) {
        listOf(
            NavDestination(MainTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavDestination(MainTab.TRACK, strings.navTrack, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_track"),
            NavDestination(MainTab.DIARY, strings.navDiary, Icons.Rounded.Book, Icons.Outlined.Book, "nav_diary"),
            NavDestination(MainTab.PROGRESS, strings.navProgress, Icons.Rounded.Insights, Icons.Outlined.Insights, "nav_progress"),
            NavDestination(MainTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val scrollState = rememberScrollState()

        LaunchedEffect(state.activeTab, state.activeTrackTab) {
            scrollState.scrollTo(0)
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        destinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.switchTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight().statusBarsPadding(),
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        destinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.switchTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    // Forest header extending cleanly behind the status bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ForestDark)
                            .statusBarsPadding()
                    ) {
                        BrandHeaderBar(
                            strings = strings,
                            hasPin = state.settings.hasPin,
                            onToggleLang = { vm.toggleLanguage() },
                            onLockClick = { vm.lockNow() },
                        )
                    }

                    // Scrollable Content Area centered cleanly for tablets
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .imePadding()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp),
                        ) {
                            if (state.activeTab == MainTab.HOME ||
                                state.activeTab == MainTab.TRACK ||
                                state.activeTab == MainTab.DIARY
                            ) {
                                DateSelectorBar(
                                    activeDate = state.activeDate,
                                    strings = strings,
                                    onSelectDate = vm::setActiveDate,
                                    onStepDate = vm::stepActiveDate,
                                    onToday = vm::goToday,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            AnimatedContent(
                                targetState = state.activeTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "mainTabTransition",
                            ) { tab ->
                                when (tab) {
                                    MainTab.HOME -> HomeScreen(
                                        state = state,
                                        strings = strings,
                                        onOpenTrack = vm::openTrack,
                                        onOpenDiary = { vm.switchTab(MainTab.DIARY) },
                                    )
                                    MainTab.TRACK -> TrackScreen(
                                        state = state,
                                        strings = strings,
                                        onSelectSubTab = { sub -> vm.openTrack(sub) },
                                        onUpdateEntry = vm::updateActiveEntry,
                                        onSaveToast = vm::saveExplicitToast,
                                        onGratitudeSearchChange = vm::setGratitudeSearch,
                                        onJumpToDate = { date ->
                                            vm.setActiveDate(date)
                                            vm.switchTab(MainTab.DIARY)
                                        },
                                    )
                                    MainTab.DIARY -> DiaryScreen(
                                        state = state,
                                        strings = strings,
                                        onUpdateEntry = vm::updateActiveEntry,
                                        onSaveToast = vm::saveExplicitToast,
                                        onDeleteDay = vm::deleteActiveDay,
                                        onSelectDate = vm::setActiveDate,
                                        onStepCalendarMonth = vm::stepCalendarMonth,
                                        onSearchChange = vm::setDiarySearch,
                                    )
                                    MainTab.PROGRESS -> ProgressScreen(
                                        state = state,
                                        strings = strings,
                                        onSelectRange = vm::setChartRange,
                                        onStepCompareMonth = vm::stepCompareMonth,
                                    )
                                    MainTab.SETTINGS -> SettingsScreen(
                                        state = state,
                                        strings = strings,
                                        onUpdateReminder = vm::updateReminder,
                                        onNotificationDenied = vm::emitNotificationDenied,
                                        onSetPin = vm::setPin,
                                        onClearPin = vm::clearPin,
                                        onLockNow = vm::lockNow,
                                        onSetLanguage = vm::setLanguage,
                                        onSetThemeMode = vm::setThemeMode,
                                        onBuildJson = vm::buildJsonBackup,
                                        onBuildCsv = vm::buildCsvBackup,
                                        onNotifyExported = vm::notifyExported,
                                        onRestoreJson = vm::restoreFromJson,
                                        onWipeAllData = vm::wipeAllData,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
