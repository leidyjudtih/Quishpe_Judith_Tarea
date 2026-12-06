/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : Validaciones.kt (reglas de negocio, sin dependencias de Android)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 * Propósito: validar el inicio de sesión y el formulario de registro de bienes.
 */
package com.example.inventariofff.domain

import com.example.inventariofff.data.Bien
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Límites del formulario: se usan para los casos de prueba normal, límite y erróneo. */
object ReglasInventario {
    const val NOMBRE_MIN = 3
    const val NOMBRE_MAX = 40
    const val CANTIDAD_MIN = 1
    const val CANTIDAD_MAX = 9999
    const val STOCK_BAJO = 10
    const val DIAS_POR_CADUCAR = 30
}

/** Datos que el voluntario escribe en el formulario (todo llega como texto). */
data class FormularioBien(
    val nombre: String = "",
    val categoria: String = "",
    val cantidad: String = "",
    val donante: String = "",
    val caducidad: String = ""
)

/** Mensaje de error por campo; null significa que el campo es válido. */
data class ErroresBien(
    val nombre: String? = null,
    val categoria: String? = null,
    val cantidad: String? = null,
    val caducidad: String? = null
) {
    val hayErrores: Boolean
        get() = listOf(nombre, categoria, cantidad, caducidad).any { it != null }
}

/** Valida el acceso con un usuario de prueba (aún no hay servidor). */
object ValidadorLogin {
    const val USUARIO_PRUEBA = "voluntario"
    const val CLAVE_PRUEBA = "fff2026"

    fun validar(usuario: String, clave: String): String? = when {
        usuario.isBlank() || clave.isBlank() -> "Ingresa usuario y contraseña"
        clave.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
        usuario.trim() != USUARIO_PRUEBA || clave != CLAVE_PRUEBA -> "Usuario o contraseña incorrectos"
        else -> null
    }
}

/** Reglas del formulario de registro de bienes. */
object ValidadorBien {

    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }
    private const val MILIS_POR_DIA = 86_400_000L

    // Nombre: obligatorio, entre 3 y 40 caracteres y sin repetir dentro de la misma categoría.
    fun validarNombre(nombre: String, categoria: String, existentes: List<Bien>): String? {
        val limpio = nombre.trim()
        return when {
            limpio.isEmpty() -> "Escribe el nombre del bien"
            limpio.length < ReglasInventario.NOMBRE_MIN -> "Mínimo ${ReglasInventario.NOMBRE_MIN} caracteres"
            limpio.length > ReglasInventario.NOMBRE_MAX -> "Máximo ${ReglasInventario.NOMBRE_MAX} caracteres"
            existentes.any { it.nombre.equals(limpio, ignoreCase = true) && it.categoria == categoria } ->
                "Este bien ya está registrado en $categoria"
            else -> null
        }
    }

    // Categoría: debe elegirse una de las opciones.
    fun validarCategoria(categoria: String): String? =
        if (categoria.isBlank()) "Elige una categoría" else null

    // Cantidad: número entero entre 1 y 9999.
    fun validarCantidad(texto: String): String? {
        val numero = texto.trim().toIntOrNull()
        return when {
            texto.isBlank() -> "Escribe la cantidad"
            numero == null -> "Solo números enteros, sin letras ni decimales"
            numero < ReglasInventario.CANTIDAD_MIN -> "La cantidad debe ser mayor que 0"
            numero > ReglasInventario.CANTIDAD_MAX -> "Máximo ${ReglasInventario.CANTIDAD_MAX} unidades por registro"
            else -> null
        }
    }

    // Caducidad: opcional; si se escribe debe ser una fecha real con formato dd/mm/aaaa y no estar vencida.
    fun validarCaducidad(texto: String, hoy: Date): String? {
        if (texto.isBlank()) return null
        val fecha = convertirFecha(texto) ?: return "Fecha no válida, usa dd/mm/aaaa"
        return if (diasEntre(hoy, fecha) < 0) "El producto ya está caducado" else null
    }

    /** Ejecuta todas las validaciones y devuelve los errores de cada campo. */
    fun validar(formulario: FormularioBien, existentes: List<Bien>, hoy: Date): ErroresBien = ErroresBien(
        nombre = validarNombre(formulario.nombre, formulario.categoria, existentes),
        categoria = validarCategoria(formulario.categoria),
        cantidad = validarCantidad(formulario.cantidad),
        caducidad = validarCaducidad(formulario.caducidad, hoy)
    )

    /** Asigna el estado del bien según su cantidad y su fecha de caducidad. */
    fun clasificarEstado(cantidad: Int, caducidad: String, hoy: Date): String {
        val fecha = convertirFecha(caducidad)
        return when {
            fecha != null && diasEntre(hoy, fecha) <= ReglasInventario.DIAS_POR_CADUCAR -> "Por caducar"
            cantidad <= ReglasInventario.STOCK_BAJO -> "Stock bajo"
            else -> "Disponible"
        }
    }

    fun formatear(fecha: Date): String = formatoFecha.format(fecha)

    // Convierte "dd/mm/aaaa" en Date; devuelve null si la fecha no existe (p. ej. 31/02/2027).
    private fun convertirFecha(texto: String): Date? {
        if (!Regex("""\d{2}/\d{2}/\d{4}""").matches(texto.trim())) return null
        return try {
            formatoFecha.parse(texto.trim())
        } catch (e: ParseException) {
            null
        }
    }

    // Días completos entre dos fechas, ignorando la hora del día.
    private fun diasEntre(desde: Date, hasta: Date): Long {
        val inicio = formatoFecha.parse(formatoFecha.format(desde))!!.time
        return (hasta.time - inicio) / MILIS_POR_DIA
    }
}
