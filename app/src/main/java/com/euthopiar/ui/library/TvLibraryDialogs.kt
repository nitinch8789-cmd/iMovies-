package com.euthopiar.ui.library

import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.bitmapConfig
import coil3.request.transformations
import coil3.size.Precision
import com.euthopiar.core.model.MediaItem
import com.euthopiar.core.model.MediaType
import com.euthopiar.data.local.PlaybackHistoryEntity
import com.euthopiar.data.repository.Playlist
import com.euthopiar.data.repository.PlaylistItem
import com.euthopiar.ui.components.CardDimensions
import com.euthopiar.ui.components.LocalCardScaleMode
import com.euthopiar.ui.components.LocalSnackbarController
import com.euthopiar.ui.components.LocalTvContentFocusMemory
import com.euthopiar.ui.components.LocalTvContentFocusRoute
import com.euthopiar.ui.components.LocalTvFocusRowScope
import com.euthopiar.ui.components.TvCardContinueWatchingSpec
import com.euthopiar.ui.components.TvCardNotchTag
import com.euthopiar.ui.components.TvFocusRowScope
import com.euthopiar.ui.components.TvHeroGlassPillButton
import com.euthopiar.ui.components.TvHorizontalMediaCard
import com.euthopiar.ui.components.TvModalButtonRow
import com.euthopiar.ui.components.TvModalGlassContainer
import com.euthopiar.ui.components.TvModalPillButton
import com.euthopiar.ui.components.TvShowcaseCardFrame
import com.euthopiar.ui.components.buildBottomRoundedNotchPath
import com.euthopiar.ui.components.drawHorizontalCategoryLens
import com.euthopiar.ui.components.rememberHeroFrostedGlassModifier
import com.euthopiar.ui.components.rememberPosterTint
import com.euthopiar.ui.components.rememberTvCardMediaEnrichment
import com.euthopiar.ui.components.rememberTvGlassFocusColors
import com.euthopiar.ui.components.rememberTvHorizontalBringIntoViewSpec
import com.euthopiar.ui.components.tvCategoryDockGlassSurface
import com.euthopiar.ui.components.tvClickable
import com.euthopiar.ui.components.tvHorizontalLeftFeatherFade
import com.euthopiar.ui.icons.LucideIcons
import com.euthopiar.ui.library.components.AddToPlaylistSheet
import com.euthopiar.ui.navigation.LocalTvRailFocusRequester
import com.euthopiar.ui.navigation.LocalTvRailFocused
import com.euthopiar.ui.navigation.NavTab
import com.euthopiar.ui.theme.Accent
import com.euthopiar.ui.theme.AppTypography
import com.euthopiar.ui.theme.Dimens
import com.euthopiar.ui.theme.EuthopiarGlassTokens
import com.euthopiar.ui.theme.EuthopiarMotionTokens
import com.euthopiar.ui.theme.HairlineWidth
import com.euthopiar.ui.theme.LocalAmoledMode
import com.euthopiar.ui.theme.LocalHeroMoodState
import com.euthopiar.ui.theme.LocalLowEndDevice
import com.euthopiar.ui.theme.LocalReduceMotion
import com.euthopiar.ui.theme.ShapeFull
import com.euthopiar.ui.theme.TextPrimary
import com.euthopiar.ui.theme.TextSecondary
import com.euthopiar.ui.theme.euthopiarAmbientTvCanvas
import com.euthopiar.ui.theme.heroMoodGlassSurface
import com.euthopiar.ui.theme.rememberHeroMoodGlassColorState
import com.euthopiar.ui.theme.rememberWindowDimensions
import com.euthopiar.ui.util.TrimTransparentTransformation
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun TvLibraryDialogsOverlay(
    activeTab: TvLibraryTab,
    savedFilter: LibraryFilter,
    sortOrder: LibrarySortOrder,
    itemsCount: Int,
    refineActiveCount: Int,
    playlists: List<Playlist>,
    moodColor: Color,
    isAmoled: Boolean,
    reduceMotion: Boolean,
    showRefineDialog: Boolean,
    showCreatePlaylistDialog: Boolean,
    showClearHistoryDialog: Boolean,
    pendingDeletePlaylist: Playlist?,
    quickActionItem: LibraryItem?,
    quickActionPlaylistItem: Pair<Playlist, PlaylistItem>?,
    notchFocusRequester: FocusRequester,
    utilityFocusRequester: FocusRequester,
    onDismissRefine: () -> Unit,
    onSelectSavedFilter: (LibraryFilter) -> Unit,
    onSelectSortOrder: (LibrarySortOrder) -> Unit,
    onResetSavedRefine: () -> Unit,
    onDismissCreatePlaylist: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDismissClearHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onDismissDeletePlaylist: () -> Unit,
    onConfirmDeletePlaylist: (Playlist) -> Unit,
    onDismissQuickAction: () -> Unit,
    onDismissQuickActionPlaylist: () -> Unit,
    onMediaClick: (String, MediaType, String?) -> Unit,
    onPlayMedia: (String, String, String?, Int?, Int?, MediaType, String?, String?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMarkCompleted: (LibraryItem) -> Unit,
    onMoveToToBeWatched: (LibraryItem) -> Unit,
    onRemoveItem: (LibraryItem) -> Unit,
    onRemoveFromPlaylist: (String, PlaylistItem) -> Unit,
    onAddToPlaylistFromLibrary: (LibraryItem) -> Unit,
    onAddToPlaylistFromPlaylistItem: (PlaylistItem) -> Unit
) {
    if (showRefineDialog) {
        TvLibraryRefineDialog(
            selectedFilter = savedFilter,
            selectedSort = sortOrder,
            liveCount = itemsCount,
            activeCount = refineActiveCount,
            moodColor = moodColor,
            isAmoled = isAmoled,
            reduceMotion = reduceMotion,
            onSelectFilter = onSelectSavedFilter,
            onSelectSort = onSelectSortOrder,
            onReset = onResetSavedRefine,
            onDismiss = {
                onDismissRefine()
                runCatching { utilityFocusRequester.requestFocus() }
            }
        )
    }

    if (showCreatePlaylistDialog) {
        TvCreatePlaylistDialog(
            existingPlaylists = playlists,
            isAmoled = isAmoled,
            onCreate = { name ->
                onCreatePlaylist(name)
                onDismissCreatePlaylist()
                runCatching { utilityFocusRequester.requestFocus() }
            },
            onDismiss = {
                onDismissCreatePlaylist()
                runCatching { utilityFocusRequester.requestFocus() }
            }
        )
    }

    if (showClearHistoryDialog) {
        TvLibraryConfirmDialog(
            eyebrow = "Watch History",
            title = "Clear all watch history?",
            message = "Your recent playback entries will be removed. You can still undo immediately afterward.",
            confirmLabel = "Clear History",
            isAmoled = isAmoled,
            onConfirm = {
                onDismissClearHistory()
                onClearHistory()
                runCatching { notchFocusRequester.requestFocus() }
            },
            onDismiss = {
                onDismissClearHistory()
                runCatching { utilityFocusRequester.requestFocus() }
            }
        )
    }

    pendingDeletePlaylist?.let { playlistToDelete ->
        TvLibraryConfirmDialog(
            eyebrow = "Playlist",
            title = "Delete \"${playlistToDelete.title}\"?",
            message = "This removes the playlist collection. Your saved titles in Watchlist remain untouched.",
            confirmLabel = "Delete Playlist",
            isAmoled = isAmoled,
            onConfirm = { onConfirmDeletePlaylist(playlistToDelete) },
            onDismiss = onDismissDeletePlaylist
        )
    }

    quickActionItem?.let { item ->
        TvLibraryItemActionsDialog(
            item = item,
            activeTab = activeTab,
            savedFilter = savedFilter,
            isAmoled = isAmoled,
            reduceMotion = reduceMotion,
            onPlay = {
                onDismissQuickAction()
                onPlayMedia(
                    item.mediaId,
                    item.title,
                    item.episodeTitle,
                    item.seasonNumber,
                    item.episodeNumber,
                    item.mediaType,
                    item.provider,
                    item.episodeData
                )
            },
            onDetails = {
                onDismissQuickAction()
                onMediaClick(item.mediaId, item.mediaType, item.provider)
            },
            onAddToPlaylist = {
                onDismissQuickAction()
                onAddToPlaylistFromLibrary(item)
            },
            onToggleFavorite = {
                onDismissQuickAction()
                onToggleFavorite(item.mediaId)
            },
            onToggleCompleted = {
                onDismissQuickAction()
                if (item.isCompleted) onMoveToToBeWatched(item) else onMarkCompleted(item)
            },
            onRemove = {
                onDismissQuickAction()
                onRemoveItem(item)
            },
            onDismiss = onDismissQuickAction
        )
    }

    quickActionPlaylistItem?.let { (playlist, plItem) ->
        TvPlaylistItemActionsDialog(
            playlist = playlist,
            item = plItem,
            isAmoled = isAmoled,
            reduceMotion = reduceMotion,
            onPlay = {
                onDismissQuickActionPlaylist()
                onPlayMedia(
                    plItem.mediaId,
                    sanitizeTitle(plItem.title),
                    plItem.episodeTitle?.let { sanitizeTitle(it) },
                    plItem.seasonNumber,
                    plItem.episodeNumber,
                    if (plItem.isTvSeries) MediaType.TV_SERIES else MediaType.MOVIE,
                    plItem.provider,
                    plItem.episodeData
                )
            },
            onDetails = {
                onDismissQuickActionPlaylist()
                onMediaClick(
                    plItem.mediaId,
                    if (plItem.isTvSeries) MediaType.TV_SERIES else MediaType.MOVIE,
                    plItem.provider
                )
            },
            onAddToPlaylist = {
                onDismissQuickActionPlaylist()
                onAddToPlaylistFromPlaylistItem(plItem)
            },
            onRemoveFromPlaylist = if (!playlist.isSystem) {
                {
                    onDismissQuickActionPlaylist()
                    onRemoveFromPlaylist(playlist.id, plItem)
                }
            } else null,
            onDismiss = onDismissQuickActionPlaylist
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun TvLibraryGlassDialogShell(
    maxWidth: Dp,
    isAmoled: Boolean,
    testTag: String,
    initialFocusRequester: FocusRequester? = null,
    onDismiss: () -> Unit,
    content: @Composable (dismissWithAnim: () -> Unit) -> Unit
) {
    TvModalGlassContainer(
        onDismissRequest = onDismiss,
        maxWidth = maxWidth,
        horizontalMargin = Dimens.TvOverscanPadding,
        verticalMargin = 20.dp,
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(28.dp),
        hazeState = null,
        disableWindowBlur = isAmoled,
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        initialFocusRequester = initialFocusRequester,
        modifier = Modifier.testTag(testTag)
    ) { dismissWithAnim ->
        content(dismissWithAnim)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun TvLibraryRefineDialog(
    selectedFilter: LibraryFilter,
    selectedSort: LibrarySortOrder,
    liveCount: Int,
    activeCount: Int,
    moodColor: Color,
    isAmoled: Boolean,
    reduceMotion: Boolean,
    onSelectFilter: (LibraryFilter) -> Unit,
    onSelectSort: (LibrarySortOrder) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val firstFocusRequester = remember { FocusRequester() }
    val resetFocusRequester = remember { FocusRequester() }
    val doneFocusRequester = remember { FocusRequester() }

    TvLibraryGlassDialogShell(
        maxWidth = 660.dp,
        isAmoled = isAmoled,
        testTag = "tv_library_refine_dialog",
        initialFocusRequester = firstFocusRequester,
        onDismiss = onDismiss
    ) { dismissWithAnim ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Filter & Sort",
                style = AppTypography.titleLarge.copy(
                    fontSize = 22.sp,
                    letterSpacing = (-0.3).sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Collection",
                        style = AppTypography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.68f),
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TV_SAVED_FILTERS.forEachIndexed { index, filter ->
                            TvLibraryDialogPill(
                                label = filter.tvDisplayLabel(),
                                isSelected = selectedFilter == filter,
                                reduceMotion = reduceMotion,
                                testTag = "tv_library_filter_${filter.name.lowercase()}",
                                modifier = if (index == 0) Modifier.focusRequester(firstFocusRequester) else Modifier,
                                onClick = { onSelectFilter(filter) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Sort By",
                        style = AppTypography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.68f),
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LibrarySortOrder.entries.forEach { order ->
                            TvLibraryDialogPill(
                                label = order.label,
                                isSelected = selectedSort == order,
                                reduceMotion = reduceMotion,
                                testTag = "tv_library_sort_${order.name.lowercase()}",
                                onClick = { onSelectSort(order) }
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(HairlineWidth)
                    .background(Color.White.copy(alpha = 0.14f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TvModalPillButton(
                    text = "Reset All",
                    icon = LucideIcons.Close,
                    isPrimary = false,
                    enabled = activeCount > 0,
                    onClick = onReset,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(resetFocusRequester)
                        .focusProperties {
                            left = FocusRequester.Cancel
                            right = doneFocusRequester
                        }
                        .testTag("tv_library_dialog_reset")
                )

                TvModalPillButton(
                    text = "Done",
                    isPrimary = true,
                    onClick = dismissWithAnim,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(doneFocusRequester)
                        .focusProperties {
                            left = resetFocusRequester
                            right = FocusRequester.Cancel
                        }
                        .testTag("tv_library_dialog_done")
                )
            }
        }
    }
}

@Composable
internal fun TvLibraryDialogPill(
    label: String,
    isSelected: Boolean,
    reduceMotion: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val colors = rememberTvGlassFocusColors(
        isFocused = isFocused,
        isSelected = isSelected,
        unfocusedContainer = Color.White.copy(alpha = 0.07f),
        selectedContainer = Color.White.copy(alpha = 0.22f),
        focusedContainer = Color.White,
        focusedContentColor = EuthopiarGlassTokens.TextDark,
        unfocusedContentColor = Color.White,
        unselectedContentColor = Color.White.copy(alpha = 0.80f),
        unfocusedBorderAlpha = 0.14f,
        selectedBorderAlpha = 0.36f,
        reduceMotion = reduceMotion
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .height(40.dp)
            .zIndex(if (isFocused) 2f else 0f)
            .testTag(testTag)
            .tvClickable(
                shape = ShapeFull,
                focusedScale = EuthopiarMotionTokens.ControlFocusScale,
                pressScale = EuthopiarMotionTokens.KeyPressRecoilScale,
                focusedBorderWidth = 0.dp,
                focusedElevation = 0.dp,
                onFocusChange = { isFocused = it },
                onClickLabel = label,
                onClick = onClick
            )
            .clip(ShapeFull)
            .background(colors.containerColor)
            .border(HairlineWidth, colors.borderColor, ShapeFull)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = label,
            style = AppTypography.labelLarge.copy(
                fontSize = 16.sp,
                fontWeight = if (isFocused || isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = colors.contentColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
internal fun TvLibraryItemActionsDialog(
    item: LibraryItem,
    activeTab: TvLibraryTab,
    savedFilter: LibraryFilter,
    isAmoled: Boolean,
    reduceMotion: Boolean,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleCompleted: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    val firstActionFocus = remember { FocusRequester() }
    val removeLabel = when {
        activeTab == TvLibraryTab.HISTORY -> "Remove from History"
        activeTab == TvLibraryTab.SAVED -> "Delete from Saved"
        savedFilter == LibraryFilter.FAVORITES -> "Remove from Favorites"
        savedFilter == LibraryFilter.WATCHLIST || savedFilter == LibraryFilter.TO_BE_WATCHED -> "Remove from Watchlist"
        else -> "Remove from Library"
    }

    TvLibraryGlassDialogShell(
        maxWidth = 480.dp,
        isAmoled = isAmoled,
        testTag = "tv_library_actions_dialog",
        initialFocusRequester = firstActionFocus,
        onDismiss = onDismiss
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = item.title,
                style = AppTypography.titleMedium.copy(
                    letterSpacing = (-0.3).sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(HairlineWidth)
                    .background(Color.White.copy(alpha = 0.12f))
            )

            TvLibraryActionDialogRow(
                icon = LucideIcons.Play,
                label = if (item.currentPositionMs > 1000L && !item.isCompleted) "Resume Playback" else "Play Now",
                reduceMotion = reduceMotion,
                testTag = "tv_library_action_play",
                modifier = Modifier.focusRequester(firstActionFocus),
                onClick = onPlay
            )
            TvLibraryActionDialogRow(
                icon = LucideIcons.Info,
                label = "View Details",
                reduceMotion = reduceMotion,
                testTag = "tv_library_action_details",
                onClick = onDetails
            )
            TvLibraryActionDialogRow(
                icon = LucideIcons.PlaylistAdd,
                label = "Add to Playlist",
                reduceMotion = reduceMotion,
                testTag = "tv_library_action_add_to_playlist",
                onClick = onAddToPlaylist
            )
            TvLibraryActionDialogRow(
                icon = if (item.isFavorite) LucideIcons.Favorite else LucideIcons.FavoriteBorder,
                label = if (item.isFavorite) "Remove from Favorites" else "Add to Favorites",
                reduceMotion = reduceMotion,
                testTag = "tv_library_action_favorite",
                onClick = onToggleFavorite
            )
            TvLibraryActionDialogRow(
                icon = LucideIcons.CheckCircle,
                label = if (item.isCompleted) "Move to To Watch" else "Mark as Completed",
                reduceMotion = reduceMotion,
                testTag = "tv_library_action_status",
                onClick = onToggleCompleted
            )
            TvLibraryActionDialogRow(
                icon = LucideIcons.Delete,
                label = removeLabel,
                reduceMotion = reduceMotion,
                testTag = "tv_library_action_remove",
                onClick = onRemove
            )
        }
    }
}

@Composable
internal fun TvPlaylistItemActionsDialog(
    playlist: Playlist,
    item: PlaylistItem,
    isAmoled: Boolean,
    reduceMotion: Boolean,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val firstFocus = remember { FocusRequester() }

    TvLibraryGlassDialogShell(
        maxWidth = 460.dp,
        isAmoled = isAmoled,
        testTag = "tv_library_playlist_item_actions",
        initialFocusRequester = firstFocus,
        onDismiss = onDismiss
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = sanitizeTitle(item.title),
                style = AppTypography.titleMedium.copy(
                    letterSpacing = (-0.3).sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(HairlineWidth)
                    .background(Color.White.copy(alpha = 0.12f))
            )
            TvLibraryActionDialogRow(
                icon = LucideIcons.Play,
                label = "Play Now",
                reduceMotion = reduceMotion,
                testTag = "tv_library_pl_action_play",
                modifier = Modifier.focusRequester(firstFocus),
                onClick = onPlay
            )
            TvLibraryActionDialogRow(
                icon = LucideIcons.Info,
                label = "View Details",
                reduceMotion = reduceMotion,
                testTag = "tv_library_pl_action_details",
                onClick = onDetails
            )
            TvLibraryActionDialogRow(
                icon = LucideIcons.PlaylistAdd,
                label = "Add to Playlist",
                reduceMotion = reduceMotion,
                testTag = "tv_library_pl_action_add_to_playlist",
                onClick = onAddToPlaylist
            )
            if (onRemoveFromPlaylist != null) {
                TvLibraryActionDialogRow(
                    icon = LucideIcons.Delete,
                    label = "Remove from ${playlist.title}",
                    reduceMotion = reduceMotion,
                    testTag = "tv_library_pl_action_remove",
                    onClick = onRemoveFromPlaylist
                )
            }
        }
    }
}

@Composable
internal fun TvLibraryActionDialogRow(
    icon: ImageVector,
    label: String,
    reduceMotion: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val colors = rememberTvGlassFocusColors(
        isFocused = isFocused,
        unfocusedContainer = Color.White.copy(alpha = 0.06f),
        focusedContainer = Color.White,
        focusedContentColor = EuthopiarGlassTokens.TextDark,
        unfocusedContentColor = Color.White,
        unselectedContentColor = Color.White.copy(alpha = 0.90f),
        unfocusedBorderAlpha = 0.12f,
        reduceMotion = reduceMotion
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.buttonHeight)
            .zIndex(if (isFocused) 2f else 0f)
            .testTag(testTag)
            .tvClickable(
                shape = RoundedCornerShape(14.dp),
                focusedScale = EuthopiarMotionTokens.ControlFocusScale,
                pressScale = EuthopiarMotionTokens.KeyPressRecoilScale,
                focusedBorderWidth = 0.dp,
                focusedElevation = 0.dp,
                onFocusChange = { isFocused = it },
                onClickLabel = label,
                onClick = onClick
            )
            .clip(RoundedCornerShape(14.dp))
            .background(colors.containerColor)
            .border(HairlineWidth, colors.borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.contentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = AppTypography.labelLarge.copy(
                fontSize = 16.sp,
                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                color = colors.contentColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun TvCreatePlaylistDialog(
    existingPlaylists: List<Playlist>,
    isAmoled: Boolean,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val inputPillFocus = remember { FocusRequester() }
    val imeFieldFocus = remember { FocusRequester() }
    val cancelFocus = remember { FocusRequester() }
    val createFocus = remember { FocusRequester() }

    var isEditing by remember { mutableStateOf(false) }
    var isPillFocused by remember { mutableStateOf(false) }
    var textValue by remember { mutableStateOf(TextFieldValue("")) }

    val trimmed = textValue.text.trim()
    val isDuplicate = remember(trimmed, existingPlaylists) {
        trimmed.isNotEmpty() && existingPlaylists.any { it.title.equals(trimmed, ignoreCase = true) }
    }
    val canCreate = trimmed.isNotEmpty() && !isDuplicate

    LaunchedEffect(isEditing) {
        if (isEditing) {
            withFrameNanos { }
            runCatching {
                imeFieldFocus.requestFocus()
                keyboardController?.show()
            }
        }
    }

    val exitEditMode: (moveToCreate: Boolean) -> Unit = { moveToCreate ->
        isEditing = false
        keyboardController?.hide()
        scope.launch {
            withFrameNanos { }
            val target = if (moveToCreate && canCreate) createFocus else inputPillFocus
            runCatching { target.requestFocus() }
        }
    }

    BackHandler(enabled = isEditing) {
        exitEditMode(false)
    }

    var backArmed by remember { mutableStateOf(false) }
    var enterArmed by remember { mutableStateOf(false) }
    var downArmed by remember { mutableStateOf(false) }
    LaunchedEffect(isEditing) {
        if (!isEditing) {
            backArmed = false
            enterArmed = false
            downArmed = false
        }
    }

    TvModalGlassContainer(
        onDismissRequest = onDismiss,
        maxWidth = 520.dp,
        horizontalMargin = Dimens.TvOverscanPadding,
        verticalMargin = 20.dp,
        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 22.dp),
        shape = RoundedCornerShape(28.dp),
        hazeState = null,
        disableWindowBlur = isAmoled,
        dismissOnBackPress = !isEditing,
        dismissOnClickOutside = true,
        initialFocusRequester = inputPillFocus,
        modifier = Modifier.testTag("tv_library_create_playlist_dialog")
    ) { dismissWithAnim ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Create Playlist",
                style = AppTypography.titleLarge.copy(
                    fontSize = 22.sp,
                    letterSpacing = (-0.3).sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.buttonHeight)
                    .focusRequester(inputPillFocus)
                    .focusProperties {
                        down = if (canCreate) createFocus else cancelFocus
                    }
                    .testTag("tv_library_playlist_name_pill")
                    .tvClickable(
                        shape = RoundedCornerShape(14.dp),
                        focusedScale = 1.02f,
                        pressScale = EuthopiarMotionTokens.KeyPressRecoilScale,
                        focusedBorderWidth = 0.dp,
                        focusedElevation = 0.dp,
                        onFocusChange = { isPillFocused = it },
                        onClickLabel = "Edit playlist name",
                        onClick = { if (!isEditing) isEditing = true }
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = if (isEditing || isPillFocused) 0.14f else 0.07f))
                    .border(
                        width = if (isEditing || isPillFocused) 1.2.dp else HairlineWidth,
                        color = Color.White.copy(alpha = if (isEditing || isPillFocused) 0.72f else 0.18f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (isEditing) {
                        if (textValue.text.isEmpty()) {
                            Text(
                                text = "Playlist name",
                                style = AppTypography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.48f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = textValue,
                            onValueChange = { incoming ->
                                if (incoming.text.length <= MAX_PLAYLIST_TITLE_LENGTH) {
                                    textValue = incoming
                                } else {
                                    val clipped = incoming.text.take(MAX_PLAYLIST_TITLE_LENGTH)
                                    textValue = incoming.copy(
                                        text = clipped,
                                        selection = TextRange(clipped.length)
                                    )
                                }
                            },
                            singleLine = true,
                            textStyle = AppTypography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            ),
                            cursorBrush = SolidColor(Color.White),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = { exitEditMode(true) }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(imeFieldFocus)
                                .onPreviewKeyEvent { event ->
                                    when (event.key) {
                                        Key.Back, Key.Escape -> when (event.type) {
                                            KeyEventType.KeyDown -> {
                                                if (event.nativeKeyEvent.repeatCount == 0) {
                                                    backArmed = true
                                                }
                                                true
                                            }
                                            KeyEventType.KeyUp -> {
                                                val wasArmed = backArmed
                                                backArmed = false
                                                if (wasArmed && !event.nativeKeyEvent.isCanceled) {
                                                    exitEditMode(false)
                                                }
                                                true
                                            }
                                            else -> true
                                        }
                                        Key.DirectionDown -> when (event.type) {
                                            KeyEventType.KeyDown -> {
                                                if (event.nativeKeyEvent.repeatCount == 0) {
                                                    downArmed = true
                                                }
                                                true
                                            }
                                            KeyEventType.KeyUp -> {
                                                val wasArmed = downArmed
                                                downArmed = false
                                                if (wasArmed && !event.nativeKeyEvent.isCanceled) {
                                                    exitEditMode(false)
                                                }
                                                true
                                            }
                                            else -> true
                                        }
                                        Key.Enter, Key.NumPadEnter -> when (event.type) {
                                            KeyEventType.KeyDown -> {
                                                if (event.nativeKeyEvent.repeatCount == 0) {
                                                    enterArmed = true
                                                }
                                                true
                                            }
                                            KeyEventType.KeyUp -> {
                                                val wasArmed = enterArmed
                                                enterArmed = false
                                                if (wasArmed && !event.nativeKeyEvent.isCanceled) {
                                                    exitEditMode(true)
                                                }
                                                true
                                            }
                                            else -> true
                                        }
                                        else -> false
                                    }
                                }
                                .testTag("tv_library_playlist_name_input")
                        )
                    } else {
                        Text(
                            text = textValue.text.ifBlank { "Playlist name" },
                            style = AppTypography.bodyMedium.copy(
                                fontWeight = if (textValue.text.isBlank()) FontWeight.Normal else FontWeight.Medium,
                                color = if (textValue.text.isBlank()) Color.White.copy(alpha = 0.56f) else Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (isDuplicate || textValue.text.length >= 30) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isDuplicate) {
                        Text(
                            text = "You already have a playlist with that name",
                            style = AppTypography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.80f),
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    if (textValue.text.length >= 30) {
                        Text(
                            text = "${textValue.text.length}/$MAX_PLAYLIST_TITLE_LENGTH",
                            style = AppTypography.badge.copy(
                                color = Color.White.copy(alpha = 0.70f),
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvModalPillButton(
                    text = "Cancel",
                    isPrimary = false,
                    onClick = dismissWithAnim,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(cancelFocus)
                        .focusProperties {
                            left = FocusRequester.Cancel
                            right = if (canCreate) createFocus else FocusRequester.Cancel
                            up = inputPillFocus
                        }
                        .testTag("tv_library_create_playlist_cancel")
                )

                TvModalPillButton(
                    text = "Create",
                    isPrimary = true,
                    enabled = canCreate,
                    onClick = {
                        if (canCreate) {
                            keyboardController?.hide()
                            onCreate(trimmed)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(createFocus)
                        .focusProperties {
                            left = cancelFocus
                            right = FocusRequester.Cancel
                            up = inputPillFocus
                        }
                        .testTag("tv_library_create_playlist_confirm")
                )
            }
        }
    }
}

@Composable
internal fun TvLibraryConfirmDialog(
    eyebrow: String,
    title: String,
    message: String,
    confirmLabel: String,
    isAmoled: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val cancelFocus = remember { FocusRequester() }
    val confirmFocus = remember { FocusRequester() }

    TvLibraryGlassDialogShell(
        maxWidth = 480.dp,
        isAmoled = isAmoled,
        testTag = "tv_library_confirm_dialog",
        initialFocusRequester = cancelFocus,
        onDismiss = onDismiss
    ) { dismissWithAnim ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = eyebrow,
                style = AppTypography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.64f),
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
            Text(
                text = title,
                style = AppTypography.titleLarge.copy(
                    fontSize = 22.sp,
                    letterSpacing = (-0.3).sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
            Text(
                text = message,
                style = AppTypography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.80f)
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            TvModalButtonRow(
                confirmText = confirmLabel,
                onConfirm = onConfirm,
                dismissText = "Cancel",
                onDismiss = dismissWithAnim,
                isDestructive = true,
                cancelFocusRequester = cancelFocus,
                confirmFocusRequester = confirmFocus,
                modifier = Modifier
            )
        }
    }
}
