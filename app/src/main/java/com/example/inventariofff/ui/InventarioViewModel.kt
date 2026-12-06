/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : InventarioViewModel.kt (capa de UI - estado)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 * Propósito: guardar el estado de la app y atender los eventos de las pantallas.
 */
package com.example.inventariofff.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.inventariofff.data.Bien
import com.example.inventariofff.data.inventarioInicial
import com.example.inventariofff.domain.ErroresBien
import com.example.inventariofff.domain.FormularioBien
import com.example.inventariofff.domain.ValidadorBien
import com.example.inventariofff.domain.ValidadorLogin
import java.util.Date

/**
 * El ViewModel sobrevive a la rotación de pantalla, así no se pierden
 * los bienes registrados ni lo que el voluntario escribió en el formulario.
 */
class InventarioViewModel : ViewModel() {

    // ---- Estado observable: Compose redibuja la pantalla cuando cambia ----
    private val _bienes = mutableStateListOf<Bien>().apply { addAll(inventarioInicial) }
    val bienes: List<Bien> get() = _bienes

    var formulario by mutableStateOf(FormularioBien())
        private set
    var errores by mutableStateOf(ErroresBien())
        private set
    var usuarioActivo by mutableStateOf<String?>(null)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    // ---- Sesión ----
    fun iniciarSesion(usuario: String, clave: String): String? {
        val error = ValidadorLogin.validar(usuario, clave)
        if (error == null) usuarioActivo = usuario.trim()
        return error
    }

    fun cerrarSesion() {
        usuarioActivo = null
        limpiarFormulario()
    }

    // ---- Eventos onValueChange del formulario: actualizan el campo y borran su error ----
    fun onNombreChange(valor: String) {
        formulario = formulario.copy(nombre = valor)
        errores = errores.copy(nombre = null)
    }

    fun onCategoriaChange(valor: String) {
        formulario = formulario.copy(categoria = valor)
        errores = errores.copy(categoria = null, nombre = null)
    }

    fun onCantidadChange(valor: String) {
        formulario = formulario.copy(cantidad = valor)
        errores = errores.copy(cantidad = null)
    }

    fun onDonanteChange(valor: String) {
        formulario = formulario.copy(donante = valor)
    }

    fun onCaducidadChange(valor: String) {
        formulario = formulario.copy(caducidad = valor)
        errores = errores.copy(caducidad = null)
    }

    fun limpiarFormulario() {
        formulario = FormularioBien()
        errores = ErroresBien()
    }

    // ---- Evento onClick de "Guardar": valida y, si todo está bien, agrega a la lista ----
    fun registrarBien(): Boolean {
        val hoy = Date()
        errores = ValidadorBien.validar(formulario, _bienes, hoy)
        if (errores.hayErrores) return false

        val cantidad = formulario.cantidad.trim().toInt()
        val caducidad = formulario.caducidad.trim()
        val nuevo = Bien(
            codigo = generarCodigo(formulario.categoria),
            nombre = formulario.nombre.trim(),
            categoria = formulario.categoria,
            cantidad = cantidad,
            donante = formulario.donante.trim().ifBlank { "Anónimo" },
            fechaIngreso = ValidadorBien.formatear(hoy),
            caducidad = caducidad.ifBlank { "—" },
            estado = ValidadorBien.clasificarEstado(cantidad, caducidad, hoy)
        )
        _bienes.add(0, nuevo)
        mensaje = "Se registró ${nuevo.nombre} con el código ${nuevo.codigo}"
        limpiarFormulario()
        return true
    }

    fun mensajeMostrado() {
        mensaje = null
    }

    fun buscarPorCodigo(codigo: String?): Bien? = _bienes.firstOrNull { it.codigo == codigo }

    // Código = 3 letras de la categoría + número correlativo (ALI-003, MED-002...).
    private fun generarCodigo(categoria: String): String {
        val prefijo = categoria.take(3).uppercase()
        val siguiente = _bienes.count { it.codigo.startsWith(prefijo) } + 1
        return "%s-%03d".format(prefijo, siguiente)
    }
}
