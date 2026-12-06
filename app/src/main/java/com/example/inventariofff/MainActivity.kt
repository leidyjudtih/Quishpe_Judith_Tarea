/*
 * Proyecto : Inventario FFF - Fundación Familia de Familias
 * Archivo  : MainActivity.kt (punto de entrada)
 * Autora   : Judith Quishpe
 * Fecha    : 05/12/2026
 * Materia  : Desarrollo de Aplicaciones Móviles - Momento 1 (Actividad práctica integradora)
 */
package com.example.inventariofff

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.inventariofff.navigation.NavegacionApp
import com.example.inventariofff.ui.theme.InventarioFFFTheme

/** Única Activity: carga el tema y el grafo de navegación de Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InventarioFFFTheme {
                NavegacionApp()
            }
        }
    }
}
