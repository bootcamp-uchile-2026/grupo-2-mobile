package cl.uchile.dcc.mobile.ecotienda.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import cl.uchile.dcc.mobile.ecotienda.R

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
)

val RecoletaFontFamily = FontFamily(
    Font(R.font.recoleta_black, FontWeight.Black),
)

private fun recoletaStyle(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit = 0.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
) = TextStyle(
    fontFamily = RecoletaFontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
)

private fun poppinsStyle(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    letterSpacing: TextUnit = 0.sp,
) = TextStyle(
    fontFamily = PoppinsFontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
)

val DisplayLargeStyle = recoletaStyle(44.sp, 52.sp, (-0.88).sp)
val DisplayMediumStyle = recoletaStyle(36.sp, 44.sp, (-0.54).sp)

val HeadingH1Style = recoletaStyle(32.sp, 40.sp, (-0.32).sp)
val HeadingH2Style = recoletaStyle(28.sp, 36.sp, (-0.14).sp)
val HeadingH3Style = recoletaStyle(24.sp, 32.sp, (-0.12).sp)
val HeadingH4Style = recoletaStyle(20.sp, 28.sp, fontWeight = FontWeight.Medium)
val HeadingH5Style = recoletaStyle(18.sp, 26.sp, fontWeight = FontWeight.Medium)

val BodyLargeStyle = poppinsStyle(18.sp, 28.sp)
val BodyMediumStyle = poppinsStyle(16.sp, 24.sp)
val BodySmallStyle = poppinsStyle(14.sp, 22.sp)

val LabelLargeStyle = poppinsStyle(16.sp, 24.sp, FontWeight.Medium)
val LabelMediumStyle = poppinsStyle(14.sp, 20.sp, FontWeight.Medium)
val LabelSmallStyle = poppinsStyle(12.sp, 16.sp, FontWeight.Medium, 0.12.sp)

val ButtonLargeStyle = poppinsStyle(16.sp, 24.sp, FontWeight.SemiBold, 0.08.sp)
val ButtonMediumStyle = poppinsStyle(14.sp, 20.sp, FontWeight.SemiBold, 0.07.sp)
val ButtonSmallStyle = poppinsStyle(12.sp, 16.sp, FontWeight.SemiBold, 0.12.sp)

val LinkMediumStyle = poppinsStyle(16.sp, 24.sp, FontWeight.Medium)
val LinkSmallStyle = poppinsStyle(14.sp, 22.sp, FontWeight.Medium)

val PriceLargeStyle = poppinsStyle(24.sp, 32.sp, FontWeight.SemiBold)
val PriceMediumStyle = poppinsStyle(18.sp, 24.sp, FontWeight.SemiBold)
val PriceSmallStyle = poppinsStyle(14.sp, 20.sp, FontWeight.SemiBold)
val PriceOldStyle = poppinsStyle(14.sp, 20.sp)

val CaptionStyle = poppinsStyle(12.sp, 18.sp, letterSpacing = 0.12.sp)
val OverlineStyle = poppinsStyle(12.sp, 16.sp, FontWeight.SemiBold, 0.96.sp)

val CustomBrandTitleStyle = HeadingH1Style
val CustomBrandParagraph = BodyMediumStyle

val Typography = Typography(
    displayLarge = DisplayLargeStyle,
    displayMedium = DisplayMediumStyle,
    displaySmall = HeadingH1Style,
    headlineLarge = HeadingH1Style,
    headlineMedium = HeadingH2Style,
    headlineSmall = HeadingH3Style,
    titleLarge = HeadingH4Style,
    titleMedium = HeadingH5Style,
    titleSmall = LabelLargeStyle,
    bodyLarge = BodyLargeStyle,
    bodyMedium = BodyMediumStyle,
    bodySmall = BodySmallStyle,
    labelLarge = ButtonLargeStyle,
    labelMedium = LabelMediumStyle,
    labelSmall = LabelSmallStyle,
)
