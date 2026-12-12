package com.euthopiar.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.euthopiar.ui.theme.AppFontFamily
import com.euthopiar.ui.theme.EuthopiarMotionTokens
import com.euthopiar.ui.theme.GlassDefaults
import com.euthopiar.ui.theme.HairlineWidth
import com.euthopiar.ui.theme.HudEnterEasing
import com.euthopiar.ui.theme.LocalAmoledMode
import com.euthopiar.ui.theme.LocalHeroMoodState
import com.euthopiar.ui.theme.LocalLowEndDevice
import com.euthopiar.ui.theme.LocalReduceMotion
import com.euthopiar.ui.theme.Motion
import com.euthopiar.ui.theme.ShapeFull
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.launch

/**
 * Frosted Liquid-Glass Category Dock for 10-foot TV Home.
 *
 * Supports both a standalone floating pill dock and a top-flush display notch (`isTopNotch = true`)
 * whose top edge meets the top edge of the Hero Canvas seamlessly with concentric rounded bottom corners:
 * - Real-time Haze refraction + obsidian anchor + open U-bezel rim lighting
 * - Measured sliding luminous white liquid-glass active lens with interruptible springs
 * - Full D-pad focus graph routing (`Up`/`Down` <-> Hero controls, `Left` on first tab -> Left Rail)
 * - Unclipped focus halos so selected & unfocused focus rings never clip against container edges
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HeroCategoryBar(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    isTopNotch: Boolean = false,
    entryFocusRequester: FocusRequester = remember { FocusRequester() },
    downFocusRequester: FocusRequester? = null,
    rightEdgeFocusRequester: FocusRequester? = null
) {
    if (options.isEmpty()) return

    val clampedSelected = selectedIndex.coerceIn(0, options.lastIndex)
    val isAmoled = LocalAmoledMode.current
    val reduceMotion = LocalReduceMotion.current
    val heroMoodTarget = LocalHeroMoodState.current.targetColor
    val animatedMoodColor by animateColorAsState(
        targetValue = heroMoodTarget,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 600, easing = LinearOutSlowInEasing),
        label = "tvHeroNotchMoodTint"
    )

    val pillFocusRequesters = remember(options) { List(options.size) { FocusRequester() } }
    val focusedStates = remember(options) {
        mutableStateListOf<Boolean>().apply { repeat(options.size) { add(false) } }
    }
    val pillBounds = remember(options) {
        mutableStateListOf<Pair<Float, Float>>().apply { repeat(options.size) { add(0f to 0f) } }
    }

    val targetBounds = pillBounds.getOrElse(clampedSelected) { 0f to 0f }
    var hasSnappedInitialLens by remember(options) { mutableStateOf(false) }
    val lensLeftAnim = remember { Animatable(0f) }
    val lensWidthAnim = remember { Animatable(0f) }

    LaunchedEffect(clampedSelected, targetBounds, reduceMotion) {
        if (targetBounds.second <= 1f) return@LaunchedEffect
        if (!hasSnappedInitialLens || reduceMotion) {
            hasSnappedInitialLens = true
            lensLeftAnim.snapTo(targetBounds.first)
            lensWidthAnim.snapTo(targetBounds.second)
        } else {
            launch {
                lensLeftAnim.animateTo(
                    targetBounds.first,
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f)
                )
            }
            launch {
                lensWidthAnim.animateTo(
                    targetBounds.second,
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f)
                )
            }
        }
    }

    val notchBottomRadius = 24.dp
    val pillNotchBottomRadius = 18.dp
    val dockShape = remember(isTopNotch) {
        if (isTopNotch) {
            RoundedCornerShape(
                topStart = 0.dp,
                topEnd = 0.dp,
                bottomStart = notchBottomRadius,
                bottomEnd = notchBottomRadius
            )
        } else {
            ShapeFull
        }
    }
    val tabShape = remember(isTopNotch) {
        if (isTopNotch) {
            RoundedCornerShape(
                topStart = 0.dp,
                topEnd = 0.dp,
                bottomStart = pillNotchBottomRadius,
                bottomEnd = pillNotchBottomRadius
            )
        } else {
            ShapeFull
        }
    }
    val rowPadding = remember(isTopNotch) {
        if (isTopNotch) {
            // Top=0dp hangs flush with Hero top bezel; 6dp side/bottom cradle matches 18dp + 6dp = 24dp notch corners
            PaddingValues(start = 6.dp, end = 6.dp, top = 0.dp, bottom = 6.dp)
        } else {
            PaddingValues(4.dp)
        }
    }

    Box(
        modifier = modifier
            .height(46.dp)
            .wrapContentWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        // Clipped optical frosted-glass dock rendered behind unclipped focusable pills
        Box(
            modifier = Modifier
                .matchParentSize()
                .tvCategoryDockGlassSurface(
                    shape = dockShape,
                    hazeState = hazeState,
                    isAmoled = isAmoled,
                    isTopNotch = isTopNotch,
                    notchBottomCornerRadius = notchBottomRadius,
                    moodColor = animatedMoodColor
                )
        )

        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(rowPadding)
                .drawBehind {
                    val widthPx = lensWidthAnim.value
                    if (widthPx > 1f && size.height > 0f) {
                        drawHorizontalCategoryLens(
                            left = lensLeftAnim.value,
                            width = widthPx,
                            height = size.height,
                            isTopNotch = isTopNotch,
                            notchBottomRadiusPx = pillNotchBottomRadius.toPx()
                        )
                    }
                }
                .focusRequester(entryFocusRequester)
                .focusProperties {
                    enter = { pillFocusRequesters[clampedSelected] }
                }
                .focusGroup(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isTopNotch) 6.dp else 4.dp)
        ) {
            options.forEachIndexed { index, label ->
                HeroCategoryPill(
                    label = label,
                    index = index,
                    lastIndex = options.lastIndex,
                    isSelected = index == clampedSelected,
                    isFocused = focusedStates.getOrElse(index) { false },
                    reduceMotion = reduceMotion,
                    isTopNotch = isTopNotch,
                    itemShape = tabShape,
                    notchBottomCornerRadius = pillNotchBottomRadius,
                    clampHorizontalEdges = isTopNotch,
                    focusRequester = pillFocusRequesters[index],
                    prevFocusRequester = pillFocusRequesters.getOrNull(index - 1),
                    nextFocusRequester = pillFocusRequesters.getOrNull(index + 1),
                    downFocusRequester = downFocusRequester,
                    rightEdgeFocusRequester = rightEdgeFocusRequester,
                    onPositioned = { x, w ->
                        if (index < pillBounds.size && pillBounds[index] != (x to w)) {
                            pillBounds[index] = x to w
                        }
                    },
                    onFocusChange = { focused ->
                        if (index < focusedStates.size) {
                            focusedStates[index] = focused
                        }
                    },
                    onActivate = { onSelected(index) }
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun HeroCategoryPill(
    label: String,
    index: Int,
    lastIndex: Int,
    isSelected: Boolean,
    isFocused: Boolean,
    reduceMotion: Boolean,
    isTopNotch: Boolean,
    itemShape: Shape,
    notchBottomCornerRadius: androidx.compose.ui.unit.Dp,
    clampHorizontalEdges: Boolean,
    focusRequester: FocusRequester,
    prevFocusRequester: FocusRequester?,
    nextFocusRequester: FocusRequester?,
    downFocusRequester: FocusRequester?,
    rightEdgeFocusRequester: FocusRequester?,
    onPositioned: (Float, Float) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onActivate: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val textColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color(0xFF0B0B0F)
            isSelected -> Color.White
            else -> Color.White.copy(alpha = 0.72f)
        },
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = Motion.DurationMicro),
        label = "tvHeroCatTextTint_$label"
    )

    val focusFillAlpha by animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = if (reduceMotion || !isFocused) snap() else tween(durationMillis = 120),
        label = "tvHeroCatFocusFill_$label"
    )

    val focusScale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = if (reduceMotion) snap() else EuthopiarMotionTokens.SpringFocus,
        label = "tvHeroCatFocusScale_$label"
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .zIndex(if (isFocused) 2f else 0f)
            .onGloballyPositioned { coordinates ->
                onPositioned(coordinates.positionInParent().x, coordinates.size.width.toFloat())
            }
            .semantics {
                role = Role.Tab
                selected = isSelected
            }
            .focusRequester(focusRequester)
            .focusProperties {
                if (index > 0 && prevFocusRequester != null) {
                    left = prevFocusRequester
                }
                right = when {
                    index < lastIndex && nextFocusRequester != null -> nextFocusRequester
                    index == lastIndex && rightEdgeFocusRequester != null -> rightEdgeFocusRequester
                    else -> FocusRequester.Cancel
                }
                if (clampHorizontalEdges) {
                    up = FocusRequester.Cancel
                }
                if (downFocusRequester != null) {
                    down = downFocusRequester
                }
            }
            .tvClickable(
                shape = itemShape,
                focusedScale = 1.0f,
                focusedBorderWidth = 0.dp,
                focusedElevation = 0.dp,
                focusKey = "hero:notch:$label",
                focusFallbackKey = "hero:notch",
                onClickLabel = "Filter catalog by $label",
                onFocusChange = onFocusChange,
                onClick = {
                    if (!isSelected) {
                        try {
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        } catch (_: Exception) {
                        }
                        onActivate()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = focusScale
                    scaleY = focusScale
                    transformOrigin = if (isTopNotch) TransformOrigin(0.5f, 0f) else TransformOrigin.Center
                    shape = itemShape
                    clip = false
                    shadowElevation = (if (isTopNotch) 3.dp else 6.dp).toPx() * focusFillAlpha
                    ambientShadowColor = Color.Black.copy(alpha = 0.40f)
                    spotShadowColor = Color.Black.copy(alpha = 0.50f)
                }
                .drawBehind {
                    if (focusFillAlpha > 0.01f) {
                        if (isTopNotch) {
                            val bottomRadiusPx = notchBottomCornerRadius.toPx()
                            val fillPath = buildBottomRoundedNotchPath(
                                left = 0f,
                                top = 0f,
                                width = size.width,
                                height = size.height,
                                bottomCornerRadiusPx = bottomRadiusPx,
                                closedTop = true
                            )
                            drawPath(
                                path = fillPath,
                                color = Color.White.copy(alpha = focusFillAlpha)
                            )
                        } else {
                            val corner = CornerRadius(size.height / 2f, size.height / 2f)
                            drawRoundRect(
                                color = Color.White.copy(alpha = focusFillAlpha),
                                cornerRadius = corner
                            )
                        }
                    }
                }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = AppFontFamily,
                fontSize = 16.sp,
                fontWeight = if (isSelected || isFocused) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.01f.sp,
                color = textColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }
    }
}

internal fun Modifier.tvCategoryDockGlassSurface(
    shape: Shape,
    hazeState: HazeState?,
    isAmoled: Boolean,
    isTopNotch: Boolean,
    notchBottomCornerRadius: androidx.compose.ui.unit.Dp,
    moodColor: Color = Color.Unspecified
): Modifier = this
    .clip(shape)
    .background(if (isAmoled) Color.Black else Color(0xFF19191F), shape)
    .border(1.dp, Color.White.copy(alpha = 0.08f), shape)

internal fun buildBottomRoundedNotchPath(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    bottomCornerRadiusPx: Float,
    closedTop: Boolean
): Path {
    val r = left + width
    val b = top + height
    val cr = bottomCornerRadiusPx.coerceIn(0f, minOf(width * 0.5f, height).coerceAtLeast(0f))
    return Path().apply {
        moveTo(left, top)
        lineTo(left, (b - cr).coerceAtLeast(top))
        if (cr > 0.5f) {
            arcTo(
                rect = Rect(
                    left = left,
                    top = b - 2f * cr,
                    right = left + 2f * cr,
                    bottom = b
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
        }
        lineTo((r - cr).coerceAtLeast(left + cr), b)
        if (cr > 0.5f) {
            arcTo(
                rect = Rect(
                    left = r - 2f * cr,
                    top = b - 2f * cr,
                    right = r,
                    bottom = b
                ),
                startAngleDegrees = 90f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
        }
        lineTo(r, top)
        if (closedTop) {
            close()
        }
    }
}

internal fun DrawScope.drawHorizontalCategoryLens(
    left: Float,
    width: Float,
    height: Float,
    isTopNotch: Boolean,
    notchBottomRadiusPx: Float
) {
    if (width <= 0f || height <= 0f) return
    val radius = if (isTopNotch) CornerRadius(notchBottomRadiusPx, notchBottomRadiusPx)
        else CornerRadius(18.dp.toPx(), 18.dp.toPx())
    drawRoundRect(
        color = Color(0xFF30323A),
        topLeft = Offset(left, 0f),
        size = Size(width, height),
        cornerRadius = radius
    )
}
