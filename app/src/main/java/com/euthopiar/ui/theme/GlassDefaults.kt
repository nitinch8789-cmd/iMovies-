package com.euthopiar.ui.theme

import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.graphics.ColorUtils
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Shared state holding the active Hero banner's ambient mood color so top-level frosted glass
 * chrome (Hero top category notch and Left TV Navigation Rail) stays atmospheric and cohesive
 * even when scrolled down over black catalogue rails or switching to other tabs.
 */
@Stable
class HeroMoodState(
    initialColor: Color = Color(0xFF2A2859)
) {
    var targetColor by mutableStateOf(initialColor)
}

val LocalHeroMoodState = staticCompositionLocalOf { HeroMoodState() }

/**
 * Shared styling constants and ambient tint helpers for frosted-glass surfaces.
 */
object GlassDefaults {
    val BlurRadius: Dp = 24.dp
    const val TintAlpha: Float = 0.08f
    val TintColor: Color = Color.White.copy(alpha = TintAlpha)
    const val NoiseFactor: Float = 0f

    val BorderBrush: Brush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.35f),
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.06f)
        )
    )

    val RailBorderBrush: Brush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.28f),
            Color.White.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.05f)
        )
    )

    val NavbarFallbackColor: Color = Color(0xCC1A1A1F)
    val PillFallbackColor: Color = Color.White.copy(alpha = 0.16f)

    /**
     * Tones an extracted Hero swatch down into a deep obsidian hue so glass stays legible and rich
     * rather than muddy or neon over dark backgrounds.
     */
    fun resolveHeroMoodObsidianTint(
        moodColor: Color,
        baseObsidian: Color,
        isAmoled: Boolean,
        blendAmount: Float
    ): Color {
        if (moodColor == Color.Unspecified || blendAmount <= 0f) return baseObsidian
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(moodColor.toArgb(), hsl)
        hsl[1] = hsl[1].coerceIn(0.24f, 0.60f)
        // Preserve rich mood-tinted presence on #000000 AMOLED while keeping obsidian strictly darker than standard.
        hsl[2] = if (isAmoled) 0.19f else 0.22f
        val deepMood = Color(ColorUtils.HSLToColor(hsl))
        val effectiveBlend = (if (isAmoled) blendAmount * 0.92f else blendAmount).coerceIn(0f, 1f)
        return lerp(baseObsidian, deepMood, effectiveBlend)
    }

    /**
     * Produces a delicate mood-kissed white highlight for glass lift layers.
     */
    fun resolveHeroMoodSheenTint(
        moodColor: Color,
        blendAmount: Float = 0.18f
    ): Color {
        if (moodColor == Color.Unspecified || blendAmount <= 0f) return Color.White
        return lerp(Color.White, moodColor, blendAmount.coerceIn(0f, 1f))
    }

    @Immutable
    data class HeroMoodSurfacePalette(
        val anchorTint: Color,
        val liftTint: Color,
        val sheenColor: Color,
        val solidSurfaceColor: Color,
        val borderBrush: Brush
    )

    /**
     * Resolves a unified Hero-synced obsidian glass palette shared by the navigation rail,
     * hero category notch, and all glassmorphism dialogs/sheets.
     */
    fun resolveHeroMoodSurfacePalette(
        moodColor: Color,
        isAmoled: Boolean,
        anchorBase: Color = if (isAmoled) Color(0xFF040507) else Color(0xFF090B12),
        fallbackBase: Color = if (isAmoled) Color(0xFF06080C) else Color(0xFF0D1017),
        anchorBlend: Float = 0.58f,
        anchorAlpha: Float = 0.46f,
        liftAlpha: Float = 0.042f,
        solidBlend: Float = 0.50f,
        solidAlpha: Float = 0.86f,
        borderTopAlpha: Float = 0.28f,
        borderMidAlpha: Float = 0.12f,
        borderBottomAlpha: Float = 0.05f
    ): HeroMoodSurfacePalette {
        val anchorTint = resolveHeroMoodObsidianTint(
            moodColor = moodColor,
            baseObsidian = anchorBase,
            isAmoled = isAmoled,
            blendAmount = anchorBlend
        ).copy(alpha = anchorAlpha)
        val liftTint = resolveHeroMoodSheenTint(
            moodColor = moodColor,
            blendAmount = 0.22f
        ).copy(alpha = liftAlpha)
        val sheenColor = resolveHeroMoodSheenTint(
            moodColor = moodColor,
            blendAmount = 0.16f
        )
        val solidSurfaceColor = resolveHeroMoodObsidianTint(
            moodColor = moodColor,
            baseObsidian = fallbackBase,
            isAmoled = isAmoled,
            blendAmount = solidBlend
        ).copy(alpha = solidAlpha)
        val borderBrush = Brush.verticalGradient(
            0.00f to sheenColor.copy(alpha = borderTopAlpha),
            0.45f to Color.White.copy(alpha = borderMidAlpha),
            1.00f to Color.White.copy(alpha = borderBottomAlpha)
        )
        return HeroMoodSurfacePalette(
            anchorTint = anchorTint,
            liftTint = liftTint,
            sheenColor = sheenColor,
            solidSurfaceColor = solidSurfaceColor,
            borderBrush = borderBrush
        )
    }

    /**
     * Resolves the continuous base canvas color for 10-foot TV surfaces:
     * strict #000000 in AMOLED mode, or a softly lifted mood-tinted slate in Ambient Dark mode.
     */
    fun resolveAmbientTvCanvasBase(
        isAmoled: Boolean,
        moodColor: Color = Color.Unspecified
    ): Color {
        if (isAmoled) return Color.Black
        val baseSlate = Color(0xFF10131C)
        if (moodColor == Color.Unspecified) return baseSlate
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(moodColor.toArgb(), hsl)
        hsl[1] = hsl[1].coerceIn(0.24f, 0.54f)
        hsl[2] = 0.24f
        val moodTone = Color(ColorUtils.HSLToColor(hsl))
        return lerp(baseSlate, moodTone, 0.26f)
    }
}

/**
 * Animates the current Hero carousel mood color smoothly as a [State] so callers can read it
 * strictly inside the Draw phase without triggering whole-screen recompositions.
 */
@Composable
fun rememberHeroMoodGlassColorState(
    label: String = "heroMoodGlassColor"
): State<Color> {
    val reduceMotion = LocalReduceMotion.current
    val target = LocalHeroMoodState.current.targetColor
    return animateColorAsState(
        targetValue = target,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 280, easing = LinearOutSlowInEasing),
        label = label
    )
}

/**
 * Animates the current Hero carousel mood color smoothly (zero extra extraction compute).
 */
@Composable
fun rememberHeroMoodGlassColor(
    label: String = "heroMoodGlassColor"
): Color = rememberHeroMoodGlassColorState(label = label).value

/**
 * Applies the unified Hero-synced obsidian frosted glass surface, top-lit diffuse sheen,
 * inner refraction bevel, and top specular catchlight streak.
 *
 * Keeps in-window Haze blur scaled to 0.35x (`HazeInputScale.Fixed(0.35f)`) when [blurRadius] >= 7.dp
 * to preserve GPU headroom, and falls back to the mood-lit optical obsidian depth gradient on low-end
 * devices or when [hazeState] is null.
 */
fun Modifier.heroMoodGlassSurface(
    shape: Shape,
    moodColor: Color,
    isAmoled: Boolean,
    hazeState: HazeState? = null,
    blurRadius: Dp = GlassDefaults.BlurRadius,
    borderWidth: Dp = 0.75.dp,
    topLightAlpha: Float = 0.10f,
    catchlightAlpha: Float = 0.36f,
    solidAlpha: Float = 0.86f,
    anchorAlpha: Float? = null,
    liftAlpha: Float? = null,
    inputScale: HazeInputScale? = null,
    useWindowBlurTranslucentFill: Boolean = false
): Modifier {
    // Native Material-style solid surface: no Haze sampling, blur, gradients, or glass bevel passes.
    val surface = if (isAmoled) Color(0xFF101014) else Color(0xFF19191F)
    return this
        .clip(shape)
        .background(surface)
        .border(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.07f),
            shape = shape
        )
}
/**
 * Enables native API 31+ behind-window blur on separate Android Dialog windows cleanly.
 */
@Composable
fun ApplyDialogWindowBlur(
    enabled: Boolean = true,
    blurRadiusPx: Int = 45
) {
    val isLowEndDevice = LocalLowEndDevice.current
    if (!enabled || isLowEndDevice || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val view = LocalView.current
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window
            ?: generateSequence(view.parent) { it.parent }
                .filterIsInstance<DialogWindowProvider>()
                .firstOrNull()?.window
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.setDimAmount(0f)
            val lp = window.attributes
            if (lp.blurBehindRadius != blurRadiusPx) {
                lp.blurBehindRadius = blurRadiusPx
                window.attributes = lp
            }
        }
    }
}

private class AmbientTvCanvasPainterState {
    var cachedSize: Size = Size.Zero
    var cachedTint: Color = Color.Unspecified
    var hasInitialized: Boolean = false
    var baseCanvas: Color = Color.Black
    var plumeTopRight: Brush? = null
    var plumeMidTransition: Brush? = null
    var plumeBottomLeft: Brush? = null
    var plumeBottomRight: Brush? = null

    fun resolve(size: Size, accentTint: Color) {
        if (hasInitialized && size == cachedSize && accentTint == cachedTint) return
        cachedSize = size
        cachedTint = accentTint
        hasInitialized = true

        val primaryIndigo = if (accentTint != Color.Unspecified) {
            lerp(Color(0xFF262D4A), accentTint, 0.46f)
        } else {
            Color(0xFF262D4A)
        }
        val secondaryRose = if (accentTint != Color.Unspecified) {
            lerp(Color(0xFF4A2635), accentTint, 0.36f)
        } else {
            Color(0xFF4A2635)
        }
        val tertiaryTeal = if (accentTint != Color.Unspecified) {
            lerp(Color(0xFF1E3A3A), accentTint, 0.38f)
        } else {
            Color(0xFF1E3A3A)
        }
        baseCanvas = GlassDefaults.resolveAmbientTvCanvasBase(
            isAmoled = false,
            moodColor = accentTint
        )

        val maxDim = maxOf(size.width, size.height).coerceAtLeast(1f)
        plumeTopRight = Brush.radialGradient(
            0.00f to primaryIndigo.copy(alpha = 0.24f),
            0.26f to primaryIndigo.copy(alpha = 0.14f),
            0.55f to primaryIndigo.copy(alpha = 0.055f),
            0.80f to primaryIndigo.copy(alpha = 0.015f),
            1.00f to Color.Transparent,
            center = Offset(size.width * 0.78f, size.height * 0.18f),
            radius = maxDim * 0.78f
        )
        plumeMidTransition = Brush.radialGradient(
            0.00f to primaryIndigo.copy(alpha = 0.18f),
            0.28f to primaryIndigo.copy(alpha = 0.11f),
            0.56f to primaryIndigo.copy(alpha = 0.045f),
            0.82f to primaryIndigo.copy(alpha = 0.012f),
            1.00f to Color.Transparent,
            center = Offset(size.width * 0.34f, size.height * 0.48f),
            radius = maxDim * 0.72f
        )
        plumeBottomLeft = Brush.radialGradient(
            0.00f to secondaryRose.copy(alpha = 0.18f),
            0.28f to secondaryRose.copy(alpha = 0.10f),
            0.56f to secondaryRose.copy(alpha = 0.04f),
            0.82f to secondaryRose.copy(alpha = 0.01f),
            1.00f to Color.Transparent,
            center = Offset(size.width * 0.16f, size.height * 0.84f),
            radius = maxDim * 0.68f
        )
        plumeBottomRight = Brush.radialGradient(
            0.00f to tertiaryTeal.copy(alpha = 0.16f),
            0.30f to tertiaryTeal.copy(alpha = 0.08f),
            0.58f to tertiaryTeal.copy(alpha = 0.03f),
            0.82f to tertiaryTeal.copy(alpha = 0.008f),
            1.00f to Color.Transparent,
            center = Offset(size.width * 0.88f, size.height * 0.86f),
            radius = maxDim * 0.62f
        )
    }
}

/**
 * Draw-phase-only TV display canvas:
 * - AMOLED: Strict #000000 pure black with zero ambient plumes.
 * - Non-AMOLED: Mood-lifted dark canvas sculpted with full-resolution native GPU 5-stop radial
 *   chiaroscuro lighting cached per (size, tint) so tint animations never trigger recomposition.
 */
fun Modifier.euthopiarAmbientTvCanvas(
    isAmoled: Boolean,
    accentTintProvider: () -> Color
): Modifier = this.drawWithCache {
    val holder = AmbientTvCanvasPainterState()
    onDrawBehind {
        if (isAmoled) {
            drawRect(Color.Black)
        } else {
            holder.resolve(size = size, accentTint = accentTintProvider())
            drawRect(holder.baseCanvas)
            holder.plumeTopRight?.let { drawRect(it) }
            holder.plumeMidTransition?.let { drawRect(it) }
            holder.plumeBottomLeft?.let { drawRect(it) }
            holder.plumeBottomRight?.let { drawRect(it) }
        }
    }
}

/**
 * Unified TV display canvas:
 * - AMOLED: Strict #000000 pure black with zero ambient plumes.
 * - Non-AMOLED: Mood-lifted dark canvas sculpted with smooth 5-stop uneven radial chiaroscuro lighting.
 */
@Composable
fun Modifier.euthopiarAmbientTvCanvas(
    isAmoled: Boolean = LocalAmoledMode.current,
    accentTint: Color = Color.Unspecified
): Modifier = this.euthopiarAmbientTvCanvas(
    isAmoled = isAmoled,
    accentTintProvider = { accentTint }
)

/**
 * Applies a multi-pass asymmetric atmospheric fade to TV hero artwork/trailer layers:
 * uses an offscreen gradual vertical S-curve combined with a left editorial legibility feather
 * and three wide staggered radial cutouts so the artwork melts organically into the underlying
 * ambient canvas without harsh horizontal cutoff lines.
 */
fun Modifier.tvUnevenHeroFeather(
    heroMoodColor: Color,
    baseBg: Color,
    isAmoled: Boolean
): Modifier = this
    .graphicsLayer {
        compositingStrategy = CompositingStrategy.Offscreen
    }
    .drawWithCache {
        val verticalMask = Brush.verticalGradient(
            0.00f to Color.Black,
            0.26f to Color.Black,
            0.42f to Color(0xE6000000),
            0.56f to Color(0xB8000000),
            0.69f to Color(0x75000000),
            0.80f to Color(0x33000000),
            0.89f to Color(0x0D000000),
            0.96f to Color.Transparent,
            1.00f to Color.Transparent
        )
        val leftLegibilityFeather = Brush.horizontalGradient(
            0.00f to Color(0x48000000),
            0.24f to Color(0x22000000),
            0.50f to Color.Transparent
        )
        val leftPocket = Brush.radialGradient(
            0.00f to Color(0xBA000000),
            0.46f to Color(0x66000000),
            0.78f to Color(0x1E000000),
            1.00f to Color.Transparent,
            center = Offset(size.width * 0.16f, size.height * 0.76f),
            radius = (size.width * 0.50f).coerceAtLeast(1f)
        )
        val midWave = Brush.radialGradient(
            0.00f to Color(0x7A000000),
            0.54f to Color(0x33000000),
            1.00f to Color.Transparent,
            center = Offset(size.width * 0.52f, size.height * 0.92f),
            radius = (size.width * 0.42f).coerceAtLeast(1f)
        )
        val rightTail = Brush.radialGradient(
            0.00f to Color(0x88000000),
            0.52f to Color(0x36000000),
            1.00f to Color.Transparent,
            center = Offset(size.width * 0.88f, size.height * 0.84f),
            radius = (size.width * 0.38f).coerceAtLeast(1f)
        )
        val mistBrush = if (!isAmoled) {
            val mistColor = lerp(baseBg, heroMoodColor, 0.30f)
            Brush.radialGradient(
                0.00f to mistColor.copy(alpha = 0.16f),
                0.52f to mistColor.copy(alpha = 0.07f),
                1.00f to Color.Transparent,
                center = Offset(size.width * 0.22f, size.height * 0.86f),
                radius = (size.width * 0.46f).coerceAtLeast(1f)
            )
        } else {
            null
        }
        onDrawWithContent {
            drawContent()
            drawRect(brush = verticalMask, blendMode = BlendMode.DstIn)
            drawRect(brush = leftLegibilityFeather, blendMode = BlendMode.DstOut)
            drawRect(brush = leftPocket, blendMode = BlendMode.DstOut)
            drawRect(brush = midWave, blendMode = BlendMode.DstOut)
            drawRect(brush = rightTail, blendMode = BlendMode.DstOut)
            if (mistBrush != null) {
                drawRect(brush = mistBrush)
            }
        }
    }
