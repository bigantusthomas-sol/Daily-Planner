package com.oya.planner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.oya.planner.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ---- Colour tokens: V3 "next stop" direction ----
// Ground and ink are warm and tinted toward the brand green, never pure grey.
val Paper = Color(0xFFFBF7EF)          // ground for every screen
val Surface = Color(0xFFFFFFFF)        // raised things only: input card, preview card, notification
val Ink = Color(0xFF14201A)            // text, selected chips, secondary buttons
val Secondary = Color(0xFF5E655F)      // muted ink, meta (5.7:1 on Paper)
val Muted = Color(0xFF8A8F86)          // switched-off things only, never body text
val Hairline = Color(0xFFE7E0D2)       // rules and the route line
val HairlineStrong = Color(0xFFD9D0BF) // outlines on chips and icon buttons
val Fill = Color(0xFFF3EDE1)           // quiet notes on paper
val FillStrong = Color(0xFFEDE5D6)

val OyaGreen = Color(0xFF14532D)       // ONE job: the key action on a screen + the active tab
val GreenTint = Color(0xFFE3EEE6)
val NextYellow = Color(0xFFFFD23F)     // ONE job: "next up", the thing that's coming next
val Attention = Color(0xFFB45309)      // kept for older code paths
val Clash = Color(0xFFB4441E)          // clashes, missed, deadlines (text)
val AttentionText = Color(0xFF9A3A1A)
val AttentionTint = Color(0xFFFBE6DC)
val LockBg = Color(0xFF0F1E16)

// ---- Type ----
// Display face: Bricolage Grotesque (open licence, Google Fonts) for times, counts and headlines.
// Body face: Plus Jakarta Sans for everything you read and tap.
// Both are SIL Open Font Licence fonts from Google Fonts, bundled in res/font.
// Bricolage is the large-optical-size (opsz 96) cut, made for display sizes.
val DisplayFont: FontFamily = FontFamily(
    Font(R.font.bricolage_grotesque_bold, FontWeight.Bold),
    Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold),
)
val OyaFont: FontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)


object OyaType {
    // Scale 12 · 14 · 16 · 21 · 28 · 37 · 50 · 66 (ratio ≈ 1.333)
    val numeralXL = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 66.sp, lineHeight = 64.sp, letterSpacing = (-2).sp, color = Ink)
    val numeralL = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 50.sp, lineHeight = 50.sp, letterSpacing = (-1.6).sp, color = Ink)
    val numeralM = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 30.sp, letterSpacing = (-0.6).sp, color = Ink)
    val numeralS = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 18.sp, color = Ink)
    val display = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, lineHeight = 40.sp, letterSpacing = (-1.2).sp, color = Ink)
    val h1 = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 37.sp, lineHeight = 38.sp, letterSpacing = (-1).sp, color = Ink)
    val h1Small = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 32.sp, letterSpacing = (-0.8).sp, color = Ink)
    val h2 = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 32.sp, letterSpacing = (-0.6).sp, color = Ink)
    val h3 = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 26.sp, letterSpacing = (-0.3).sp, color = Ink)
    val body = TextStyle(fontFamily = OyaFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, color = Ink)
    val bodyStrong = TextStyle(fontFamily = OyaFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, color = Ink)
    val meta = TextStyle(fontFamily = OyaFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, color = Secondary)
    val metaStrong = TextStyle(fontFamily = OyaFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, color = Ink)
    val label = TextStyle(fontFamily = OyaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 1.2.sp, color = Secondary)
    val tab = TextStyle(fontFamily = OyaFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
}

@Composable
fun OyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = OyaGreen,
            onPrimary = Color.White,
            primaryContainer = GreenTint,
            onPrimaryContainer = OyaGreen,
            secondary = Ink,
            onSecondary = Paper,
            background = Paper,
            onBackground = Ink,
            surface = Paper,
            onSurface = Ink,
            surfaceVariant = Fill,
            onSurfaceVariant = Secondary,
            outline = HairlineStrong,
            outlineVariant = Hairline,
        ),
        typography = Typography(
            bodyLarge = OyaType.body,
            bodyMedium = OyaType.meta,
            titleLarge = OyaType.h3,
            titleMedium = OyaType.bodyStrong,
            labelLarge = OyaType.bodyStrong,
        ),
        content = content,
    )
}
