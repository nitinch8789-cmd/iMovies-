package com.euthopiar.ui.theme

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.euthopiar.data.preferences.PreferencesRepository
import kotlinx.coroutines.flow.flowOf

val LocalLowEndDevice = compositionLocalOf { false }

private fun readSystemReduceMotion(context: Context): Boolean = try {
    val durationScale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    val transitionScale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.TRANSITION_ANIMATION_SCALE,
        1f
    )
    durationScale == 0f || transitionScale == 0f
} catch (_: Exception) {
    false
}

private val DarkColorScheme = darkColorScheme(
    primary = TextPrimary,
    onPrimary = Background,
    primaryContainer = SurfaceHigh,
    onPrimaryContainer = TextPrimary,
    secondary = TextPrimary,
    onSecondary = Background,
    secondaryContainer = SurfaceLow,
    onSecondaryContainer = TextPrimary,
    tertiary = Accent,
    background = Background,
    onBackground = TextPrimary,
    surface = SurfaceLow,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMid,
    onSurfaceVariant = TextSecondary,
    outline = Outline,
    error = Error
)

fun androidx.compose.material3.ColorScheme.toAmoled(): androidx.compose.material3.ColorScheme {
    return this.copy(
        background = androidx.compose.ui.graphics.Color.Black,
        surface = androidx.compose.ui.graphics.Color.Black,
        surfaceVariant = androidx.compose.ui.graphics.Color(0xFF0A0A0A),
        primaryContainer = androidx.compose.ui.graphics.Color(0xFF0A0A0C),
        secondaryContainer = androidx.compose.ui.graphics.Color(0xFF050507)
    )
}

@Composable
fun rememberReduceMotion(): Boolean = LocalReduceMotion.current

@Composable
fun EuthopiarTheme(
    amoled: Boolean? = null,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val context = LocalContext.current

    val userReduceMotion by remember(context) {
        try {
            PreferencesRepository.getInstance(context.applicationContext).reduceMotion
        } catch (_: Exception) {
            flowOf(false)
        }
    }.collectAsState(initial = false)

    var systemReduceMotion by remember(context) {
        mutableStateOf(readSystemReduceMotion(context))
    }

    DisposableEffect(context) {
        systemReduceMotion = readSystemReduceMotion(context)
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                systemReduceMotion = readSystemReduceMotion(context)
            }

            override fun onChange(selfChange: Boolean, uri: Uri?) {
                systemReduceMotion = readSystemReduceMotion(context)
            }
        }
        try {
            val animatorUri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
            val transitionUri = Settings.Global.getUriFor(Settings.Global.TRANSITION_ANIMATION_SCALE)
            if (animatorUri != null) {
                resolver.registerContentObserver(animatorUri, false, observer)
            }
            if (transitionUri != null) {
                resolver.registerContentObserver(transitionUri, false, observer)
            }
        } catch (_: Exception) {
        }
        onDispose {
            try {
                resolver.unregisterContentObserver(observer)
            } catch (_: Exception) {
            }
        }
    }

    // Material performance profile: force solid-surface fallbacks and skip Haze/blur effects.
    // This is a rendering mode flag consumed by existing UI components, not a hardware claim.
    val isLowEndDevice = true

    val reduceMotion = userReduceMotion || systemReduceMotion

    val preferenceAmoled by remember(context) {
        try {
            PreferencesRepository.getInstance(context.applicationContext).amoledMode
        } catch (_: Exception) {
            flowOf(true)
        }
    }.collectAsState(initial = true)

    val isAmoled = amoled ?: preferenceAmoled
    val colorScheme = if (isAmoled) DarkColorScheme.toAmoled() else DarkColorScheme

    val surfaces = remember(isAmoled) {
        if (isAmoled) {
            AppSurfaces(
                scrim = androidx.compose.ui.graphics.Color(0xCC000000),
                glassTint = androidx.compose.ui.graphics.Color(0xFA000000),
                outline = androidx.compose.ui.graphics.Color(0x33FFFFFF),
                isAmoled = true
            )
        } else {
            AppSurfaces(
                scrim = OverlayScrim,
                glassTint = GlassSurfaceNavbar,
                outline = Outline,
                isAmoled = false
            )
        }
    }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = false
                insetsController.isAppearanceLightNavigationBars = false
            }
        }
    }

    val windowDimensions = rememberWindowDimensions()

    CompositionLocalProvider(
        LocalReduceMotion provides reduceMotion,
        LocalAmoledMode provides isAmoled,
        LocalAppSurfaces provides surfaces,
        LocalLowEndDevice provides isLowEndDevice
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AdaptiveTypography.getTypography(windowDimensions.isTV),
            shapes = AppShapes,
            content = content
        )
    }
}
