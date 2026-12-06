/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : NavegacionApp.kt (navegación con Navigation Compose)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 * Propósito: definir las rutas y el grafo Login -> Menú -> Registro / Listado -> Detalle.
 */
package com.example.inventariofff.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.inventariofff.ui.InventarioViewModel
import com.example.inventariofff.ui.pantallas.PantallaDetalle
import com.example.inventariofff.ui.pantallas.PantallaListado
import com.example.inventariofff.ui.pantallas.PantallaLogin
import com.example.inventariofff.ui.pantallas.PantallaMenu
import com.example.inventariofff.ui.pantallas.PantallaRegistro

/** Rutas de las pantallas; "detalle" recibe el código del bien como argumento. */
object Rutas {
    const val LOGIN = "login"
    const val MENU = "menu"
    const val REGISTRO = "registro"
    const val LISTADO = "listado"
    const val DETALLE = "detalle/{codigo}"
    fun detalle(codigo: String) = "detalle/$codigo"
}

@Composable
fun NavegacionApp(viewModel: InventarioViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Rutas.LOGIN) {

        // 1. Inicio de sesión: si es correcto va al menú y borra el login de la pila.
        composable(Rutas.LOGIN) {
            PantallaLogin(
                onIngresar = { usuario, clave ->
                    val error = viewModel.iniciarSesion(usuario, clave)
                    if (error == null) {
                        navController.navigate(Rutas.MENU) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                        }
                    }
                    error
                }
            )
        }

        // 2. Menú principal con el resumen del inventario.
        composable(Rutas.MENU) {
            PantallaMenu(
                usuario = viewModel.usuarioActivo ?: "voluntario",
                bienes = viewModel.bienes,
                onRegistrar = { navController.navigate(Rutas.REGISTRO) },
                onVerListado = { navController.navigate(Rutas.LISTADO) },
                onCerrarSesion = {
                    viewModel.cerrarSesion()
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        // 3. Registro: si se guarda bien, salta al listado dejando el menú debajo.
        composable(Rutas.REGISTRO) {
            PantallaRegistro(
                formulario = viewModel.formulario,
                errores = viewModel.errores,
                onNombreChange = viewModel::onNombreChange,
                onCategoriaChange = viewModel::onCategoriaChange,
                onCantidadChange = viewModel::onCantidadChange,
                onDonanteChange = viewModel::onDonanteChange,
                onCaducidadChange = viewModel::onCaducidadChange,
                onLimpiar = viewModel::limpiarFormulario,
                onGuardar = {
                    if (viewModel.registrarBien()) {
                        navController.navigate(Rutas.LISTADO) { popUpTo(Rutas.MENU) }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        // 4. Listado con LazyColumn; al tocar un bien abre su detalle.
        composable(Rutas.LISTADO) {
            PantallaListado(
                bienes = viewModel.bienes,
                mensaje = viewModel.mensaje,
                onMensajeMostrado = viewModel::mensajeMostrado,
                onBienClick = { bien -> navController.navigate(Rutas.detalle(bien.codigo)) },
                onRegistrar = { navController.navigate(Rutas.REGISTRO) },
                onVolver = { navController.popBackStack() }
            )
        }

        // 5. Detalle: lee el argumento {codigo} de la ruta y busca el bien.
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("codigo") { type = NavType.StringType })
        ) { entrada ->
            val codigo = entrada.arguments?.getString("codigo")
            PantallaDetalle(
                bien = viewModel.buscarPorCodigo(codigo),
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
