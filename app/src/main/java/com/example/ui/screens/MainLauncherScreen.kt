package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.tv.foundation.lazy.grid.TvGridCells
import androidx.tv.foundation.lazy.grid.TvGridItemSpan
import androidx.tv.foundation.lazy.grid.TvLazyVerticalGrid
import androidx.tv.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.TvOff
import com.example.ui.components.OnboardingDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.model.AppItem
import com.example.ui.components.AppCard
import com.example.ui.components.AppOptionDialog
import com.example.ui.components.AppVisibilityDialog
import com.example.ui.components.AuraHubTab
import com.example.ui.components.AuraSplashOverlay
import com.example.ui.components.CategoryMoveDialog
import com.example.ui.components.CustomBannerDialog
import com.example.ui.components.FocusClickSoundObserver
import com.example.ui.components.FolderManagerDialog
import com.example.ui.components.GuestExitDialog
import com.example.ui.components.GuestModeManagerDialog
import com.example.ui.components.HeaderBar
import com.example.ui.components.HelpOverlayDialog
import com.example.ui.components.HiddenVaultDialog
import com.example.ui.components.HotkeyDialog
import com.example.ui.components.HubNavigationBar
import com.example.data.model.AppType
import com.example.ui.components.LocalFocusClickSoundEnabled
import com.example.ui.components.OledScreensaverOverlay
import com.example.ui.components.OverscanCalibratorOverlay
import com.example.ui.components.QuickControlPanel
import com.example.ui.components.QuickLaunchRow
import com.example.ui.components.RenameAppDialog
import com.example.ui.components.SettingsSidebar
import com.example.ui.components.SoloPronoCompanionShelf
import com.example.ui.components.SpotlightBanner
import com.example.ui.components.StartupAppPickerDialog
import com.example.ui.components.StartupCountdownOverlay
import com.example.ui.components.TransparencyNoticeDialog
import com.example.ui.components.TvSearchDialog
import com.example.ui.components.UsageInsightsDialog
import com.example.ui.components.VaultSettingsDialog
import com.example.ui.components.WallpaperBackground
import com.example.ui.components.WebShortcutDialog
import com.example.ui.components.localizedCategoryName
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvPrimary
import com.example.ui.theme.TvSurfaceVariant
import com.example.ui.viewmodel.LauncherViewModel
import com.soloprono.auratv.core.designsystem.LocalTvFocusClickSoundEnabled
import com.soloprono.auratv.core.designsystem.LocalTvReduceMotion
import com.soloprono.auratv.feature.ambient.ui.AmbientDeckViewModel
import com.soloprono.auratv.feature.ambient.ui.AmbientHubScreen
import com.soloprono.auratv.feature.ambient.ui.AmbientScreensaverOverlay
import com.soloprono.auratv.feature.lounge.ui.LoungeHubScreen
import com.soloprono.auratv.feature.lounge.ui.LoungeViewModel
import com.soloprono.auratv.feature.media.ui.MediaHubScreen
import com.soloprono.auratv.feature.media.ui.MediaHubViewModel
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun MainLauncherScreen(
    viewModel: LauncherViewModel,
    ambientViewModel: AmbientDeckViewModel = viewModel(),
    loungeViewModel: LoungeViewModel = viewModel(),
    mediaHubViewModel: MediaHubViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val allApps by viewModel.allApps.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val hubSettings by viewModel.hubSettings.collectAsStateWithLifecycle()
    val cacheUsageMb by viewModel.cacheUsageMb.collectAsStateWithLifecycle()
    val loungeUiState by loungeViewModel.uiState.collectAsStateWithLifecycle()
    val mediaUiState by mediaHubViewModel.uiState.collectAsStateWithLifecycle()
    val isSettingsLoaded by viewModel.isSettingsLoaded.collectAsStateWithLifecycle()
    val isAppsLoaded by viewModel.isAppsLoaded.collectAsStateWithLifecycle()
    var activeHubTab by remember { mutableStateOf(AuraHubTab.HOME) }

    // Automatically pause Lo-Fi Lounge soundscapes when playing a video or song in Media Hub
    LaunchedEffect(mediaUiState.activePlayback) {
        if (mediaUiState.activePlayback != null && loungeUiState.isPlaying) {
            loungeViewModel.pausePlayback()
        }
    }
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val storageInfo by viewModel.storageInfo.collectAsStateWithLifecycle()

    // Dialog state
    val selectedAppForOptions by viewModel.selectedAppForOptions.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
    val showHelpOverlay by viewModel.showHelpOverlay.collectAsStateWithLifecycle()
    val showVaultUnlockModal by viewModel.showVaultUnlockModal.collectAsStateWithLifecycle()
    val showCustomBannerDialogForApp by viewModel.showCustomBannerDialogForApp.collectAsStateWithLifecycle()
    val showHotkeyDialogForApp by viewModel.showHotkeyDialogForApp.collectAsStateWithLifecycle()
    val showCategoryDialogForApp by viewModel.showCategoryDialogForApp.collectAsStateWithLifecycle()
    val showTransparencyNotice by viewModel.showTransparencyNotice.collectAsStateWithLifecycle()
    val showAppVisibilityManager by viewModel.showAppVisibilityManager.collectAsStateWithLifecycle()
    val showFolderManager by viewModel.showFolderManager.collectAsStateWithLifecycle()
    val showRenameDialogForApp by viewModel.showRenameDialogForApp.collectAsStateWithLifecycle()
    val showVaultSettings by viewModel.showVaultSettings.collectAsStateWithLifecycle()
    val showUsageInsights by viewModel.showUsageInsights.collectAsStateWithLifecycle()
    val showTvSearchDialog by viewModel.showTvSearchDialog.collectAsStateWithLifecycle()
    val showStartupAppPicker by viewModel.showStartupAppPicker.collectAsStateWithLifecycle()
    val hasHandledStartupAutoLaunch by viewModel.hasHandledStartupAutoLaunch.collectAsStateWithLifecycle()
    val showGuestModeManager by viewModel.showGuestModeManager.collectAsStateWithLifecycle()
    val showGuestExitDialog by viewModel.showGuestExitDialog.collectAsStateWithLifecycle()
    val showWebShortcutDialog by viewModel.showWebShortcutDialog.collectAsStateWithLifecycle()
    val editingWebShortcut by viewModel.editingWebShortcut.collectAsStateWithLifecycle()
    val sleepTimerRemainingSeconds by viewModel.sleepTimerRemainingSeconds.collectAsStateWithLifecycle()
    val sleepTimerScreensaverRequested by viewModel.sleepTimerScreensaverRequested.collectAsStateWithLifecycle()
    val showQuickPanel by viewModel.showQuickPanel.collectAsStateWithLifecycle()
    val isReorderMode by viewModel.isReorderMode.collectAsStateWithLifecycle()
    val showOverscanCalibrator by viewModel.showOverscanCalibrator.collectAsStateWithLifecycle()
    var activeStartupApp by remember { mutableStateOf<AppItem?>(null) }
    var isHeaderSearchFocused by remember { mutableStateOf(false) }

    val hasBlockingOverlay = !isSettingsLoaded ||
        !settings.isOnboardingCompleted ||
        showTransparencyNotice ||
        activeStartupApp != null ||
        showOverscanCalibrator ||
        showSettings ||
        showHelpOverlay ||
        showVaultUnlockModal ||
        showCustomBannerDialogForApp != null ||
        showHotkeyDialogForApp != null ||
        showCategoryDialogForApp != null ||
        showAppVisibilityManager ||
        showFolderManager ||
        showRenameDialogForApp != null ||
        showVaultSettings ||
        showUsageInsights ||
        showTvSearchDialog ||
        showStartupAppPicker ||
        showGuestModeManager ||
        showGuestExitDialog ||
        showWebShortcutDialog ||
        selectedAppForOptions != null ||
        loungeUiState.isOledBlackoutActive ||
        mediaUiState.activePlayback != null

    LaunchedEffect(settings.isGuestModeEnabled) {
        if (settings.isGuestModeEnabled && activeHubTab != AuraHubTab.HOME) {
            activeHubTab = AuraHubTab.HOME
        }
    }

    BackHandler(enabled = !isReorderMode && activeHubTab != AuraHubTab.HOME && !hasBlockingOverlay) {
        activeHubTab = AuraHubTab.HOME
    }

    BackHandler(enabled = isReorderMode) {
        viewModel.isReorderMode.value = false
    }

    LaunchedEffect(
        isSettingsLoaded,
        settings.hasAcceptedTransparency,
        settings.isOnboardingCompleted,
        settings.startupAppPackage,
        settings.isGuestModeEnabled,
        allApps,
        hasHandledStartupAutoLaunch
    ) {
        if (isSettingsLoaded &&
            !hasHandledStartupAutoLaunch &&
            settings.hasAcceptedTransparency &&
            settings.isOnboardingCompleted &&
            allApps.isNotEmpty()
        ) {
            viewModel.hasHandledStartupAutoLaunch.value = true
            if (settings.startupAppPackage.isNotBlank()) {
                val target = allApps.firstOrNull {
                    it.packageName == settings.startupAppPackage &&
                        (!settings.isGuestModeEnabled || (it.isGuestApproved && !it.isHidden))
                }
                if (target != null) {
                    activeStartupApp = target
                }
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshInstalledApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val context = LocalContext.current
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                viewModel.searchQuery.value = spokenText
            }
        }
    }

    val launchVoiceSearch = remember {
        {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, context.getString(R.string.voice_search_prompt))
            }
            try {
                speechRecognizerLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(context, context.getString(R.string.voice_search_not_available), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val dynamicAccentColor = remember(settings.accentColorHex) {
        try {
            Color(android.graphics.Color.parseColor(settings.accentColorHex))
        } catch (_: Exception) {
            TvFocusGlow
        }
    }

    // Category app counts (respects Guest Mode + hidden vault + auto-hide sideloaded)
    val categoryCounts = remember(allApps, isVaultUnlocked, settings.autoHideSideloaded, settings.isGuestModeEnabled) {
        val visibleApps = allApps.filter { app ->
            if (settings.isGuestModeEnabled && (!app.isGuestApproved || app.isHidden)) return@filter false
            if (app.isHidden && !isVaultUnlocked) return@filter false
            if (settings.autoHideSideloaded && app.appType == AppType.SIDELOADED && !isVaultUnlocked) return@filter false
            true
        }
        val map = mutableMapOf<String, Int>()
        map["All"] = visibleApps.size
        visibleApps.forEach { app ->
            map[app.category] = (map[app.category] ?: 0) + 1
        }
        map
    }

    // Derive list of available categories without cluttering bar with empty unused tabs
    val categoryList = remember(allApps, settings.categoriesOrder, categoryCounts, selectedCategory, settings.isGuestModeEnabled) {
        val baseCategories = listOf("Favorites", "Games", "Media", "Tools", "TV Apps", "Sideloaded", "Streaming", "System")
        val customFolders = settings.categoriesOrder.split(",").map { it.trim() }.filter { it.isNotEmpty() && it != "All" }
        val appCategories = allApps.map { it.category }.distinct().filter { it != "All" }
        (listOf("All") + (customFolders + baseCategories + appCategories))
            .distinct()
            .filter { cat ->
                if (settings.isGuestModeEnabled) {
                    cat == "All" || cat == selectedCategory || (categoryCounts[cat] ?: 0) > 0
                } else {
                    cat == "All" ||
                        cat == "Favorites" ||
                        cat == selectedCategory ||
                        customFolders.contains(cat) ||
                        (categoryCounts[cat] ?: 0) > 0
                }
            }
    }

    // Filter & Sort apps
    val filteredApps = remember(allApps, searchQuery, selectedCategory, isVaultUnlocked, settings.sortOrder, settings.autoHideSideloaded, settings.isGuestModeEnabled) {
        val baseFiltered = allApps.filter { app ->
            // Guest Mode filter
            if (settings.isGuestModeEnabled && (!app.isGuestApproved || app.isHidden)) return@filter false
            // Vault filter
            if (app.isHidden && !isVaultUnlocked) return@filter false
            // Auto-hide sideloaded filter
            if (settings.autoHideSideloaded && app.appType == AppType.SIDELOADED && !isVaultUnlocked) return@filter false

            // Category filter
            if (selectedCategory != "All" && app.category != selectedCategory) return@filter false

            // Search filter
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim().lowercase()
                val matchName = app.label.lowercase().contains(q)
                val matchPkg = app.packageName.lowercase().contains(q)
                if (!matchName && !matchPkg) return@filter false
            }

            true
        }

        when (settings.sortOrder) {
            "RECENTLY_USED" -> {
                baseFiltered.sortedWith(
                    compareByDescending<AppItem> { it.lastLaunchedTime }
                        .thenByDescending { it.launchCount }
                        .thenBy { it.label.lowercase() }
                )
            }
            "FREQUENTLY_USED" -> {
                baseFiltered.sortedWith(
                    compareByDescending<AppItem> { it.launchCount }
                        .thenByDescending { it.lastLaunchedTime }
                        .thenBy { it.label.lowercase() }
                )
            }
            "INSTALL_DATE" -> {
                baseFiltered.sortedWith(
                    compareByDescending<AppItem> { it.firstInstallTime }
                        .thenBy { it.label.lowercase() }
                )
            }
            "CUSTOM" -> {
                baseFiltered.sortedWith(
                    compareBy<AppItem> { it.displayOrder }
                        .thenBy { if (it.category == "Favorites") 0 else 1 }
                        .thenBy { it.label.lowercase() }
                )
            }
            else -> { // "ALPHABETICAL"
                baseFiltered.sortedWith(
                    compareBy<AppItem> { if (it.category == "Favorites") 0 else 1 }
                        .thenBy { it.label.lowercase() }
                )
            }
        }
    }

    // Quick-launch row (Favorites + Recently launched, fallback to top visible apps)
    val quickLaunchApps = remember(allApps, isVaultUnlocked, settings.autoHideSideloaded, settings.isGuestModeEnabled) {
        val visible = allApps.filter { app ->
            if (settings.isGuestModeEnabled && (!app.isGuestApproved || app.isHidden)) return@filter false
            if (app.isHidden && !isVaultUnlocked) return@filter false
            if (settings.autoHideSideloaded && app.appType == AppType.SIDELOADED && !isVaultUnlocked) return@filter false
            true
        }
        val favorites = visible.filter { it.category == "Favorites" }
        val recent = visible
            .filter { it.lastLaunchedTime > 0L && it.category != "Favorites" }
            .sortedByDescending { it.lastLaunchedTime }
        val combined = (favorites + recent).distinctBy { it.packageName }
        if (combined.isNotEmpty()) {
            combined.take(8)
        } else {
            visible.take(6)
        }
    }

    // Currently focused or pinned app for Spotlight Banner
    var focusedPackageName by remember { mutableStateOf<String?>(null) }
    val pinnedSpotlightApp = remember(settings.pinnedSpotlightPackage, allApps, isVaultUnlocked, settings.autoHideSideloaded, settings.isGuestModeEnabled) {
        val pkg = settings.pinnedSpotlightPackage
        if (pkg.isBlank()) null
        else allApps.firstOrNull { app ->
            app.packageName == pkg &&
                (!settings.isGuestModeEnabled || (app.isGuestApproved && !app.isHidden)) &&
                (!app.isHidden || isVaultUnlocked) &&
                (!settings.autoHideSideloaded || app.appType != AppType.SIDELOADED || isVaultUnlocked)
        }
    }
    val spotlightApp = remember(pinnedSpotlightApp, focusedPackageName, filteredApps, quickLaunchApps) {
        if (pinnedSpotlightApp != null) {
            pinnedSpotlightApp
        } else {
            val fromGrid = filteredApps.firstOrNull { it.packageName == focusedPackageName }
            val fromQuick = quickLaunchApps.firstOrNull { it.packageName == focusedPackageName }
            fromGrid ?: fromQuick ?: filteredApps.firstOrNull() ?: quickLaunchApps.firstOrNull()
        }
    }

    // Group apps for category section headers (respect custom categoriesOrder)
    val groupedApps = remember(filteredApps, categoryList) {
        val orderIndex = categoryList.withIndex().associate { it.value to it.index }
        filteredApps
            .groupBy { it.category }
            .entries
            .sortedBy { orderIndex[it.key] ?: Int.MAX_VALUE }
            .associate { it.key to it.value }
    }

    // OLED Screensaver, Sleep Timer & Night Dim State
    var lastActivityTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isScreensaverActive by remember { mutableStateOf(false) }

    LaunchedEffect(sleepTimerScreensaverRequested) {
        if (sleepTimerScreensaverRequested) {
            isScreensaverActive = true
            viewModel.sleepTimerScreensaverRequested.value = false
        }
    }

    var currentHour by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    LaunchedEffect(Unit) {
        while (true) {
            currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            kotlinx.coroutines.delay(60_000L)
        }
    }
    val isNightDimActive = remember(settings.nightDimEnabled, settings.nightDimStartHour, settings.nightDimEndHour, currentHour) {
        if (!settings.nightDimEnabled) {
            false
        } else if (settings.nightDimStartHour > settings.nightDimEndHour) {
            currentHour >= settings.nightDimStartHour || currentHour < settings.nightDimEndHour
        } else if (settings.nightDimStartHour < settings.nightDimEndHour) {
            currentHour in settings.nightDimStartHour until settings.nightDimEndHour
        } else {
            true
        }
    }

    LaunchedEffect(hasBlockingOverlay) {
        if (!hasBlockingOverlay) {
            lastActivityTime = System.currentTimeMillis()
        }
    }

    LaunchedEffect(settings.screensaverTimeoutMinutes, lastActivityTime, isScreensaverActive, hasBlockingOverlay) {
        if (settings.screensaverTimeoutMinutes > 0 && !isScreensaverActive && !hasBlockingOverlay) {
            val timeoutMillis = settings.screensaverTimeoutMinutes * 60 * 1000L
            while (true) {
                kotlinx.coroutines.delay(3000L)
                val elapsed = System.currentTimeMillis() - lastActivityTime
                if (elapsed >= timeoutMillis) {
                    isScreensaverActive = true
                    break
                }
            }
        }
    }

    var isContentVisible by remember { mutableStateOf(false) }
    var showSplashOverlay by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        isContentVisible = true
    }
    val introAlpha by animateFloatAsState(
        targetValue = if (isContentVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (settings.reduceMotion) 0 else 240),
        label = "introAlpha"
    )

    CompositionLocalProvider(
        LocalFocusClickSoundEnabled provides settings.focusClickSoundEnabled,
        LocalTvFocusClickSoundEnabled provides settings.focusClickSoundEnabled,
        LocalTvReduceMotion provides settings.reduceMotion
    ) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .alpha(introAlpha)
            .onKeyEvent { keyEvent ->
                lastActivityTime = System.currentTimeMillis()
                if (isScreensaverActive) {
                    if (keyEvent.type == KeyEventType.KeyUp) {
                        isScreensaverActive = false
                    }
                    return@onKeyEvent true
                }

                if (!isSettingsLoaded ||
                    !settings.isOnboardingCompleted ||
                    showTransparencyNotice ||
                    activeStartupApp != null ||
                    showOverscanCalibrator
                ) {
                    return@onKeyEvent false
                }

                if (keyEvent.type != KeyEventType.KeyUp) {
                    return@onKeyEvent false
                }

                val nativeKeyCode = keyEvent.nativeKeyEvent.keyCode
                val isVoiceKey = nativeKeyCode == KeyEvent.KEYCODE_SEARCH ||
                    nativeKeyCode == KeyEvent.KEYCODE_VOICE_ASSIST ||
                    nativeKeyCode == KeyEvent.KEYCODE_ASSIST ||
                    nativeKeyCode == 143 // KEYCODE_MIC

                if (isVoiceKey) {
                    launchVoiceSearch()
                    return@onKeyEvent true
                }

                if (keyEvent.key == Key.Guide || keyEvent.key == Key.Help) {
                    viewModel.showHelpOverlay.value = true
                    return@onKeyEvent true
                }

                if (keyEvent.key == Key.Menu) {
                    if (settings.isGuestModeEnabled) {
                        viewModel.showGuestExitDialog.value = true
                    } else {
                        viewModel.showSettings.value = true
                    }
                    return@onKeyEvent true
                }

                // Remote Number Hotkeys (0-9) — active on Home tab only
                val hotkeyNumber = if (activeHubTab != AuraHubTab.HOME) null else when (keyEvent.key) {
                    Key.Zero, Key.NumPad0 -> 0
                    Key.One, Key.NumPad1 -> 1
                    Key.Two, Key.NumPad2 -> 2
                    Key.Three, Key.NumPad3 -> 3
                    Key.Four, Key.NumPad4 -> 4
                    Key.Five, Key.NumPad5 -> 5
                    Key.Six, Key.NumPad6 -> 6
                    Key.Seven, Key.NumPad7 -> 7
                    Key.Eight, Key.NumPad8 -> 8
                    Key.Nine, Key.NumPad9 -> 9
                    else -> null
                }

                if (hotkeyNumber != null) {
                    if (isHeaderSearchFocused || isReorderMode) {
                        false
                    } else {
                        viewModel.launchAppByHotkey(hotkeyNumber)
                    }
                } else {
                    if (!isReorderMode && !showQuickPanel) {
                        // Secret D-Pad Sequence Registration
                        when (keyEvent.key) {
                            Key.DirectionUp -> viewModel.registerDpadKey("UP")
                            Key.DirectionDown -> viewModel.registerDpadKey("DOWN")
                            Key.DirectionLeft -> viewModel.registerDpadKey("LEFT")
                            Key.DirectionRight -> viewModel.registerDpadKey("RIGHT")
                        }
                    }
                    false
                }
            }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Wallpaper Background
            WallpaperBackground(
                wallpaperUri = settings.wallpaperUri,
                dimLevel = settings.wallpaperDimLevel,
                reduceMotion = settings.reduceMotion,
                isNightDimActive = isNightDimActive
            )

            val overscanPadding by animateDpAsState(
                targetValue = settings.overscanMarginDp.coerceIn(0, 48).dp,
                animationSpec = if (settings.reduceMotion) tween(0) else spring(dampingRatio = 0.8f, stiffness = 360f),
                label = "overscanMarginPadding"
            )

            // Content Overlay (Respects overscan calibration while Wallpaper stays full-bleed)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(overscanPadding)
            ) {
                // Single unified top bar shared consistently across all 4 pillars (zero layout jump)
                val storageSummary = if (storageInfo.totalBytes > 0L) {
                    val freeGb = storageInfo.freeBytes / (1024.0 * 1024.0 * 1024.0)
                    String.format(java.util.Locale.getDefault(), "%.1f GB %s", freeGb, stringResource(R.string.free_space))
                } else {
                    null
                }
                HubNavigationBar(
                    selectedTab = activeHubTab,
                    isLoungeAudioPlaying = loungeUiState.isPlaying,
                    accentColor = dynamicAccentColor,
                    reduceMotion = settings.reduceMotion,
                    use24HourClock = settings.use24HourClock,
                    showClockWidget = settings.showClockWidget,
                    searchQuery = searchQuery,
                    onClearSearch = { viewModel.searchQuery.value = "" },
                    onOpenSearch = { viewModel.showTvSearchDialog.value = true },
                    isQuickPanelOpen = showQuickPanel,
                    onToggleQuickPanel = { viewModel.toggleQuickPanel() },
                    onOpenSettings = {
                        viewModel.showQuickPanel.value = false
                        viewModel.showSettings.value = true
                    },
                    isGuestModeEnabled = settings.isGuestModeEnabled,
                    onOpenGuestExit = { viewModel.showGuestExitDialog.value = true },
                    sleepTimerRemainingSeconds = sleepTimerRemainingSeconds,
                    onClickSleepTimer = { viewModel.cancelSleepTimer() },
                    onSelectTab = { nextTab ->
                        activeHubTab = nextTab
                        if (nextTab != AuraHubTab.HOME) {
                            viewModel.isReorderMode.value = false
                            viewModel.showQuickPanel.value = false
                        }
                    }
                )

                // Slide-Down TV Quick Control Panel (includes Vault, Storage, Network, Remote Guide)
                QuickControlPanel(
                    visible = showQuickPanel,
                    layoutMode = settings.layoutMode,
                    isReorderMode = isReorderMode,
                    nightDimEnabled = settings.nightDimEnabled,
                    sleepTimerRemainingSeconds = sleepTimerRemainingSeconds,
                    overscanMarginDp = settings.overscanMarginDp,
                    isGuestModeEnabled = settings.isGuestModeEnabled,
                    accentColor = dynamicAccentColor,
                    reduceMotion = settings.reduceMotion,
                    onToggleLayoutMode = { viewModel.toggleLayoutMode() },
                    onToggleReorderMode = {
                        viewModel.toggleReorderMode()
                        if (viewModel.isReorderMode.value && settings.sortOrder != "CUSTOM") {
                            viewModel.setSortOrder("CUSTOM")
                        }
                    },
                    onToggleNightDim = { viewModel.toggleNightDim() },
                    onCycleSleepTimer = { viewModel.cycleSleepTimer() },
                    onStartScreensaver = { isScreensaverActive = true },
                    onOpenOverscanCalibrator = { viewModel.showOverscanCalibrator.value = true },
                    onRefreshApps = { viewModel.refreshInstalledApps(showToast = true) },
                    onOpenDisplaySettings = { viewModel.openDisplaySettings() },
                    onOpenSoundSettings = { viewModel.openSoundSettings() },
                    onOpenBluetoothSettings = { viewModel.openBluetoothSettings() },
                    onOpenSystemSettings = { viewModel.openSystemSettings() },
                    onDismiss = { viewModel.showQuickPanel.value = false },
                    isVaultUnlocked = isVaultUnlocked,
                    onOpenVault = { viewModel.showVaultUnlockModal.value = true },
                    storageSummary = storageSummary,
                    onOpenStorageSettings = { viewModel.openStorageSettings() },
                    onOpenNetworkSettings = { viewModel.openNetworkSettings() },
                    onOpenHelp = { viewModel.showHelpOverlay.value = true }
                )

                AnimatedContent(
                    targetState = activeHubTab,
                    transitionSpec = {
                        if (settings.reduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                        }
                    },
                    label = "hubTabTransition",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { currentTab ->
                    when (currentTab) {
                        AuraHubTab.AMBIENT -> {
                            AmbientHubScreen(
                                viewModel = ambientViewModel,
                                accentColor = dynamicAccentColor,
                                use24HourClock = settings.use24HourClock,
                                reduceMotion = settings.reduceMotion,
                                onStartAmbientScreensaver = { isScreensaverActive = true }
                            )
                        }

                        AuraHubTab.LOUNGE -> {
                            LoungeHubScreen(
                                viewModel = loungeViewModel,
                                accentColor = dynamicAccentColor,
                                use24HourClock = settings.use24HourClock,
                                reduceMotion = settings.reduceMotion
                            )
                        }

                        AuraHubTab.MEDIA -> {
                            MediaHubScreen(
                                viewModel = mediaHubViewModel,
                                accentColor = dynamicAccentColor,
                                reduceMotion = settings.reduceMotion
                            )
                        }

                        AuraHubTab.HOME -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                // Dynamic Category Filter Row + Add URL Pill + Quick Sort Cycle Pill
                CategoryFilterRow(
                    categories = categoryList,
                    categoryCounts = categoryCounts,
                    selectedCategory = selectedCategory,
                    sortOrder = settings.sortOrder,
                    accentColor = dynamicAccentColor,
                    reduceMotion = settings.reduceMotion,
                    onSelectCategory = { viewModel.selectedCategory.value = it },
                    onAddWebShortcut = if (settings.isGuestModeEnabled) null else ({
                        viewModel.editingWebShortcut.value = null
                        viewModel.showWebShortcutDialog.value = true
                    }),
                    onCycleSortOrder = {
                        val orderCycle = listOf(
                            "ALPHABETICAL",
                            "CUSTOM",
                            "RECENTLY_USED",
                            "FREQUENTLY_USED",
                            "INSTALL_DATE"
                        )
                        val idx = orderCycle.indexOf(settings.sortOrder)
                        val next = orderCycle[(idx + 1) % orderCycle.size]
                        viewModel.setSortOrder(next)
                    }
                )

                // Reorder Mode Active Banner
                AnimatedVisibility(
                    visible = isReorderMode && !settings.isGuestModeEnabled,
                    enter = if (settings.reduceMotion) fadeIn(tween(0)) else expandVertically() + fadeIn(),
                    exit = if (settings.reduceMotion) fadeOut(tween(0)) else shrinkVertically() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(dynamicAccentColor.copy(alpha = 0.16f))
                            .border(1.dp, dynamicAccentColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("reorder_mode_banner"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = dynamicAccentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.reorder_mode_banner_hint),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        var isDoneFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDoneFocused) Color.White else dynamicAccentColor)
                                .onFocusChanged { isDoneFocused = it.isFocused }
                                .focusable()
                                .clickable { viewModel.isReorderMode.value = false }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("btn_done_reorder"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.done),
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // App Grid / Category Rows Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (filteredApps.isNotEmpty()) {
                        val effectiveReorder = isReorderMode && !settings.isGuestModeEnabled
                        AnimatedContent(
                            targetState = settings.layoutMode,
                            transitionSpec = {
                                if (settings.reduceMotion) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                                }
                            },
                            label = "layoutModeTransition"
                        ) { activeLayoutMode ->
                            if (activeLayoutMode == "ROWS") {
                                val rowCardWidth = if (settings.cardRatio == "16:9") {
                                    when (settings.columnsCount) {
                                        4 -> 224.dp
                                        5 -> 188.dp
                                        6 -> 162.dp
                                        else -> 142.dp
                                    }
                                } else {
                                    when (settings.columnsCount) {
                                        4 -> 156.dp
                                        5 -> 136.dp
                                        6 -> 118.dp
                                        else -> 104.dp
                                    }
                                }
                                LazyColumn(
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("app_rows_list")
                                ) {
                                    if (settings.showSpotlightBanner && spotlightApp != null && searchQuery.isBlank()) {
                                        item(key = "rows_spotlight_banner") {
                                            SpotlightBanner(
                                                app = spotlightApp,
                                                accentColor = dynamicAccentColor,
                                                reduceMotion = settings.reduceMotion,
                                                onLaunch = { viewModel.launchApp(it) },
                                                onOptions = if (settings.isGuestModeEnabled) null else ({ viewModel.selectedAppForOptions.value = it }),
                                                isPinned = settings.pinnedSpotlightPackage == spotlightApp.packageName && settings.pinnedSpotlightPackage.isNotBlank(),
                                                onTogglePin = if (settings.isGuestModeEnabled) null else ({ viewModel.togglePinSpotlight(it) }),
                                                modifier = Modifier.padding(bottom = 12.dp)
                                            )
                                        }
                                    }

                                    if (settings.showQuickLaunchRow && selectedCategory == "All" && searchQuery.isBlank() && quickLaunchApps.isNotEmpty()) {
                                        item(key = "rows_quick_launch") {
                                            QuickLaunchRow(
                                                apps = quickLaunchApps,
                                                accentColor = dynamicAccentColor,
                                                accentColorHex = settings.accentColorHex,
                                                usePaletteExtraction = settings.usePaletteExtraction,
                                                reduceMotion = settings.reduceMotion,
                                                showBadges = settings.showAppBadges,
                                                onLaunch = { viewModel.launchApp(it) },
                                                onOptions = if (settings.isGuestModeEnabled) null else ({ viewModel.selectedAppForOptions.value = it }),
                                                onFocused = { focusedPackageName = it.packageName },
                                                modifier = Modifier.padding(bottom = 10.dp)
                                            )
                                        }
                                    }

                                    groupedApps.forEach { (catName, appsInCat) ->
                                        item(key = "row_section_$catName") {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 24.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(4.dp)
                                                            .height(16.dp)
                                                            .clip(RoundedCornerShape(2.dp))
                                                            .background(dynamicAccentColor)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = localizedCategoryName(catName).uppercase(),
                                                        color = Color.White.copy(alpha = 0.92f),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 1.2.sp
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "(${appsInCat.size})",
                                                        color = Color.White.copy(alpha = 0.45f),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }

                                                LazyRow(
                                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("category_row_$catName")
                                                ) {
                                                    items(
                                                        items = appsInCat,
                                                        key = { it.packageName }
                                                    ) { app ->
                                                        val idx = appsInCat.indexOfFirst { it.packageName == app.packageName }
                                                        AppCard(
                                                            app = app,
                                                            cardRatio = settings.cardRatio,
                                                            showLabels = settings.showLabels,
                                                            reduceMotion = settings.reduceMotion,
                                                            onLaunch = { viewModel.launchApp(it) },
                                                            onOptions = if (settings.isGuestModeEnabled) null else ({ viewModel.selectedAppForOptions.value = it }),
                                                            accentColorHex = settings.accentColorHex,
                                                            usePaletteExtraction = settings.usePaletteExtraction,
                                                            showBadges = settings.showAppBadges,
                                                            isReorderMode = effectiveReorder,
                                                            canMoveLeft = idx > 0,
                                                            canMoveRight = idx in 0 until appsInCat.lastIndex,
                                                            onMoveLeft = { viewModel.moveAppInOrder(app, -1, appsInCat, showFeedbackToast = false) },
                                                            onMoveRight = { viewModel.moveAppInOrder(app, 1, appsInCat, showFeedbackToast = false) },
                                                            onExitReorderMode = { viewModel.isReorderMode.value = false },
                                                            onFocused = { focusedPackageName = it.packageName },
                                                            modifier = Modifier.width(rowCardWidth)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (hubSettings.showSoloPronoShelf && !settings.isGuestModeEnabled && selectedCategory == "All" && searchQuery.isBlank()) {
                                        item(key = "rows_soloprono_shelf") {
                                            SoloPronoCompanionShelf(
                                                accentColor = dynamicAccentColor,
                                                reduceMotion = settings.reduceMotion,
                                                modifier = Modifier.padding(horizontal = 24.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                TvLazyVerticalGrid(
                                    columns = TvGridCells.Fixed(settings.columnsCount.coerceIn(4, 7)),
                                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 28.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("app_grid")
                                ) {
                                    // Focused-App / Pinned Spotlight Banner
                                    if (settings.showSpotlightBanner && spotlightApp != null && searchQuery.isBlank()) {
                                        item(span = { TvGridItemSpan(maxLineSpan) }, key = "spotlight_banner") {
                                            SpotlightBanner(
                                                app = spotlightApp,
                                                accentColor = dynamicAccentColor,
                                                reduceMotion = settings.reduceMotion,
                                                onLaunch = { viewModel.launchApp(it) },
                                                onOptions = if (settings.isGuestModeEnabled) null else ({ viewModel.selectedAppForOptions.value = it }),
                                                isPinned = settings.pinnedSpotlightPackage == spotlightApp.packageName && settings.pinnedSpotlightPackage.isNotBlank(),
                                                onTogglePin = if (settings.isGuestModeEnabled) null else ({ viewModel.togglePinSpotlight(it) }),
                                                modifier = Modifier.padding(bottom = 10.dp)
                                            )
                                        }
                                    }

                                    // Quick-Launch Row
                                    if (settings.showQuickLaunchRow && selectedCategory == "All" && searchQuery.isBlank() && quickLaunchApps.isNotEmpty()) {
                                        item(span = { TvGridItemSpan(maxLineSpan) }, key = "quick_launch_row") {
                                            QuickLaunchRow(
                                                apps = quickLaunchApps,
                                                accentColor = dynamicAccentColor,
                                                accentColorHex = settings.accentColorHex,
                                                usePaletteExtraction = settings.usePaletteExtraction,
                                                reduceMotion = settings.reduceMotion,
                                                showBadges = settings.showAppBadges,
                                                onLaunch = { viewModel.launchApp(it) },
                                                onOptions = if (settings.isGuestModeEnabled) null else ({ viewModel.selectedAppForOptions.value = it }),
                                                onFocused = { focusedPackageName = it.packageName },
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            )
                                        }
                                    }

                                    if (settings.showCategoryHeaders) {
                                        groupedApps.forEach { (catName, appsInCat) ->
                                            item(span = { TvGridItemSpan(maxLineSpan) }, key = "header_$catName") {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 12.dp, bottom = 6.dp, start = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(4.dp)
                                                            .height(16.dp)
                                                            .clip(RoundedCornerShape(2.dp))
                                                            .background(dynamicAccentColor)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = localizedCategoryName(catName).uppercase(),
                                                        color = Color.White.copy(alpha = 0.9f),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 1.2.sp
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "(${appsInCat.size})",
                                                        color = Color.White.copy(alpha = 0.4f),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                            items(
                                                items = appsInCat,
                                                key = { it.packageName }
                                            ) { app ->
                                                val idx = appsInCat.indexOfFirst { it.packageName == app.packageName }
                                                AppCard(
                                                    app = app,
                                                    cardRatio = settings.cardRatio,
                                                    showLabels = settings.showLabels,
                                                    reduceMotion = settings.reduceMotion,
                                                    onLaunch = { viewModel.launchApp(it) },
                                                    onOptions = if (settings.isGuestModeEnabled) null else ({ viewModel.selectedAppForOptions.value = it }),
                                                    accentColorHex = settings.accentColorHex,
                                                    usePaletteExtraction = settings.usePaletteExtraction,
                                                    showBadges = settings.showAppBadges,
                                                    isReorderMode = effectiveReorder,
                                                    canMoveLeft = idx > 0,
                                                    canMoveRight = idx in 0 until appsInCat.lastIndex,
                                                    onMoveLeft = { viewModel.moveAppInOrder(app, -1, appsInCat, showFeedbackToast = false) },
                                                    onMoveRight = { viewModel.moveAppInOrder(app, 1, appsInCat, showFeedbackToast = false) },
                                                    onExitReorderMode = { viewModel.isReorderMode.value = false },
                                                    onFocused = { focusedPackageName = it.packageName }
                                                )
                                            }
                                        }
                                    } else {
                                        items(
                                            items = filteredApps,
                                            key = { it.packageName }
                                        ) { app ->
                                            val idx = filteredApps.indexOfFirst { it.packageName == app.packageName }
                                            AppCard(
                                                app = app,
                                                cardRatio = settings.cardRatio,
                                                showLabels = settings.showLabels,
                                                reduceMotion = settings.reduceMotion,
                                                onLaunch = { viewModel.launchApp(it) },
                                                onOptions = if (settings.isGuestModeEnabled) null else ({ viewModel.selectedAppForOptions.value = it }),
                                                accentColorHex = settings.accentColorHex,
                                                usePaletteExtraction = settings.usePaletteExtraction,
                                                showBadges = settings.showAppBadges,
                                                isReorderMode = effectiveReorder,
                                                canMoveLeft = idx > 0,
                                                canMoveRight = idx in 0 until filteredApps.lastIndex,
                                                onMoveLeft = { viewModel.moveAppInOrder(app, -1, filteredApps, showFeedbackToast = false) },
                                                onMoveRight = { viewModel.moveAppInOrder(app, 1, filteredApps, showFeedbackToast = false) },
                                                onExitReorderMode = { viewModel.isReorderMode.value = false },
                                                onFocused = { focusedPackageName = it.packageName }
                                            )
                                        }
                                    }

                                    if (hubSettings.showSoloPronoShelf && !settings.isGuestModeEnabled && selectedCategory == "All" && searchQuery.isBlank()) {
                                        item(span = { TvGridItemSpan(maxLineSpan) }, key = "grid_soloprono_shelf") {
                                            SoloPronoCompanionShelf(
                                                accentColor = dynamicAccentColor,
                                                reduceMotion = settings.reduceMotion
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else if (!isAppsLoaded) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                androidx.compose.material3.CircularProgressIndicator(
                                    color = dynamicAccentColor,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = stringResource(R.string.loading_tv_apps),
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        // Empty State
                        EmptyStateView(
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            isVaultUnlocked = isVaultUnlocked,
                            accentColor = dynamicAccentColor
                        )
                    }
                }

                // Auto-fade Remote Control Shortcuts Hint Bar after 9s so more app rows stay visible
                var showRemoteHintBar by remember(activeHubTab) { mutableStateOf(true) }
                LaunchedEffect(activeHubTab) {
                    if (activeHubTab == AuraHubTab.HOME) {
                        showRemoteHintBar = true
                        delay(9_000L)
                        showRemoteHintBar = false
                    }
                }
                AnimatedVisibility(
                    visible = showRemoteHintBar,
                    enter = fadeIn(tween(200)) + expandVertically(),
                    exit = fadeOut(tween(450)) + shrinkVertically()
                ) {
                    RemoteControlShortcutsBar()
                }
                            }
                        }
                    }
                }
            }

            // Dialogs
            if (!settings.isGuestModeEnabled) {
            selectedAppForOptions?.let { app ->
                val siblingList = remember(app, settings.layoutMode, settings.showCategoryHeaders, groupedApps, filteredApps) {
                    if (settings.layoutMode == "ROWS" || settings.showCategoryHeaders) {
                        groupedApps[app.category] ?: filteredApps
                    } else {
                        filteredApps
                    }
                }
                val idxInSiblings = siblingList.indexOfFirst { it.packageName == app.packageName }
                AppOptionDialog(
                    app = app,
                    onDismiss = { viewModel.selectedAppForOptions.value = null },
                    onLaunch = { viewModel.launchApp(it) },
                    onToggleFavorite = { viewModel.toggleAppFavorite(it) },
                    onDeepStopInfo = { viewModel.openAppDetails(it) },
                    onOpenCustomBanner = { viewModel.showCustomBannerDialogForApp.value = it },
                    onOpenHotkeyAssign = { viewModel.showHotkeyDialogForApp.value = it },
                    onOpenCategoryMove = { viewModel.showCategoryDialogForApp.value = it },
                    onToggleHide = { viewModel.toggleAppHidden(it) },
                    onOpenRename = { viewModel.showRenameDialogForApp.value = it },
                    onUninstall = { viewModel.uninstallApp(it) },
                    canMoveLeft = idxInSiblings > 0,
                    canMoveRight = idxInSiblings in 0 until siblingList.lastIndex,
                    onMoveLeft = { target -> viewModel.moveAppInOrder(target, -1, siblingList) },
                    onMoveRight = { target -> viewModel.moveAppInOrder(target, 1, siblingList) },
                    onStartReorderMode = {
                        viewModel.isReorderMode.value = true
                        if (settings.sortOrder != "CUSTOM") {
                            viewModel.setSortOrder("CUSTOM")
                        }
                    },
                    isSpotlightPinned = settings.pinnedSpotlightPackage == app.packageName && settings.pinnedSpotlightPackage.isNotBlank(),
                    onTogglePinSpotlight = { viewModel.togglePinSpotlight(it) },
                    onEditWebShortcut = { target ->
                        viewModel.editingWebShortcut.value = target
                        viewModel.showWebShortcutDialog.value = true
                    },
                    onDeleteWebShortcut = { target -> viewModel.deleteWebShortcut(target) },
                    accentColor = dynamicAccentColor
                )
            }

            showRenameDialogForApp?.let { app ->
                RenameAppDialog(
                    app = app,
                    accentColor = dynamicAccentColor,
                    onDismiss = { viewModel.showRenameDialogForApp.value = null },
                    onSaveTitle = { newTitle -> viewModel.setCustomTitle(app, newTitle) }
                )
            }

            showCustomBannerDialogForApp?.let { app ->
                CustomBannerDialog(
                    app = app,
                    accentColor = dynamicAccentColor,
                    onDismiss = { viewModel.showCustomBannerDialogForApp.value = null },
                    onSaveBannerPath = { bannerPath ->
                        viewModel.setCustomBanner(app, bannerPath)
                    }
                )
            }

            showHotkeyDialogForApp?.let { app ->
                HotkeyDialog(
                    app = app,
                    allApps = allApps,
                    accentColor = dynamicAccentColor,
                    onDismiss = { viewModel.showHotkeyDialogForApp.value = null },
                    onSetHotkey = { key ->
                        viewModel.setFastLaunchHotkey(app, key)
                    }
                )
            }

            showCategoryDialogForApp?.let { app ->
                CategoryMoveDialog(
                    app = app,
                    existingCategories = categoryList,
                    accentColor = dynamicAccentColor,
                    onDismiss = { viewModel.showCategoryDialogForApp.value = null },
                    onMoveCategory = { newCategory ->
                        viewModel.setAppCategory(app, newCategory)
                    }
                )
            }

            if (showAppVisibilityManager) {
                AppVisibilityDialog(
                    allApps = allApps,
                    accentColor = dynamicAccentColor,
                    onToggleVisibility = { viewModel.toggleAppHidden(it) },
                    onUnhideAll = { viewModel.unhideAllApps() },
                    onHideSideloaded = { viewModel.hideAllSideloadedApps() },
                    onDismiss = { viewModel.showAppVisibilityManager.value = false }
                )
            }

            if (showFolderManager) {
                val orderedFolders = remember(settings.categoriesOrder) {
                    settings.categoriesOrder.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                }
                FolderManagerDialog(
                    allApps = allApps,
                    existingCategories = categoryList,
                    categoriesOrder = orderedFolders,
                    accentColor = dynamicAccentColor,
                    onMoveAppToCategory = { app, newCategory ->
                        viewModel.setAppCategory(app, newCategory)
                    },
                    onCreateFolder = { viewModel.createFolder(it) },
                    onRenameFolder = { oldName, newName -> viewModel.renameFolder(oldName, newName) },
                    onDeleteFolder = { viewModel.deleteFolder(it) },
                    onReorderFolders = { viewModel.reorderFolders(it) },
                    onDismiss = { viewModel.showFolderManager.value = false }
                )
            }

            if (showVaultUnlockModal) {
                HiddenVaultDialog(
                    isVaultUnlocked = isVaultUnlocked,
                    hasCustomPin = settings.vaultPinHash.isNotBlank(),
                    currentSequence = settings.vaultSequence,
                    accentColor = dynamicAccentColor,
                    onDismiss = { viewModel.showVaultUnlockModal.value = false },
                    onLockVault = { viewModel.lockVault() },
                    onOpenVaultSettings = {
                        if (!isVaultUnlocked && settings.vaultPinHash.isNotBlank()) {
                            viewModel.showSettings.value = false
                            viewModel.showVaultUnlockModal.value = true
                        } else {
                            viewModel.showVaultSettings.value = true
                        }
                    },
                    onUnlockWithCode = { code ->
                        viewModel.unlockVaultWithCode(code)
                    }
                )
            }

            if (showVaultSettings) {
                VaultSettingsDialog(
                    hasCustomPin = settings.vaultPinHash.isNotBlank(),
                    currentSequence = settings.vaultSequence,
                    isVaultUnlocked = isVaultUnlocked,
                    accentColor = dynamicAccentColor,
                    onSavePin = { viewModel.setVaultPin(it) },
                    onClearPin = { viewModel.clearVaultPin() },
                    onSaveSequence = { viewModel.setVaultSequence(it) },
                    onToggleLock = {
                        if (isVaultUnlocked) viewModel.lockVault()
                        else viewModel.showVaultUnlockModal.value = true
                    },
                    onDismiss = { viewModel.showVaultSettings.value = false }
                )
            }

            if (showSettings) {
                val startupAppLabel = remember(settings.startupAppPackage, allApps) {
                    if (settings.startupAppPackage.isBlank()) null
                    else allApps.firstOrNull { it.packageName == settings.startupAppPackage }?.label
                }
                SettingsSidebar(
                    settings = settings,
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onDismiss = { viewModel.showSettings.value = false },
                    onExportBackup = { viewModel.exportBackup() },
                    onImportBackup = { jsonText -> viewModel.importBackup(jsonText) },
                    onResetAllBanners = { viewModel.resetAllBannersAndMetadata() },
                    onToggleVaultUnlock = {
                        if (isVaultUnlocked) {
                            viewModel.lockVault()
                        } else if (settings.vaultPinHash.isNotBlank()) {
                            viewModel.showSettings.value = false
                            viewModel.showVaultUnlockModal.value = true
                        } else {
                            viewModel.isVaultUnlocked.value = true
                        }
                    },
                    onClearCache = { viewModel.clearImageCache() },
                    onOpenHelp = { viewModel.showHelpOverlay.value = true },
                    onOpenAppVisibilityManager = { viewModel.showAppVisibilityManager.value = true },
                    onOpenFolderManager = { viewModel.showFolderManager.value = true },
                    onOpenVaultSettings = {
                        if (!isVaultUnlocked && settings.vaultPinHash.isNotBlank()) {
                            viewModel.showSettings.value = false
                            viewModel.showVaultUnlockModal.value = true
                        } else {
                            viewModel.showVaultSettings.value = true
                        }
                    },
                    onPreviewScreensaver = {
                        viewModel.showSettings.value = false
                        isScreensaverActive = true
                    },
                    onOpenUsageInsights = {
                        viewModel.showSettings.value = false
                        viewModel.showUsageInsights.value = true
                    },
                    onOpenDisplaySettings = { viewModel.openDisplaySettings() },
                    onOpenSoundSettings = { viewModel.openSoundSettings() },
                    onOpenBluetoothSettings = { viewModel.openBluetoothSettings() },
                    onOpenSystemSettings = { viewModel.openSystemSettings() },
                    startupAppLabel = startupAppLabel,
                    onOpenStartupAppPicker = {
                        viewModel.showSettings.value = false
                        viewModel.showStartupAppPicker.value = true
                    },
                    onOpenGuestModeManager = {
                        viewModel.showSettings.value = false
                        viewModel.showGuestModeManager.value = true
                    },
                    onGenerateBackupJson = { viewModel.generateBackupJson() },
                    onParseBackupPreview = { jsonText -> viewModel.parseBackupPreview(jsonText) },
                    sleepTimerRemainingSeconds = sleepTimerRemainingSeconds,
                    onSetSleepTimer = { viewModel.startSleepTimer(it) },
                    onOpenAddWebShortcut = {
                        viewModel.showSettings.value = false
                        viewModel.editingWebShortcut.value = null
                        viewModel.showWebShortcutDialog.value = true
                    },
                    isReorderMode = isReorderMode,
                    onToggleReorderMode = {
                        viewModel.showSettings.value = false
                        viewModel.toggleReorderMode()
                        if (viewModel.isReorderMode.value && settings.sortOrder != "CUSTOM") {
                            viewModel.setSortOrder("CUSTOM")
                        }
                    },
                    onOpenOverscanCalibrator = {
                        viewModel.showSettings.value = false
                        viewModel.showOverscanCalibrator.value = true
                    },
                    mediaCacheCapMb = hubSettings.mediaCacheCapMb,
                    cacheUsageMb = cacheUsageMb,
                    onSelectMediaCacheCapMb = { viewModel.setMediaCacheCapMb(it) },
                    showSoloPronoShelf = hubSettings.showSoloPronoShelf,
                    onToggleSoloPronoShelf = { viewModel.setShowSoloPronoShelf(it) }
                )
            }

            if (showStartupAppPicker) {
                StartupAppPickerDialog(
                    allApps = allApps,
                    selectedPackage = settings.startupAppPackage,
                    isVaultUnlocked = isVaultUnlocked,
                    accentColor = dynamicAccentColor,
                    onSelectApp = { viewModel.setStartupApp(it) },
                    onDismiss = { viewModel.showStartupAppPicker.value = false }
                )
            }

            if (showUsageInsights) {
                UsageInsightsDialog(
                    allApps = allApps,
                    isVaultUnlocked = isVaultUnlocked,
                    accentColor = dynamicAccentColor,
                    onLaunchApp = { app ->
                        viewModel.showUsageInsights.value = false
                        viewModel.launchApp(app)
                    },
                    onResetStats = { viewModel.resetLaunchStats() },
                    onDismiss = { viewModel.showUsageInsights.value = false }
                )
            }

            if (showGuestModeManager) {
                GuestModeManagerDialog(
                    allApps = allApps,
                    accentColor = dynamicAccentColor,
                    onToggleApproved = { viewModel.toggleGuestApproved(it) },
                    onApproveAllTv = { viewModel.approveAllTvAppsForGuest() },
                    onClearApprovals = { viewModel.clearGuestApprovals() },
                    onEnterGuestMode = { viewModel.enterGuestMode() },
                    onDismiss = { viewModel.showGuestModeManager.value = false }
                )
            }

            if (showWebShortcutDialog) {
                WebShortcutDialog(
                    editingApp = editingWebShortcut,
                    existingCategories = categoryList,
                    accentColor = dynamicAccentColor,
                    onSave = { existingPkg, title, url, category ->
                        viewModel.saveWebShortcut(existingPkg, title, url, category)
                    },
                    onDismiss = {
                        viewModel.showWebShortcutDialog.value = false
                        viewModel.editingWebShortcut.value = null
                    }
                )
            }

            if (showOverscanCalibrator) {
                OverscanCalibratorOverlay(
                    overscanMarginDp = settings.overscanMarginDp,
                    accentColor = dynamicAccentColor,
                    onChangeMargin = { viewModel.setOverscanMarginDp(it) },
                    onDismiss = { viewModel.showOverscanCalibrator.value = false }
                )
            }
            } // end if (!settings.isGuestModeEnabled)

            if (showGuestExitDialog && settings.isGuestModeEnabled) {
                GuestExitDialog(
                    hasCustomPin = settings.vaultPinHash.isNotBlank(),
                    currentSequence = settings.vaultSequence,
                    accentColor = dynamicAccentColor,
                    onVerifyCode = { code -> viewModel.exitGuestModeWithCode(code) },
                    onDismiss = { viewModel.showGuestExitDialog.value = false }
                )
            }

            if (showTvSearchDialog) {
                TvSearchDialog(
                    initialQuery = searchQuery,
                    allApps = if (settings.isGuestModeEnabled) allApps.filter { it.isGuestApproved && !it.isHidden } else allApps,
                    isVaultUnlocked = isVaultUnlocked,
                    autoHideSideloaded = settings.autoHideSideloaded,
                    accentColor = dynamicAccentColor,
                    onQueryChange = { viewModel.searchQuery.value = it },
                    onLaunchApp = { viewModel.launchApp(it) },
                    onOptionsApp = if (settings.isGuestModeEnabled) null else ({ viewModel.selectedAppForOptions.value = it }),
                    onTriggerVoiceSearch = launchVoiceSearch,
                    onDismiss = { viewModel.showTvSearchDialog.value = false }
                )
            }

            activeStartupApp?.let { startupTarget ->
                StartupCountdownOverlay(
                    app = startupTarget,
                    accentColor = dynamicAccentColor,
                    reduceMotion = settings.reduceMotion,
                    onLaunchNow = { appToLaunch ->
                        activeStartupApp = null
                        viewModel.launchApp(appToLaunch)
                    },
                    onCancel = { activeStartupApp = null }
                )
            }

            if (showHelpOverlay) {
                HelpOverlayDialog(
                    allApps = if (settings.isGuestModeEnabled) allApps.filter { it.isGuestApproved && !it.isHidden } else allApps,
                    currentVaultSequence = settings.vaultSequence,
                    isVaultUnlocked = isVaultUnlocked,
                    isGuestModeEnabled = settings.isGuestModeEnabled,
                    hasCustomPin = settings.vaultPinHash.isNotBlank(),
                    accentColor = dynamicAccentColor,
                    onDismiss = { viewModel.showHelpOverlay.value = false }
                )
            }

            if (!showSplashOverlay && showTransparencyNotice) {
                TransparencyNoticeDialog(
                    onAccept = { viewModel.acceptTransparencyNotice() }
                )
            } else if (!showSplashOverlay && isSettingsLoaded && !settings.isOnboardingCompleted) {
                OnboardingDialog(
                    accentColor = dynamicAccentColor,
                    onComplete = { viewModel.completeOnboarding() }
                )
            }

            if (isScreensaverActive) {
                if (settings.screensaverStyle == "AMBIENT_DECK" || activeHubTab == AuraHubTab.AMBIENT) {
                    val ambientCustomLabel = if (settings.screensaverCustomText == com.example.ui.components.SCREENSAVER_LABEL_HIDDEN) {
                        ""
                    } else {
                        settings.screensaverCustomText.trim()
                    }
                    AmbientScreensaverOverlay(
                        viewModel = ambientViewModel,
                        accentColor = dynamicAccentColor,
                        use24HourClock = settings.use24HourClock,
                        reduceMotion = settings.reduceMotion,
                        customLabel = ambientCustomLabel,
                        brightness = settings.screensaverBrightness,
                        showDate = settings.screensaverShowDate,
                        autoHideHints = settings.screensaverAutoHideHints,
                        onDismiss = {
                            isScreensaverActive = false
                            lastActivityTime = System.currentTimeMillis()
                        }
                    )
                } else {
                    OledScreensaverOverlay(
                        accentColor = dynamicAccentColor,
                        use24HourClock = settings.use24HourClock,
                        clockStyle = settings.screensaverStyle,
                        wallpaperTintEnabled = settings.screensaverWallpaperTint,
                        wallpaperUri = settings.wallpaperUri,
                        customText = settings.screensaverCustomText,
                        brightness = settings.screensaverBrightness,
                        showDate = settings.screensaverShowDate,
                        autoHideHints = settings.screensaverAutoHideHints,
                        reduceMotion = settings.reduceMotion,
                        onDismiss = {
                            isScreensaverActive = false
                            lastActivityTime = System.currentTimeMillis()
                        }
                    )
                }
            }
            AnimatedVisibility(
                visible = showSplashOverlay,
                exit = fadeOut(tween(if (settings.reduceMotion) 0 else 280))
            ) {
                AuraSplashOverlay(
                    accentColor = dynamicAccentColor,
                    reduceMotion = settings.reduceMotion,
                    onFinished = { showSplashOverlay = false }
                )
            }
        }
    }
    }
}

@Composable
private fun CategoryFilterRow(
    categories: List<String>,
    categoryCounts: Map<String, Int> = emptyMap(),
    selectedCategory: String,
    sortOrder: String = "ALPHABETICAL",
    accentColor: Color = TvFocusGlow,
    reduceMotion: Boolean = false,
    onSelectCategory: (String) -> Unit,
    onAddWebShortcut: (() -> Unit)? = null,
    onCycleSortOrder: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 24.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            contentPadding = PaddingValues(start = 24.dp, end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
        items(categories) { catName ->
            val isSelected = catName == selectedCategory
            var isFocused by remember { mutableStateOf(false) }
            FocusClickSoundObserver(isFocused)
            val count = categoryCounts[catName] ?: 0
            val chipScale by animateFloatAsState(
                targetValue = if (isFocused && !reduceMotion) 1.05f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                label = "chipScale"
            )
            val chipBg by animateColorAsState(
                targetValue = when {
                    isFocused -> accentColor
                    isSelected -> Color.White.copy(alpha = 0.08f)
                    else -> Color.Transparent
                },
                animationSpec = tween(durationMillis = if (reduceMotion) 0 else 150),
                label = "chipBg"
            )
            val chipBorder by animateColorAsState(
                targetValue = when {
                    isFocused -> Color.White.copy(alpha = 0.85f)
                    else -> Color.Transparent
                },
                animationSpec = tween(durationMillis = if (reduceMotion) 0 else 150),
                label = "chipBorder"
            )

            val localizedTitle = localizedCategoryName(catName)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(chipScale)
                    .clip(RoundedCornerShape(10.dp))
                    .background(chipBg)
                    .border(1.dp, chipBorder, RoundedCornerShape(10.dp))
                    .onFocusChanged { isFocused = it.isFocused }
                    .focusable()
                    .clickable { onSelectCategory(catName) }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("category_chip_$catName")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (catName == "Favorites") {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = localizedTitle,
                            tint = if (isFocused) Color.Black else Color(0xFFF59E0B),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                    }

                    Text(
                        text = localizedTitle,
                        color = when {
                            isFocused -> Color.Black
                            isSelected -> Color.White
                            else -> Color.White.copy(alpha = 0.64f)
                        },
                        fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )

                    if (count > 0) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = count.toString(),
                            color = when {
                                isFocused -> Color.Black.copy(alpha = 0.72f)
                                isSelected -> accentColor
                                else -> Color.White.copy(alpha = 0.42f)
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .width(if (isSelected && !isFocused) 24.dp else 0.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accentColor)
                )
            }
        }
        }

        Spacer(modifier = Modifier.width(10.dp))

        if (onAddWebShortcut != null) {
            var isAddUrlFocused by remember { mutableStateOf(false) }
            FocusClickSoundObserver(isAddUrlFocused)
            val addUrlScale by animateFloatAsState(
                targetValue = if (isAddUrlFocused && !reduceMotion) 1.06f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                label = "addUrlPillScale"
            )
            val addUrlBg by animateColorAsState(
                targetValue = if (isAddUrlFocused) accentColor else Color.White.copy(alpha = 0.06f),
                animationSpec = tween(durationMillis = if (reduceMotion) 0 else 160),
                label = "addUrlPillBg"
            )
            Row(
                modifier = Modifier
                    .scale(addUrlScale)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(addUrlBg)
                    .border(
                        width = 1.dp,
                        color = if (isAddUrlFocused) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .onFocusChanged { isAddUrlFocused = it.isFocused }
                    .focusable()
                    .clickable { onAddWebShortcut() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("btn_quick_add_url"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = stringResource(R.string.web_shortcut_add_title),
                    tint = if (isAddUrlFocused) Color.Black else accentColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.web_shortcut_add_pill),
                    color = if (isAddUrlFocused) Color.Black else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        // Quick Sort Cycle Pill
        var isSortPillFocused by remember { mutableStateOf(false) }
        FocusClickSoundObserver(isSortPillFocused)
        val sortPillScale by animateFloatAsState(
            targetValue = if (isSortPillFocused && !reduceMotion) 1.06f else 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
            label = "sortPillScale"
        )
        val sortShortLabel = when (sortOrder) {
            "CUSTOM" -> stringResource(R.string.sort_custom_short)
            "RECENTLY_USED" -> stringResource(R.string.sort_recent_short)
            "FREQUENTLY_USED" -> stringResource(R.string.sort_frequent_short)
            "INSTALL_DATE" -> stringResource(R.string.sort_newest_short)
            else -> stringResource(R.string.sort_alphabetical_short)
        }
        val sortPillBg by animateColorAsState(
            targetValue = if (isSortPillFocused) accentColor else Color.White.copy(alpha = 0.06f),
            animationSpec = tween(durationMillis = if (reduceMotion) 0 else 160),
            label = "sortPillBg"
        )
        Row(
            modifier = Modifier
                .scale(sortPillScale)
                .clip(RoundedCornerShape(10.dp))
                .background(sortPillBg)
                .border(
                    width = 1.dp,
                    color = if (isSortPillFocused) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                )
                .onFocusChanged { isSortPillFocused = it.isFocused }
                .focusable()
                .clickable { onCycleSortOrder() }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("quick_sort_pill"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Sort,
                contentDescription = stringResource(R.string.app_sort_order),
                tint = if (isSortPillFocused) Color.Black else accentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.quick_sort_pill_format, sortShortLabel),
                color = if (isSortPillFocused) Color.Black else Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun RemoteControlShortcutsBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShortcutHintPill(keyLabel = "OK", actionText = stringResource(R.string.shortcut_launch))
            ShortcutHintPill(keyLabel = stringResource(R.string.shortcut_key_hold_ok), actionText = stringResource(R.string.shortcut_options))
            ShortcutHintPill(keyLabel = "0-9", actionText = stringResource(R.string.shortcut_hotkey))
            ShortcutHintPill(keyLabel = "MIC", actionText = stringResource(R.string.shortcut_voice))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                color = Color.White.copy(alpha = 0.35f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
private fun ShortcutHintPill(keyLabel: String, actionText: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(
                text = keyLabel,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = actionText,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EmptyStateView(
    searchQuery: String,
    selectedCategory: String,
    isVaultUnlocked: Boolean,
    accentColor: Color = TvFocusGlow
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.TvOff,
                contentDescription = stringResource(R.string.empty_title),
                tint = accentColor.copy(alpha = 0.65f),
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (searchQuery.isNotBlank()) stringResource(R.string.empty_matching, searchQuery) else stringResource(R.string.empty_category, localizedCategoryName(selectedCategory)),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (!isVaultUnlocked) stringResource(R.string.empty_tip_vault) else stringResource(R.string.empty_tip_category),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}
