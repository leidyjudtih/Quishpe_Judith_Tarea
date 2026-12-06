/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : PantallaMenu.kt (pantalla 2: menú principal)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 */
package com.example.inventariofff.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.inventariofff.data.Bien
import com.example.inventariofff.ui.componentes.BarraSuperior

/** Muestra el resumen del inventario (se recalcula solo cuando cambia la lista) y los accesos. */
@Composable
fun PantallaMenu(
    usuario: String,
    bienes: List<Bien>,
    onRegistrar: () -> Unit,
    onVerListado: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val totalUnidades = bienes.sumOf { it.cantidad }
    val alertas = bienes.count { it.estado != "Disponible" }

    Scaffold(
        topBar = {
            BarraSuperior(titulo = "Menú principal") {
                IconButton(onClick = onCerrarSesion) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                }
            }
        }
    ) { relleno ->
        Column(Modifier.padding(relleno).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Hola, $usuario", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Resumen del inventario de la fundación", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaDato("Bienes", bienes.size.toString(), Icons.Filled.Inventory2,
                    MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
                TarjetaDato("Unidades", totalUnidades.toString(), Icons.Filled.Assessment,
                    MaterialTheme.colorScheme.tertiaryContainer, Modifier.weight(1f))
                TarjetaDato("Alertas", alertas.toString(), Icons.Filled.WarningAmber,
                    MaterialTheme.colorScheme.secondaryContainer, Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
            Text("¿Qué deseas hacer?", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            TarjetaAccion("Registrar bien donado", "Ingresa una nueva donación", Icons.Filled.AddBox, onRegistrar)
            Spacer(Modifier.height(12.dp))
            TarjetaAccion("Ver inventario", "Consulta y busca los bienes", Icons.AutoMirrored.Filled.List, onVerListado)
        }
    }
}

/** Tarjeta de un indicador; TalkBack lee "Bienes: 5" en una sola frase. */
@Composable
private fun TarjetaDato(titulo: String, valor: String, icono: ImageVector, fondo: Color, modifier: Modifier) {
    Card(
        modifier.clearAndSetSemantics { contentDescription = "$titulo: $valor" },
        colors = CardDefaults.cardColors(containerColor = fondo)
    ) {
        Column(Modifier.padding(12.dp)) {
            Icon(icono, null)
            Spacer(Modifier.height(6.dp))
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(titulo, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Tarjeta pulsable de al menos 72 dp de alto (supera el mínimo táctil de 48 dp). */
@Composable
private fun TarjetaAccion(titulo: String, detalle: String, icono: ImageVector, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
