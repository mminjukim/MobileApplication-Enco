package ddwu.com.mobile.enco.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EncoDarkColorScheme = darkColorScheme(
    primary = EncoColors.Primary,
    onPrimary = EncoColors.OnPrimary,
    secondary = EncoColors.Accent,
    onSecondary = EncoColors.OnAccent,
    tertiary = EncoColors.TextHighlight,
    onTertiary = EncoColors.OnPrimary,
    background = EncoColors.Background,
    onBackground = EncoColors.TextPrimary,
    surface = EncoColors.Surface,
    onSurface = EncoColors.TextPrimary,
    surfaceVariant = EncoColors.Surface,
    onSurfaceVariant = EncoColors.TextSecondary,
    outline = EncoColors.Divider,
    outlineVariant = EncoColors.Divider,
    error = EncoColors.Error,
    onError = EncoColors.OnAccent,
    surfaceTint = Color.Transparent
)

private val EncoShapes = Shapes(
    extraSmall = RoundedCornerShape(EncoRadius.None),
    small = RoundedCornerShape(EncoRadius.Sm),
    medium = RoundedCornerShape(EncoRadius.Md),
    large = RoundedCornerShape(EncoRadius.Md),
    extraLarge = RoundedCornerShape(EncoRadius.Md)
)

@Composable
fun EncoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EncoDarkColorScheme,
        typography = EncoTypography,
        shapes = EncoShapes,
        content = content
    )
}
