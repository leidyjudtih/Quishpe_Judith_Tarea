/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : Componentes.kt (piezas reutilizables de la interfaz)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 */
package com.example.inventariofff.ui.componentes

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CleanHands
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Barra superior común; la flecha "Volver" tiene contentDescription para TalkBack. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = { Text(titulo, modifier = Modifier.semantics { heading() }) },
        navigationIcon = {
            if (onVolver != null) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        },
        actions = { acciones() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/** Etiqueta de color según el estado; además del color muestra el texto (no depende solo del color). */
@Composable
fun EtiquetaEstado(estado: String) {
    val (fondo, texto) = when (estado) {
        "Disponible" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        "Stock bajo" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(color = fondo, shape = RoundedCornerShape(8.dp)) {
        Text(
            estado,
            color = texto,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/** Ícono que representa cada categoría de bien. */
fun iconoCategoria(categoria: String): ImageVector = when (categoria) {
    "Alimentos" -> Icons.Filled.Restaurant
    "Higiene" -> Icons.Filled.CleanHands
    "Ropa" -> Icons.Filled.Checkroom
    else -> Icons.Filled.MedicalServices
}
