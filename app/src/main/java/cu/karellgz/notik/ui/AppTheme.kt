package cu.karellgz.notik.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val Primary = Color(0xFFB33F1E)
val Secondary = Color(0xFF8A2F18)
val Tertiary = Color(0xFFFF8A65)
val Type = Typography()

private val LightColorScheme =
    lightColorScheme(primary = Primary, secondary = Secondary, tertiary = Tertiary)
private val DarkColorScheme =
    darkColorScheme(primary = Primary, secondary = Secondary, tertiary = Tertiary)

@Composable
fun AppTheme(
    dark: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val ctx = LocalContext.current

    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> if (dark) dynamicDarkColorScheme(
            ctx
        ) else dynamicLightColorScheme(ctx)

        dark -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(colorScheme = colors, typography = Type, content = content)
}