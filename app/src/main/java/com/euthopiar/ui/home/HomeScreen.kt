package com.euthopiar.ui.home

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.width
import com.euthopiar.ui.theme.LocalReduceMotion
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.euthopiar.ui.theme.rememberWindowDimensions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.hazeSource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.euthopiar.core.model.CatalogRow
import com.euthopiar.core.model.MediaItem
import com.euthopiar.core.registry.PluginRegistry
import com.euthopiar.ui.icons.LucideIcons
import com.euthopiar.ui.navigation.LocalTvRailFocusRequester
import com.euthopiar.ui.theme.HudEnterEasing
import com.euthopiar.ui.components.EmptyState
import com.euthopiar.ui.components.AppFilterChip
import com.euthopiar.ui.components.HeroCategoryBar
import com.euthopiar.ui.components.SnapWheelSelector
import com.euthopiar.ui.components.CompactErrorState
import com.euthopiar.ui.components.ContentRow
import com.euthopiar.ui.components.ContinueWatchingRow
import com.euthopiar.ui.components.ErrorState
import com.euthopiar.ui.components.HeroCarousel
import com.euthopiar.ui.details.sheets.MediaDetailsActionSheet
import com.euthopiar.ui.details.sheets.SheetScreen
import com.euthopiar.ui.components.rememberHeroStretchState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.zIndex
import com.euthopiar.ui.components.LocalSnackbarController
import com.euthopiar.ui.components.LocalTvContentFocusMemory
import com.euthopiar.ui.components.LocalTvContentFocusRoute
import com.euthopiar.ui.components.LocalTvFocusRowScope
import com.euthopiar.ui.components.OfflineBanner
import com.euthopiar.ui.components.TvFocusRowScope
import com.euthopiar.ui.library.components.AddToPlaylistSheet
import com.euthopiar.ui.longpress.LongPressHost
import com.euthopiar.ui.longpress.SheetActions
import com.euthopiar.ui.longpress.UserReaction
import com.euthopiar.ui.longpress.toSheetItem
import com.euthopiar.ui.components.TopHeaderBar
import com.euthopiar.ui.components.TopTenRow
import com.euthopiar.ui.components.HomeUpdateBanner
import com.euthopiar.ui.components.UpdateInfoDialog
import com.euthopiar.ui.components.DonationReminderDialog
import com.euthopiar.data.common.DonationConfig
import com.euthopiar.data.preferences.PreferencesRepository
import com.euthopiar.data.update.AppUpdateManager
import com.euthopiar.data.update.UpdateCheckState
import kotlinx.coroutines.flow.first
import com.euthopiar.ui.navigation.ObserveScrollForNavbar
import com.euthopiar.ui.theme.Accent
import com.euthopiar.ui.theme.GlassDefaults
import com.euthopiar.ui.theme.LocalAmoledMode
import com.euthopiar.ui.theme.LocalHeroMoodState
import com.euthopiar.ui.theme.euthopiarAmbientTvCanvas
import com.euthopiar.ui.theme.rememberHeroMoodGlassColorState
import com.euthopiar.ui.theme.AppTypography
import com.euthopiar.ui.theme.SurfaceMid
import com.euthopiar.ui.theme.Background
import com.euthopiar.ui.theme.Dimens
import com.euthopiar.ui.theme.Motion

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalComposeUiApi::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class
)
@Composable
fun HomeScreen(
    onMediaClick: (MediaItem) -> Unit,
    onContinueWatchingClick: ((com.euthopiar.data.local.PlaybackHistoryEntity) -> Unit)? = null,
    onPlayHero: ((MediaItem, com.euthopiar.data.local.PlaybackHistoryEntity?) -> Unit)? = null,
    onNavigateToPluginManager: (() -> Unit)? = null,
    viewModel: HomeViewModel = viewModel(),
    registry: PluginRegistry = PluginRegistry.Default,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val continueWatching by viewModel.continueWatching.collectAsState()
    val universalTopTen by viewModel.universalTopTen.collectAsState()
    val playbackHistoryMap by viewModel.playbackHistoryMap.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()
    val watchlistItems by viewModel.watchlistItems.collectAsState()
    val watchlistStatusMap by viewModel.watchlistStatusMap.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val top10Style by viewModel.top10Style.collectAsState()
    val sectionLabelStyle by viewModel.sectionLabelStyle.collectAsState()
    val longPressStyle by viewModel.longPressStyle.collectAsState()
    val mediaReactions by viewModel.mediaReactions.collectAsState()
    val snackbarController = LocalSnackbarController.current
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isAnimeLoading by viewModel.isAnimeLoading.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    var quickActionItem by remember { mutableStateOf<MediaItem?>(null) }
    var quickActionContinueWatching by remember { mutableStateOf<com.euthopiar.data.local.PlaybackHistoryEntity?>(null) }
    var addToPlaylistMedia by remember { mutableStateOf<MediaItem?>(null) }
    var watchlistSheetMedia by remember { mutableStateOf<MediaItem?>(null) }
    var showAdultWarning by rememberSaveable { mutableStateOf(false) }

    // GitHub Release Update Management
    val updateManager = remember(context) { AppUpdateManager.getInstance(context) }
    val updateState by updateManager.updateState.collectAsState()
    val bannerDismissed by updateManager.bannerDismissedForSession.collectAsState()
    val downloadState by updateManager.downloadState.collectAsState()
    val autoPopupShown by updateManager.autoPopupShownForSession.collectAsState()
    val preferencesRepository = remember(context) { PreferencesRepository.getInstance(context) }
    val autoCheckUpdates by preferencesRepository.autoCheckUpdates.collectAsState(initial = true)
    val skippedUpdateVersion by preferencesRepository.skippedUpdateVersion.collectAsState(initial = "")
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showDonationDialog by remember { mutableStateOf(false) }

    // Notify AppLaunchCoordinator when Home catalog data is ready for dynamic early release
    LaunchedEffect(uiState) {
        if (uiState is HomeUiState.Success) {
            com.euthopiar.ui.splash.AppLaunchCoordinator.notifyHomeDataReady()
        } else if (uiState is HomeUiState.Error) {
            com.euthopiar.ui.splash.AppLaunchCoordinator.notifyHomeDataReady()
        }
    }

    // Automatic update check on app launch
    LaunchedEffect(autoCheckUpdates) {
        if (autoCheckUpdates && updateState is UpdateCheckState.Idle) {
            updateManager.checkForUpdates(forceManual = false)
        }
    }

    // Auto-popup update dialog once per app session when update is available and not skipped
    LaunchedEffect(updateState, skippedUpdateVersion, autoPopupShown) {
        val available = updateState as? UpdateCheckState.UpdateAvailable
        if (available != null && !autoPopupShown && available.release.versionName != skippedUpdateVersion) {
            showUpdateDialog = true
            updateManager.markAutoPopupShownForSession()
        }
    }

    // Home Donation Reminder Evaluation (New Install first content load, Post-App Update, 24-Hour Cooldown)
    var donationEvaluatedThisSession by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (donationEvaluatedThisSession) return@LaunchedEffect
        // Must wait until home page gets loaded with content for the first time
        if (uiState !is HomeUiState.Success) return@LaunchedEffect

        // Smooth settling delay after home rails and hero render
        delay(1800L)

        val currentVersion = updateManager.getCurrentVersionName()
        val lastSavedVersion = preferencesRepository.lastAppVersion.first()
        val lastPrompt = preferencesRepository.lastDonationPromptTimestamp.first()
        val now = System.currentTimeMillis()

        // If an automatic update check is actively in-flight, give it up to 1.5s to settle
        var checksRemaining = 15
        while (updateState is UpdateCheckState.Checking && checksRemaining > 0) {
            delay(100L)
            checksRemaining--
        }

        // Suppress if an app update is checking or available, or an action sheet is active
        val isUpdateActive = updateState is UpdateCheckState.Checking ||
            updateState is UpdateCheckState.UpdateAvailable ||
            showUpdateDialog
        val isSheetActive = quickActionItem != null ||
            addToPlaylistMedia != null ||
            watchlistSheetMedia != null

        if (isUpdateActive || isSheetActive) {
            return@LaunchedEffect
        }

        // Trigger conditions:
        // 1. New installers after onboarding and content loaded for the first time (lastPrompt == 0L)
        // 2. After application update (lastSavedVersion is set and differs from currentVersion)
        // 3. 24-hour recurring cooldown expired
        // 4. System clock skew recovery
        val isNewInstallFirstContent = (lastPrompt == 0L)
        val isPostAppUpdate = (lastSavedVersion.isNotBlank() && lastSavedVersion != currentVersion)
        val isCooldownExpired = (lastPrompt > 0L && (now - lastPrompt >= DonationConfig.COOLDOWN_MS))
        val isClockSkew = (lastPrompt > now)

        if (isNewInstallFirstContent || isPostAppUpdate || isCooldownExpired || isClockSkew) {
            preferencesRepository.setLastDonationPromptTimestamp(now)
            preferencesRepository.setLastAppVersion(currentVersion)
            showDonationDialog = true
            donationEvaluatedThisSession = true
        } else {
            // Keep app version up-to-date even when donation popup is not triggered
            if (lastSavedVersion != currentVersion) {
                preferencesRepository.setLastAppVersion(currentVersion)
            }
            donationEvaluatedThisSession = true
        }
    }
    val windowDimensions = rememberWindowDimensions()
    val isReducedMotion = LocalReduceMotion.current
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val navbarVisible = com.euthopiar.ui.navigation.LocalNavbarVisible.current
    val railFocusRequester = LocalTvRailFocusRequester.current
    val isRailFocused by com.euthopiar.ui.navigation.LocalTvRailFocused.current
    val tvContentFocusMemory = LocalTvContentFocusMemory.current
    val tvContentFocusRoute = LocalTvContentFocusRoute.current
        ?: tvContentFocusMemory?.activeRoute
        ?: com.euthopiar.ui.navigation.NavTab.HOME.route
    val isWindowFocused = LocalWindowInfo.current.isWindowFocused
    val isHomeOverlayActive = quickActionItem != null ||
        addToPlaylistMedia != null ||
        watchlistSheetMedia != null ||
        showUpdateDialog ||
        showDonationDialog
    var wasHomeOverlayActive by remember { mutableStateOf(false) }
    LaunchedEffect(isHomeOverlayActive, tvContentFocusMemory, tvContentFocusRoute, windowDimensions.isTV) {
        if (windowDimensions.isTV && wasHomeOverlayActive && !isHomeOverlayActive) {
            tvContentFocusMemory?.markPendingRestore(tvContentFocusRoute)
        }
        wasHomeOverlayActive = isHomeOverlayActive
    }
    val shouldHideHomeNavbar = showUpdateDialog ||
        showDonationDialog ||
        quickActionItem != null ||
        addToPlaylistMedia != null ||
        watchlistSheetMedia != null

    androidx.compose.runtime.DisposableEffect(shouldHideHomeNavbar) {
        navbarVisible.value = !shouldHideHomeNavbar
        onDispose {
            navbarVisible.value = true
        }
    }

    if (windowDimensions.isPhone && !shouldHideHomeNavbar) {
        ObserveScrollForNavbar(lazyListState)
    }
    val heroPlayFocusRequester = remember { FocusRequester() }
    val heroCategoryFocusRequester = remember { FocusRequester() }
    val updateBannerFocusRequester = remember { FocusRequester() }
    val firstContentRowFocusRequester = remember { FocusRequester() }
    var isHeroFocused by remember { mutableStateOf(false) }

    // When focus re-enters Hero from scrolled rows below, glide smoothly back to top once
    // rather than fighting D-pad navigation inside Hero.
    LaunchedEffect(isHeroFocused, windowDimensions.isTV) {
        if (windowDimensions.isTV && isHeroFocused &&
            (lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0)
        ) {
            lazyListState.animateScrollToItem(0, 0)
        }
    }

    var hasRequestedInitialHeroFocus by rememberSaveable { mutableStateOf(false) }
    val hasHeroItems = (uiState as? HomeUiState.Success)?.heroItems?.isNotEmpty() == true
    LaunchedEffect(
        windowDimensions.isTV,
        hasHeroItems,
        isWindowFocused,
        isHomeOverlayActive,
        isRailFocused
    ) {
        val hasSavedOrPending = tvContentFocusMemory?.isPendingRestore(tvContentFocusRoute) == true ||
            tvContentFocusMemory?.hasSavedFocusTarget(tvContentFocusRoute) == true ||
            tvContentFocusMemory?.isRouteCurrentlyFocused(tvContentFocusRoute) == true
        if (windowDimensions.isTV &&
            hasHeroItems &&
            !hasRequestedInitialHeroFocus &&
            isWindowFocused &&
            !isHomeOverlayActive &&
            !isRailFocused &&
            !hasSavedOrPending &&
            lazyListState.firstVisibleItemIndex == 0 &&
            lazyListState.firstVisibleItemScrollOffset == 0
        ) {
            hasRequestedInitialHeroFocus = true
            withFrameNanos { }
            withFrameNanos { }
            val stillBlocked = isHomeOverlayActive ||
                isRailFocused ||
                tvContentFocusMemory?.isPendingRestore(tvContentFocusRoute) == true ||
                tvContentFocusMemory?.hasSavedFocusTarget(tvContentFocusRoute) == true ||
                tvContentFocusMemory?.isRouteCurrentlyFocused(tvContentFocusRoute) == true
            if (!stillBlocked) {
                try {
                    heroPlayFocusRequester.requestFocus()
                } catch (_: Exception) {}
            }
        }
    }

    val tabReselectionEvents = com.euthopiar.ui.navigation.LocalTabReselection.current
    LaunchedEffect(tabReselectionEvents) {
        tabReselectionEvents.collect { tab ->
            if (tab == com.euthopiar.ui.navigation.NavTab.HOME) {
                if (lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0) {
                    lazyListState.animateScrollToItem(0)
                }
            }
        }
    }

    val isHeroOffScreen by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0
        }
    }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val heroScrollOffsetPx by remember {
        derivedStateOf {
            if (lazyListState.firstVisibleItemIndex == 0) {
                lazyListState.firstVisibleItemScrollOffset.toFloat()
            } else {
                1000f
            }
        }
    }
    val headerScrollFraction by remember {
        derivedStateOf {
            val t = (heroScrollOffsetPx / with(density) { 140.dp.toPx() }).coerceIn(0f, 1f)
            // Smootherstep S(t) = 6t^5 - 15t^4 + 10t^3 ensures zero derivative at both ends (no start/end snap)
            t * t * t * (t * (t * 6f - 15f) + 10f)
        }
    }

    val homeHazeState = rememberHazeState()
    val availableUpdateRelease = (updateState as? UpdateCheckState.UpdateAvailable)?.release
    val isUpdateBannerVisible = availableUpdateRelease != null &&
        !bannerDismissed &&
        availableUpdateRelease.versionName != skippedUpdateVersion
    val isFallbackCategoryBarVisible = (uiState as? HomeUiState.Success)?.let {
        it.availableTabs.size > 1 && it.heroItems.isEmpty()
    } == true
    val isHomeModalActive = quickActionItem != null ||
        addToPlaylistMedia != null ||
        watchlistSheetMedia != null ||
        showUpdateDialog ||
        showDonationDialog
    val isLowEndDevice = com.euthopiar.ui.theme.LocalLowEndDevice.current
    val isHomeHazeEnabled = !isLowEndDevice && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val isHomeHazeActive = isHomeHazeEnabled && if (windowDimensions.isTV) {
        isHomeModalActive
    } else {
        isFallbackCategoryBarVisible ||
        isUpdateBannerVisible ||
        isHomeModalActive
    }

    val isAmoled = LocalAmoledMode.current
    val heroMoodColorState = rememberHeroMoodGlassColorState(label = "homeAmbientCanvasMood")
    val screenBg = if (windowDimensions.isTV) {
        if (isAmoled) Color.Black else Color(0xFF10131C)
    } else if (isAmoled) {
        Color.Black
    } else {
        Background
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
            // Screen content behind the sheet (captured into homeHazeState only when a consumer is active)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (windowDimensions.isTV) {
                            Modifier.euthopiarAmbientTvCanvas(
                                isAmoled = isAmoled,
                                accentTintProvider = { heroMoodColorState.value }
                            )
                        } else {
                            Modifier.background(screenBg)
                        }
                    )
                    .then(if (isHomeHazeActive) Modifier.hazeSource(state = homeHazeState) else Modifier)
            ) {
        // Key Crossfade only by top-level screen stage (Loading / Error / Success) so in-place
        // updates like switching HeroCategoryBar filters never tear down or flash the HeroCarousel.
        val screenStage = when (uiState) {
            is HomeUiState.Loading -> 0
            is HomeUiState.Error -> 1
            is HomeUiState.Success -> 2
        }

        Crossfade(
            targetState = screenStage,
            animationSpec = if (isReducedMotion) snap() else tween(durationMillis = Motion.DurationStandard, easing = HudEnterEasing),
            label = "HomeScreenTransition"
        ) { stage ->
            when (stage) {
                0 -> {
                    // Keep canvas quiet obsidian; never flash wireframe skeleton
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val isIgnitionActive by com.euthopiar.ui.splash.AppLaunchCoordinator.isIgnitionActive.collectAsState()
                        val hasCompletedInitialLaunch = com.euthopiar.ui.splash.AppLaunchCoordinator.hasCompletedInitialLaunch
                        if (!isIgnitionActive && hasCompletedInitialLaunch) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = Color.White.copy(alpha = 0.65f),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }

                1 -> {
                    val state = uiState as? HomeUiState.Error ?: return@Crossfade
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.error is com.euthopiar.ui.util.UserError.NoSources) {
                            EmptyState(
                                icon = LucideIcons.Extension,
                                title = "No sources yet",
                                message = "Add a source to start watching.",
                                actionLabel = if (onNavigateToPluginManager != null) "Browse Sources" else null,
                                onActionClick = onNavigateToPluginManager
                            )
                        } else {
                            ErrorState(
                                error = state.error,
                                onRetry = { viewModel.loadCatalog() }
                            )
                        }
                    }
                }

                else -> {
                    val state = uiState as? HomeUiState.Success ?: return@Crossfade
                    if (state.filteredRows.isEmpty() && state.heroItems.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                icon = LucideIcons.Extension,
                                title = "No sources yet",
                                message = "Add a source to start watching.",
                                actionLabel = if (onNavigateToPluginManager != null) "Browse Sources" else null,
                                onActionClick = onNavigateToPluginManager
                            )
                        }
                    } else {
                        val heroItemCount = state.heroItems.size
                        val pagerState = rememberPagerState(
                            initialPage = remember(heroItemCount) {
                                if (heroItemCount > 1) (1000 / 2) * heroItemCount else 0
                            },
                            pageCount = { if (heroItemCount > 1) heroItemCount * 1000 else heroItemCount.coerceAtLeast(1) }
                        )

                    val heroStretchState = rememberHeroStretchState(
                        listState = lazyListState,
                        onRefresh = null
                    )
                    val isFeedScrolling by remember {
                        derivedStateOf {
                            lazyListState.isScrollInProgress || heroStretchState.stretchPx > 0f
                        }
                    }
                    val heroStretchModifier = if (state.heroItems.isNotEmpty() && !windowDimensions.isTV) {
                        Modifier.nestedScroll(heroStretchState.nestedScrollConnection)
                    } else {
                        Modifier
                    }

                    var isFirstHomeComposition by remember { mutableStateOf(true) }
                    LaunchedEffect(Unit) {
                        isFirstHomeComposition = false
                    }
                    val skipHomeRowEntrance = tvContentFocusMemory?.hasSavedFocusTarget(tvContentFocusRoute) == true ||
                        tvContentFocusMemory?.isPendingRestore(tvContentFocusRoute) == true

                    val currentTabIndex = state.availableTabs.indexOf(selectedTab).coerceAtLeast(0)
                    val rowsForTab = state.rowsByTab[selectedTab] ?: state.filteredRows
                    val rankedTop10 = remember(rowsForTab) {
                        rowsForTab.firstOrNull { row ->
                            val t = row.title.trim().lowercase()
                            (t == "top 10" || t.startsWith("top 10") || t.startsWith("top ten") || t == "top 10 today") &&
                            row.items.size >= 5
                        }
                    }
                    val topTenForTab = remember(selectedTab, universalTopTen, rankedTop10) {
                        if (universalTopTen.isNotEmpty()) {
                            universalTopTen.take(10)
                        } else {
                            rankedTop10?.items?.take(10) ?: emptyList()
                        }
                    }
                    val contentRowsForTab = remember(rowsForTab, rankedTop10, topTenForTab) {
                        val base = if (rankedTop10 != null) {
                            rowsForTab.filter { it.title != rankedTop10.title }
                        } else {
                            rowsForTab
                        }
                        val distinctRows = base.distinctBy { "${it.title}_${it.subtitle.orEmpty()}_${it.eyebrow.orEmpty()}" }
                        deduplicateProminentRows(
                            topTenItems = topTenForTab,
                            rows = distinctRows,
                            maxRowsToFilter = 3
                        )
                    }

                    val pendingRestoreVersion = tvContentFocusMemory?.pendingRestoreVersion(tvContentFocusRoute) ?: 0
                    LaunchedEffect(
                        tvContentFocusMemory,
                        tvContentFocusRoute,
                        pendingRestoreVersion,
                        isWindowFocused,
                        isHomeOverlayActive,
                        windowDimensions.isTV
                    ) {
                        val mem = tvContentFocusMemory ?: return@LaunchedEffect
                        if (!windowDimensions.isTV || !isWindowFocused || isHomeOverlayActive) return@LaunchedEffect
                        if (!mem.isPendingRestore(tvContentFocusRoute)) return@LaunchedEffect

                        // Wait one frame for window focus & newly re-entered LazyColumn/haze nodes to settle
                        withFrameNanos { }

                        var restored = mem.tryRestoreExactForRoute(tvContentFocusRoute)
                        if (!restored) {
                            val savedLazyKey = mem.savedLazyItemKeyForRoute(tvContentFocusRoute)
                            if (savedLazyKey != null &&
                                lazyListState.layoutInfo.visibleItemsInfo.none { it.key == savedLazyKey }
                            ) {
                                val targetIndex = resolveHomeLazyItemIndex(
                                    targetLazyKey = savedLazyKey,
                                    hasFallbackCategoryBar = state.availableTabs.size > 1 && state.heroItems.isEmpty(),
                                    hasContinueWatching = continueWatching.isNotEmpty(),
                                    hasWatchlist = watchlistItems.isNotEmpty(),
                                    hasTopTen = topTenForTab.isNotEmpty(),
                                    isCatalogEmptyWithEmptyHero = contentRowsForTab.isEmpty() && state.heroItems.isEmpty(),
                                    contentRows = contentRowsForTab
                                )
                                if (targetIndex != null) {
                                    lazyListState.scrollToItem(targetIndex)
                                    withFrameNanos { }
                                }
                            }

                            var remainingFrames = 12
                            while (!restored && remainingFrames > 0 && mem.isPendingRestore(tvContentFocusRoute)) {
                                withFrameNanos { }
                                restored = mem.tryRestoreExactForRoute(tvContentFocusRoute)
                                remainingFrames--
                            }
                        }

                        if (!restored && mem.isPendingRestore(tvContentFocusRoute)) {
                            if (!mem.restoreFallbackForRoute(tvContentFocusRoute)) {
                                if (state.heroItems.isNotEmpty() &&
                                    (lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0)
                                ) {
                                    lazyListState.scrollToItem(0, 0)
                                    withFrameNanos { }
                                }
                                try {
                                    heroPlayFocusRequester.requestFocus()
                                } catch (_: Exception) {
                                }
                                mem.clearPendingRestore(tvContentFocusRoute)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRestorer()
                            .focusGroup()
                    ) {

                        val lazyTopPadding = if (state.heroItems.isEmpty()) {
                            Dimens.spacing48 + 56.dp
                        } else {
                            0.dp
                        }
                        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

                        var heroSize by remember { mutableStateOf(IntSize.Zero) }
                        val defaultBringIntoViewSpec = LocalBringIntoViewSpec.current
                        val tvHeroAwareBringIntoViewSpec = remember(defaultBringIntoViewSpec, windowDimensions.isTV) {
                            object : BringIntoViewSpec {
                                override fun calculateScrollDistance(
                                    offset: Float,
                                    size: Float,
                                    containerSize: Float
                                ): Float {
                                    // Prevent Android TV's default pivot BringIntoViewSpec from scrolling
                                    // LazyColumn down when moving between Hero controls while Hero is in view.
                                    if (windowDimensions.isTV &&
                                        (isHeroFocused || (heroSize.height > 0 && size >= heroSize.height * 0.9f))
                                    ) {
                                        return if (offset < 0f) offset else 0f
                                    }
                                    if (windowDimensions.isTV && containerSize > 0f && size < containerSize * 0.72f) {
                                        val topComfortable = containerSize * 0.12f
                                        val bottomComfortable = containerSize * 0.88f
                                        if (offset < topComfortable || offset + size > bottomComfortable) {
                                            return offset - (containerSize * 0.28f)
                                        }
                                        return 0f
                                    }
                                    return defaultBringIntoViewSpec.calculateScrollDistance(
                                        offset,
                                        size,
                                        containerSize
                                    )
                                }
                            }
                        }

                        val heroBringIntoViewResponder = remember {
                            object : BringIntoViewResponder {
                                override fun calculateRectForParent(localRect: Rect): Rect {
                                    return if (heroSize.width > 0 && heroSize.height > 0) {
                                        Rect(0f, 0f, heroSize.width.toFloat(), heroSize.height.toFloat())
                                    } else {
                                        localRect
                                    }
                                }

                                override suspend fun bringChildIntoView(localRect: () -> Rect?) {
                                    // HeroCarousel has no internal vertical scroll.
                                }
                            }
                        }

                        val firstContentRowKey = when {
                            continueWatching.isNotEmpty() -> "continue_watching"
                            watchlistItems.isNotEmpty() -> "watchlist_row"
                            topTenForTab.isNotEmpty() -> "universal_top_10"
                            contentRowsForTab.isNotEmpty() -> "first_catalog_row"
                            else -> null
                        }
                        val upTargetWhenOnScreen: FocusRequester? = when {
                            !windowDimensions.isTV -> null
                            state.heroItems.isNotEmpty() && !isHeroOffScreen -> heroPlayFocusRequester
                            state.heroItems.isEmpty() && state.availableTabs.size > 1 && lazyListState.firstVisibleItemIndex <= 1 -> heroCategoryFocusRequester
                            else -> null
                        }
                        val needsOffscreenHeroUpScroll = windowDimensions.isTV && (
                            (state.heroItems.isNotEmpty() && isHeroOffScreen) ||
                            (state.heroItems.isEmpty() && state.availableTabs.size > 1 && lazyListState.firstVisibleItemIndex > 1)
                        )
                        val firstRowUpScrollModifier = if (needsOffscreenHeroUpScroll) {
                            Modifier.onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp) {
                                    val targetRequester = if (state.heroItems.isNotEmpty()) {
                                        heroPlayFocusRequester
                                    } else {
                                        heroCategoryFocusRequester
                                    }
                                    coroutineScope.launch {
                                        lazyListState.scrollToItem(0, 0)
                                        withFrameNanos { }
                                        try {
                                            targetRequester.requestFocus()
                                        } catch (_: Exception) {
                                        }
                                    }
                                    true
                                } else {
                                    false
                                }
                            }
                        } else {
                            Modifier
                        }

                        androidx.compose.runtime.CompositionLocalProvider(
                            androidx.compose.foundation.LocalOverscrollConfiguration provides null,
                            LocalBringIntoViewSpec provides tvHeroAwareBringIntoViewSpec
                        ) {
                            LazyColumn(
                                state = lazyListState,
                                contentPadding = PaddingValues(top = lazyTopPadding),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(heroStretchModifier)
                            ) {
                            // 1. Apple TV Style Hero Carousel
                            item(key = "hero_carousel", contentType = "hero") {
                                val heroModifier = Modifier
                                    .then(
                                        if (windowDimensions.isTV) {
                                            Modifier.bringIntoViewResponder(heroBringIntoViewResponder)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .onSizeChanged { heroSize = it }
                                    .onFocusChanged { isHeroFocused = it.hasFocus }
                                HeroCarousel(
                                    items = state.heroItems,
                                    pagerState = pagerState,
                                    bookmarkedIds = bookmarkedIds,
                                    playbackMap = playbackHistoryMap,
                                    onPlayClick = { item, history ->
                                        if (onPlayHero != null) {
                                            onPlayHero(item, history)
                                        } else if (history != null && onContinueWatchingClick != null) {
                                            onContinueWatchingClick(history)
                                        } else {
                                            onMediaClick(item)
                                        }
                                    },
                                    onDetailsClick = { onMediaClick(it) },
                                    onBookmarkClick = { watchlistSheetMedia = it },
                                    isOffScreen = isHeroOffScreen,
                                    isOverlayActive = isHomeOverlayActive,
                                    isFeedScrolling = { isFeedScrolling },
                                    playFocusRequester = heroPlayFocusRequester,
                                    categoryOptions = remember(windowDimensions.isTV, state.availableTabs) {
                                        if (windowDimensions.isTV && state.availableTabs.size > 1) {
                                            state.availableTabs.map { it.label }
                                        } else {
                                            emptyList()
                                        }
                                    },
                                    selectedCategoryIndex = currentTabIndex,
                                    onCategorySelected = { index ->
                                        if (index in state.availableTabs.indices) {
                                            viewModel.selectTab(state.availableTabs[index])
                                        }
                                    },
                                    categoryEntryFocusRequester = heroCategoryFocusRequester,
                                    categoryRightEdgeFocusRequester = if (windowDimensions.isTV && isUpdateBannerVisible) {
                                        updateBannerFocusRequester
                                    } else {
                                        null
                                    },
                                    modifier = heroModifier,
                                    stretchPx = { heroStretchState.stretchPx },
                                    scrollOffsetPx = { heroScrollOffsetPx }
                                )
                            }

                            // 2. Category Selector (Mobile: Snap Wheel below Hero; TV: Top-Center HeroCategoryBar notch unless Hero is empty)
                            if (state.availableTabs.size > 1 && (!windowDimensions.isTV || state.heroItems.isEmpty())) {
                                item(key = "category_tabs", contentType = if (windowDimensions.isTV) "hero_category_bar" else "snap_wheel") {
                                    if (windowDimensions.isTV) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    start = windowDimensions.startContentMargin,
                                                    top = Dimens.spacing8,
                                                    bottom = Dimens.spacing16
                                                )
                                        ) {
                                            CompositionLocalProvider(
                                                LocalTvFocusRowScope provides TvFocusRowScope(
                                                    rowKey = "hero:notch",
                                                    lazyItemKey = "category_tabs"
                                                )
                                            ) {
                                                HeroCategoryBar(
                                                    options = state.availableTabs.map { it.label },
                                                    selectedIndex = currentTabIndex,
                                                    onSelected = { index ->
                                                        if (index in state.availableTabs.indices) {
                                                            viewModel.selectTab(state.availableTabs[index])
                                                        }
                                                    },
                                                    hazeState = if (isHomeHazeEnabled) homeHazeState else null,
                                                    entryFocusRequester = heroCategoryFocusRequester,
                                                    downFocusRequester = if (windowDimensions.isTV && firstContentRowKey != null) {
                                                        firstContentRowFocusRequester
                                                    } else {
                                                        null
                                                    },
                                                    rightEdgeFocusRequester = if (windowDimensions.isTV && isUpdateBannerVisible) {
                                                        updateBannerFocusRequester
                                                    } else {
                                                        null
                                                    }
                                                )
                                            }
                                        }
                                    } else {
                                        SnapWheelSelector(
                                            options = state.availableTabs.map { it.label },
                                            selectedIndex = currentTabIndex,
                                            onSelected = { index ->
                                                if (index in state.availableTabs.indices) {
                                                    viewModel.selectTab(state.availableTabs[index])
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = Dimens.spacing8)
                                        )
                                    }
                                }
                            }

                            if (contentRowsForTab.isEmpty() && state.heroItems.isEmpty()) {
                                item(key = "empty_catalog_loading", contentType = "loader") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(240.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            trackColor = Color.White.copy(alpha = 0.2f),
                                            strokeWidth = 3.dp
                                        )
                                    }
                                }
                            } else {
                                // 3. Continue Watching Row
                                if (continueWatching.isNotEmpty()) {
                                    item(key = "continue_watching", contentType = "continue_watching") {
                                        val isFirstRow = firstContentRowKey == "continue_watching"
                                        ContinueWatchingRow(
                                            items = continueWatching,
                                            sectionLabelStyle = sectionLabelStyle,
                                            leftFocusRequester = railFocusRequester,
                                            upFocusRequester = if (isFirstRow) upTargetWhenOnScreen else null,
                                            firstCardFocusRequester = if (isFirstRow) firstContentRowFocusRequester else null,
                                            onItemClick = { item ->
                                                if (onContinueWatchingClick != null) {
                                                    onContinueWatchingClick(item)
                                                } else {
                                                    val type = if (item.seasonNumber != null) {
                                                        com.euthopiar.core.model.MediaType.TV_SERIES
                                                    } else {
                                                        com.euthopiar.core.model.MediaType.MOVIE
                                                    }
                                                    onMediaClick(
                                                        MediaItem(
                                                            id = item.mediaId,
                                                            title = item.title,
                                                            url = "",
                                                            posterUrl = item.posterUrl,
                                                            backdropUrl = item.backdropUrl,
                                                            type = type
                                                        )
                                                    )
                                                }
                                            },
                                            onDeleteItem = { item ->
                                                viewModel.removeFromContinueWatchingWithUndo(item.id) { undo ->
                                                    snackbarController.show(
                                                        message = "Removed from Continue Watching",
                                                        actionLabel = "Undo",
                                                        durationMillis = 5000L
                                                    ) { undo() }
                                                }
                                            },
                                            onClearAll = {
                                                viewModel.clearContinueWatchingWithUndo { undo ->
                                                    snackbarController.show(
                                                        message = "Cleared Continue Watching",
                                                        actionLabel = "Undo",
                                                        durationMillis = 5000L
                                                    ) { undo() }
                                                }
                                            },
                                            modifier = (if (isFirstRow) firstRowUpScrollModifier else Modifier).staggeredEntrance(
                                                tabKey = "persistent_home_rows",
                                                rowIndex = 0,
                                                isEntering = !skipHomeRowEntrance,
                                                isFirstComposition = isFirstHomeComposition,
                                                reduceMotion = isReducedMotion
                                            )
                                        )
                                    }
                                }

                                // 3.5 My List / Watchlist Row (UX Guide §4)
                                if (watchlistItems.isNotEmpty()) {
                                    item(key = "watchlist_row", contentType = "watchlist") {
                                        val isFirstRow = firstContentRowKey == "watchlist_row"
                                        val watchlistRow = remember(watchlistItems) {
                                            com.euthopiar.core.model.CatalogRow(
                                                title = "My List",
                                                items = watchlistItems
                                            )
                                        }
                                        ContentRow(
                                            row = watchlistRow,
                                            sectionLabelStyle = sectionLabelStyle,
                                            onItemClick = { onMediaClick(it) },
                                            onItemLongClick = { quickActionItem = it },
                                            rowFocusKey = "watchlist",
                                            lazyItemKey = "watchlist_row",
                                            leftFocusRequester = railFocusRequester,
                                            upFocusRequester = if (isFirstRow) upTargetWhenOnScreen else null,
                                            firstCardFocusRequester = if (isFirstRow) firstContentRowFocusRequester else null,
                                            modifier = (if (isFirstRow) firstRowUpScrollModifier else Modifier).staggeredEntrance(
                                                tabKey = "persistent_home_rows",
                                                rowIndex = 1,
                                                isEntering = !skipHomeRowEntrance,
                                                isFirstComposition = isFirstHomeComposition,
                                                reduceMotion = isReducedMotion
                                            )
                                        )
                                    }
                                }

                                // 4. Universal TMDB Top 10 today Row (Bridged across all plugins)
                                if (topTenForTab.isNotEmpty()) {
                                    item(key = "universal_top_10", contentType = "top_10") {
                                        val isFirstRow = firstContentRowKey == "universal_top_10"
                                        TopTenRow(
                                            title = if (selectedTab == HomeFilterTab.ANIME) "Top 10 Anime today" else "Top 10 today",
                                            items = topTenForTab,
                                            style = top10Style,
                                            sectionLabelStyle = sectionLabelStyle,
                                            subtitle = "Updated daily",
                                            eyebrow = "THIS WEEK",
                                            onItemClick = { onMediaClick(it) },
                                            onItemLongClick = { quickActionItem = it },
                                            rowFocusKey = "top10:${selectedTab.name}",
                                            lazyItemKey = "universal_top_10",
                                            upFocusRequester = if (isFirstRow) upTargetWhenOnScreen else null,
                                            firstCardFocusRequester = if (isFirstRow) firstContentRowFocusRequester else null,
                                            leftFocusRequester = railFocusRequester,
                                            modifier = (if (isFirstRow) firstRowUpScrollModifier else Modifier).staggeredEntrance(
                                                tabKey = selectedTab,
                                                rowIndex = 2,
                                                isEntering = !skipHomeRowEntrance,
                                                isFirstComposition = isFirstHomeComposition,
                                                reduceMotion = isReducedMotion
                                            )
                                        )
                                    }
                                }

                                if (selectedTab == HomeFilterTab.ANIME && contentRowsForTab.isEmpty() && isAnimeLoading) {
                                    item(key = "anime_tab_loader", contentType = "loader") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(28.dp),
                                                strokeWidth = 2.dp
                                            )
                                        }
                                    }
                                }

                                if (selectedTab == HomeFilterTab.ADULT) {
                                    item(key = "adult_sxyprn_entry", contentType = "adult_entry") {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 24.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text("Adult 18+")
                                            Text("Sxyprn खोलने के लिए पुष्टि करें। यह वेबसाइट ऐप के सुरक्षित बाहरी ब्राउज़र में खुलेगी।")
                                            Button(onClick = { showAdultWarning = true }) {
                                                Text("Open Sxyprn")
                                            }
                                        }
                                    }
                                }

                                // 5. Multi-Category Content Rows (Progressively Loaded & Virtualized)
                                itemsIndexed(
                                    items = contentRowsForTab,
                                    key = { _, row -> "stremio_${row.title}_${row.subtitle.orEmpty()}_${row.eyebrow.orEmpty()}" },
                                    contentType = { _, row -> if (row.items.isEmpty()) "catalog_row_error" else "catalog_row" }
                                ) { index, row ->
                                    val rowKey = "stremio_${row.title}_${row.subtitle.orEmpty()}_${row.eyebrow.orEmpty()}"
                                    val stagger = index + 3
                                    val isFirstCatalogRow = firstContentRowKey == "first_catalog_row" && index == 0
                                    if (row.items.isEmpty()) {
                                        CompactErrorState(
                                            message = "Could not load ${row.title}",
                                            onRetry = { viewModel.refreshCatalog() },
                                            modifier = Modifier.staggeredEntrance(
                                                tabKey = selectedTab,
                                                rowIndex = stagger,
                                                isEntering = !skipHomeRowEntrance,
                                                isFirstComposition = isFirstHomeComposition,
                                                reduceMotion = isReducedMotion
                                            )
                                        )
                                    } else {
                                        ContentRow(
                                            row = row,
                                            sectionLabelStyle = sectionLabelStyle,
                                            onItemClick = { onMediaClick(it) },
                                            onItemLongClick = { quickActionItem = it },
                                            rowFocusKey = "row:${selectedTab.name}:$rowKey",
                                            lazyItemKey = rowKey,
                                            leftFocusRequester = railFocusRequester,
                                            upFocusRequester = if (isFirstCatalogRow) upTargetWhenOnScreen else null,
                                            firstCardFocusRequester = if (isFirstCatalogRow) firstContentRowFocusRequester else null,
                                            modifier = (if (isFirstCatalogRow) firstRowUpScrollModifier else Modifier).staggeredEntrance(
                                                tabKey = selectedTab,
                                                rowIndex = stagger,
                                                isEntering = !skipHomeRowEntrance,
                                                isFirstComposition = isFirstHomeComposition,
                                                reduceMotion = isReducedMotion
                                            )
                                        )
                                    }
                                }
                            }

                            // Bottom Spacer for Navigation Bar clearance (dynamic system insets)
                            val bottomSpacerHeight = when {
                                windowDimensions.isPhone -> Dimens.navBarHeight + navBarBottom + Dimens.spacing16
                                windowDimensions.isTV -> maxOf(navBarBottom + Dimens.spacing24, Dimens.TvOverscanPadding)
                                else -> navBarBottom + Dimens.spacing24
                            }
                            item(key = "home_bottom_spacer", contentType = "spacer") {
                                Spacer(modifier = Modifier.height(bottomSpacerHeight))
                            }
                        }
                    }
                }
            }
        }
    }
}
} // Close Box(hazeSource)

        if (showAdultWarning) {
            AlertDialog(
                onDismissRequest = { showAdultWarning = false },
                title = { Text("18+ Content") },
                text = { Text("यह केवल वयस्कों (18+) के लिए है। आगे बढ़ने पर Sxyprn वेबसाइट बाहरी ब्राउज़र में खुलेगी।") },
                confirmButton = {
                    TextButton(onClick = {
                        showAdultWarning = false
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://sxyprn.com/")))
                        }
                    }) { Text("I am 18+ — Continue") }
                },
                dismissButton = {
                    TextButton(onClick = { showAdultWarning = false }) { Text("Cancel") }
                }
            )
        }

        val isPreviewActive = quickActionItem != null
        val headerAlpha by animateFloatAsState(
            targetValue = if (isPreviewActive) 0f else 1f,
            animationSpec = if (isReducedMotion) snap() else tween(durationMillis = 200, easing = HudEnterEasing),
            label = "HeaderPreviewAlpha"
        )

        // Pinned Top Header Bar, Offline Banner & Update Banner (outside hazeSource, samples homeHazeState)
        Column(
            modifier = Modifier
                .align(if (windowDimensions.isTV) Alignment.TopEnd else Alignment.TopCenter)
                .then(
                    if (windowDimensions.isTV) Modifier.widthIn(max = 460.dp)
                    else Modifier.fillMaxWidth()
                )
                .graphicsLayer {
                    alpha = headerAlpha
                }
        ) {
            if (!windowDimensions.isTV) {
                TopHeaderBar(
                    registry = registry,
                    scrollFraction = { headerScrollFraction },
                    hazeState = if (!isHomeHazeEnabled || isPreviewActive) null else homeHazeState,
                    hasUpdateAvailable = updateState is UpdateCheckState.UpdateAvailable,
                    onUpdateBadgeClick = { showUpdateDialog = true }
                )
            }
            Column(
                horizontalAlignment = if (windowDimensions.isTV) Alignment.End else Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = if (windowDimensions.isTV) Dimens.spacing16 else 0.dp,
                        end = if (windowDimensions.isTV) maxOf(windowDimensions.horizontalMargin, Dimens.TvOverscanPadding) else 0.dp,
                        top = 0.dp
                    )
            ) {
                OfflineBanner()
                val successState = uiState as? HomeUiState.Success
                val hasSuccessHero = successState?.heroItems?.isNotEmpty() == true
                val hasCategoryTabs = (successState?.availableTabs?.size ?: 0) > 1
                val updateLeftRequester = when {
                    !windowDimensions.isTV -> null
                    hasSuccessHero && !isHeroOffScreen && hasCategoryTabs -> heroCategoryFocusRequester
                    hasSuccessHero && isHeroOffScreen -> railFocusRequester
                    !hasSuccessHero && hasCategoryTabs && lazyListState.firstVisibleItemIndex <= 1 -> heroCategoryFocusRequester
                    else -> railFocusRequester
                }
                val updateDownRequester = when {
                    !windowDimensions.isTV -> null
                    hasSuccessHero && !isHeroOffScreen -> heroPlayFocusRequester
                    !hasSuccessHero && hasCategoryTabs && lazyListState.firstVisibleItemIndex <= 1 -> heroCategoryFocusRequester
                    else -> null
                }
                HomeUpdateBanner(
                    hazeState = if (!isHomeHazeEnabled || isPreviewActive) null else homeHazeState,
                    entryFocusRequester = updateBannerFocusRequester,
                    leftFocusRequester = updateLeftRequester,
                    downFocusRequester = updateDownRequester,
                    onOpenUpdatePopup = { _, _ -> showUpdateDialog = true },
                    onDismiss = { updateManager.dismissBannerForSession() }
                )
            }
        }

    // Long-Press Quick Actions Host (sits on top of blurred hazeSource content)
    quickActionItem?.let { item ->
        val isBookmarked = item.id in bookmarkedIds
        val reactionStr = mediaReactions[item.id]
        val reaction = UserReaction.fromId(reactionStr)
        val cwHistory = quickActionContinueWatching
        val history = cwHistory ?: playbackHistoryMap[item.id]
        val sheetItem = item.toSheetItem(
            history = history,
            inWatchlist = isBookmarked,
            reaction = reaction
        )

        val actions = SheetActions(
            onPlay = {
                quickActionItem = null
                quickActionContinueWatching = null
                if (onPlayHero != null) {
                    onPlayHero(item, history)
                } else if (history != null && onContinueWatchingClick != null) {
                    onContinueWatchingClick(history)
                } else {
                    onMediaClick(item)
                }
            },
            onResume = {
                quickActionItem = null
                quickActionContinueWatching = null
                if (onPlayHero != null) {
                    onPlayHero(item, history)
                } else if (history != null && onContinueWatchingClick != null) {
                    onContinueWatchingClick(history)
                } else {
                    onMediaClick(item)
                }
            },
            onToggleWatchlist = {
                viewModel.toggleBookmark(item)
                snackbarController.show(
                    message = if (isBookmarked) "Removed from watchlist" else "Added to watchlist",
                    actionLabel = "Undo",
                    durationMillis = 4000L
                ) {
                    viewModel.toggleBookmark(item)
                }
            },
            onReact = { nextReaction ->
                viewModel.setMediaReaction(item.id, nextReaction)
            },
            onShare = {
                quickActionItem = null
                quickActionContinueWatching = null
                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, item.title)
                    putExtra(android.content.Intent.EXTRA_TEXT, "Watch ${item.title} on Euthopiar")
                }
                context.startActivity(android.content.Intent.createChooser(shareIntent, "Share ${item.title}"))
            },
            onDownload = {
                quickActionItem = null
                quickActionContinueWatching = null
                onMediaClick(item)
            },
            onOpenDetails = {
                quickActionItem = null
                quickActionContinueWatching = null
                onMediaClick(item)
            },
            onNotInterested = {
                quickActionItem = null
                quickActionContinueWatching = null
                snackbarController.show("We'll show fewer recommendations like this")
            },
            onAddToPlaylist = {
                val target = item
                quickActionItem = null
                quickActionContinueWatching = null
                addToPlaylistMedia = target
            },
            onRemoveContinueWatching = cwHistory?.let { targetHistory ->
                {
                    quickActionItem = null
                    quickActionContinueWatching = null
                    viewModel.removeFromContinueWatchingWithUndo(targetHistory.id) { undo ->
                        snackbarController.show(
                            message = "Removed from Continue Watching",
                            actionLabel = "Undo",
                            durationMillis = 5000L
                        ) { undo() }
                    }
                }
            },
            onClearContinueWatching = cwHistory?.let {
                {
                    quickActionItem = null
                    quickActionContinueWatching = null
                    viewModel.clearContinueWatchingWithUndo { undo ->
                        snackbarController.show(
                            message = "Cleared Continue Watching",
                            actionLabel = "Undo",
                            durationMillis = 5000L
                        ) { undo() }
                    }
                }
            }
        )

        LongPressHost(
            item = sheetItem,
            style = longPressStyle,
            actions = actions,
            onDismiss = {
                quickActionItem = null
                quickActionContinueWatching = null
            }
        )
    }

    addToPlaylistMedia?.let { media ->
        AddToPlaylistSheet(
            mediaId = media.id,
            title = media.title,
            posterUrl = media.posterUrl ?: media.backdropUrl,
            backdropUrl = media.backdropUrl ?: media.posterUrl,
            isTvSeries = media.type == com.euthopiar.core.model.MediaType.TV_SERIES,
            year = media.year,
            provider = media.provider,
            hazeState = if (isHomeHazeEnabled) homeHazeState else null,
            onDismiss = { addToPlaylistMedia = null },
            onPlaylistAction = { msg -> snackbarController.show(msg) }
        )
    }

    watchlistSheetMedia?.let { media ->
        val currentStatus = watchlistStatusMap[media.id]
        MediaDetailsActionSheet(
            mediaId = media.id,
            title = media.title,
            posterUrl = media.posterUrl ?: media.backdropUrl,
            backdropUrl = media.backdropUrl ?: media.posterUrl,
            isTvSeries = media.type == com.euthopiar.core.model.MediaType.TV_SERIES || media.type == com.euthopiar.core.model.MediaType.ANIME,
            year = media.year,
            provider = media.provider,
            initialScreen = SheetScreen.WATCHLIST_CATEGORY,
            watchlistStatus = currentStatus,
            hazeState = if (isHomeHazeEnabled) homeHazeState else null,
            onSelectWatchlistCategory = { statusKey, label ->
                val isMove = !currentStatus.isNullOrBlank() && currentStatus != statusKey
                val toastMsg = if (isMove) "Moved to $label" else "Added to $label"
                viewModel.setWatchlistStatus(media, statusKey)
                snackbarController.show(toastMsg)
            },
            onRemoveFromWatchlist = {
                val previousStatus = currentStatus ?: "TO_BE_WATCHED"
                viewModel.removeFromWatchlist(media.id)
                snackbarController.show(
                    message = "Removed from watchlist",
                    actionLabel = "Undo",
                    durationMillis = 4000L
                ) {
                    viewModel.setWatchlistStatus(media, previousStatus)
                }
            },
            onPlaylistAction = { msg -> snackbarController.show(msg) },
            onDismiss = { watchlistSheetMedia = null }
        )
    }

    // Application Update Information Popup
    if (showUpdateDialog) {
        val available = updateState as? UpdateCheckState.UpdateAvailable
        if (available != null) {
            UpdateInfoDialog(
                release = available.release,
                currentVersion = available.currentVersion,
                downloadState = downloadState,
                hazeState = null,
                onDismiss = { showUpdateDialog = false },
                onDownloadAndInstall = { rel -> updateManager.downloadAndInstallUpdate(rel) },
                onTriggerInstall = { file, fallbackUrl -> updateManager.triggerInstallApk(file, fallbackUrl) },
                onSkipVersion = { version ->
                    updateManager.skipVersion(version)
                    showUpdateDialog = false
                }
            )
        }
    }

    // Home Donation Reminder Popup
    if (showDonationDialog && !showUpdateDialog) {
        DonationReminderDialog(
            hazeState = null,
            onDismiss = { showDonationDialog = false }
        )
    }
} // Close outer Box
} // Close fun HomeScreen

@Composable
private fun Modifier.staggeredEntrance(
    tabKey: Any,
    rowIndex: Int,
    isEntering: Boolean,
    isFirstComposition: Boolean,
    reduceMotion: Boolean
): Modifier {
    var hasPlayed by rememberSaveable("home_stagger_${tabKey}_$rowIndex") { mutableStateOf(false) }
    if (reduceMotion || !isEntering || (hasPlayed && !isFirstComposition) || rowIndex >= 6) return this

    val animatable = remember(tabKey, rowIndex) { Animatable(0f) }
    LaunchedEffect(tabKey, rowIndex) {
        delay(rowIndex * 35L)
        animatable.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 240, easing = HudEnterEasing)
        )
        hasPlayed = true
    }

    val density = androidx.compose.ui.platform.LocalDensity.current
    val translateYPx = with(density) { 10.dp.toPx() }

    return this.graphicsLayer {
        val progress = animatable.value
        alpha = progress
        translationY = (1f - progress) * translateYPx
    }
}


/**
 * Deduplicates content cards across the Top 10 row and the first [maxRowsToFilter] catalog rows.
 * Prevents prominent repetitive cards while leaving subsequent/genre rows untouched.
 */
private fun deduplicateProminentRows(
    topTenItems: List<MediaItem>,
    rows: List<CatalogRow>,
    maxRowsToFilter: Int = 3
): List<CatalogRow> {
    if (rows.isEmpty()) return rows

    val seenIds = HashSet<String>()
    val seenNormalizedTitles = HashSet<String>()

    fun normTitle(t: String): String = t.lowercase().filter { it.isLetterOrDigit() }
    fun normId(id: String): String = id.trim().removePrefix("movie_").removePrefix("tv_")

    for (item in topTenItems) {
        val cleanId = normId(item.id)
        if (cleanId.isNotEmpty()) seenIds.add(cleanId)
        val cleanTitle = normTitle(item.title)
        if (cleanTitle.isNotEmpty()) seenNormalizedTitles.add(cleanTitle)
    }

    return rows.mapIndexed { index, row ->
        if (index < maxRowsToFilter) {
            val uniqueItems = row.items.filter { item ->
                val cleanId = normId(item.id)
                val cleanTitle = normTitle(item.title)

                val isDuplicate = (cleanId.isNotEmpty() && cleanId in seenIds) ||
                        (cleanTitle.isNotEmpty() && cleanTitle in seenNormalizedTitles)

                if (!isDuplicate) {
                    if (cleanId.isNotEmpty()) seenIds.add(cleanId)
                    if (cleanTitle.isNotEmpty()) seenNormalizedTitles.add(cleanTitle)
                    true
                } else {
                    false
                }
            }
            if (uniqueItems.size >= 3) {
                row.copy(items = uniqueItems)
            } else {
                row
            }
        } else {
            row
        }
    }
}

private fun resolveHomeLazyItemIndex(
    targetLazyKey: String,
    hasFallbackCategoryBar: Boolean,
    hasContinueWatching: Boolean,
    hasWatchlist: Boolean,
    hasTopTen: Boolean,
    isCatalogEmptyWithEmptyHero: Boolean,
    contentRows: List<CatalogRow>
): Int? {
    var index = 0
    if (targetLazyKey == "hero_carousel") return index
    index++

    if (hasFallbackCategoryBar) {
        if (targetLazyKey == "category_tabs") return index
        index++
    }

    if (isCatalogEmptyWithEmptyHero) return null

    if (hasContinueWatching) {
        if (targetLazyKey == "continue_watching") return index
        index++
    }

    if (hasWatchlist) {
        if (targetLazyKey == "watchlist_row") return index
        index++
    }

    if (hasTopTen) {
        if (targetLazyKey == "universal_top_10") return index
        index++
    }

    contentRows.forEach { row ->
        val rowKey = "stremio_${row.title}_${row.subtitle.orEmpty()}_${row.eyebrow.orEmpty()}"
        if (targetLazyKey == rowKey) return index
        index++
    }

    return null
}