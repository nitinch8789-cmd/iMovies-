package com.euthopiar.ui.details

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import android.net.ConnectivityManager
import android.os.PowerManager
import com.euthopiar.ui.icons.LucideIcons
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.euthopiar.ui.components.LocalTvContentFocusMemory
import com.euthopiar.ui.components.TvHeroGlassPillButton
import com.euthopiar.ui.components.rememberHeroFrostedGlassModifier
import com.euthopiar.ui.theme.LocalHeroMoodState
import com.euthopiar.ui.theme.LocalLowEndDevice
import com.euthopiar.ui.theme.ShapeFull
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.addPathNodes
import com.euthopiar.download.DownloadItem
import com.euthopiar.download.DownloadRepository
import com.euthopiar.download.DownloadState
import com.euthopiar.ui.theme.LocalReduceMotion
import com.euthopiar.ui.details.sheets.MediaDetailsActionSheet
import com.euthopiar.ui.details.sheets.SheetScreen
import com.euthopiar.ui.library.components.AddToPlaylistSheet
import com.euthopiar.ui.library.sanitizeTitle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.euthopiar.ui.components.VelvetAlertDialog
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.transformations
import coil3.size.Precision
import com.euthopiar.core.model.CastMember
import com.euthopiar.core.model.EpisodeItem
import com.euthopiar.core.model.MediaDetail
import com.euthopiar.core.model.MediaItem
import com.euthopiar.core.model.MediaType
import com.euthopiar.data.local.PlaybackHistoryEntity
import com.euthopiar.ui.components.AppAsyncImage
import com.euthopiar.ui.components.AppTabRow
import com.euthopiar.ui.components.LocalSnackbarController
import com.euthopiar.ui.components.ContentRatingBadge
import com.euthopiar.ui.components.ErrorState
import com.euthopiar.ui.components.MetaLine
import com.euthopiar.ui.components.PosterCard
import com.euthopiar.ui.components.PrimaryButton
import com.euthopiar.ui.components.ProgressBarThin
import com.euthopiar.ui.components.QualityBadge
import com.euthopiar.ui.components.tvFocusable
import com.euthopiar.ui.components.TrailerPlayerSurface
import com.euthopiar.ui.components.rememberPosterTint
import com.euthopiar.ui.theme.Accent
import com.euthopiar.ui.theme.AppFontFamily
import com.euthopiar.ui.theme.AppTypography
import com.euthopiar.ui.theme.Background
import com.euthopiar.ui.theme.Dimens
import com.euthopiar.ui.theme.Error
import com.euthopiar.ui.theme.GlassDefaults
import com.euthopiar.ui.theme.HairlineWidth
import com.euthopiar.ui.theme.HeroMoodState
import com.euthopiar.ui.theme.LocalHeroMoodState
import com.euthopiar.ui.theme.Motion
import com.euthopiar.ui.theme.Outline
import com.euthopiar.ui.theme.ShapeFull
import com.euthopiar.ui.theme.ShapeM
import com.euthopiar.ui.theme.ShapeS
import com.euthopiar.ui.theme.Success
import com.euthopiar.ui.theme.SurfaceHigh
import com.euthopiar.ui.theme.SurfaceLow
import com.euthopiar.ui.theme.SurfaceMid
import com.euthopiar.ui.theme.TextPrimary
import com.euthopiar.ui.theme.TextSecondary
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.FastOutSlowInEasing
import com.euthopiar.ui.theme.LocalAmoledMode
import com.euthopiar.ui.theme.TextTertiary
import com.euthopiar.ui.theme.pressable
import com.euthopiar.ui.theme.rememberWindowDimensions
import com.euthopiar.ui.util.TrimTransparentTransformation
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import com.euthopiar.ui.components.TvRouteFocusMemory
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.rememberHazeState
import android.os.Build
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaDetailsScreen(
    mediaId: String,
    provider: String? = null,
    type: String? = null,
    initialTitle: String? = null,
    initialPosterUrl: String? = null,
    initialLogoUrl: String? = null,
    depth: Int = 1,
    onBack: () -> Unit,
    onCloseToRoot: (() -> Unit)? = null,
    onPlayMedia: (detail: MediaDetail, episode: EpisodeItem?) -> Unit = { _, _ -> },
    onNavigateToMedia: ((MediaItem) -> Unit)? = null,
    onNavigateToPluginManager: (() -> Unit)? = null,
    viewModel: MediaDetailsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pluginService = remember { com.euthopiar.app.plugin.PluginRepositoryService.getInstance(context) }
    val installedPlugins by pluginService.installedPluginsFlow.collectAsState()
    val addonRepo = remember { com.euthopiar.core.addons.AddonRepository.getInstance(context) }
    val addonState by addonRepo.uiState.collectAsState()
    var showNoPluginsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        com.euthopiar.core.p2p.P2pStreamingEngine.prewarmEngine(context)
    }

    val hasAnyStreamProviders = remember(installedPlugins, addonState.addons) {
        installedPlugins.any { it.isEnabled } || addonState.addons.any { addon ->
            addon.enabled &&
                addon.manifestUrl != com.euthopiar.core.addons.AddonRepository.DEFAULT_CATALOG_MANIFEST_URL &&
                addon.manifestUrl != com.euthopiar.core.addons.AddonRepository.DEFAULT_OPENSUBTITLES_MANIFEST_URL
        }
    }

    var isNavigatingAway by remember { mutableStateOf(false) }
    val lastNavTime = remember { longArrayOf(0L) }
    val safeNavigate: (() -> Unit) -> Unit = remember {
        { action ->
            val now = android.os.SystemClock.elapsedRealtime()
            if (now - lastNavTime[0] >= 500L) {
                lastNavTime[0] = now
                isNavigatingAway = true
                action()
            }
        }
    }

    val handlePlayRequest: (detail: MediaDetail, episode: EpisodeItem?) -> Unit = remember(hasAnyStreamProviders, onPlayMedia) {
        { d, ep ->
            if (!hasAnyStreamProviders) {
                showNoPluginsDialog = true
            } else {
                safeNavigate { onPlayMedia(d, ep) }
            }
        }
    }
    BackHandler(onBack = { safeNavigate(onBack) })
    val windowDims = rememberWindowDimensions()
    val parsedType = remember(type) {
        when (type?.uppercase()) {
            "TV_SERIES" -> MediaType.TV_SERIES
            "ANIME" -> MediaType.ANIME
            "LIVE_TV", "CHANNEL", "TV_CHANNEL", "LIVE" -> MediaType.LIVE_TV
            else -> MediaType.MOVIE
        }
    }

    LaunchedEffect(mediaId, provider, parsedType, initialTitle, initialPosterUrl, initialLogoUrl) {
        viewModel.loadDetails(
            mediaId = mediaId,
            provider = provider,
            type = parsedType,
            fallbackTitle = initialTitle,
            fallbackPosterUrl = initialPosterUrl,
            fallbackLogoUrl = initialLogoUrl
        )
    }

    val uiState by viewModel.uiState.collectAsState()
    val selectedSeason by viewModel.selectedSeason.collectAsState()
    val isWatchlist by viewModel.isWatchlist.collectAsState()
    val watchlistStatus by viewModel.watchlistStatus.collectAsState()
    val latestPlayback by viewModel.latestPlayback.collectAsState()
    val episodePlaybackMap by viewModel.episodePlaybackMap.collectAsState()
    val castMembers by viewModel.cast.collectAsState()
    val selectedAudioType by viewModel.selectedAudioType.collectAsState()
    val isInPlaylist by viewModel.isInPlaylist.collectAsState()
    val snackbarController = LocalSnackbarController.current
    val downloadRepository = remember { DownloadRepository.getInstance(context) }
    val downloads by downloadRepository.downloads.collectAsState()

    val isLowEndDevice = LocalLowEndDevice.current
    val detailsHazeState = rememberHazeState()
    val effectiveDetailsHazeState = if (
        !isLowEndDevice && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        detailsHazeState
    } else {
        null
    }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tvDetailsFocusMemory = remember(mediaId, depth) { TvRouteFocusMemory() }
    val tvDetailsFocusRoute = remember(mediaId, depth) { "details:$mediaId:$depth" }
    val tvDetailsListState = remember(mediaId, depth) { LazyListState() }

    var showSeasonSheet by remember { mutableStateOf(false) }
    var showDownloadSheet by remember { mutableStateOf(false) }
    var showWatchlistSheet by remember { mutableStateOf(false) }
    var showAddToPlaylistSheet by remember { mutableStateOf(false) }
    var selectedEpisodeForPlaylist by remember { mutableStateOf<EpisodeItem?>(null) }
    var selectedRelatedMediaForPlaylist by remember { mutableStateOf<com.euthopiar.core.model.MediaItem?>(null) }
    var showTrailerDialog by remember { mutableStateOf(false) }
    var episodeToDownload by remember { mutableStateOf<EpisodeItem?>(null) }

    val connectivityManager = remember { context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager }
    val isMetered = try { connectivityManager?.isActiveNetworkMetered == true } catch (_: Exception) { false }
    val powerManager = remember { context.getSystemService(Context.POWER_SERVICE) as? PowerManager }
    val isPowerSaver = try { powerManager?.isPowerSaveMode == true } catch (_: Exception) { false }

    var isAmbientMuted by remember { mutableStateOf(true) }
    var isTrailerPlaybackActive by remember { mutableStateOf(false) }
    var isBackdropTrailerEnabled by remember(mediaId) { mutableStateOf(true) }
    var hasTrailerFailed by remember(mediaId) { mutableStateOf(false) }

    LaunchedEffect(mediaId) {
        isTrailerPlaybackActive = false
        isBackdropTrailerEnabled = true
        hasTrailerFailed = false
    }

    val coroutineScope = rememberCoroutineScope()

    val isAmoled = LocalAmoledMode.current
    val screenBg = if (isAmoled) Color.Black else Background

    // Isolate Media Details mood color strictly to this item's own backdrop (never Home's Hero Carousel)
    val activeDetailsArtworkUrl = when (val current = uiState) {
        is MediaDetailsUiState.Success -> current.detail.backdropUrl ?: current.detail.posterUrl ?: initialPosterUrl
        is MediaDetailsUiState.Loading -> current.posterUrl ?: initialPosterUrl
        else -> initialPosterUrl
    }
    val extractedDetailsTint = rememberPosterTint(
        itemId = "details_backdrop:${mediaId}:${activeDetailsArtworkUrl ?: ""}",
        imageUrl = activeDetailsArtworkUrl,
        fallbackColor = Color(0xFF1E222E)
    )
    val detailsMoodState = remember(mediaId) { HeroMoodState(initialColor = extractedDetailsTint) }
    LaunchedEffect(extractedDetailsTint) {
        detailsMoodState.targetColor = extractedDetailsTint
    }

    CompositionLocalProvider(
        LocalHeroMoodState provides detailsMoodState
    ) {
        val isAnyMediaOverlayOpen = showSeasonSheet ||
            showDownloadSheet ||
            showWatchlistSheet ||
            showAddToPlaylistSheet ||
            selectedEpisodeForPlaylist != null ||
            selectedRelatedMediaForPlaylist != null ||
            showNoPluginsDialog ||
            showTrailerDialog
        var detailsBackArmed by remember { mutableStateOf(false) }
        LaunchedEffect(isAnyMediaOverlayOpen) {
            if (isAnyMediaOverlayOpen) {
                detailsBackArmed = false
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(screenBg)
                .onKeyEvent { event ->
                    if (isAnyMediaOverlayOpen) {
                        detailsBackArmed = false
                        return@onKeyEvent false
                    }
                    if (event.key == Key.Back || event.key == Key.Escape) {
                        when (event.type) {
                            KeyEventType.KeyDown -> {
                                if (event.nativeKeyEvent.repeatCount == 0) {
                                    detailsBackArmed = true
                                }
                                true
                            }
                            KeyEventType.KeyUp -> {
                                val wasArmed = detailsBackArmed
                                detailsBackArmed = false
                                if (wasArmed && !event.nativeKeyEvent.isCanceled) {
                                    safeNavigate(onBack)
                                }
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
        ) {
            var cachedLoadingState by remember(mediaId) { mutableStateOf<MediaDetailsUiState.Loading?>(null) }
            var cachedErrorState by remember(mediaId) { mutableStateOf<MediaDetailsUiState.Error?>(null) }
            var cachedSuccessState by remember(mediaId) { mutableStateOf<MediaDetailsUiState.Success?>(null) }
            when (val current = uiState) {
                is MediaDetailsUiState.Loading -> cachedLoadingState = current
                is MediaDetailsUiState.Error -> cachedErrorState = current
                is MediaDetailsUiState.Success -> cachedSuccessState = current
            }
            val uiPhase = when (uiState) {
                is MediaDetailsUiState.Loading -> 0
                is MediaDetailsUiState.Error -> 1
                is MediaDetailsUiState.Success -> 2
            }
            Crossfade(
                targetState = uiPhase,
                animationSpec = tween(
                    durationMillis = Motion.DurationEmphasized,
                    easing = FastOutSlowInEasing
                ),
                label = "MediaDetailsTransition"
            ) { phase ->
                val state: MediaDetailsUiState = when (phase) {
                    0 -> (uiState as? MediaDetailsUiState.Loading) ?: cachedLoadingState ?: uiState
                    1 -> (uiState as? MediaDetailsUiState.Error) ?: cachedErrorState ?: uiState
                    else -> (uiState as? MediaDetailsUiState.Success) ?: cachedSuccessState ?: uiState
                }
            when (state) {
                is MediaDetailsUiState.Loading -> {
                    val resolvedLogo = state.logoUrl
                        ?: initialLogoUrl
                        ?: com.euthopiar.core.util.TmdbBridge.getCachedLogo(
                            mediaId,
                            parsedType == MediaType.TV_SERIES || parsedType == MediaType.ANIME
                        )
                    if (windowDims.isTV) {
                        TvMediaDetailsLoadingView(
                            title = state.title ?: initialTitle,
                            posterUrl = state.posterUrl ?: initialPosterUrl,
                            logoUrl = resolvedLogo,
                            onBack = { safeNavigate(onBack) }
                        )
                    } else {
                        MediaDetailsLoadingView(
                            title = state.title ?: initialTitle,
                            posterUrl = state.posterUrl ?: initialPosterUrl,
                            logoUrl = resolvedLogo,
                            screenBg = screenBg
                        )
                    }
                }

                is MediaDetailsUiState.Error -> {
                    if (windowDims.isTV) {
                        TvMediaDetailsErrorView(
                            error = state.error,
                            onRetry = { viewModel.retry() },
                            onBack = { safeNavigate(onBack) }
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorState(
                                error = state.error,
                                onRetry = { viewModel.retry() }
                            )
                        }
                    }
                }

                is MediaDetailsUiState.Success -> {
                    val detail = state.detail
                    val isLiveTv = detail.type == MediaType.LIVE_TV ||
                        detail.url.contains("stremio_type:channel", ignoreCase = true) ||
                        detail.url.contains("stremio_type:tv_channel", ignoreCase = true) ||
                        detail.url.contains("stremio_type:live", ignoreCase = true)
                    val isTv = !isLiveTv && (detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME)

                    // Episode pagination / audio filter / chunking (max 20 episodes displayed at a time)
                    val targetSeasonNum = selectedSeason ?: 1
                    val lazySeasonEpisodes = remember(detail.episodes, targetSeasonNum, selectedAudioType) {
                        PlaybackTargetHelper.filterSeasonEpisodesByAudio(
                            episodes = detail.episodes,
                            selectedSeason = targetSeasonNum,
                            selectedAudioType = selectedAudioType
                        )
                    }
                    val playbackTargetDetail = remember(detail, targetSeasonNum, lazySeasonEpisodes) {
                        val rawSeasonCount = detail.episodes.count { it.seasonNumber == targetSeasonNum }
                        if (lazySeasonEpisodes.isNotEmpty() && lazySeasonEpisodes.size != rawSeasonCount) {
                            detail.copy(episodes = lazySeasonEpisodes)
                        } else {
                            detail
                        }
                    }

                    // Target episode and resume point calculation
                    val (targetEpisodeForPlay, resumePlaybackForPlay) = remember(playbackTargetDetail, selectedSeason, episodePlaybackMap, latestPlayback) {
                        PlaybackTargetHelper.resolveDetailsPlaybackTarget(
                            detail = playbackTargetDetail,
                            selectedSeason = selectedSeason,
                            episodePlaybackMap = episodePlaybackMap,
                            latestPlayback = latestPlayback
                        )
                    }

                    val chunkSize = 20
                    val totalEpisodes = lazySeasonEpisodes.size
                    val isChunked = totalEpisodes > chunkSize
                    val chunkCount = if (isChunked) (totalEpisodes + chunkSize - 1) / chunkSize else 1
                    var selectedChunkIndex by remember(detail.id, selectedSeason, selectedAudioType) { mutableIntStateOf(0) }
                    val safeChunkIndex = selectedChunkIndex.coerceIn(0, (chunkCount - 1).coerceAtLeast(0))
                    val displayedEpisodes = remember(lazySeasonEpisodes, safeChunkIndex, isChunked) {
                        if (!isChunked) lazySeasonEpisodes
                        else {
                            val s = safeChunkIndex * chunkSize
                            lazySeasonEpisodes.subList(s, minOf(s + chunkSize, totalEpisodes))
                        }
                    }

                    val episodeDownloadMap = remember(windowDims.isTV, downloads, detail.id, detail.title) {
                        if (windowDims.isTV) {
                            emptyMap<String, DownloadItem>() to emptyMap<Pair<Int, Int>, DownloadItem>()
                        } else {
                            val byId = HashMap<String, DownloadItem>()
                            val bySeasonEp = HashMap<Pair<Int, Int>, DownloadItem>()
                            for (d in downloads) {
                                if (d.episodeId != null) byId[d.episodeId] = d
                                if (d.seasonNumber != null && d.episodeNumber != null &&
                                    (d.mediaId == detail.id || d.title.contains(detail.title, ignoreCase = true))
                                ) {
                                    bySeasonEp[d.seasonNumber to d.episodeNumber] = d
                                }
                            }
                            byId to bySeasonEp
                        }
                    }

                    val isExternalOverlayOpen = showSeasonSheet ||
                        showDownloadSheet ||
                        showWatchlistSheet ||
                        showAddToPlaylistSheet ||
                        selectedEpisodeForPlaylist != null ||
                        selectedRelatedMediaForPlaylist != null ||
                        showNoPluginsDialog ||
                        showTrailerDialog

                    run {
                        val canPlayAmbientTrailer = !hasTrailerFailed &&
                            isBackdropTrailerEnabled &&
                            !detail.trailerUrl.isNullOrBlank() &&
                            !isMetered &&
                            !isPowerSaver &&
                            !showTrailerDialog &&
                            !isNavigatingAway

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .focusProperties { canFocus = !showTrailerDialog }
                        ) {
                        TvMediaDetailsView(
                            detail = detail,
                            isTv = isTv,
                            isLiveTv = isLiveTv,
                            depth = depth,
                            selectedSeason = selectedSeason ?: 1,
                            selectedAudioType = selectedAudioType,
                            isWatchlist = isWatchlist,
                            watchlistStatus = watchlistStatus,
                            isInPlaylist = isInPlaylist,
                            targetEpisodeForPlay = targetEpisodeForPlay,
                            resumePlaybackForPlay = resumePlaybackForPlay,
                            episodePlaybackMap = episodePlaybackMap,
                            castMembers = castMembers,
                            displayedEpisodes = displayedEpisodes,
                            totalEpisodesCount = totalEpisodes,
                            chunkCount = chunkCount,
                            selectedChunkIndex = safeChunkIndex,
                            chunkSize = chunkSize,
                            canPlayAmbientTrailer = canPlayAmbientTrailer,
                            isAmbientMuted = isAmbientMuted,
                            isTrailerPlaybackActive = isTrailerPlaybackActive,
                            hasTrailerFailed = hasTrailerFailed,
                            isAnyExternalOverlayOpen = isExternalOverlayOpen,
                            hazeState = detailsHazeState,
                            focusMemory = tvDetailsFocusMemory,
                            focusRoute = tvDetailsFocusRoute,
                            listState = tvDetailsListState,
                            onBack = { safeNavigate(onBack) },
                            onCloseToRoot = onCloseToRoot?.let { close -> { safeNavigate { close() } } },
                            onPlayPrimary = { handlePlayRequest(detail, targetEpisodeForPlay) },
                            onOpenTrailer = { showTrailerDialog = true },
                            onToggleAmbientMute = {
                                if (!isBackdropTrailerEnabled) {
                                    isBackdropTrailerEnabled = true
                                    isAmbientMuted = false
                                } else {
                                    isAmbientMuted = !isAmbientMuted
                                }
                            },
                            onToggleAmbientEnabled = { isBackdropTrailerEnabled = !isBackdropTrailerEnabled },
                            onAmbientPlaybackActive = { isTrailerPlaybackActive = it },
                            onAmbientPlaybackError = {
                                hasTrailerFailed = true
                                isTrailerPlaybackActive = false
                            },
                            onOpenWatchlist = { showWatchlistSheet = true },
                            onOpenPlaylist = { showAddToPlaylistSheet = true },
                            onOpenSeasonSheet = { showSeasonSheet = true },
                            onSelectSeason = { seasonNum -> viewModel.selectSeason(seasonNum) },
                            onSelectAudioType = { type -> viewModel.selectAudioType(type) },
                            onSelectChunk = { selectedChunkIndex = it },
                            onPlayEpisode = { ep -> handlePlayRequest(detail, ep) },
                            onToggleEpisodeWatched = { ep -> viewModel.toggleEpisodeWatched(detail, ep) },
                            onAddToPlaylistEpisode = { selectedEpisodeForPlaylist = it },
                            onNavigateToMedia = onNavigateToMedia?.let { nav -> { item -> safeNavigate { nav(item) } } },
                            onAddToPlaylistMedia = { selectedRelatedMediaForPlaylist = it },
                            onShowMessage = { snackbarController.show(it) }
                        )
                        }
                    }
                }
            }
        }

        val successDetail = (uiState as? MediaDetailsUiState.Success)?.detail

        if (showNoPluginsDialog) {
            NoStreamingEngineDialog(
                onDismiss = { showNoPluginsDialog = false },
                onNavigateToPlugins = {
                    showNoPluginsDialog = false
                    onNavigateToPluginManager?.invoke()
                },
                hazeState = effectiveDetailsHazeState
            )
        }

        // Season Selector Sheet (Frosted Glass, Fix 2)
        if (showSeasonSheet && successDetail != null) {
            val detail = successDetail
            val availableSeasons = remember(detail.episodes) {
                detail.episodes.map { it.seasonNumber }.distinct().sorted()
            }
            SeasonSheet(
                seriesTitle = detail.title,
                availableSeasons = availableSeasons,
                selectedSeason = selectedSeason ?: availableSeasons.firstOrNull() ?: 1,
                episodes = detail.episodes,
                onSelectSeason = { seasonNum ->
                    viewModel.selectSeason(seasonNum)
                },
                onDismiss = {
                    showSeasonSheet = false
                },
                hazeState = effectiveDetailsHazeState,
                seasonBanners = detail.seasonBanners,
                seasonYears = detail.seasonYears,
                seasonNames = detail.seasonNames,
                fallbackBackdropUrl = detail.backdropUrl ?: detail.posterUrl
            )
        }

        // Watchlist Category Bottom Sheet
        if (showWatchlistSheet && successDetail != null) {
            val detail = successDetail
            val isTv = detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME
            val currentEp = if (isTv) {
                selectedSeason?.let { s ->
                    detail.episodes.firstOrNull { it.seasonNumber == s }
                } ?: detail.episodes.firstOrNull()
            } else null

            MediaDetailsActionSheet(
                mediaId = detail.id,
                title = detail.title,
                posterUrl = detail.posterUrl ?: detail.backdropUrl,
                backdropUrl = detail.backdropUrl ?: detail.posterUrl,
                isTvSeries = isTv,
                year = detail.year,
                provider = provider,
                seasonNumber = currentEp?.seasonNumber,
                episodeNumber = currentEp?.episodeNumber,
                episodeTitle = currentEp?.title,
                episodeData = currentEp?.data,
                initialScreen = SheetScreen.WATCHLIST_CATEGORY,
                watchlistStatus = watchlistStatus,
                hazeState = effectiveDetailsHazeState,
                onSelectWatchlistCategory = { statusKey, label ->
                    val isMove = !watchlistStatus.isNullOrBlank() && watchlistStatus != statusKey
                    val toastMsg = if (isMove) "Moved to $label" else "Added to $label"
                    viewModel.setWatchlistCategory(statusKey) { err -> snackbarController.show(err) }
                    snackbarController.show(toastMsg)
                },
                onRemoveFromWatchlist = {
                    val previousStatus = watchlistStatus ?: "TO_BE_WATCHED"
                    viewModel.setWatchlistCategory("REMOVE") { err -> snackbarController.show(err) }
                    snackbarController.show(
                        message = "Removed from watchlist",
                        actionLabel = "Undo",
                        durationMillis = 4000L
                    ) {
                        viewModel.setWatchlistCategory(previousStatus) { err -> snackbarController.show(err) }
                    }
                },
                onPlaylistAction = { msg -> snackbarController.show(msg) },
                onDismiss = { showWatchlistSheet = false }
            )
        }

        // Playlist Bottom Sheet
        if (showAddToPlaylistSheet && successDetail != null) {
            val detail = successDetail
            val isTv = detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME
            val currentEp = if (isTv) {
                selectedSeason?.let { s ->
                    detail.episodes.firstOrNull { it.seasonNumber == s }
                } ?: detail.episodes.firstOrNull()
            } else null

            AddToPlaylistSheet(
                mediaId = detail.id,
                title = detail.title,
                posterUrl = detail.posterUrl ?: detail.backdropUrl,
                backdropUrl = detail.backdropUrl ?: detail.posterUrl,
                isTvSeries = isTv,
                year = detail.year,
                provider = provider,
                seasonNumber = currentEp?.seasonNumber,
                episodeNumber = currentEp?.episodeNumber,
                episodeTitle = currentEp?.title,
                episodeData = currentEp?.data,
                hazeState = effectiveDetailsHazeState,
                onDismiss = { showAddToPlaylistSheet = false },
                onPlaylistAction = { msg -> snackbarController.show(msg) }
            )
        }

        if (selectedEpisodeForPlaylist != null && successDetail != null) {
            val ep = selectedEpisodeForPlaylist!!
            val detail = successDetail
            AddToPlaylistSheet(
                mediaId = detail.id,
                title = detail.title,
                posterUrl = detail.posterUrl ?: detail.backdropUrl,
                backdropUrl = detail.backdropUrl ?: detail.posterUrl,
                isTvSeries = true,
                year = detail.year,
                provider = provider,
                seasonNumber = ep.seasonNumber,
                episodeNumber = ep.episodeNumber,
                episodeTitle = ep.title,
                episodeData = ep.data ?: "${detail.id}:${ep.seasonNumber}:${ep.episodeNumber}",
                hazeState = effectiveDetailsHazeState,
                onDismiss = { selectedEpisodeForPlaylist = null },
                onPlaylistAction = { msg -> snackbarController.show(msg) }
            )
        }

        if (selectedRelatedMediaForPlaylist != null) {
            val related = selectedRelatedMediaForPlaylist!!
            AddToPlaylistSheet(
                mediaId = related.id,
                title = related.title,
                posterUrl = related.posterUrl ?: related.backdropUrl,
                backdropUrl = related.backdropUrl ?: related.posterUrl,
                isTvSeries = related.type == MediaType.TV_SERIES,
                year = related.year,
                provider = related.provider,
                hazeState = effectiveDetailsHazeState,
                onDismiss = { selectedRelatedMediaForPlaylist = null },
                onPlaylistAction = { msg -> snackbarController.show(msg) }
            )
        }

        // Full Trailer Interactive In-Window Overlay
        AnimatedVisibility(
            visible = showTrailerDialog && successDetail != null,
            enter = fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.96f),
            exit = fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 0.96f),
            modifier = Modifier.zIndex(100f)
        ) {
            CompositionLocalProvider(LocalTvContentFocusMemory provides null) {
            val trailerDetail = successDetail
            val tUrl = trailerDetail?.trailerUrl
            if (trailerDetail != null && !tUrl.isNullOrBlank()) {
                val context = LocalContext.current
                val configuration = LocalConfiguration.current
                val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                val activity = remember(context) {
                    var c: Context? = context
                    while (c is ContextWrapper) {
                        if (c is Activity) break
                        c = c.baseContext
                    }
                    c as? Activity
                }

                var isForcedLandscape by remember { mutableStateOf(false) }
                var isChromeVisible by remember { mutableStateOf(true) }
                var dragOffsetY by remember { mutableFloatStateOf(0f) }
                val overlayScope = rememberCoroutineScope()
                val trailerPlayFocusRequester = remember { FocusRequester() }

                LaunchedEffect(windowDims.isTV, showTrailerDialog) {
                    if (windowDims.isTV && showTrailerDialog) {
                        for (frame in 0 until 6) {
                            withFrameNanos { }
                            val focused = try {
                                trailerPlayFocusRequester.requestFocus()
                                true
                            } catch (_: Throwable) {
                                false
                            }
                            if (focused) break
                        }
                    }
                }

                fun closeTrailerOverlay() {
                    if (isForcedLandscape) {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        isForcedLandscape = false
                    }
                    showTrailerDialog = false
                }

                DisposableEffect(Unit) {
                    onDispose {
                        if (isForcedLandscape) {
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    }
                }

                val dragProgress = (dragOffsetY / 600f).coerceIn(0f, 1f)
                val cardScale = 1f - (dragProgress * 0.06f)
                var trailerBackArmed by remember { mutableStateOf(false) }

                BackHandler(enabled = !trailerBackArmed) { closeTrailerOverlay() }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .focusProperties { canFocus = showTrailerDialog }
                        .onPreviewKeyEvent { event ->
                            if (event.key == Key.Back || event.key == Key.Escape) {
                                when (event.type) {
                                    KeyEventType.KeyDown -> {
                                        if (event.nativeKeyEvent.repeatCount == 0) {
                                            trailerBackArmed = true
                                        }
                                        true
                                    }
                                    KeyEventType.KeyUp -> {
                                        val wasArmed = trailerBackArmed
                                        trailerBackArmed = false
                                        if (wasArmed && !event.nativeKeyEvent.isCanceled) {
                                            closeTrailerOverlay()
                                        }
                                        true
                                    }
                                    else -> false
                                }
                            } else {
                                false
                            }
                        }
                        .background(Color(0xFF07080D).copy(alpha = 0.94f * (1f - dragProgress * 0.4f)))
                        .then(
                            if (windowDims.isTV) Modifier
                            else Modifier
                                .draggable(
                                    orientation = Orientation.Vertical,
                                    state = rememberDraggableState { delta ->
                                        val next = dragOffsetY + if (dragOffsetY + delta < 0f) delta * 0.18f else delta
                                        dragOffsetY = next.coerceAtLeast(-24f)
                                    },
                                    onDragStopped = { velocity ->
                                        val projected = dragOffsetY + velocity * 0.15f
                                        if (dragOffsetY > 140f || (dragOffsetY > 28f && velocity > 900f) || projected > 240f) {
                                            closeTrailerOverlay()
                                        } else {
                                            overlayScope.launch {
                                                Animatable(dragOffsetY).animateTo(
                                                    targetValue = 0f,
                                                    initialVelocity = velocity,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                ) {
                                                    dragOffsetY = value
                                                }
                                            }
                                        }
                                    }
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { closeTrailerOverlay() }
                                )
                        )
                ) {
                    // Floating 16:9 Cinema Frame
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = if (isLandscape || windowDims.isTV) {
                                Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationY = dragOffsetY
                                        scaleX = cardScale
                                        scaleY = cardScale
                                    }
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .aspectRatio(16f / 9f)
                                    .graphicsLayer {
                                        translationY = dragOffsetY
                                        scaleX = cardScale
                                        scaleY = cardScale
                                    }
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                            }
                            .then(
                                if (windowDims.isTV) Modifier
                                else Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { /* prevent backdrop dismissal when clicking video frame */ }
                                )
                            )
                        ) {
                            TrailerPlayerSurface(
                                trailerUrl = tUrl,
                                startMuted = false,
                                autoPlay = true,
                                posterUrl = trailerDetail.backdropUrl ?: trailerDetail.posterUrl,
                                showBuiltInTopChrome = false,
                                isFullscreen = isLandscape || isForcedLandscape || windowDims.isTV,
                                enableTvRemoteControls = windowDims.isTV,
                                playPauseFocusRequester = if (windowDims.isTV) trailerPlayFocusRequester else null,
                                onToggleFullscreen = {
                                    if (!windowDims.isTV) {
                                        val target = if (isLandscape || isForcedLandscape) {
                                            isForcedLandscape = false
                                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                        } else {
                                            isForcedLandscape = true
                                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        }
                                        activity?.requestedOrientation = target
                                    }
                                },
                                onControlsVisibilityChanged = { visible -> isChromeVisible = visible },
                                onPlaybackFailure = {
                                    snackbarController.show("Unable to play trailer right now")
                                },
                                onOpenExternal = if (windowDims.isTV) {
                                    {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(tUrl)))
                                        } catch (_: Exception) {}
                                    }
                                } else null,
                                onCloseVideo = if (windowDims.isTV) {
                                    { closeTrailerOverlay() }
                                } else null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Auto-Hiding Frosted Glass Top Bar
                    AnimatedVisibility(
                        visible = isChromeVisible,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(220)),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(
                                    horizontal = if (windowDims.isTV) Dimens.TvOverscanPadding else 16.dp,
                                    vertical = if (windowDims.isTV) Dimens.TvOverscanPadding else 12.dp
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Side (Logo or Clean Title)
                            if (!trailerDetail.logoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(trailerDetail.logoUrl)
                                        .precision(Precision.INEXACT)
                                        .transformations(TrimTransparentTransformation.Default)
                                        .build(),
                                    contentDescription = trailerDetail.title,
                                    modifier = Modifier
                                        .heightIn(max = if (windowDims.isTV) 46.dp else 32.dp)
                                        .widthIn(max = if (windowDims.isTV) 240.dp else 180.dp),
                                    contentScale = ContentScale.Fit,
                                    alignment = Alignment.CenterStart
                                )
                            } else {
                                Text(
                                    text = sanitizeTitle(trailerDetail.title),
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontSize = if (windowDims.isTV) 20.sp else 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = (-0.2).sp,
                                        color = Color.White
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }

                            if (!windowDims.isTV) {
                                Spacer(modifier = Modifier.width(16.dp))

                                // Mobile/Tablet Top-Right Action Buttons (TV uses aligned bottom cinema dock)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MediaDetailsGlassIconButton(
                                        icon = LucideIcons.OpenInNew,
                                        contentDescription = "Open trailer externally",
                                        onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(tUrl)))
                                            } catch (_: Exception) {}
                                        },
                                        size = 40.dp,
                                        radius = 12.dp,
                                        iconSize = 18.dp,
                                        hazeState = effectiveDetailsHazeState,
                                        isOverArtwork = true
                                    )
                                    MediaDetailsGlassIconButton(
                                        icon = LucideIcons.Close,
                                        contentDescription = "Close trailer",
                                        onClick = { closeTrailerOverlay() },
                                        size = 40.dp,
                                        radius = 12.dp,
                                        iconSize = 18.dp,
                                        hazeState = effectiveDetailsHazeState,
                                        isOverArtwork = true
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
    }
}


/**
 * Small frosted glass mute/unmute button for the ambient backdrop trailer.
 */
@Composable
fun FrostedMuteButton(
    isMuted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .sizeIn(minWidth = Dimens.minTouchTarget, minHeight = Dimens.minTouchTarget)
            .pressable(
                role = Role.Button,
                onClickLabel = if (isMuted) "Unmute trailer" else "Mute trailer",
                debounceIntervalMs = 0L,
                onClick = onToggle
            )
            .tvFocusable(shape = ShapeFull),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(ShapeFull)
                .background(Background.copy(alpha = 0.65f))
                .border(HairlineWidth, Color.White.copy(alpha = 0.25f), ShapeFull),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isMuted) LucideIcons.VolumeMute else LucideIcons.VolumeUp,
                contentDescription = if (isMuted) "Unmute trailer" else "Mute trailer",
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Glass surface modifier matching Fix 3:
 * - Small controls: translucent fill (white ~7%), backdrop blur ~18px, 0.5px hairline border (white ~16%).
 * - Over hero artwork: backdrop blur 16-20px, black ~36% luminance anchor + white ~6%, 1dp hairline with vertical gradient (white 32% top, 10% 1/3, 6% 2/3, 16% bottom).
 * - On plain black page: very subtle faint surface (white ~7%) with 0.5px hairline.
 */
fun Modifier.mediaDetailsGlassSurface(
    shape: Shape = RoundedCornerShape(12.dp),
    hazeState: HazeState? = null,
    isOverArtwork: Boolean = false,
    alphaFill: Float = 0.07f
): Modifier = this
    .clip(shape)
    .background(
        if (isOverArtwork) Color(0xFF17191F).copy(alpha = 0.94f)
        else Color(0xFF19191F),
        shape
    )
    .border(1.dp, Color.White.copy(alpha = 0.08f), shape)

/**
 * Monochromatic Glass Chip (Fix 4):
 * 24dp tall, 8dp radius (not fully rounded), 8dp horizontal padding, 12sp medium white text.
 * No yellow badge, no red tomato, no logos, no colors.
 */
@Composable
fun MediaDetailsGlassChip(
    text: String,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    Box(
        modifier = modifier
            .height(24.dp)
            .mediaDetailsGlassSurface(
                shape = RoundedCornerShape(8.dp),
                hazeState = hazeState,
                alphaFill = 0.07f
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            ),
            maxLines = 1
        )
    }
}

/**
 * Glass Square Back / Close Button (Fix 1, Fix 3):
 * 36x36 dp (12 dp radius) when scrolled in top bar, or 40x40 dp (14 dp radius) when floating unscrolled.
 */
@Composable
fun MediaDetailsGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    radius: Dp = 12.dp,
    iconSize: Dp = 18.dp,
    hazeState: HazeState? = null,
    isOverArtwork: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "glassBtnScale"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .mediaDetailsGlassSurface(
                    shape = RoundedCornerShape(radius),
                    hazeState = hazeState,
                    isOverArtwork = isOverArtwork
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White.copy(alpha = 0.95f),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * 16:9 Backdrop Hero with clean bottom dissolve and ambient trailer player.
 * Dark bottom fade and dark HUD scrim are drawn INSIDE the layer the glass blurs (Fix 3).
 */
@Composable
private fun DetailsBackdropHero(
    backdropUrl: String?,
    logoUrl: String?,
    title: String,
    trailerUrl: String? = null,
    canPlayTrailer: Boolean = false,
    isMuted: Boolean = true,
    onPlaybackActive: (Boolean) -> Unit = {},
    onPlaybackError: () -> Unit = {},
    mediaId: String? = null,
    onHeroClick: (() -> Unit)? = null,
    showMuteButton: Boolean = false,
    onToggleMute: () -> Unit = {},
    hasFailed: Boolean = false,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val heroHeight = (configuration.screenHeightDp * 0.38f).coerceIn(240f, 340f).dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroHeight)
            .clipToBounds()
            .background(Color.Black)
            .then(
                if (onHeroClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onHeroClick() }
                } else Modifier
            )
    ) {
        // Static backdrop image (always present at base to ensure seamless backing)
        AppAsyncImage(
            model = backdropUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            titleForFallback = title,
            modifier = Modifier.fillMaxSize()
        )

        // Ambient Backdrop Trailer Player
        if (!trailerUrl.isNullOrBlank() && !hasFailed) {
            AmbientBackdropPlayer(
                trailerUrl = trailerUrl,
                canPlay = canPlayTrailer,
                isMuted = isMuted,
                onPlaybackActive = onPlaybackActive,
                onPlaybackError = onPlaybackError,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Gradient dissolve into Black + top HUD scrim inside the blurred layer (Fix 3)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.55f),
                            0.25f to Color.Transparent,
                            0.60f to Color.Black.copy(alpha = 0.65f),
                            1.0f to Color.Black
                        )
                    )
                )
        )

        // Frosted Mute Button overlay (if visible)
        AnimatedVisibility(
            visible = showMuteButton,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(300)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = Dimens.spacing16, bottom = Dimens.spacing16)
        ) {
            FrostedMuteButton(
                isMuted = isMuted,
                onToggle = onToggleMute
            )
        }
    }
}

/**
 * Cinematic loading view with content logo in the dead center of the screen,
 * calm breathing animation, and atmospheric backdrop without any back button.
 */
@Composable
private fun MediaDetailsLoadingView(
    title: String?,
    posterUrl: String?,
    logoUrl: String?,
    screenBg: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val cleanTitle = remember(title) { title?.let { sanitizeTitle(it) }.orEmpty() }

    val (breatheAlpha, breatheScale) = if (!reduceMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "LoadingBreathe")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.82f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = EaseInOutCubic),
                repeatMode = RepeatMode.Reverse
            ),
            label = "BreatheAlpha"
        )
        val scale by infiniteTransition.animateFloat(
            initialValue = 0.985f,
            targetValue = 1.015f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = EaseInOutCubic),
                repeatMode = RepeatMode.Reverse
            ),
            label = "BreatheScale"
        )
        alpha to scale
    } else {
        1.0f to 1.0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg),
        contentAlignment = Alignment.Center
    ) {
        // 1. Atmospheric Ambient Backdrop (Dimmed & Scrimmed)
        if (!posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(posterUrl)
                    .precision(Precision.INEXACT)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.16f },
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                screenBg.copy(alpha = 0.82f),
                                screenBg.copy(alpha = 0.94f),
                                screenBg
                            )
                        )
                    )
            )
        }

        // 2. Optical Center Breathing Content Custom Logo (NO back button on loading screen)
        var isLogoFailed by remember(logoUrl) { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    scaleX = breatheScale
                    scaleY = breatheScale
                    alpha = breatheAlpha
                },
            contentAlignment = Alignment.Center
        ) {
            // Keep empty while logo resolves (no text flicker). Only render when logo is present.
            if (!logoUrl.isNullOrBlank() && !isLogoFailed) {
                // Soft radial ambient backlight (Peter Bakaus color science)
                Box(
                    modifier = Modifier
                        .size(width = 300.dp, height = 130.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.04f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(logoUrl)
                        .precision(Precision.INEXACT)
                        .transformations(TrimTransparentTransformation.Default)
                        .build(),
                    contentDescription = cleanTitle,
                    onError = { isLogoFailed = true },
                    modifier = Modifier
                        .heightIn(min = 40.dp, max = 76.dp)
                        .widthIn(max = 260.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center
                )
            }
        }
    }
}

/**
 * Title Header: Clear PNG logo or styled heading title (medium weight, no bold).
 */
@Composable
private fun DetailsTitleHeader(
    title: String,
    logoUrl: String?,
    modifier: Modifier = Modifier,
    alphaProvider: () -> Float = { 1f }
) {
    val context = LocalContext.current
    val cleanTitle = remember(title) { sanitizeTitle(title) }
    Box(
        modifier = modifier.graphicsLayer { this.alpha = alphaProvider() }
    ) {
        if (!logoUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(logoUrl)
                    .precision(Precision.INEXACT)
                    .transformations(TrimTransparentTransformation.Default)
                    .build(),
                contentDescription = cleanTitle,
                modifier = Modifier
                    .heightIn(min = 40.dp, max = 64.dp)
                    .widthIn(max = 260.dp),
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterStart
            )
        } else {
            Text(
                text = cleanTitle,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                ),
                modifier = Modifier.semantics { heading() }
            )
        }
    }
}

/**
 * Metadata Block (Fix 4):
 * Line 1: Meta text items (year · seasons/duration · genres)
 * Line 2: One wrapping row directly under the metadata line and above the Play button,
 * containing four plain glass chips: content rating (TV-14), quality (4K), IMDb 7.0, RT 72%.
 * Chips: 24dp tall, 8dp radius, 8dp horizontal padding, 12sp medium white text, 6dp gaps.
 * No yellow badge, no red tomato, no logos, no colors. Hide any chip whose data is missing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsMetaBlock(
    detail: MediaDetail,
    hazeState: HazeState? = null
) {
    val isLiveTv = detail.type == MediaType.LIVE_TV ||
        detail.url.contains("stremio_type:channel", ignoreCase = true) ||
        detail.url.contains("stremio_type:tv_channel", ignoreCase = true) ||
        detail.url.contains("stremio_type:live", ignoreCase = true)
    val isTv = !isLiveTv && (detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME)
    val metaTextItems = remember(detail, isLiveTv) {
        buildList {
            if (isLiveTv) {
                add("LIVE CHANNEL")
            } else {
                detail.year?.let { if (it > 0) add("$it") }
                val durationOrSeasons = if (isTv && detail.episodes.isNotEmpty()) {
                    val totalSeasons = detail.episodes.map { it.seasonNumber }.distinct().size
                    if (totalSeasons > 1) "$totalSeasons Seasons" else "1 Season"
                } else {
                    detail.duration
                }
                durationOrSeasons?.takeIf { it.isNotBlank() }?.let { add(it) }
            }
            if (detail.genres.isNotEmpty()) {
                add(detail.genres.take(2).joinToString(", "))
            }
        }
    }

    val contentRating = detail.contentRating?.takeIf { it.isNotBlank() }
    val qualityLabel = when {
        detail.episodes.any { it.title.contains("4K", ignoreCase = true) } || detail.title.contains("4K", ignoreCase = true) -> "4K"
        detail.episodes.any { it.title.contains("1080", ignoreCase = true) } || detail.title.contains("1080", ignoreCase = true) -> "1080p"
        detail.episodes.isNotEmpty() || detail.type == MediaType.MOVIE -> "HD"
        else -> null
    }

    val imdbRating = detail.rating?.toDoubleOrNull()?.let { imdbVal ->
        if (imdbVal > 0.0) String.format(java.util.Locale.US, "%.1f", imdbVal) else null
    }
    val rtScore = detail.rottenTomatoesRating?.takeIf { it.isNotBlank() }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Line 1: Metadata line
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            metaTextItems.forEach { item ->
                Text(
                    text = item,
                    style = AppTypography.labelSmall,
                    color = Color.White.copy(alpha = 0.60f),
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }

        // Line 2: One wrapping row directly under the metadata line and above the Play button
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            if (!contentRating.isNullOrBlank()) {
                MediaDetailsGlassChip(
                    text = contentRating,
                    hazeState = hazeState
                )
            }
            if (!qualityLabel.isNullOrBlank()) {
                MediaDetailsGlassChip(
                    text = qualityLabel,
                    hazeState = hazeState
                )
            }
            if (!imdbRating.isNullOrBlank()) {
                MediaDetailsGlassChip(
                    text = "IMDb $imdbRating",
                    hazeState = hazeState
                )
            }
            if (!rtScore.isNullOrBlank()) {
                val formattedRt = if (rtScore.endsWith("%")) rtScore else "$rtScore%"
                MediaDetailsGlassChip(
                    text = "RT $formattedRt",
                    hazeState = hazeState
                )
            }
        }
    }
}

/**
 * Action Block (Fix 4, Fix 5):
 * - Primary Play Pill (white).
 * - Thin progress bar if resume.
 * - Old separate rating row below Play button is REMOVED.
 * - Five equal columns. Each is a glass rounded square: 46x46dp, 15dp radius, outline icon 20dp in white.
 * - Label under it: 11sp, white 70%, regular weight. Full white at medium weight for active states (no bold).
 * - State indicators: small white dot on Playlist tile, checked bookmark on Watchlist tile.
 */
@Composable
private fun DetailsActionBlock(
    detail: MediaDetail,
    targetEpisode: EpisodeItem?,
    latestPlayback: PlaybackHistoryEntity?,
    isInWatchlist: Boolean,
    watchlistStatus: String? = null,
    isInPlaylist: Boolean = false,
    downloads: List<DownloadItem> = emptyList(),
    hasStreamEngine: Boolean = true,
    onPlay: () -> Unit,
    onWatchlist: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onTrailer: (() -> Unit)? = null,
    onPlaylist: (() -> Unit)? = null,
    hazeState: HazeState? = null,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val isLiveTv = detail.type == MediaType.LIVE_TV ||
        detail.url.contains("stremio_type:channel", ignoreCase = true) ||
        detail.url.contains("stremio_type:tv_channel", ignoreCase = true) ||
        detail.url.contains("stremio_type:live", ignoreCase = true)
    val isTv = !isLiveTv && (detail.type == MediaType.TV_SERIES || detail.type == MediaType.ANIME || detail.episodes.isNotEmpty())
    val actionState = remember(latestPlayback, detail.type) {
        PlaybackTargetHelper.resolveActionState(latestPlayback, detail.type)
    }

    val playFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val windowDimensions = rememberWindowDimensions()

    LaunchedEffect(windowDimensions.isTV, detail.id) {
        if (windowDimensions.isTV) {
            kotlinx.coroutines.delay(120)
            try {
                playFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    val mediaDownload = remember(downloads, detail.id, detail.title) {
        downloads.firstOrNull {
            (it.mediaId == detail.id || it.title.equals(detail.title, ignoreCase = true)) && it.episodeId == null
        }
    }

    val seriesDownloads = remember(downloads, detail.id, detail.title, detail.episodes) {
        if (!isTv) emptyList()
        else downloads.filter { item ->
            item.mediaId == detail.id ||
            item.title.contains(detail.title, ignoreCase = true) ||
            detail.episodes.any { ep -> ep.id == item.episodeId }
        }
    }

    val activeDownloadingEp = remember(seriesDownloads) {
        seriesDownloads.firstOrNull { it.state == DownloadState.DOWNLOADING || it.state == DownloadState.QUEUED }
    }
    val activePausedEp = remember(seriesDownloads) {
        seriesDownloads.firstOrNull { it.state == DownloadState.PAUSED }
    }
    val activeFailedEp = remember(seriesDownloads) {
        seriesDownloads.firstOrNull { it.state == DownloadState.FAILED }
    }
    val targetEpDownload = remember(seriesDownloads, targetEpisode) {
        if (targetEpisode == null) null
        else seriesDownloads.firstOrNull {
            it.episodeId == targetEpisode.id ||
            (it.seasonNumber == targetEpisode.seasonNumber && it.episodeNumber == targetEpisode.episodeNumber)
        }
    }

    val (resolvedDownloadState, resolvedProgressFraction) = remember(
        isTv, mediaDownload, seriesDownloads, activeDownloadingEp, activePausedEp, activeFailedEp, targetEpDownload
    ) {
        if (isTv) {
            when {
                activeDownloadingEp != null -> {
                    val p = (activeDownloadingEp.progressPercentage / 100f).coerceIn(0f, 1f)
                    DownloadState.DOWNLOADING to p
                }
                activePausedEp != null -> {
                    val p = (activePausedEp.progressPercentage / 100f).coerceIn(0f, 1f)
                    DownloadState.PAUSED to p
                }
                targetEpDownload != null -> {
                    val p = (targetEpDownload.progressPercentage / 100f).coerceIn(0f, 1f)
                    targetEpDownload.state to p
                }
                activeFailedEp != null -> {
                    DownloadState.FAILED to 0f
                }
                seriesDownloads.isNotEmpty() && seriesDownloads.all { it.state == DownloadState.COMPLETED } -> {
                    DownloadState.COMPLETED to 1f
                }
                else -> null to 0f
            }
        } else {
            if (mediaDownload != null) {
                val p = (mediaDownload.progressPercentage / 100f).coerceIn(0f, 1f)
                mediaDownload.state to p
            } else {
                null to 0f
            }
        }
    }

    val isDownloading = resolvedDownloadState == DownloadState.DOWNLOADING || resolvedDownloadState == DownloadState.QUEUED
    val isPaused = resolvedDownloadState == DownloadState.PAUSED
    val isDownloaded = resolvedDownloadState == DownloadState.COMPLETED
    val isDownloadFailed = resolvedDownloadState == DownloadState.FAILED

    val downloadLabel = when {
        isDownloaded -> "Downloaded"
        isDownloading -> "Downloading"
        isPaused -> "Paused"
        isDownloadFailed -> "Retry"
        else -> "Download"
    }
    val downloadIcon = when {
        isDownloaded -> LucideIcons.Check
        isDownloading -> LucideIcons.Pause
        isPaused -> LucideIcons.Play
        isDownloadFailed -> LucideIcons.Refresh
        else -> LucideIcons.Download
    }

    val handleDownloadClick: () -> Unit = {
        val downloadRepo = DownloadRepository.getInstance(context)
        when {
            isLiveTv -> {
                onShowMessage("Live channels cannot be downloaded offline")
            }
            isDownloading -> {
                val activeItem = if (isTv) activeDownloadingEp else mediaDownload
                if (activeItem != null) downloadRepo.pauseDownload(activeItem.id)
            }
            isPaused -> {
                val pausedItem = if (isTv) (activePausedEp ?: targetEpDownload) else mediaDownload
                if (pausedItem != null) downloadRepo.resumeDownload(pausedItem.id)
            }
            isDownloadFailed -> {
                val failedItem = if (isTv) (activeFailedEp ?: targetEpDownload) else mediaDownload
                if (failedItem != null) downloadRepo.resumeDownload(failedItem.id) else onDownload()
            }
            isDownloaded -> {
                onShowMessage("Media is already downloaded for offline playback")
            }
            else -> onDownload()
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Primary Play Pill (White pill)
        val primaryLabel = if (isLiveTv) "Watch Live" else actionState.label
        PrimaryButton(
            text = primaryLabel,
            icon = LucideIcons.Play,
            onClick = onPlay,
            isFaded = !hasStreamEngine,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(playFocusRequester)
        )

        if (!isLiveTv && actionState is PlaybackActionState.Resume) {
            Spacer(modifier = Modifier.height(Dimens.spacing8))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
                modifier = Modifier.fillMaxWidth()
            ) {
                ProgressBarThin(
                    progress = actionState.progress,
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.85f),
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
                Text(
                    text = "${actionState.minutesLeft} min left",
                    style = AppTypography.timeLabel.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Color.White.copy(alpha = 0.60f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val watchlistLabel = when {
            !isInWatchlist -> "Watchlist"
            watchlistStatus == "WATCHING" -> "Watching"
            watchlistStatus == "COMPLETED" -> "Completed"
            watchlistStatus == "TO_BE_WATCHED" -> "To Watch"
            else -> "Saved"
        }
        val watchlistIcon = if (isInWatchlist) LucideIcons.Check else LucideIcons.Bookmark

        // Action Buttons Row: 5 equal columns, glass rounded squares (46x46dp, 15dp radius)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Watchlist Action
            ActionButtonItem(
                icon = watchlistIcon,
                label = watchlistLabel,
                onClick = onWatchlist,
                isActive = isInWatchlist,
                hazeState = hazeState,
                modifier = Modifier.weight(1f)
            )

            // Playlist Action
            if (onPlaylist != null) {
                ActionButtonItem(
                    icon = if (isInPlaylist) LucideIcons.Check else LucideIcons.PlaylistAdd,
                    label = "Playlist",
                    onClick = onPlaylist,
                    isActive = isInPlaylist,
                    hazeState = hazeState,
                    modifier = Modifier.weight(1f)
                )
            }

            // Download Action
            ActionButtonItem(
                icon = downloadIcon,
                label = downloadLabel,
                onClick = handleDownloadClick,
                isActive = isDownloaded || isDownloading || isPaused,
                isDownloading = isDownloading,
                isPaused = isPaused,
                downloadProgress = resolvedProgressFraction,
                hazeState = hazeState,
                modifier = Modifier.weight(1f)
            )

            // Share Action
            ActionButtonItem(
                icon = LucideIcons.Share,
                label = "Share",
                onClick = onShare,
                hazeState = hazeState,
                modifier = Modifier.weight(1f)
            )

            // Trailer Action
            if (onTrailer != null) {
                ActionButtonItem(
                    icon = LucideIcons.Movie,
                    label = "Trailer",
                    onClick = onTrailer,
                    hazeState = hazeState,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ActionButtonItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    isDownloading: Boolean = false,
    isPaused: Boolean = false,
    downloadProgress: Float = 0f,
    hazeState: HazeState? = null
) {
    val reduceMotion = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scaleAnim by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.96f else 1f,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = 0.76f,
            stiffness = 500f
        ),
        label = "actionBtnScale"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = downloadProgress.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) tween(0) else tween(300),
        label = "actionDownloadProgress"
    )

    val tileShape = RoundedCornerShape(15.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = label,
                onClick = {
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    } catch (_: Throwable) {}
                    onClick()
                }
            )
            .graphicsLayer {
                scaleX = scaleAnim
                scaleY = scaleAnim
            }
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .mediaDetailsGlassSurface(
                        shape = tileShape,
                        hazeState = hazeState,
                        alphaFill = if (isActive) 0.14f else 0.07f
                    )
                    .tvFocusable(shape = tileShape),
                contentAlignment = Alignment.Center
            ) {
            if (isPressed) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(tileShape)
                        .background(Color.White.copy(alpha = 0.06f))
                )
            }

            if (isDownloading) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { animatedProgress.coerceAtLeast(0.04f) },
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        strokeCap = StrokeCap.Round
                    )
                    Icon(
                        imageVector = LucideIcons.Pause,
                        contentDescription = "Pause",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            } else if (isPaused) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { animatedProgress.coerceAtLeast(0.04f) },
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = Color.White.copy(alpha = 0.5f),
                        trackColor = Color.White.copy(alpha = 0.2f),
                        strokeCap = StrokeCap.Round
                    )
                    Icon(
                        imageVector = LucideIcons.Play,
                        contentDescription = "Resume",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            } else {
                AnimatedContent(
                    targetState = icon,
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            (scaleIn(tween(160), initialScale = 0.95f) + fadeIn(tween(160)))
                                .togetherWith(scaleOut(tween(140), targetScale = 0.95f) + fadeOut(tween(140)))
                        }
                    },
                    label = "actionIconAnim"
                ) { targetIcon ->
                    Icon(
                        imageVector = targetIcon,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 11.sp,
                fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal,
                color = if (isActive) Color.White else Color.White.copy(alpha = 0.70f)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Expandable Synopsis Block (medium font weight, no bold).
 */
@Composable
private fun ExpandableOverview(overview: String?) {
    if (overview.isNullOrBlank()) return
    var expanded by remember(overview) { mutableStateOf(false) }
    var canExpand by remember(overview) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = overview,
            style = AppTypography.bodyLarge,
            color = Color.White.copy(alpha = 0.70f),
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { textLayoutResult ->
                if (!expanded) {
                    canExpand = textLayoutResult.hasVisualOverflow || textLayoutResult.lineCount > 3
                }
            },
            modifier = Modifier.animateContentSize(spring(dampingRatio = 0.82f, stiffness = 380f))
        )
        if (canExpand) {
            Spacer(modifier = Modifier.height(Dimens.spacing4))
            Text(
                text = if (expanded) "Less" else "More",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                modifier = Modifier
                    .pressable { expanded = !expanded }
                    .padding(vertical = Dimens.spacing4)
            )
        }
    }
}

/**
 * Details Tabs: Episodes, Details & Cast, More Like This (Fix 7).
 * Transparent background on black page, 0.5px hairline underneath.
 */
@Composable
private fun DetailsTabsContent(
    detail: MediaDetail,
    isTv: Boolean,
    selectedSeason: Int,
    castMembers: List<CastMember>,
    episodePlaybackMap: Map<Pair<Int, Int>, PlaybackHistoryEntity>,
    downloads: List<DownloadItem> = emptyList(),
    onSelectSeason: () -> Unit,
    onPlayEpisode: (EpisodeItem) -> Unit,
    onDownloadEpisode: (EpisodeItem) -> Unit,
    onToggleWatched: (EpisodeItem) -> Unit,
    onNavigateToMedia: ((MediaItem) -> Unit)?,
    onAddToPlaylistEpisode: (EpisodeItem) -> Unit = {},
    onAddToPlaylistMedia: ((MediaItem) -> Unit)? = null,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    hazeState: HazeState? = null,
    isTabRowVisible: Boolean = true,
    displayedEpisodes: List<EpisodeItem> = emptyList(),
    totalEpisodesCount: Int = 0,
    chunkCount: Int = 1,
    selectedChunkIndex: Int = 0,
    chunkSize: Int = 20,
    onSelectChunk: (Int) -> Unit = {},
    onScrollToEpisodesHeader: (() -> Unit)? = null,
    renderEpisodes: Boolean = false
) {
    val tabTitles = remember(isTv) {
        if (isTv) listOf("Episodes", "Details & Cast", "More like this")
        else listOf("Details & Cast", "More like this")
    }

    val episodeDownloadMap = remember(downloads, detail.id, detail.title) {
        val byId = HashMap<String, DownloadItem>()
        val bySeasonEp = HashMap<Pair<Int, Int>, DownloadItem>()
        for (d in downloads) {
            if (d.episodeId != null) byId[d.episodeId] = d
            if (d.seasonNumber != null && d.episodeNumber != null &&
                (d.mediaId == detail.id || d.title.contains(detail.title, ignoreCase = true))
            ) {
                bySeasonEp[d.seasonNumber to d.episodeNumber] = d
            }
        }
        byId to bySeasonEp
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (isTabRowVisible) {
            AppTabRow(
                tabs = tabTitles,
                selectedTabIndex = selectedTabIndex,
                onTabSelected = onTabSelected
            )
        } else {
            // Keep identical height space when tab row is pinned outside to avoid jump
            Spacer(modifier = Modifier.height(44.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        val reduceMotion = LocalReduceMotion.current
        val density = LocalDensity.current
        val slideOffsetPx = with(density) { 6.dp.roundToPx() }
        val currentTitle = tabTitles.getOrNull(selectedTabIndex) ?: ""
        val tabSnackbarController = LocalSnackbarController.current
        AnimatedContent(
            targetState = currentTitle,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    val targetIdx = tabTitles.indexOf(targetState)
                    val initialIdx = tabTitles.indexOf(initialState)
                    val slideDirection = if (targetIdx >= initialIdx) 1 else -1
                    (fadeIn(tween(180)) + slideInHorizontally(tween(180)) { slideOffsetPx * slideDirection })
                        .togetherWith(fadeOut(tween(140)) + slideOutHorizontally(tween(140)) { -slideOffsetPx * slideDirection })
                }
            },
            label = "tabContentAnim"
        ) { title ->
            when (title) {
                "Episodes" -> {
                    // Rendered here for tablet two-column layout. On phone, LazyColumn virtualizes below tabs_content.
                    if (renderEpisodes || displayedEpisodes.isNotEmpty() || totalEpisodesCount > 0) {
                        var expandedEpId by remember(selectedSeason, selectedChunkIndex) { mutableStateOf<String?>(null) }
                        EpisodesTabContent(
                            selectedSeason = selectedSeason,
                            episodeCount = totalEpisodesCount,
                            onSelectSeason = onSelectSeason,
                            hazeState = hazeState,
                            chunkCount = chunkCount,
                            selectedChunkIndex = selectedChunkIndex,
                            chunkSize = chunkSize,
                            onSelectChunk = onSelectChunk
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (displayedEpisodes.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No episodes available for this season",
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color.White.copy(alpha = 0.50f)
                                    )
                                )
                            }
                        } else {
                            displayedEpisodes.forEachIndexed { index, episode ->
                                val playback = episodePlaybackMap[episode.seasonNumber to episode.episodeNumber]
                                val progress = if (playback != null && playback.durationMs > 0) {
                                    (playback.currentPositionMs.toFloat() / playback.durationMs.toFloat()).coerceIn(0f, 1f)
                                } else 0f
                                val isWatched = playback?.isCompleted == true || (playback != null && playback.durationMs > 0 && playback.currentPositionMs >= (playback.durationMs * 0.9f).toLong())
                                val isExpanded = expandedEpId == episode.id
                                val epDownload = episodeDownloadMap.first[episode.id] ?: episodeDownloadMap.second[episode.seasonNumber to episode.episodeNumber]
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                ) {
                                    EpisodeRowItem(
                                        episode = episode,
                                        detail = detail,
                                        progress = progress,
                                        isWatched = isWatched,
                                        isExpanded = isExpanded,
                                        downloadItem = epDownload,
                                        staggerIndex = index,
                                        hazeState = hazeState,
                                        onRowClick = {
                                            expandedEpId = if (isExpanded) null else episode.id
                                        },
                                        onPlayClick = { onPlayEpisode(episode) },
                                        onDownloadClick = { onDownloadEpisode(episode) },
                                        onToggleWatched = { onToggleWatched(episode) },
                                        onAddToPlaylist = { onAddToPlaylistEpisode(episode) },
                                        onShowMessage = { tabSnackbarController.show(it) }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(0.5.dp)
                                            .background(Color.White.copy(alpha = 0.14f))
                                    )
                                }
                            }

                            if (chunkCount > 1) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    EpisodesPaginationButtons(
                                        safeChunkIndex = selectedChunkIndex,
                                        chunkCount = chunkCount,
                                        chunkSize = chunkSize,
                                        totalEpisodes = totalEpisodesCount,
                                        hazeState = hazeState,
                                        onSelectChunk = onSelectChunk,
                                        onScrolled = {
                                            onScrollToEpisodesHeader?.invoke()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                "Details & Cast", "Details" -> {
                    DetailsMetaTabContent(
                        detail = detail,
                        castMembers = castMembers
                    )
                }
                "More like this" -> {
                    RecommendationsTabContent(
                        recommendations = detail.recommendations,
                        onNavigateToMedia = onNavigateToMedia,
                        onAddToPlaylistMedia = onAddToPlaylistMedia
                    )
                }
            }
        }
    }
}

/**
 * Episodes Tab Content (Fix 6):
 * - Season dropdown: 34dp tall visually (48dp tap target), 12dp radius, 13sp text, outline chevron icon.
 * - Right side: episode count for selected season in 11sp muted.
 * - Hairline under season control row.
 * - Episode rows: 104x60dp thumbnail (10dp radius, 0.5px hairline border, 2dp progress bar, tiny outline check when watched).
 * - Title: 15sp, Medium weight (not bold), single line with ellipsis.
 * - Description: 12sp, white 62%, line height 1.4, clamped to 2 lines, smooth expand/collapse.
 * - Glass download tile (32x32dp, 11dp radius, 16dp icon) + 40dp overflow menu.
 * - Hairline between every row and after the last one. Vertical padding 12dp.
 */
@Composable
private fun EpisodesTabContent(
    selectedSeason: Int,
    episodeCount: Int,
    onSelectSeason: () -> Unit,
    hazeState: HazeState? = null,
    chunkCount: Int = 1,
    selectedChunkIndex: Int = 0,
    chunkSize: Int = 20,
    onSelectChunk: (Int) -> Unit = {}
) {
    val reduceMotion = LocalReduceMotion.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Season control row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Glass dropdown
            val dropdownInteractionSource = remember { MutableInteractionSource() }
            val isDropdownPressed by dropdownInteractionSource.collectIsPressedAsState()
            val dropdownHaptic = LocalHapticFeedback.current
            val dropdownScale by animateFloatAsState(
                targetValue = if (isDropdownPressed && !reduceMotion) 0.96f else 1f,
                animationSpec = if (reduceMotion) snap() else spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "dropdownScale"
            )

            Box(
                modifier = Modifier
                    .height(48.dp)
                    .graphicsLayer {
                        scaleX = dropdownScale
                        scaleY = dropdownScale
                    }
                    .clickable(
                        interactionSource = dropdownInteractionSource,
                        indication = null,
                        role = Role.Button,
                        onClickLabel = "Select season, currently Season $selectedSeason",
                        onClick = {
                            try {
                                dropdownHaptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            } catch (_: Throwable) {}
                            onSelectSeason()
                        }
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .mediaDetailsGlassSurface(
                            shape = RoundedCornerShape(12.dp),
                            hazeState = hazeState,
                            alphaFill = 0.08f
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AnimatedContent(
                            targetState = selectedSeason,
                            transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(120)) },
                            label = "seasonLabelCrossfade"
                        ) { s ->
                            Text(
                                text = "Season $s",
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            )
                        }

                        Icon(
                            imageVector = LucideIcons.ChevronDown,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Right: episode count for selected season in 11sp muted
            AnimatedContent(
                targetState = episodeCount,
                transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(120)) },
                label = "epCountCrossfade"
            ) { count ->
                Text(
                    text = "$count ${if (count == 1) "episode" else "episodes"}",
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.60f)
                    )
                )
            }
        }

        // Frosted range pills for seasons with > 20 episodes
        if (chunkCount > 1) {
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    count = chunkCount,
                    key = { chunkIdx -> "ep_chunk_${selectedSeason}_$chunkIdx" },
                    contentType = { "ep_chunk_pill" }
                ) { chunkIdx ->
                    val startEp = chunkIdx * chunkSize + 1
                    val endEp = minOf((chunkIdx + 1) * chunkSize, episodeCount)
                    val isSelected = chunkIdx == selectedChunkIndex
                    val pillLabel = "Episodes $startEp–$endEp"

                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .mediaDetailsGlassSurface(
                                shape = RoundedCornerShape(12.dp),
                                hazeState = hazeState,
                                alphaFill = if (isSelected) 0.22f else 0.08f
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.60f),
                                                Color.White.copy(alpha = 0.20f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                } else Modifier
                            )
                            .pressable {
                                onSelectChunk(chunkIdx)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pillLabel,
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.70f)
                            )
                        )
                    }
                }
            }
        }

        // Hairline under season control row (0.5px, white 14%)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(Color.White.copy(alpha = 0.14f))
        )

        Spacer(modifier = Modifier.height(4.dp))

    }
}

@Composable
internal fun EpisodesPaginationButtons(
    safeChunkIndex: Int,
    chunkCount: Int,
    chunkSize: Int,
    totalEpisodes: Int,
    hazeState: HazeState? = null,
    onSelectChunk: (Int) -> Unit,
    onScrolled: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (chunkCount <= 1) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (safeChunkIndex > 0) {
            val prevStart = (safeChunkIndex - 1) * chunkSize + 1
            val prevEnd = safeChunkIndex * chunkSize
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .mediaDetailsGlassSurface(
                        shape = RoundedCornerShape(12.dp),
                        hazeState = hazeState,
                        alphaFill = 0.08f
                    )
                    .pressable {
                        onSelectChunk(safeChunkIndex - 1)
                        onScrolled()
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = LucideIcons.ArrowBack,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Previous: Episodes $prevStart–$prevEnd",
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (safeChunkIndex < chunkCount - 1) {
            val nextStart = (safeChunkIndex + 1) * chunkSize + 1
            val nextEnd = minOf((safeChunkIndex + 2) * chunkSize, totalEpisodes)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .mediaDetailsGlassSurface(
                        shape = RoundedCornerShape(12.dp),
                        hazeState = hazeState,
                        alphaFill = 0.12f
                    )
                    .border(
                        width = 0.5.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.15f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .pressable {
                        onSelectChunk(safeChunkIndex + 1)
                        onScrolled()
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Episodes $nextStart–$nextEnd",
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = LucideIcons.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeRowItem(
    episode: EpisodeItem,
    detail: MediaDetail,
    progress: Float,
    isWatched: Boolean,
    isExpanded: Boolean,
    downloadItem: DownloadItem? = null,
    staggerIndex: Int,
    hazeState: HazeState?,
    onRowClick: () -> Unit,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onToggleWatched: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val rowInteractionSource = remember { MutableInteractionSource() }
    val isRowPressed by rowInteractionSource.collectIsPressedAsState()

    val rowScale by animateFloatAsState(
        targetValue = if (isRowPressed && !reduceMotion) 0.96f else 1f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.76f, stiffness = 450f),
        label = "epRowScale"
    )

    var showOptions by remember { mutableStateOf(false) }

    // Stagger animation for first 8 rows on enter
    val enterAnimProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(episode.id) {
        if (!reduceMotion && staggerIndex < 8) {
            delay(staggerIndex * 40L)
            enterAnimProgress.animateTo(1f, animationSpec = tween(220, easing = FastOutSlowInEasing))
        } else {
            enterAnimProgress.snapTo(1f)
        }
    }

    val staggerOffsetY = (1f - enterAnimProgress.value) * 10f
    val staggerAlpha = enterAnimProgress.value

    // 80ms delayed fade for expanded description
    val descFadeAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0.85f,
        animationSpec = tween(
            durationMillis = if (isExpanded) 160 else 140,
            delayMillis = if (isExpanded && !reduceMotion) 80 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "descFadeAnim"
    )

    // Episode download state
    val epDownloadState = downloadItem?.state
    val epDownloadProgress = if (downloadItem != null && downloadItem.progressPercentage > 0f) {
        (downloadItem.progressPercentage / 100f).coerceIn(0f, 1f)
    } else 0f
    val isEpDownloading = epDownloadState == DownloadState.DOWNLOADING || epDownloadState == DownloadState.QUEUED
    val isEpPaused = epDownloadState == DownloadState.PAUSED
    val isEpDownloaded = epDownloadState == DownloadState.COMPLETED
    val isEpDownloadFailed = epDownloadState == DownloadState.FAILED

    val animatedEpProgress by animateFloatAsState(
        targetValue = epDownloadProgress,
        animationSpec = if (reduceMotion) tween(0) else tween(300),
        label = "epProgress"
    )

    val epDownloadIcon = when {
        isEpDownloaded -> LucideIcons.Check
        isEpDownloadFailed -> LucideIcons.Refresh
        else -> LucideIcons.Download
    }

    // Clean title to avoid "1. 1. Title" or duplicate numbering
    val rawTitle = episode.title.trim()
    val displayTitle = remember(episode.episodeNumber, rawTitle) {
        if (rawTitle.matches(Regex("""^(?:Episode\s+)?${episode.episodeNumber}[:.\s\-]+.*""", RegexOption.IGNORE_CASE))) {
            rawTitle
        } else if (rawTitle.isBlank()) {
            "Episode ${episode.episodeNumber}"
        } else {
            "${episode.episodeNumber}. $rawTitle"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
                translationY = staggerOffsetY
                alpha = staggerAlpha
            }
            .background(if (isRowPressed) Color.White.copy(alpha = 0.06f) else Color.Transparent)
            .clickable(
                interactionSource = rowInteractionSource,
                indication = null,
                onClick = onRowClick
            )
            .padding(vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Thumbnail: about 104 by 60 dp, 10 dp radius, with a 0.5 px hairline border
                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 60.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(0.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F101A))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = "Play episode ${episode.episodeNumber}",
                            onClick = onPlayClick
                        )
                ) {
                    AppAsyncImage(
                        model = episode.thumbnail ?: detail.backdropUrl ?: detail.posterUrl,
                        contentDescription = episode.title,
                        contentScale = ContentScale.Crop,
                        titleForFallback = "E${episode.episodeNumber}",
                        modifier = Modifier.fillMaxSize()
                    )

                    // 2 dp white progress line runs along bottom edge
                    if (progress > 0f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth(progress)
                                .height(2.dp)
                                .background(Color.White.copy(alpha = 0.90f))
                        )
                    }

                    // Watched indicator: tiny outline check on a glass chip at thumbnail corner
                    if (isWatched) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .mediaDetailsGlassSurface(
                                    shape = RoundedCornerShape(6.dp),
                                    hazeState = hazeState,
                                    alphaFill = 0.20f
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = LucideIcons.Check,
                                contentDescription = "Watched",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title and Description
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = displayTitle,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isWatched) Color.White.copy(alpha = 0.70f) else Color.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val epDuration = episode.duration
                    if (!epDuration.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = epDuration,
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.White.copy(alpha = if (isWatched) 0.50f else 0.60f)
                            )
                        )
                    }

                    val epDescription = episode.description
                    if (!epDescription.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = epDescription,
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 16.8.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.White.copy(alpha = (if (isWatched) 0.50f else 0.62f) * if (isExpanded) descFadeAlpha else 1f)
                            ),
                            maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.animateContentSize(
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right side: glass download tile (32 by 32 dp, 11 dp radius, outline icon at 16 dp)
                val handleEpDownloadClick: () -> Unit = {
                    val downloadRepo = DownloadRepository.getInstance(context)
                    when {
                        isEpDownloading && downloadItem != null -> downloadRepo.pauseDownload(downloadItem.id)
                        isEpPaused && downloadItem != null -> downloadRepo.resumeDownload(downloadItem.id)
                        isEpDownloadFailed && downloadItem != null -> downloadRepo.resumeDownload(downloadItem.id)
                        isEpDownloaded -> {
                            onShowMessage("Episode is downloaded")
                        }
                        else -> onDownloadClick()
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = when {
                                isEpDownloaded -> "Episode downloaded"
                                isEpDownloading -> "Downloading episode ${(animatedEpProgress * 100).toInt()}%"
                                isEpPaused -> "Paused at ${(animatedEpProgress * 100).toInt()}%"
                                isEpDownloadFailed -> "Retry episode download"
                                else -> "Download episode"
                            },
                            onClick = handleEpDownloadClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .mediaDetailsGlassSurface(
                                shape = RoundedCornerShape(11.dp),
                                hazeState = hazeState,
                                alphaFill = if (isEpDownloaded) 0.16f else 0.08f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isEpDownloading) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    progress = { animatedEpProgress.coerceAtLeast(0.04f) },
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 1.75.dp,
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.20f),
                                    strokeCap = StrokeCap.Round
                                )
                                Icon(
                                    imageVector = LucideIcons.Pause,
                                    contentDescription = "Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(9.dp)
                                )
                            }
                        } else if (isEpPaused) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    progress = { animatedEpProgress.coerceAtLeast(0.04f) },
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 1.75.dp,
                                    color = Color.White.copy(alpha = 0.50f),
                                    trackColor = Color.White.copy(alpha = 0.20f),
                                    strokeCap = StrokeCap.Round
                                )
                                Icon(
                                    imageVector = LucideIcons.Play,
                                    contentDescription = "Resume",
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        } else {
                            AnimatedContent(
                                targetState = epDownloadIcon,
                                transitionSpec = {
                                    if (reduceMotion) {
                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    } else {
                                        (scaleIn(tween(160), initialScale = 0.94f) + fadeIn(tween(160)))
                                            .togetherWith(scaleOut(tween(140), targetScale = 0.94f) + fadeOut(tween(140)))
                                    }
                                },
                                label = "epDownloadIconAnim"
                            ) { targetIcon ->
                                Icon(
                                    imageVector = targetIcon,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = if (isEpDownloaded) 1f else 0.90f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Overflow menu icon as a small outline three-dot button with 48 dp accessible tap area
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = "Episode options",
                            onClick = { showOptions = true }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = MoreVerticalIcon,
                        contentDescription = "Episode options",
                        tint = Color.White.copy(alpha = 0.70f),
                        modifier = Modifier.size(18.dp)
                    )

                    DropdownMenu(
                        expanded = showOptions,
                        onDismissRequest = { showOptions = false },
                        shape = RoundedCornerShape(14.dp),
                        containerColor = Color(0xFF12131A).copy(alpha = 0.96f),
                        border = BorderStroke(HairlineWidth, Color.White.copy(alpha = 0.16f))
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isWatched) "Mark as unwatched" else "Mark as watched",
                                    style = AppTypography.bodyMedium,
                                    color = Color.White
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isWatched) LucideIcons.VisibilityOff else LucideIcons.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isWatched) Color.White.copy(alpha = 0.70f) else Color.White
                                )
                            },
                            onClick = {
                                showOptions = false
                                onToggleWatched()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Add to playlist\u2026",
                                    style = AppTypography.bodyMedium,
                                    color = Color.White
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = LucideIcons.PlaylistAdd,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            },
                            onClick = {
                                showOptions = false
                                onAddToPlaylist()
                            }
                        )
                    }
                }
            }

            // Play action button inside expanded area (Fix 6 requirement)
            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 116.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .mediaDetailsGlassSurface(
                                shape = RoundedCornerShape(10.dp),
                                hazeState = hazeState,
                                alphaFill = 0.14f
                            )
                            .pressable(onClick = onPlayClick)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = LucideIcons.Play,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (progress > 0f && !isWatched) "Resume Episode (${(progress * 100).toInt()}%)" else "Play Episode",
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendationsTabContent(
    recommendations: List<MediaItem>,
    onNavigateToMedia: ((MediaItem) -> Unit)?,
    onAddToPlaylistMedia: ((MediaItem) -> Unit)? = null
) {
    if (recommendations.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.spacing32),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No related titles found",
                style = AppTypography.bodyMedium,
                color = TextTertiary
            )
        }
        return
    }

    val recommendationKeys = remember(recommendations) {
        val seen = HashMap<String, Int>(recommendations.size)
        recommendations.map { item ->
            val baseKey = "${item.id}_${item.provider ?: ""}"
            val count = seen[baseKey] ?: 0
            seen[baseKey] = count + 1
            if (count == 0) baseKey else "${baseKey}_$count"
        }
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = Dimens.spacing16),
        horizontalArrangement = Arrangement.spacedBy(Dimens.posterGap),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(
            items = recommendations,
            key = { index, _ -> recommendationKeys[index] },
            contentType = { _, _ -> "recommendation_card" }
        ) { _, item ->
            PosterCard(
                posterUrl = item.posterUrl ?: item.backdropUrl,
                title = item.title,
                onClick = { onNavigateToMedia?.invoke(item) },
                onLongClick = onAddToPlaylistMedia?.let { cb -> { cb(item) } }
            )
        }
    }
}

@Composable
private fun DetailsMetaTabContent(
    detail: MediaDetail,
    castMembers: List<CastMember>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.spacing16)
    ) {
        // Cast Gallery
        if (castMembers.isNotEmpty()) {
            Text(
                text = "Cast & Crew",
                style = AppTypography.titleMedium,
                color = TextPrimary,
                modifier = Modifier
                    .padding(bottom = Dimens.spacing8)
                    .semantics { heading() }
            )

            val castKeys = remember(castMembers) {
                val seen = HashMap<String, Int>(castMembers.size)
                castMembers.map { member ->
                    val baseKey = "${member.id}_${member.name}_${member.character ?: ""}"
                    val count = seen[baseKey] ?: 0
                    seen[baseKey] = count + 1
                    if (count == 0) baseKey else "${baseKey}_$count"
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(
                    items = castMembers,
                    key = { index, _ -> castKeys[index] },
                    contentType = { _, _ -> "cast_card" }
                ) { _, cast ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(80.dp)
                    ) {
                        AppAsyncImage(
                            model = cast.profileUrl,
                            contentDescription = cast.name,
                            contentScale = ContentScale.Crop,
                            titleForFallback = cast.name,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(Dimens.spacing4))
                        Text(
                            text = cast.name,
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val character = cast.character
                        if (!character.isNullOrBlank()) {
                            Text(
                                text = character,
                                style = AppTypography.labelSmall.copy(fontSize = 10.sp),
                                color = TextTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimens.spacing16))
        }

        // Additional Metadata
        Text(
            text = "Information",
            style = AppTypography.titleMedium,
            color = TextPrimary,
            modifier = Modifier
                .padding(bottom = Dimens.spacing8)
                .semantics { heading() }
        )

        detail.genres.takeIf { it.isNotEmpty() }?.let { genres ->
            MetaRow(label = "Genres", value = genres.joinToString(", "))
        }

        detail.contentRating?.let { rating ->
            MetaRow(label = "Content Rating", value = rating)
        }

        MetaRow(label = "Source Provider", value = detail.provider ?: "Default")
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spacing4),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = AppTypography.bodyMedium, color = TextTertiary)
        Text(text = value, style = AppTypography.bodyMedium, color = TextPrimary)
    }
}


private val MoreVerticalIcon: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "MoreVertical",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        listOf(5f, 12f, 19f).forEach { cy ->
            addPath(
                pathData = addPathNodes("M12 ${cy - 1f} A1 1 0 1 0 12 ${cy + 1f} A1 1 0 1 0 12 ${cy - 1f} Z"),
                stroke = SolidColor(Color.White),
                fill = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
    }.build()
}

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
