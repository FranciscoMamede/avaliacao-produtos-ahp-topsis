package br.ufu.facom.decideplus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Paleta Decide+ — verde floresta com neutros esverdeados. */
object DecideColors {
    val Background = Color(0xFFF5F7F5)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFEDF2EF)
    val Border = Color(0xFFE1E7E3)
    val Track = Color(0xFFD9DCDA)

    val Primary = Color(0xFF2E5E50)
    val PrimaryDark = Color(0xFF1F443A)
    val PrimaryContainer = Color(0xFFD6EAE1)
    val OnPrimaryContainer = Color(0xFF1F443A)

    val TextPrimary = Color(0xFF181C1A)
    val TextSecondary = Color(0xFF66706B)
    val TextMuted = Color(0xFF8C9590)

    val Disabled = Color(0xFFDCE3DF)
    val OnDisabled = Color(0xFF9BA59F)

    val Error = Color(0xFFA9343B)
    val ErrorContainer = Color(0xFFFBE8E9)
    val ErrorBorder = Color(0xFFF0C4C7)

    val Success = Color(0xFF2E7D57)
    val SuccessContainer = Color(0xFFE2F2E8)

    val Gold = Color(0xFF8A6512)
    val GoldContainer = Color(0xFFFBEFC8)
    val GoldBright = Color(0xFFF4D27A)

    val Cost = Color(0xFFB4532A)
    val CostContainer = Color(0xFFFBE7DC)

    // Ícones das categorias
    val BlueContainer = Color(0xFFDDEBFB)
    val Blue = Color(0xFF3A6EB0)
    val PurpleContainer = Color(0xFFEDE4FA)
    val Purple = Color(0xFF7A4FC0)
    val GreenContainer = Color(0xFFDCEFE3)
    val Green = Color(0xFF2F6B4E)
    val OrangeContainer = Color(0xFFFBE4D7)
    val Orange = Color(0xFFC2562E)

    /** Cores para séries de produtos nos gráficos. */
    val Series = listOf(
        Color(0xFF2E5E50), Color(0xFF6FA58F), Color(0xFFD9A441), Color(0xFF7A8FB8),
        Color(0xFFB86B5A), Color(0xFF9A7FC0)
    )
}

private val ColorScheme = lightColorScheme(
    primary = DecideColors.Primary,
    onPrimary = Color.White,
    primaryContainer = DecideColors.PrimaryContainer,
    onPrimaryContainer = DecideColors.OnPrimaryContainer,
    secondary = DecideColors.Primary,
    background = DecideColors.Background,
    onBackground = DecideColors.TextPrimary,
    surface = DecideColors.Surface,
    onSurface = DecideColors.TextPrimary,
    surfaceVariant = DecideColors.SurfaceMuted,
    onSurfaceVariant = DecideColors.TextSecondary,
    outline = DecideColors.Border,
    outlineVariant = DecideColors.Border,
    error = DecideColors.Error,
    errorContainer = DecideColors.ErrorContainer
)

private val Sans = FontFamily.SansSerif

private val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.8).sp),
    headlineSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 1.2.sp)
)

@Composable
fun DecidePlusTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, typography = AppTypography, content = content)
}
