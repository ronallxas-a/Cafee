package com.kopiaiyee.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Palet warna selaras dengan pembaruan Web Kopi A/I (public/css/tokens.css) dan terverifikasi WCAG 2.2 AA:
// - Customer / Menu: Purr'Coffee (krem hangat, karamel AA #AD541A, cokelat sangrai) di atas background doodle kopi
// - Dashboard Admin & Supervisor: Quantro (frame luar charcoal gelap, kanvas membulat terang/gelap, aksen amber)
internal val PurrCaramel = Color(0xFFAD541A)      // 5.17:1 pada putih & teks putih (WCAG AA)
internal val PurrCaramelGlow = Color(0xFFC86A28)  // Highlight dekoratif & gradien hangat
internal val PurrCaramelSoft = Color(0xFFFDEBD9)
internal val PurrBrown = Color(0xFF8B5733)        // 5.98:1 dengan teks putih
internal val PurrBrownDeep = Color(0xFF6E4223)    // 8.51:1 dengan teks putih

internal val QuantroFrame = Color(0xFF131417)
internal val QuantroFrameSurface = Color(0xFF1D1F24)
internal val QuantroFrameBorder = Color(0xFF2A2D35)
internal val QuantroAmber = Color(0xFFF59E0B)
internal val QuantroAmberLight = Color(0xFFFBBF24)
internal val QuantroLightCanvas = Color(0xFFF6F7F9)
internal val QuantroLightLine = Color(0xFFE6E8EE)
internal val QuantroDarkCanvas = Color(0xFF16181D)
internal val QuantroDarkCard = Color(0xFF1E2128)
internal val QuantroDarkField = Color(0xFF252932)
internal val QuantroDarkLine = Color(0xFF2E333E)

internal val EspressoCanvas = Color(0xFF16181D)
internal val EspressoBar = Color(0xFF131417)
internal val EspressoCard = Color(0xFF1E2128)
internal val EspressoCardAlt = Color(0xFF252932)
internal val EspressoBorder = Color(0xFF2E333E)

internal val CoffeeDark = Color(0xFF241911)
internal val CoffeeBrown = Color(0xFF8B5733)
internal val CoffeeCaramel = PurrCaramel
internal val RoastGold = Color(0xFFF59E0B)
internal val CoffeePeach = Color(0xFFF4D2B0)
internal val CoffeeCream = Color(0xFFF9EFE3)
internal val CoffeeSand = Color(0xFFF4E6D6)
internal val CoffeeCanvas = Color(0xFFF6E9D9)
internal val CoffeePaper = Color(0xFFFFFBF6)
internal val CoffeeCardBorder = Color(0xFFEADACA)
internal val CoffeeInk = Color(0xFF241911)
internal val MutedText = Color(0xFF5E4B3E)        // 7.24:1 pada CoffeeCream, selaras --kopi-muted-700
internal val MutedTextDark = Color(0xFF9CA3B2)
internal val CoffeeOutline = Color(0xFFD8C2AC)

internal val CoffeeGreen = Color(0xFF166534)
internal val CoffeeGreenSoft = Color(0xFFDCFCE7)
internal val CoffeeGreenDarkBg = Color(0xFF173524)
internal val CoffeeGreenLight = Color(0xFF86EFAC)

internal val CoffeeOrange = Color(0xFF92400E)
internal val CoffeeOrangeSoft = Color(0xFFFEF3C7)
internal val CoffeeOrangeDarkBg = Color(0xFF3E2D13)
internal val CoffeeOrangeLight = Color(0xFFFCD34D)

internal val CoffeeRed = Color(0xFF991B1B)
internal val CoffeeRedSoft = Color(0xFFFEE2E2)
internal val CoffeeRedDarkBg = Color(0xFF3E1C1E)
internal val CoffeeRedLight = Color(0xFFFCA5A5)

internal val CoffeeInfo = Color(0xFF1E40AF)
internal val CoffeeInfoSoft = Color(0xFFDBEAFE)
internal val CoffeeInfoDarkBg = Color(0xFF1B2B45)
internal val CoffeeInfoLight = Color(0xFF93C5FD)

internal val CoffeeDisplayFont = FontFamily.Serif
internal val CoffeeBodyFont = FontFamily.SansSerif

internal object CoffeeSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 24.dp
    val TouchMin = 48.dp
}

internal fun wcagContrastRatio(foreground: Color, background: Color): Double {
    fun linearize(channel: Float): Double {
        val c = channel.toDouble()
        return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
    }
    fun relativeLuminance(color: Color): Double =
        0.2126 * linearize(color.red) + 0.7152 * linearize(color.green) + 0.0722 * linearize(color.blue)
    val l1 = relativeLuminance(foreground)
    val l2 = relativeLuminance(background)
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

internal val CoffeeTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = CoffeeDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = CoffeeDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = CoffeeDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = CoffeeDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = CoffeeBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = CoffeeBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = CoffeeBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = CoffeeBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = CoffeeBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = CoffeeBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = CoffeeBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = CoffeeBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

internal data class CoffeePalette(
    val isDark: Boolean,
    val canvas: Color,
    val headerBg: Color,
    val card: Color,
    val cardAlt: Color,
    val cardHighlight: Color,
    val cardBorder: Color,
    val ink: Color,
    val inkSecondary: Color,
    val muted: Color,
    val accent: Color,
    val ctaBg: Color,
    val ctaText: Color,
    val inputBg: Color,
    val inputBorder: Color,
    val divider: Color,
    val navBg: Color,
    val navIndicator: Color,
    val navSelected: Color,
    val navUnselected: Color,
    val successBg: Color,
    val successText: Color,
    val warningBg: Color,
    val warningText: Color,
    val dangerBg: Color,
    val dangerText: Color,
    val chartSales: Color,
    val chartHpp: Color,
    val chartExpense: Color,
    val chartGrid: Color
)

internal val WarmCreamPalette = CoffeePalette(
    isDark = false,
    canvas = CoffeeCanvas,
    headerBg = Color(0xFFFFF9F2),
    card = Color.White,
    cardAlt = CoffeePaper,
    cardHighlight = CoffeeCream,
    cardBorder = CoffeeCardBorder,
    ink = CoffeeInk,
    inkSecondary = PurrBrownDeep,
    muted = MutedText,
    accent = PurrCaramel,
    ctaBg = PurrBrown,
    ctaText = Color.White,
    inputBg = Color.White,
    inputBorder = CoffeeCardBorder,
    divider = CoffeeCardBorder,
    navBg = Color(0xFFFFF9F2),
    navIndicator = PurrCaramelSoft,
    navSelected = PurrBrownDeep,
    navUnselected = MutedText,
    successBg = CoffeeGreenSoft,
    successText = CoffeeGreen,
    warningBg = CoffeeOrangeSoft,
    warningText = CoffeeOrange,
    dangerBg = CoffeeRedSoft,
    dangerText = CoffeeRed,
    chartSales = Color(0xFFE68A00),
    chartHpp = Color(0xFF0284C7),
    chartExpense = Color(0xFFC026D3),
    chartGrid = CoffeeCardBorder
)

internal val QuantroLightPalette = CoffeePalette(
    isDark = false,
    canvas = QuantroLightCanvas,
    headerBg = QuantroFrame,
    card = Color.White,
    cardAlt = Color(0xFFF9FAFB),
    cardHighlight = Color(0xFFFEF3C7),
    cardBorder = QuantroLightLine,
    ink = Color(0xFF17191E),
    inkSecondary = Color(0xFF17191E),
    muted = Color(0xFF59606D), // 5.90:1 pada QuantroLightCanvas
    accent = Color(0xFFB45309), // 5.02:1 pada putih (WCAG AA)
    ctaBg = Color(0xFF17191E),
    ctaText = Color.White,
    inputBg = Color(0xFFF9FAFB),
    inputBorder = QuantroLightLine,
    divider = QuantroLightLine,
    navBg = QuantroFrame,
    navIndicator = Color(0xFF2B261C),
    navSelected = QuantroAmberLight,
    navUnselected = Color(0xFF9CA3AF),
    successBg = CoffeeGreenSoft,
    successText = CoffeeGreen,
    warningBg = CoffeeOrangeSoft,
    warningText = CoffeeOrange,
    dangerBg = CoffeeRedSoft,
    dangerText = CoffeeRed,
    chartSales = Color(0xFFE68A00),
    chartHpp = Color(0xFF0284C7),
    chartExpense = Color(0xFFC026D3),
    chartGrid = QuantroLightLine
)

internal val QuantroDarkPalette = CoffeePalette(
    isDark = true,
    canvas = QuantroDarkCanvas,
    headerBg = Color(0xFF0D0E11),
    card = QuantroDarkCard,
    cardAlt = QuantroDarkField,
    cardHighlight = Color(0xFF2B261C),
    cardBorder = QuantroDarkLine,
    ink = Color(0xFFF2F4F8),
    inkSecondary = QuantroAmberLight,
    muted = MutedTextDark,
    accent = QuantroAmberLight,
    ctaBg = QuantroAmber,
    ctaText = QuantroFrame,
    inputBg = QuantroDarkField,
    inputBorder = QuantroDarkLine,
    divider = QuantroDarkLine,
    navBg = Color(0xFF0D0E11),
    navIndicator = Color(0xFF2B261C),
    navSelected = QuantroAmberLight,
    navUnselected = Color(0xFF9CA3AF),
    successBg = CoffeeGreenDarkBg,
    successText = CoffeeGreenLight,
    warningBg = CoffeeOrangeDarkBg,
    warningText = CoffeeOrangeLight,
    dangerBg = CoffeeRedDarkBg,
    dangerText = CoffeeRedLight,
    chartSales = Color(0xFFFBBF24),
    chartHpp = Color(0xFF38BDF8),
    chartExpense = Color(0xFFE879F9),
    chartGrid = QuantroDarkLine
)

internal val DarkEspressoPalette = QuantroDarkPalette

internal val LocalCoffeePalette = staticCompositionLocalOf { WarmCreamPalette }

internal fun CoffeePalette.cardBorderStroke(): BorderStroke = BorderStroke(1.dp, cardBorder)

@Composable
internal fun CoffeePalette.textFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ink,
    unfocusedTextColor = ink,
    focusedBorderColor = accent,
    unfocusedBorderColor = inputBorder,
    focusedLabelColor = accent,
    unfocusedLabelColor = muted,
    focusedPlaceholderColor = muted,
    unfocusedPlaceholderColor = muted,
    focusedContainerColor = inputBg,
    unfocusedContainerColor = inputBg,
    cursorColor = accent
)

@Composable
internal fun CoffeePalette.chipColors(): SelectableChipColors = FilterChipDefaults.filterChipColors(
    selectedContainerColor = if (isDark) QuantroAmber else PurrCaramel,
    selectedLabelColor = if (isDark) QuantroFrame else Color.White,
    containerColor = card,
    labelColor = ink
)

internal val CardShapeMedium = RoundedCornerShape(18.dp)
internal val CardShapeLarge = RoundedCornerShape(22.dp)
internal val InputShape = RoundedCornerShape(14.dp)
internal val ButtonShape = RoundedCornerShape(999.dp)
