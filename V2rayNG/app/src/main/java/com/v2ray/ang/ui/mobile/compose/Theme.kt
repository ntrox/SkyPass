package com.v2ray.ang.ui.mobile.compose

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.AppNotificationManager
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private val LightColor = lightColorScheme(
    primary = Color(0xFF265993), onPrimary = Color.White,
    primaryContainer = Color(0xFFD5E4FF), onPrimaryContainer = Color(0xFF073463),
    secondary = Color(0xFF485F78), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1E4FF), onSecondaryContainer = Color(0xFF20384F),
    tertiary = Color(0xFF126C65), onTertiary = Color.White,
    tertiaryContainer = Color(0xFF9FF2E5), onTertiaryContainer = Color(0xFF005048),
    background = Color(0xFFF8F9FF), surface = Color(0xFFF8F9FF),
    onBackground = Color(0xFF171C23), onSurface = Color(0xFF171C23),
    onSurfaceVariant = Color(0xFF414852), outlineVariant = Color(0xFFC2C7D1),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF0F3FA),
    surfaceContainer = Color(0xFFEAEFF7), surfaceContainerHigh = Color(0xFFE4E9F1),
    surfaceContainerHighest = Color(0xFFDEE3EB), surfaceTint = Color(0xFF265993),
)

private val DarkColor = darkColorScheme(
    primary = Color(0xFFA4C9FF), onPrimary = Color(0xFF00315F),
    primaryContainer = Color(0xFF104479), onPrimaryContainer = Color(0xFFD5E4FF),
    secondary = Color(0xFFAFC8E4), onSecondary = Color(0xFF19324A),
    secondaryContainer = Color(0xFF304961), onSecondaryContainer = Color(0xFFD1E4FF),
    tertiary = Color(0xFF83D5C9), onTertiary = Color(0xFF003732),
    tertiaryContainer = Color(0xFF00504A), onTertiaryContainer = Color(0xFF9FF2E5),
    background = Color(0xFF10141A), surface = Color(0xFF10141A),
    onBackground = Color(0xFFDEE3EB), onSurface = Color(0xFFDEE3EB),
    onSurfaceVariant = Color(0xFFC2C7D1), outlineVariant = Color(0xFF414852),
    surfaceContainerLowest = Color(0xFF0B0F15), surfaceContainerLow = Color(0xFF181C22),
    surfaceContainer = Color(0xFF1C2027), surfaceContainerHigh = Color(0xFF272B32),
    surfaceContainerHighest = Color(0xFF32363D), surfaceTint = Color(0xFFA4C9FF),
)

val colorPing: Color @Composable get() = MaterialTheme.colorScheme.tertiary
val colorPingRed: Color @Composable get() = MaterialTheme.colorScheme.error
val colorConfigType: Color @Composable get() = MaterialTheme.colorScheme.secondary

// Fixed TV accents kept from upstream; the mobile screens take their colors from the scheme.
val colorFabActive = Color(0xFFf97910)
val colorFabInactiveLight = Color(0xFF9C9C9C)
val colorFabInactiveDark = Color(0xFF646464)
val dividerColorLight = Color(0xFFE0E0E0)
val dividerColorDark = Color(0xFF424242)

object ThemeManager {
    private val _themeMode = MutableStateFlow(
        MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _dynamicColorEnabled = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, true)
    )
    val dynamicColorEnabled: StateFlow<Boolean> = _dynamicColorEnabled.asStateFlow()

    fun setThemeMode(mode: String) {
        MmkvManager.encodeSettings(AppConfig.PREF_UI_MODE_NIGHT, mode)
        _themeMode.value = mode
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_DYNAMIC_COLOR, enabled)
        _dynamicColorEnabled.value = enabled
    }

    fun refresh() {
        _themeMode.value =
            MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
        _dynamicColorEnabled.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, true)
    }
}

@Composable
fun resolveDarkTheme(): Boolean {
    val mode by ThemeManager.themeMode.collectAsState()
    return when (mode) {
        "1" -> false
        "2" -> true
        else -> isSystemInDarkTheme()
    }
}

val LocalDarkTheme = compositionLocalOf { false }

@Composable
fun AppTheme(
    darkTheme: Boolean = resolveDarkTheme(),
    content: @Composable () -> Unit
) {
    val dynamicColor by ThemeManager.dynamicColorEnabled.collectAsState()
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColor
        else -> LightColor
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalAppNotification provides AppNotificationManager
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AppNotificationBridge()
                content()
            }
        }
    }
}
