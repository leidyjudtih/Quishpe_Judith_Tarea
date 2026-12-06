/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : PantallaDetalle.kt (pantalla 5: detalle de un bien)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 */
package com.example.inventariofff.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.inventariofff.data.Bien
import com.example.inventariofff.ui.componentes.BarraSuperior
import com.example.inventariofff.ui.componentes.EtiquetaEstado
import com.example.inventariofff.ui.componentes.iconoCategoria

/** Recibe el bien buscado por el código de la ruta; si no existe muestra un aviso. */
@Composable
fun PantallaDetalle(bien: Bien?, onVolver: () -> Unit) {
    Scaffold(topBar = { BarraSuperior(titulo = "Detalle del bien", onVolver = onVolver) }) { relleno ->
        if (bien == null) {
            Box(Modifier.padding(relleno).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No se encontró el bien solicitado")
            }
            return@Scaffold
        }
        Column(Modifier.padding(relleno).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(64.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconoCategoria(bien.categoria), null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(bien.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(bien.codigo, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EtiquetaEstado(bien.estado)
            }
            Spacer(Modifier.height(20.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.fillMaxWidth().padding(16.dp).semantics(mergeDescendants = true) {}) {
                    Text("Cantidad disponible", style = MaterialTheme.typography.labelLarge)
                    Text("${bien.cantidad} unidades", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            // Cada dato se agrupa (etiqueta + valor) para que TalkBack lo lea junto.
            listOf(
                "Categoría" to bien.categoria,
                "Donante" to bien.donante,
                "Fecha de ingreso" to bien.fechaIngreso,
                "Fecha de caducidad" to bien.caducidad
            ).forEach { (etiqueta, valor) ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp).semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(valor, fontWeight = FontWeight.Medium)
                }
                HorizontalDivider()
            }
        }
    }
}
