/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : Theme.kt (tema Material 3)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 * Propósito: colores de la app con contraste suficiente (WCAG AA, 4.5:1 o más en textos).
 */
package com.example.inventariofff.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaFFF = lightColorScheme(
    primary = Color(0xFF5B2A86),            // morado: contraste 9:1 con texto blanco
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF25005A),
    secondary = Color(0xFFA1306B),          // rosa
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9E6),
    onSecondaryContainer = Color(0xFF3E0021),
    tertiaryContainer = Color(0xFFD9F2E3),
    onTertiaryContainer = Color(0xFF0E4A2B),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF7FB),
    surface = Color(0xFFFFF7FB),
    surfaceVariant = Color(0xFFF3E5F5),
    onSurfaceVariant = Color(0xFF4A4458)
)

@Composable
fun InventarioFFFTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaFFF, typography = Typography(), content = content)
}
