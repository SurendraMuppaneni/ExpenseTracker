package uk.ac.tees.mad.s3517430.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Color definitions
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Custom colors
val PrimaryGreen = Color(0xFF2E7D32)
val PrimaryGreenDark = Color(0xFF1B5E20)
val SecondaryOrange = Color(0xFFFF6F00)
val SecondaryOrangeDark = Color(0xFFE65100)
val BackgroundLight = Color(0xFFF5F5F5)
val BackgroundDark = Color(0xFF121212)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF1E1E1E)
val ErrorRed = Color(0xFFD32F2F)
val SuccessGreen = Color(0xFF388E3C)
val WarningOrange = Color(0xFFF57C00)
val InfoBlue = Color(0xFF1976D2)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGreenDark,
    secondary = SecondaryOrangeDark,
    tertiary = Pink80,
    background = BackgroundDark,
    surface = SurfaceDark,
    error = ErrorRed,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFE0E0E0),
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    secondary = SecondaryOrange,
    tertiary = Pink40,
    background = BackgroundLight,
    surface = SurfaceLight,
    error = ErrorRed,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    onError = Color.White
)

@Composable
fun ExpenseTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Additional color extensions
val ColorScheme.success: Color
    @Composable
    get() = SuccessGreen

val ColorScheme.warning: Color
    @Composable
    get() = WarningOrange

val ColorScheme.info: Color
    @Composable
    get() = InfoBlue

// Category colors
object CategoryColors {
    val Food = Color(0xFFFF9800)
    val Transport = Color(0xFF2196F3)
    val Shopping = Color(0xFFE91E63)
    val Entertainment = Color(0xFF9C27B0)
    val Bills = Color(0xFF795548)
    val Healthcare = Color(0xFF4CAF50)
    val Education = Color(0xFF3F51B5)
    val Travel = Color(0xFF00BCD4)
    val Personal = Color(0xFFFF5722)
    val Housing = Color(0xFF607D8B)
    val Insurance = Color(0xFF009688)
    val Savings = Color(0xFF8BC34A)
    val Investment = Color(0xFFCDDC39)
    val Gifts = Color(0xFFFFC107)
    val Other = Color(0xFF9E9E9E)
}
