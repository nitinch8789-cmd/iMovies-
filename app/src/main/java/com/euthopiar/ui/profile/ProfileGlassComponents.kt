package com.euthopiar.ui.profile

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.euthopiar.ui.components.LocalTvContentFocusMemory
import com.euthopiar.ui.components.rememberTvGlassFocusColors
import com.euthopiar.ui.components.tvClickable
import com.euthopiar.ui.components.tvFocusable
import com.euthopiar.ui.components.tvToggleable
import com.euthopiar.ui.icons.LucideIcons
import com.euthopiar.ui.theme.AppFontFamily
import com.euthopiar.ui.theme.ApplyDialogWindowBlur
import com.euthopiar.ui.theme.EuthopiarGlassTokens
import com.euthopiar.ui.theme.EuthopiarMotionTokens
import com.euthopiar.ui.theme.GlassDefaults
import com.euthopiar.ui.theme.HudExitEasing
import com.euthopiar.ui.theme.LocalAmoledMode
import com.euthopiar.ui.theme.LocalLowEndDevice
import com.euthopiar.ui.theme.LocalReduceMotion
import com.euthopiar.ui.theme.Motion
import com.euthopiar.ui.theme.heroMoodGlassSurface
import com.euthopiar.ui.theme.rememberHeroMoodGlassColor
import com.euthopiar.ui.theme.rememberWindowDimensions
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Shared design tokens for the Settings & Profile redesign.
 * Bold, minimal, modern, cinematic design language.
 */
object ProfileGlassTokens {
    val BaseDarkBackground = Color(0xFF0B0B0F)
    val AmoledBackground = Color(0xFF000000)

    val GlassFill = Color.White.copy(alpha = 0.07f)
    val GlassFillPressed = Color.White.copy(alpha = 0.10f)
    val GlassFallbackFill = Color(0xFF14151F).copy(alpha = 0.94f)
    val GlassFallbackFillOpaque = Color.White.copy(alpha = 0.14f)

    val HairlineBorder = Color.White.copy(alpha = 0.16f)
    val HairlineBorderActive = Color.White.copy(alpha = 0.30f)
    val HairlineDivider = Color.White.copy(alpha = 0.10f)

    val SheetGlassFill = Color(0xFF0F1219).copy(alpha = 0.85f)
    val SheetGlassAmoledFill = Color.Black.copy(alpha = 0.92f)
    val SheetGlassFallback = Color(0xFF0F1219).copy(alpha = 0.96f)
    val SheetHairlineBorder = Color.White.copy(alpha = 0.16f)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextMuted50 = Color.White.copy(alpha = 0.50f)
    val TextLabel45 = Color.White.copy(alpha = 0.45f)
    val TextDarkButton = Color(0xFF0B0B0F)

    // Soft Indigo haze for normal dark mode (disabled in AMOLED)
    val HazeIndigoBlob = Color(0xFF262D4A)

    val HairlineWidthDp = 0.5.dp
    val DragHandleWidth = 36.dp
    val DragHandleHeight = 4.dp
    val MinTouchTarget = 48.dp

    val CachedDashedPathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
}

/**
 * Frosted-glass backdrop surface.
 * Fallback when Haze is unavailable, API < 31, or in AMOLED mode:
 * opaque translucent fill without blur.
 */
fun Modifier.profileGlassSurface(
    shape: Shape,
    hazeState: HazeState? = null,
    isAmoled: Boolean = false,
    isActive: Boolean = false,
    customFill: Color = ProfileGlassTokens.GlassFill,
    fallbackFill: Color = ProfileGlassTokens.GlassFallbackFill
): Modifier = this
    .clip(shape)
    .background(if (isAmoled) Color.Black else Color(0xFF19191F), shape)
    .border(
        width = ProfileGlassTokens.HairlineWidthDp,
        color = if (isActive) ProfileGlassTokens.HairlineBorderActive else ProfileGlassTokens.HairlineBorder,
        shape = shape
    )

/**
 * Hairline divider 0.5 px white at 14% opacity.
 */
@Composable
fun HairlineDivider(
    modifier: Modifier = Modifier
) {
    HorizontalDivider(
        thickness = ProfileGlassTokens.HairlineWidthDp,
        color = ProfileGlassTokens.HairlineDivider,
        modifier = modifier
    )
}

/**
 * Neutral glass chip (e.g. "Master", "Standard", "Kids").
 * 22 dp visual height, 8 dp radius, 11 sp medium white text (14 sp tnum on TV).
 */
@Composable
fun ProfileGlassChip(
    text: String,
    modifier: Modifier = Modifier,
    showLockIcon: Boolean = false
) {
    val isTv = rememberWindowDimensions().isTV
    Box(
        modifier = modifier
            .height(if (isTv) 28.dp else 22.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ProfileGlassTokens.GlassFill)
            .border(
                width = if (isTv) 0.75.dp else ProfileGlassTokens.HairlineWidthDp,
                color = if (isTv) Color.White.copy(alpha = 0.24f) else ProfileGlassTokens.HairlineBorder,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = if (isTv) 10.dp else 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showLockIcon) {
                Icon(
                    imageVector = LucideIcons.Lock,
                    contentDescription = "PIN Protected",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (isTv) 14.sp else 11.sp,
                    lineHeight = if (isTv) 16.sp else 13.sp,
                    fontFeatureSettings = "tnum",
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Glass pill button (e.g. "Switch", "Edit profile", "Done").
 * Height 32-44 dp (48 dp on TV), touch target at least 44-48 dp.
 */
@Composable
fun ProfileGlassPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    visualHeight: Dp = 36.dp,
    horizontalPadding: Dp = 16.dp,
    enabled: Boolean = true,
    fontSize: Int = 13
) {
    val isTv = rememberWindowDimensions().isTV
    var isFocused by remember { mutableStateOf(false) }
    val focusColors = rememberTvGlassFocusColors(
        isFocused = isFocused,
        unfocusedContainer = ProfileGlassTokens.GlassFill,
        unselectedContentColor = Color.White,
        unfocusedBorderAlpha = 0.16f
    )
    val resolvedHeight = visualHeight.coerceAtLeast(if (isTv) 48.dp else 44.dp)
    val resolvedFontSize = if (isTv) maxOf(fontSize, 16) else fontSize

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = ProfileGlassTokens.MinTouchTarget)
            .height(resolvedHeight)
            .tvClickable(
                shape = CircleShape,
                enabled = enabled,
                focusedScale = 1.07f,
                focusedBorderWidth = 0.dp,
                focusedElevation = 0.dp,
                onFocusChange = { isFocused = it },
                onClick = onClick
            )
            .clip(CircleShape)
            .background(focusColors.containerColor)
            .then(
                if (focusColors.hairlineBorderAlpha > 0.01f) {
                    Modifier.border(
                        ProfileGlassTokens.HairlineWidthDp,
                        Color.White.copy(alpha = focusColors.hairlineBorderAlpha),
                        CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = focusColors.contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = resolvedFontSize.sp,
                    lineHeight = (resolvedFontSize + 4).sp,
                    color = focusColors.contentColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Full width solid white pill button for primary actions ("Save changes", "Create profile").
 * On TV D-pad layouts: elevated frosted milky glass when unfocused -> solid #FFFFFF + dark ink on focus.
 * On touch viewports: solid #FFFFFF fill with near-black (#0B0B0F) label.
 */
@Composable
fun ProfileWhitePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    val isTv = rememberWindowDimensions().isTV
    var isFocused by remember { mutableStateOf(false) }

    if (isTv) {
        val focusColors = rememberTvGlassFocusColors(
            isFocused = isFocused,
            isPrimary = true,
            primaryUnfocusedContainer = Color.White.copy(alpha = 0.24f)
        )
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(52.dp)
                .tvClickable(
                    shape = CircleShape,
                    enabled = enabled && !isLoading,
                    focusedScale = 1.05f,
                    pressScale = 0.98f,
                    focusedBorderWidth = 0.dp,
                    focusedElevation = 0.dp,
                    onFocusChange = { isFocused = it },
                    onClick = onClick
                )
                .clip(CircleShape)
                .background(focusColors.containerColor)
                .then(
                    if (focusColors.hairlineBorderAlpha > 0.01f) {
                        Modifier.border(
                            ProfileGlassTokens.HairlineWidthDp,
                            Color.White.copy(alpha = focusColors.hairlineBorderAlpha),
                            CircleShape
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = focusColors.contentColor,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = text,
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        color = focusColors.contentColor
                    )
                )
            }
        }
        return
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isLoading && !reduceMotion) 0.98f else 1f,
        animationSpec = if (reduceMotion) snap() else EuthopiarMotionTokens.SpringPress,
        label = "whitePillScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(Color.White)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                enabled = enabled && !isLoading,
                onClick = onClick
            )
            .tvFocusable(shape = CircleShape, focusedBorderWidth = 0.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = ProfileGlassTokens.TextDarkButton,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    color = ProfileGlassTokens.TextDarkButton
                )
            )
        }
    }
}

/**
 * Glass toggle switch (Screen 3: 46 by 28 dp).
 * OFF state: glass track (7% white fill with 0.5 px hairline) and 20 dp knob in white 45%.
 * ON state: solid white track with near-black (#0B0B0F) knob.
 */
@Composable
fun ProfileGlassToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val density = LocalDensity.current
    val knobOffsetTargetPx = with(density) { (if (checked) 20.dp else 4.dp).toPx() }

    val knobOffsetPx by animateFloatAsState(
        targetValue = knobOffsetTargetPx,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.88f, stiffness = 480f),
        label = "glassToggleKnob"
    )

    val trackFillAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0.07f,
        animationSpec = if (reduceMotion) snap() else tween(180),
        label = "trackFillAlpha"
    )

    val knobColor = if (checked) ProfileGlassTokens.TextDarkButton else Color.White.copy(alpha = 0.45f)
    val trackBgColor = if (checked) Color.White else Color.White.copy(alpha = trackFillAlpha)

    Box(
        modifier = modifier
            .size(width = 54.dp, height = ProfileGlassTokens.MinTouchTarget) // at least 48 dp touch target
            .tvToggleable(
                value = checked,
                onValueChange = onCheckedChange,
                shape = CircleShape,
                enabled = enabled,
                focusedScale = 1.08f
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 28.dp)
                .clip(CircleShape)
                .background(trackBgColor)
                .then(
                    if (!checked) {
                        Modifier.border(ProfileGlassTokens.HairlineWidthDp, ProfileGlassTokens.HairlineBorder, CircleShape)
                    } else Modifier
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer { translationX = knobOffsetPx }
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(knobColor)
            )
        }
    }
}

/**
 * Hairline-divided settings row with glass icon tile on the left.
 */
@Composable
fun SettingsHairlineRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    enabled: Boolean = true
) {
    val isTv = rememberWindowDimensions().isTV
    if (isTv) {
        var isFocused by remember { mutableStateOf(false) }
        val focusColors = rememberTvGlassFocusColors(
            isFocused = isFocused,
            unfocusedContainer = Color.Transparent,
            unselectedContentColor = Color.White,
            unfocusedBorderAlpha = 0f,
        )
        Row(
            modifier = modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .tvClickable(
                    shape = RoundedCornerShape(12.dp),
                    enabled = enabled,
                    focusedScale = 1.02f,
                    focusedBorderWidth = 0.dp,
                    focusedElevation = 0.dp,
                    onFocusChange = { isFocused = it },
                    onClick = onClick,
                )
                .clip(RoundedCornerShape(12.dp))
                .background(focusColors.containerColor)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isFocused) Color.Black.copy(alpha = 0.12f) else ProfileGlassTokens.GlassFill)
                    .border(
                        ProfileGlassTokens.HairlineWidthDp,
                        if (isFocused) Color.Black.copy(alpha = 0.16f) else ProfileGlassTokens.HairlineBorder,
                        RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = focusColors.contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = focusColors.contentColor
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = focusColors.secondaryContentColor
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                imageVector = LucideIcons.ChevronRight,
                contentDescription = null,
                tint = focusColors.secondaryContentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        return
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current

    val rowScale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reduceMotion) EuthopiarMotionTokens.PressScaleLarge else 1f,
        animationSpec = if (reduceMotion) snap() else EuthopiarMotionTokens.SpringPress,
        label = "rowScale"
    )

    val rowBgColor = if (isPressed && enabled) Color.White.copy(alpha = 0.06f) else Color.Transparent

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
            }
            .background(rowBgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                enabled = enabled,
                onClick = onClick
            )
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: 38 dp square glass icon tile
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ProfileGlassTokens.GlassFill)
                .border(ProfileGlassTokens.HairlineWidthDp, ProfileGlassTokens.HairlineBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Center: Title + Subtitle Column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = ProfileGlassTokens.TextMuted50
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right: Thin outline chevron
        Icon(
            imageVector = LucideIcons.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.40f),
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Circular add / upload button with dashed hairline border.
 * Matches the Library dashed "New playlist" tile.
 */
@Composable
fun DashedCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    iconSize: Dp = 22.dp,
    contentDescription: String = "Add",
    enabled: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .aspectRatio(1f)
            .tvClickable(
                shape = CircleShape,
                enabled = enabled,
                focusedScale = 1.08f,
                onClickLabel = contentDescription,
                onFocusChange = { isFocused = it },
                onClick = onClick
            )
            .clip(CircleShape)
            .background(if (isFocused) Color.White.copy(alpha = 0.14f) else ProfileGlassTokens.GlassFill)
            .drawBehind {
                val strokeWidth = ProfileGlassTokens.HairlineWidthDp.toPx()
                drawCircle(
                    color = Color.White.copy(alpha = if (isFocused) 0.70f else 0.30f),
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = ProfileGlassTokens.CachedDashedPathEffect
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = LucideIcons.Add,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = if (isFocused) 1f else 0.70f),
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Avatar with thin outer ring and optional check indicator.
 */
@Composable
fun AvatarWithThinRing(
    avatarId: String,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 48.dp,
    ringGap: Dp = 4.dp,
    ringBorderWidth: Dp = 0.5.dp,
    ringColor: Color = Color.White.copy(alpha = 0.30f),
    isSelected: Boolean = false,
    showSelectedCheck: Boolean = false,
    isAvatarOption: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val reduceMotion = LocalReduceMotion.current
    val density = LocalDensity.current
    var isFocused by remember { mutableStateOf(false) }

    val outerSize = avatarSize + (ringGap * 2)

    val targetRingWidth = when {
        isFocused -> 2.5.dp
        isSelected -> 2.dp
        else -> ringBorderWidth
    }
    val targetRingWidthPx = with(density) { targetRingWidth.toPx() }
    val targetRingColor = when {
        isFocused || isSelected -> Color.White
        else -> ringColor
    }
    val animatedRingWidthPx by animateFloatAsState(
        targetValue = targetRingWidthPx,
        animationSpec = if (reduceMotion) snap() else tween(180, easing = FastOutSlowInEasing),
        label = "ringWidth"
    )
    val animatedRingColor by animateColorAsState(
        targetValue = targetRingColor,
        animationSpec = if (reduceMotion) snap() else tween(180, easing = FastOutSlowInEasing),
        label = "ringColor"
    )

    Box(
        modifier = modifier
            .size(outerSize)
            .aspectRatio(1f)
            .then(
                if (isAvatarOption) {
                    Modifier.semantics {
                        this.role = Role.RadioButton
                        this.selected = isSelected
                        this.contentDescription = if (isSelected) "Avatar option, selected" else "Avatar option, not selected"
                    }
                } else Modifier
            )
            .then(
                if (onClick != null) {
                    Modifier.tvClickable(
                        shape = CircleShape,
                        role = if (isAvatarOption) Role.RadioButton else Role.Button,
                        focusedScale = 1.12f,
                        pressScale = 0.95f,
                        focusedBorderWidth = 0.dp,
                        focusedElevation = 0.dp,
                        onFocusChange = { isFocused = it },
                        onClick = onClick
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // Outer thin ring drawn in draw phase without border/layout invalidation
        Box(
            modifier = Modifier
                .size(outerSize)
                .aspectRatio(1f)
                .drawBehind {
                    val strokePx = animatedRingWidthPx.coerceAtLeast(0f)
                    if (strokePx > 0f && size.minDimension > strokePx) {
                        drawCircle(
                            color = animatedRingColor,
                            radius = (size.minDimension - strokePx) * 0.5f,
                            style = Stroke(width = strokePx)
                        )
                    }
                }
        )

        // Avatar Image
        ProfileAvatarImage(
            avatarId = avatarId,
            size = avatarSize,
            modifier = Modifier
                .size(avatarSize)
                .aspectRatio(1f),
            borderColor = Color.Transparent,
            borderWidth = 0.dp
        )

        // Selected check circle badge at bottom right corner
        AnimatedVisibility(
            visible = showSelectedCheck && isSelected,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = if (reduceMotion) fadeIn(snap()) else (scaleIn(tween(180, easing = FastOutSlowInEasing), initialScale = 0.90f) + fadeIn(tween(180))),
            exit = if (reduceMotion) fadeOut(snap()) else (scaleOut(tween(Motion.DurationHudExit, easing = HudExitEasing), targetScale = 0.90f) + fadeOut(tween(Motion.DurationHudExit, easing = HudExitEasing)))
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, ProfileGlassTokens.TextDarkButton, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LucideIcons.Check,
                    contentDescription = "Selected",
                    tint = ProfileGlassTokens.TextDarkButton,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

/**
 * Reusable frosted glass confirmation dialog matching UpdateInfoDialog.
 */
@Composable
fun GlassConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    cancelText: String = "Cancel",
    isDestructive: Boolean = false,
    onCancelAction: (() -> Unit)? = null,
    hazeState: HazeState? = null,
    isAmoled: Boolean = LocalAmoledMode.current,
) {
    val cardShape = RoundedCornerShape(EuthopiarGlassTokens.RadiusDialog)
    val heroMoodColor = rememberHeroMoodGlassColor(label = "profileConfirmDialogMood")

    val reduceMotion = LocalReduceMotion.current
    val coroutineScope = rememberCoroutineScope()
    val dialogAnim = remember { Animatable(0f) }
    var isClosing by remember { mutableStateOf(false) }
    var sawBackOrEscapeDown by remember { mutableStateOf(false) }
    var isDismissArmed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!reduceMotion) {
            dialogAnim.animateTo(
                targetValue = 1f,
                animationSpec = EuthopiarMotionTokens.SpringDialogScale
            )
        } else {
            dialogAnim.snapTo(1f)
        }
    }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(180L)
        isDismissArmed = true
    }

    fun animateDismiss(action: () -> Unit) {
        if (isClosing) return
        isClosing = true
        coroutineScope.launch {
            if (!reduceMotion) {
                dialogAnim.animateTo(0f, tween(Motion.DurationHudExit, easing = HudExitEasing))
            }
            action()
        }
    }

    Dialog(
        onDismissRequest = { if (isDismissArmed) animateDismiss(onDismiss) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ApplyDialogWindowBlur(enabled = true)
        BackHandler(enabled = isDismissArmed) {
            animateDismiss(onDismiss)
        }
        CompositionLocalProvider(LocalTvContentFocusMemory provides null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val p = if (reduceMotion) 1f else dialogAnim.value
                    val alpha = (EuthopiarGlassTokens.ScrimAlpha * p).coerceIn(0f, EuthopiarGlassTokens.ScrimAlpha)
                    drawRect(Color.Black.copy(alpha = alpha))
                }
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.Back || event.key == Key.Escape) {
                        if (event.type == KeyEventType.KeyDown) {
                            sawBackOrEscapeDown = true
                            true
                        } else if (event.type == KeyEventType.KeyUp) {
                            if (sawBackOrEscapeDown || isDismissArmed) {
                                sawBackOrEscapeDown = false
                                animateDismiss(onDismiss)
                            }
                            true
                        } else {
                            false
                        }
                    } else {
                        false
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { animateDismiss(onDismiss) }
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(0.90f)
                    .graphicsLayer {
                        val animVal = if (reduceMotion) 1f else dialogAnim.value
                        val cardScale = if (reduceMotion) 1f else 0.94f + 0.06f * animVal
                        val cardTranslationY = if (reduceMotion) 0f else (1f - animVal) * 30f
                        alpha = animVal
                        scaleX = cardScale
                        scaleY = cardScale
                        translationY = cardTranslationY
                    }
                    .pointerInput(Unit) {
                        detectTapGestures {}
                    }
                    .heroMoodGlassSurface(
                        shape = cardShape,
                        moodColor = heroMoodColor,
                        isAmoled = isAmoled,
                        hazeState = hazeState,
                        blurRadius = EuthopiarGlassTokens.BlurRadius,
                        borderWidth = EuthopiarGlassTokens.HairlineWidth,
                        topLightAlpha = 0.11f,
                        catchlightAlpha = 0.36f,
                        useWindowBlurTranslucentFill = hazeState == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    )
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        style = EuthopiarGlassTokens.HeaderTitle,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = message,
                        style = EuthopiarGlassTokens.BodyText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Primary Action: 48dp Solid White Pill Button
                    ProfileWhitePillButton(
                        text = confirmText,
                        onClick = { animateDismiss(onConfirm) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Cancel Text Action
                    ProfileGlassPill(
                        text = cancelText,
                        onClick = { animateDismiss(onCancelAction ?: onDismiss) },
                        visualHeight = 48.dp,
                        fontSize = 16
                    )
                }
            }
        }
        }
    }
}
