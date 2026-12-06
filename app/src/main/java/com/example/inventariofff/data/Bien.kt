/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : Bien.kt (capa de datos)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 * Propósito: modelo de un bien donado y datos de ejemplo en memoria.
 */
package com.example.inventariofff.data

/** Representa un bien donado que ingresa al inventario de la fundación. */
data class Bien(
    val codigo: String,
    val nombre: String,
    val categoria: String,
    val cantidad: Int,
    val donante: String,
    val fechaIngreso: String,
    val caducidad: String,
    val estado: String
)

/** Categorías permitidas para clasificar las donaciones. */
val categoriasBien = listOf("Alimentos", "Higiene", "Ropa", "Medicinas")

/** Cinco bienes de ejemplo de la fundación para probar el flujo completo. */
val inventarioInicial = listOf(
    Bien("ALI-001", "Arroz 2 kg", "Alimentos", 48, "Supermercado local", "03/11/2026", "15/06/2027", "Disponible"),
    Bien("ALI-002", "Atún en lata", "Alimentos", 6, "Donante particular", "05/11/2026", "20/03/2027", "Stock bajo"),
    Bien("HIG-001", "Jabón de tocador", "Higiene", 120, "Parroquia del sector", "28/10/2026", "—", "Disponible"),
    Bien("ROP-001", "Chompas de niño", "Ropa", 35, "Unidad educativa", "01/11/2026", "—", "Disponible"),
    Bien("MED-001", "Paracetamol 500 mg", "Medicinas", 12, "Farmacia del barrio", "10/11/2026", "20/12/2026", "Por caducar")
)
