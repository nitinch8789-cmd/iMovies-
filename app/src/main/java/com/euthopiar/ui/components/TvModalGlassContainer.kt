package com.euthopiar.ui.components

import android.os.Build
import android.view.View
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.zIndex
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.euthopiar.ui.theme.AppTypography
import com.euthopiar.ui.theme.Dimens
import com.euthopiar.ui.theme.Error
import com.euthopiar.ui.theme.EuthopiarGlassTokens
import com.euthopiar.ui.theme.EuthopiarMotionTokens
import com.euthopiar.ui.theme.HairlineWidth
import com.euthopiar.ui.theme.HudExitEasing
import com.euthopiar.ui.theme.LocalAmoledMode
import com.euthopiar.ui.theme.LocalLowEndDevice
import com.euthopiar.ui.theme.LocalReduceMotion
import com.euthopiar.ui.theme.Motion
import com.euthopiar.ui.theme.heroMoodGlassSurface
import com.euthopiar.ui.theme.pressable
import com.euthopiar.ui.theme.rememberHeroMoodGlassColor
import com.euthopiar.ui.theme.rememberWindowDimensions
import dev.chrisbanes.haze.HazeState
import java.util.WeakHashMap
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private object TvModalHostTracker {
    private val activeModalCounts = WeakHashMap<View, Int>()

    fun enter(view: View) {
        activeModalCounts[view] = (activeModalCounts[view] ?: 0) + 1
    }

    fun exit(view: View) {
        val next = (activeModalCounts[view] ?: 0) - 1
        if (next <= 0) {
            activeModalCounts.remove(view)
        } else {
            activeModalCounts[view] = next
        }
    }

    fun isModalActive(view: View): Boolean = (activeModalCounts[view] ?: 0) > 0
}

private fun scheduleParentFocusRestore(
    parentView: View,
    focusMemory: TvRouteFocusMemory,
    route: String
) {
    val restore: () -> Unit = {
        if (!TvModalHostTracker.isModalActive(parentView) &&
            parentView.isAttachedToWindow &&
            parentView.hasWindowFocus() &&
            focusMemory.activeRoute == route
        ) {
            if (!focusMemory.tryRestoreExactForRoute(route) &&
                !focusMemory.isPendingRestore(route)
            ) {
                focusMemory.restoreFallbackForRoute(route)
            }
        }
    }
    val lifecycleOwner = parentView.findViewTreeLifecycleOwner()
    if (lifecycleOwner != null) {
        lifecycleOwner.lifecycleScope.launch {
            awaitFrame()
            var remainingFrames = 6
            while (!TvModalHostTracker.isModalActive(parentView) &&
                parentView.isAttachedToWindow &&
                !parentView.hasWindowFocus() &&
                remainingFrames > 0
            ) {
                awaitFrame()
                remainingFrames--
            }
            restore()
        }
    } else {
        parentView.postOnAnimation { restore() }
    }
}

/**
 * Universal frosted-glass modal shell for TV and mobile dialogs/sheets.
 *
 * Isolates dialog focus from [LocalTvContentFocusMemory], guards against held Back key bleed
 * across screens, disables behind-window blur on low-end devices or active video surfaces,
 * applies critically damped enter / brisk ease-out exit motion, and safely restores focus to
 * the parent route once the modal window closes.
 */
@Composable
fun TvModalGlassContainer(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 420.dp,
    maxHeight: Dp = Dp.Unspecified,
    horizontalMargin: Dp = 24.dp,
    verticalMargin: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    shape: Shape = RoundedCornerShape(EuthopiarGlassTokens.RadiusDialog),
    hazeState: HazeState? = null,
    disableWindowBlur: Boolean = false,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    initialFocusRequester: FocusRequester? = null,
    content: @Composable BoxScope.(dismiss: () -> Unit) -> Unit
) {
    val parentFocusMemory = LocalTvContentFocusMemory.current
    val parentFocusRoute = LocalTvContentFocusRoute.current ?: parentFocusMemory?.activeRoute
    val parentView = LocalView.current

    DisposableEffect(parentView, parentFocusMemory, parentFocusRoute) {
        TvModalHostTracker.enter(parentView)
        onDispose {
            TvModalHostTracker.exit(parentView)
            if (parentFocusMemory != null && parentFocusRoute != null) {
                scheduleParentFocusRestore(
                    parentView = parentView,
                    focusMemory = parentFocusMemory,
                    route = parentFocusRoute
                )
            }
        }
    }

    val reduceMotion = LocalReduceMotion.current
    val isAmoled = LocalAmoledMode.current
    val isLowEndDevice = LocalLowEndDevice.current
    val coroutineScope = rememberCoroutineScope()

    val scaleAnim = remember {
        Animatable(if (reduceMotion) 1f else EuthopiarMotionTokens.DialogInitialScale)
    }
    val alphaAnim = remember {
        Animatable(if (reduceMotion) 1f else 0f)
    }
    val scrimAnim = remember {
        Animatable(if (reduceMotion) EuthopiarGlassTokens.ScrimAlpha else 0f)
    }
    var isDismissing by remember { mutableStateOf(false) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            scaleAnim.snapTo(1f)
            alphaAnim.snapTo(1f)
            scrimAnim.snapTo(EuthopiarGlassTokens.ScrimAlpha)
        } else if (!isDismissing) {
            launch {
                scaleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = EuthopiarMotionTokens.SpringDialogScale
                )
            }
            launch {
                alphaAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 160, easing = LinearOutSlowInEasing)
                )
            }
            launch {
                scrimAnim.animateTo(
                    targetValue = EuthopiarGlassTokens.ScrimAlpha,
                    animationSpec = tween(durationMillis = 160, easing = LinearOutSlowInEasing)
                )
            }
        }
    }

    val dismissWithAnim: () -> Unit = {
        if (!isDismissing) {
            isDismissing = true
            if (reduceMotion) {
                onDismissRequest()
            } else {
                coroutineScope.launch {
                    coroutineScope {
                        launch {
                            scaleAnim.animateTo(
                                targetValue = EuthopiarMotionTokens.DialogInitialScale,
                                animationSpec = tween(
                                    durationMillis = Motion.DurationHudExit,
                                    easing = HudExitEasing
                                )
                            )
                        }
                        launch {
                            alphaAnim.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(
                                    durationMillis = Motion.DurationHudExit,
                                    easing = HudExitEasing
                                )
                            )
                        }
                        launch {
                            scrimAnim.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(
                                    durationMillis = Motion.DurationHudExit,
                                    easing = HudExitEasing
                                )
                            )
                        }
                    }
                    onDismissRequest()
                }
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (dismissOnBackPress || dismissOnClickOutside) {
                dismissWithAnim()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside,
            usePlatformDefaultWidth = false
        )
    ) {
        val useWindowBlur = false // Material performance profile: keep dialog windows blur-free.
        val dialogView = LocalView.current
        SideEffect {
            val window = (dialogView.parent as? DialogWindowProvider)?.window
                ?: generateSequence(dialogView.parent) { it.parent }
                    .filterIsInstance<DialogWindowProvider>()
                    .firstOrNull()?.window
            if (window != null) {
                window.setDimAmount(0f)
                if (useWindowBlur) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    val lp = window.attributes
                    if (lp.blurBehindRadius != 45) {
                        lp.blurBehindRadius = 45
                        window.attributes = lp
                    }
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val lp = window.attributes
                        if (lp.blurBehindRadius != 0) {
                            lp.blurBehindRadius = 0
                            window.attributes = lp
                        }
                    }
                }
            }
        }

        var armedBackKeyDown by remember { mutableStateOf(false) }
        BackHandler(enabled = dismissOnBackPress && !armedBackKeyDown) {
            dismissWithAnim()
        }

        if (initialFocusRequester != null) {
            LaunchedEffect(initialFocusRequester) {
                withFrameNanos { }
                runCatching { initialFocusRequester.requestFocus() }
            }
        }

        val heroMoodColor = rememberHeroMoodGlassColor(label = "tvModalGlassMood")

        CompositionLocalProvider(LocalTvContentFocusMemory provides null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val alpha = scrimAnim.value.coerceIn(0f, EuthopiarGlassTokens.ScrimAlpha)
                        drawRect(Color.Black.copy(alpha = alpha))
                    }
                    .onPreviewKeyEvent { event ->
                        if (event.key == Key.Back || event.key == Key.Escape) {
                            if (!dismissOnBackPress) {
                                return@onPreviewKeyEvent true
                            }
                            when (event.type) {
                                KeyEventType.KeyDown -> {
                                    if (event.nativeKeyEvent.repeatCount == 0) {
                                        armedBackKeyDown = true
                                    }
                                    true
                                }
                                KeyEventType.KeyUp -> {
                                    if (armedBackKeyDown) {
                                        armedBackKeyDown = false
                                        if (!event.nativeKeyEvent.isCanceled) {
                                            dismissWithAnim()
                                        }
                                    }
                                    true
                                }
                                else -> true
                            }
                        } else {
                            false
                        }
                    }
                    .pointerInput(dismissOnClickOutside) {
                        detectTapGestures {
                            if (dismissOnClickOutside) {
                                dismissWithAnim()
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = modifier
                        .padding(horizontal = horizontalMargin, vertical = verticalMargin)
                        .then(if (maxWidth != Dp.Unspecified) Modifier.widthIn(max = maxWidth) else Modifier)
                        .fillMaxWidth()
                        .then(if (maxHeight != Dp.Unspecified) Modifier.heightIn(max = maxHeight) else Modifier)
                        .graphicsLayer {
                            scaleX = scaleAnim.value
                            scaleY = scaleAnim.value
                            alpha = alphaAnim.value.coerceIn(0f, 1f)
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { }
                        }
                        .heroMoodGlassSurface(
                            shape = shape,
                            moodColor = heroMoodColor,
                            isAmoled = isAmoled,
                            hazeState = hazeState,
                            blurRadius = EuthopiarGlassTokens.BlurRadius,
                            borderWidth = HairlineWidth,
                            topLightAlpha = 0.10f,
                            catchlightAlpha = 0.36f,
                            useWindowBlurTranslucentFill = useWindowBlur
                        )
                        .padding(contentPadding)
                ) {
                    content(dismissWithAnim)
                }
            }
        }
    }
}

/**
 * Standard 48dp CircleShape pill button for modal dialogs, enforcing 16sp typography,
 * Tier 2 TV control focus scale (1.04x), key-down press recoil (0.965x), and restrained
 * monochrome destructive styling.
 */
@Composable
fun TvModalPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    isDestructive: Boolean = false,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    leadingContent: (@Composable (contentColor: Color) -> Unit)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null
) {
    val isTv = rememberWindowDimensions().isTV
    val reduceMotion = LocalReduceMotion.current

    if (isTv) {
        var isFocused by remember { mutableStateOf(false) }
        val destructiveFocusedContainer = remember { lerp(Color.White, Error, 0.12f) }
        val destructiveFocusedContent = remember { Color(0xFF991B1B) }
        val glassColors = rememberTvGlassFocusColors(
            isFocused = isFocused,
            isPrimary = isPrimary,
            unfocusedContainer = if (enabled) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.04f),
            primaryUnfocusedContainer = if (enabled) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f),
            focusedContainer = when {
                !enabled -> Color.White.copy(alpha = 0.14f)
                isDestructive && !isPrimary -> destructiveFocusedContainer
                else -> Color.White
            },
            focusedContentColor = when {
                !enabled -> Color.White.copy(alpha = 0.48f)
                isDestructive && !isPrimary -> destructiveFocusedContent
                else -> EuthopiarGlassTokens.TextDark
            },
            unfocusedContentColor = if (enabled) Color.White else Color.White.copy(alpha = 0.48f),
            unselectedContentColor = if (enabled) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.48f),
            unfocusedBorderAlpha = if (isPrimary) 0.28f else 0.16f,
            reduceMotion = reduceMotion
        )
        val borderColor = if (isDestructive && !isPrimary && isFocused && enabled) {
            Error.copy(alpha = 0.40f)
        } else {
            glassColors.borderColor
        }

        Row(
            modifier = modifier
                .defaultMinSize(minHeight = Dimens.buttonHeight)
                .zIndex(if (isFocused) 2f else 0f)
                .tvClickable(
                    shape = CircleShape,
                    enabled = enabled,
                    focusedScale = EuthopiarMotionTokens.ControlFocusScale,
                    pressScale = EuthopiarMotionTokens.KeyPressRecoilScale,
                    focusedBorderWidth = 0.dp,
                    focusedElevation = 0.dp,
                    onFocusChange = { focused ->
                        isFocused = focused
                        onFocusChange?.invoke(focused)
                    },
                    onClickLabel = text,
                    onClick = onClick
                )
                .clip(CircleShape)
                .background(glassColors.containerColor)
                .then(
                    if (borderColor.alpha > 0.01f) {
                        Modifier.border(width = HairlineWidth, color = borderColor, shape = CircleShape)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingContent != null) {
                leadingContent(glassColors.contentColor)
                Spacer(modifier = Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = glassColors.contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = AppTypography.labelLarge.copy(
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = if (isFocused || isPrimary) FontWeight.Bold else FontWeight.SemiBold,
                    color = glassColors.contentColor
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    val containerColor = when {
        isPrimary && enabled -> Color.White
        isPrimary -> Color.White.copy(alpha = 0.45f)
        enabled -> Color.White.copy(alpha = 0.08f)
        else -> Color.White.copy(alpha = 0.04f)
    }
    val contentColor = when {
        isPrimary -> EuthopiarGlassTokens.TextDark
        enabled -> Color.White
        else -> Color.White.copy(alpha = 0.48f)
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = Dimens.buttonHeight)
            .clip(CircleShape)
            .background(containerColor)
            .then(
                if (!isPrimary) {
                    Modifier.border(
                        width = HairlineWidth,
                        color = EuthopiarGlassTokens.HairlineBorder,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .pressable(
                enabled = enabled,
                scaleDown = EuthopiarMotionTokens.KeyPressRecoilScale,
                onClickLabel = text,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingContent != null) {
            leadingContent(contentColor)
            Spacer(modifier = Modifier.width(8.dp))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = AppTypography.labelLarge.copy(
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Standard modal action row placing Cancel/Dismiss on the LEFT and Confirm/Primary on the RIGHT.
 * Destructive dialogs emphasize Cancel on the LEFT with initial focus; non-destructive dialogs
 * emphasize Confirm on the RIGHT with configurable initial focus.
 */
@Composable
fun TvModalButtonRow(
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String? = "Cancel",
    onDismiss: () -> Unit = {},
    isDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
    dismissEnabled: Boolean = true,
    cancelFocusRequester: FocusRequester = remember { FocusRequester() },
    confirmFocusRequester: FocusRequester = remember { FocusRequester() },
    leftFocusTarget: FocusRequester? = null,
    rightFocusTarget: FocusRequester? = null,
    upFocusTarget: FocusRequester? = null,
    downFocusTarget: FocusRequester? = null
) {
    if (!dismissText.isNullOrBlank()) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TvModalPillButton(
                text = dismissText,
                isPrimary = isDestructive,
                isDestructive = false,
                enabled = dismissEnabled,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(cancelFocusRequester)
                    .focusProperties {
                        left = leftFocusTarget ?: FocusRequester.Cancel
                        right = confirmFocusRequester
                        upFocusTarget?.let { up = it }
                        downFocusTarget?.let { down = it }
                    },
                onClick = onDismiss
            )

            TvModalPillButton(
                text = confirmText,
                isPrimary = !isDestructive,
                isDestructive = isDestructive,
                enabled = confirmEnabled,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(confirmFocusRequester)
                    .focusProperties {
                        left = cancelFocusRequester
                        right = rightFocusTarget ?: FocusRequester.Cancel
                        upFocusTarget?.let { up = it }
                        downFocusTarget?.let { down = it }
                    },
                onClick = onConfirm
            )
        }
    } else {
        TvModalPillButton(
            text = confirmText,
            isPrimary = true,
            isDestructive = isDestructive,
            enabled = confirmEnabled,
            modifier = modifier
                .fillMaxWidth()
                .focusRequester(confirmFocusRequester)
                .focusProperties {
                    left = leftFocusTarget ?: FocusRequester.Cancel
                    right = rightFocusTarget ?: FocusRequester.Cancel
                    upFocusTarget?.let { up = it }
                    downFocusTarget?.let { down = it }
                },
            onClick = onConfirm
        )
    }
}
