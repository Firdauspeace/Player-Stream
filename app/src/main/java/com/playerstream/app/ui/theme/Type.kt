package com.playerstream.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.playerstream.app.R

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private val base = TextStyle(fontFamily = Inter, color = PsColors.Text)

val PsTypography = Typography(
    displaySmall = base.copy(fontSize = 30.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.6).sp),
    headlineMedium = base.copy(fontSize = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.6).sp),
    titleLarge = base.copy(fontSize = 21.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = base.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = base.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = base.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
    bodyMedium = base.copy(fontSize = 14.sp),
    bodySmall = base.copy(fontSize = 13.sp),
    labelLarge = base.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = base.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
    labelSmall = base.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.7.sp),
)
