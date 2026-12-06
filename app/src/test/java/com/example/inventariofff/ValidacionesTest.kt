/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : ValidacionesTest.kt (pruebas unitarias JUnit)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 * Propósito: verificar los casos normal, límite y erróneo de las reglas de negocio.
 */
package com.example.inventariofff

import com.example.inventariofff.data.inventarioInicial
import com.example.inventariofff.domain.FormularioBien
import com.example.inventariofff.domain.ValidadorBien
import com.example.inventariofff.domain.ValidadorLogin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale

class ValidacionesTest {

    // Fecha fija de referencia para que las pruebas den siempre el mismo resultado.
    private val hoy = SimpleDateFormat("dd/MM/yyyy", Locale.US).parse("05/12/2026")!!

    // ---------- Inicio de sesión ----------
    @Test fun login_correcto_noDevuelveError() = assertNull(ValidadorLogin.validar("voluntario", "fff2026"))
    @Test fun login_camposVacios_esErroneo() = assertNotNull(ValidadorLogin.validar("", ""))
    @Test fun login_claveIncorrecta_esErroneo() = assertNotNull(ValidadorLogin.validar("voluntario", "123456"))

    // ---------- Cantidad ----------
    @Test fun cantidad_normal25_esValida() = assertNull(ValidadorBien.validarCantidad("25"))
    @Test fun cantidad_limiteInferior1_esValida() = assertNull(ValidadorBien.validarCantidad("1"))
    @Test fun cantidad_limiteSuperior9999_esValida() = assertNull(ValidadorBien.validarCantidad("9999"))
    @Test fun cantidad_cero_esErronea() = assertNotNull(ValidadorBien.validarCantidad("0"))
    @Test fun cantidad_10000_esErronea() = assertNotNull(ValidadorBien.validarCantidad("10000"))
    @Test fun cantidad_conLetras_esErronea() = assertNotNull(ValidadorBien.validarCantidad("12a"))

    // ---------- Nombre ----------
    @Test fun nombre_dosLetras_esErroneo() = assertNotNull(ValidadorBien.validarNombre("Té", "Alimentos", emptyList()))
    @Test fun nombre_tresLetras_esValido() = assertNull(ValidadorBien.validarNombre("Sal", "Alimentos", emptyList()))
    @Test fun nombre_duplicadoEnMismaCategoria_esErroneo() =
        assertNotNull(ValidadorBien.validarNombre("arroz 2 KG", "Alimentos", inventarioInicial))

    // ---------- Caducidad ----------
    @Test fun caducidad_vacia_esValida() = assertNull(ValidadorBien.validarCaducidad("", hoy))
    @Test fun caducidad_fechaInexistente_esErronea() = assertNotNull(ValidadorBien.validarCaducidad("31/02/2027", hoy))
    @Test fun caducidad_hoy_esValida() = assertNull(ValidadorBien.validarCaducidad("05/12/2026", hoy))
    @Test fun caducidad_ayer_esErronea() = assertNotNull(ValidadorBien.validarCaducidad("04/12/2026", hoy))

    // ---------- Estado automático ----------
    @Test fun estado_10unidades_esStockBajo() = assertEquals("Stock bajo", ValidadorBien.clasificarEstado(10, "", hoy))
    @Test fun estado_11unidades_esDisponible() = assertEquals("Disponible", ValidadorBien.clasificarEstado(11, "", hoy))
    @Test fun estado_caducaEn20Dias_esPorCaducar() =
        assertEquals("Por caducar", ValidadorBien.clasificarEstado(50, "25/12/2026", hoy))

    // ---------- Formulario completo ----------
    @Test fun formulario_normal_noTieneErrores() {
        val formulario = FormularioBien("Fideos 400 g", "Alimentos", "25", "Tienda San José", "30/06/2027")
        assertFalse(ValidadorBien.validar(formulario, inventarioInicial, hoy).hayErrores)
    }

    @Test fun formulario_vacio_tieneErroresEnObligatorios() {
        val errores = ValidadorBien.validar(FormularioBien(), inventarioInicial, hoy)
        assertTrue(errores.hayErrores)
        assertNotNull(errores.nombre)
        assertNotNull(errores.categoria)
        assertNotNull(errores.cantidad)
        assertNull(errores.caducidad)
    }
}
