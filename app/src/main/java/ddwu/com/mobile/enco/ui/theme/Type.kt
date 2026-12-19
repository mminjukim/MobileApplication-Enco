package ddwu.com.mobile.enco.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ddwu.com.mobile.enco.R

val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold)
)

object EncoType {
    private val Base = TextStyle(
        fontFamily = Pretendard
    )
    val Display = Base.copy(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.0).sp
    )
    val Title = Base.copy(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.7).sp
    )
    val Headline = Base.copy(
        fontSize = 20.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp
    )
    val Body = Base.copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.4).sp
    )
    val BodyStrong = Base.copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.4).sp
    )
    val BodySmall = Base.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.4).sp
    )
    val Label = Base.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp
    )
    val Caption = Base.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.2).sp
    )
}

val EncoTypography = Typography(
    displayLarge = EncoType.Display,
    displayMedium = EncoType.Display,
    displaySmall = EncoType.Display,
    headlineLarge = EncoType.Display,
    headlineMedium = EncoType.Title,
    headlineSmall = EncoType.Title,
    titleLarge = EncoType.Headline,
    titleMedium = EncoType.BodyStrong,
    bodyLarge = EncoType.Body,
    bodyMedium = EncoType.BodySmall,
    bodySmall = EncoType.Caption,
    labelLarge = EncoType.BodyStrong,
    labelMedium = EncoType.Label,
    labelSmall = EncoType.Label,
)
