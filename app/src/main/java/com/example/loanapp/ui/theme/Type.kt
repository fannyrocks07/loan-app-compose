package com.example.loanapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.loanapp.R

/*
 * Tipografías de los mockups: Space Grotesk (títulos y cifras) y Manrope (texto).
 *
 * Para usarlas de verdad:
 *   1. Descarga los .ttf de Google Fonts y ponlos en app/src/main/res/font/ con estos nombres:
 *        space_grotesk_bold.ttf, space_grotesk_medium.ttf,
 *        manrope_medium.ttf, manrope_semibold.ttf, manrope_bold.ttf, manrope_extrabold.ttf
 *   2. Sustituye las dos líneas de abajo por:
 *        val Display = FontFamily(
 *            Font(R.font.space_grotesk_medium, FontWeight.Medium),
 *            Font(R.font.space_grotesk_bold, FontWeight.Bold)
 *        )
 *        val Body = FontFamily(
 *            Font(R.font.manrope_medium, FontWeight.Medium),
 *            Font(R.font.manrope_semibold, FontWeight.SemiBold),
 *            Font(R.font.manrope_bold, FontWeight.Bold),
 *            Font(R.font.manrope_extrabold, FontWeight.ExtraBold)
 *        )
 *      (y agrega los imports de androidx.compose.ui.text.font.Font y com.example.loanapp.R)
 *
 * Mientras tanto usa la fuente del sistema: el diseño se ve igual en estructura y color.
 */
val Display = FontFamily(
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_bold, FontWeight.Bold)
)
val Body = FontFamily(
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold)
)

val AppTypography = Typography(
    // Títulos grandes de onboarding ("¿Cuál es tu número?")
    headlineLarge = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold,
        fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp
    ),
    // Títulos de sección de la app ("Pagos", "Perfil")
    headlineMedium = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold,
        fontSize = 28.sp, lineHeight = 32.sp, letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold,
        fontSize = 24.sp, lineHeight = 28.sp, letterSpacing = (-0.3).sp
    ),
    // Títulos de toolbar ("Simula tu préstamo")
    titleLarge = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold,
        fontSize = 20.sp, lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = Body, fontWeight = FontWeight.Bold,
        fontSize = 15.sp, lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = Body, fontWeight = FontWeight.Bold,
        fontSize = 14.sp, lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = Body, fontWeight = FontWeight.Medium,
        fontSize = 16.sp, lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Body, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = Body, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp
    ),
    // Botones
    labelLarge = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold,
        fontSize = 16.sp, lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = Body, fontWeight = FontWeight.Bold,
        fontSize = 13.sp, lineHeight = 16.sp
    ),
    // Etiquetas en mayúsculas ("PASO 1 DE 5", "PRÉSTAMO ACTIVO")
    labelSmall = TextStyle(
        fontFamily = Body, fontWeight = FontWeight.Bold,
        fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 1.sp
    )
)

/** Estilo para cifras grandes (montos). No está en Typography porque Material no tiene slot. */
val MoneyLarge = TextStyle(
    fontFamily = Display, fontWeight = FontWeight.Bold,
    fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-1).sp
)
val MoneyMedium = TextStyle(
    fontFamily = Display, fontWeight = FontWeight.Bold,
    fontSize = 28.sp, lineHeight = 32.sp, letterSpacing = (-0.5).sp
)
val MoneySmall = TextStyle(
    fontFamily = Display, fontWeight = FontWeight.Bold,
    fontSize = 17.sp, lineHeight = 22.sp
)
