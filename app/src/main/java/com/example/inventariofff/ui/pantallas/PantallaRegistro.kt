/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : PantallaRegistro.kt (pantalla 3: formulario de registro de bienes)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 */
package com.example.inventariofff.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.inventariofff.data.categoriasBien
import com.example.inventariofff.domain.ErroresBien
import com.example.inventariofff.domain.FormularioBien
import com.example.inventariofff.domain.ReglasInventario
import com.example.inventariofff.ui.componentes.BarraSuperior

/**
 * Pantalla "sin estado propio" (state hoisting): recibe los valores del ViewModel
 * y le avisa cada cambio mediante los eventos onXxxChange / onGuardar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaRegistro(
    formulario: FormularioBien,
    errores: ErroresBien,
    onNombreChange: (String) -> Unit,
    onCategoriaChange: (String) -> Unit,
    onCantidadChange: (String) -> Unit,
    onDonanteChange: (String) -> Unit,
    onCaducidadChange: (String) -> Unit,
    onLimpiar: () -> Unit,
    onGuardar: () -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(topBar = { BarraSuperior(titulo = "Registrar bien", onVolver = onVolver) }) { relleno ->
        Column(
            Modifier.padding(relleno).fillMaxSize().imePadding()
                .verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Text("Los campos con * son obligatorios", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            // Campo 1: nombre (3 a 40 caracteres); muestra el error o un contador.
            OutlinedTextField(
                value = formulario.nombre,
                onValueChange = onNombreChange,
                label = { Text("Nombre del bien *") },
                isError = errores.nombre != null,
                supportingText = {
                    Text(errores.nombre ?: "${formulario.nombre.trim().length}/${ReglasInventario.NOMBRE_MAX}")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Campo 2: categoría con chips (cada chip mide 48 dp de área táctil).
            Text("Categoría *", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categoriasBien.forEach { categoria ->
                    FilterChip(
                        selected = formulario.categoria == categoria,
                        onClick = { onCategoriaChange(categoria) },
                        label = { Text(categoria) }
                    )
                }
            }
            MensajeError(errores.categoria)
            Spacer(Modifier.height(8.dp))

            // Campo 3: cantidad con teclado numérico (rango 1 a 9999).
            OutlinedTextField(
                value = formulario.cantidad,
                onValueChange = onCantidadChange,
                label = { Text("Cantidad *") },
                isError = errores.cantidad != null,
                supportingText = {
                    Text(errores.cantidad ?: "Entre ${ReglasInventario.CANTIDAD_MIN} y ${ReglasInventario.CANTIDAD_MAX}")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Campo 4: caducidad opcional en formato dd/mm/aaaa.
            OutlinedTextField(
                value = formulario.caducidad,
                onValueChange = onCaducidadChange,
                label = { Text("Fecha de caducidad (opcional)") },
                placeholder = { Text("dd/mm/aaaa") },
                isError = errores.caducidad != null,
                supportingText = { Text(errores.caducidad ?: "Déjalo vacío si el bien no caduca") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Campo 5: donante opcional (si queda vacío se guarda como "Anónimo").
            OutlinedTextField(
                value = formulario.donante,
                onValueChange = onDonanteChange,
                label = { Text("Donante (opcional)") },
                leadingIcon = { Icon(Icons.Filled.VolunteerActivism, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))

            // Botones de acción con altura mínima de 52 dp.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onLimpiar, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                    Text("Limpiar")
                }
                Button(onClick = onGuardar, modifier = Modifier.weight(2f).heightIn(min = 52.dp)) {
                    Icon(Icons.Filled.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Guardar bien")
                }
            }
        }
    }
}

/** Texto de error que TalkBack anuncia en cuanto aparece. */
@Composable
private fun MensajeError(mensaje: String?) {
    if (mensaje != null) {
        Text(
            mensaje,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}
