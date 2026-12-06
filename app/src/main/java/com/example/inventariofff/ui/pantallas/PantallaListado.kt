/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : PantallaListado.kt (pantalla 4: listado de bienes con LazyColumn)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 */
package com.example.inventariofff.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.inventariofff.data.Bien
import com.example.inventariofff.data.categoriasBien
import com.example.inventariofff.ui.componentes.BarraSuperior
import com.example.inventariofff.ui.componentes.EtiquetaEstado
import com.example.inventariofff.ui.componentes.iconoCategoria

@Composable
fun PantallaListado(
    bienes: List<Bien>,
    mensaje: String?,
    onMensajeMostrado: () -> Unit,
    onBienClick: (Bien) -> Unit,
    onRegistrar: () -> Unit,
    onVolver: () -> Unit
) {
    // Estado local de la búsqueda y del filtro (se conserva al rotar).
    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf("Todos") }
    val filtrados = bienes.filter {
        (filtro == "Todos" || it.categoria == filtro) && it.nombre.contains(busqueda.trim(), ignoreCase = true)
    }

    // Muestra una sola vez el aviso "Se registró..." que deja el ViewModel.
    val avisos = remember { SnackbarHostState() }
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            avisos.showSnackbar(mensaje)
            onMensajeMostrado()
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Inventario (${bienes.size})", onVolver = onVolver) },
        snackbarHost = { SnackbarHost(avisos) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onRegistrar,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Registrar") }
            )
        }
    ) { relleno ->
        Column(Modifier.padding(relleno).fillMaxSize()) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar por nombre") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (busqueda.isNotEmpty()) {
                        IconButton(onClick = { busqueda = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf("Todos") + categoriasBien).forEach { opcion ->
                    FilterChip(selected = filtro == opcion, onClick = { filtro = opcion }, label = { Text(opcion) })
                }
            }

            if (filtrados.isEmpty()) {
                EstadoVacio(busqueda)
            } else {
                // LazyColumn solo dibuja las filas visibles; key mantiene cada fila ligada a su bien.
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(filtrados, key = { it.codigo }) { bien ->
                        FilaBien(bien, onClick = { onBienClick(bien) })
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

/** Una fila del inventario; TalkBack la lee como una sola frase descriptiva. */
@Composable
private fun FilaBien(bien: Bien, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(bien.nombre, fontWeight = FontWeight.Medium) },
        supportingContent = { Text("${bien.codigo} · ${bien.cantidad} unidades · ${bien.categoria}") },
        leadingContent = {
            Box(
                Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(iconoCategoria(bien.categoria), null, tint = MaterialTheme.colorScheme.primary)
            }
        },
        trailingContent = { EtiquetaEstado(bien.estado) },
        modifier = Modifier
            .clickable(onClickLabel = "ver detalle", onClick = onClick)
            .semantics { contentDescription = "${bien.nombre}, ${bien.cantidad} unidades, ${bien.estado}" }
    )
}

/** Mensaje cuando la búsqueda o el filtro no devuelven resultados. */
@Composable
private fun EstadoVacio(busqueda: String) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.SearchOff, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text(
            if (busqueda.isBlank()) "No hay bienes en esta categoría" else "No hay bienes que coincidan con \"${busqueda.trim()}\"",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
