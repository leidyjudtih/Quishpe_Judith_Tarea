# Inventario FFF – Fundación Familia de Familias

App Android (Kotlin + Jetpack Compose) para registrar y consultar los bienes donados a la Fundación Familia de Familias.

**Autora:** Judith Quishpe · **Materia:** Desarrollo de Aplicaciones Móviles · **Docente:** Ing. Juan Pabón
**Actividad:** M1 · Sem 6–7 · Actividad práctica integradora (Nivel Intermedio) – Universidad Tecnológica Indoamérica

## Funciones
- Inicio de sesión con validación (usuario de prueba: `voluntario` · clave: `fff2026`).
- Menú con resumen del inventario (bienes, unidades y alertas).
- Registro de bienes con validación: nombre 3–40 caracteres sin duplicar por categoría, cantidad entera 1–9999 y caducidad opcional con fecha real.
- Listado con LazyColumn, búsqueda y filtro por categoría; detalle de cada bien.
- Estado en un ViewModel (no se pierde al rotar) y navegación con Navigation Compose.
- Accesibilidad: contentDescription, títulos como heading, errores con liveRegion y botones de 48 dp o más.

## Estructura
```
app/src/main/java/com/example/inventariofff/
├── data/        Bien.kt (modelo y datos de ejemplo)
├── domain/      Validaciones.kt (reglas, sin dependencias de Android)
├── navigation/  NavegacionApp.kt (NavHost y rutas)
└── ui/          InventarioViewModel.kt, pantallas/, componentes/, theme/
app/src/test/    ValidacionesTest.kt (21 pruebas JUnit)
```

## Cómo ejecutar
1. Abrir la carpeta en Android Studio y esperar la sincronización de Gradle.
2. Ejecutar la configuración **app** en un emulador (API 24 o superior).
3. Pruebas: clic derecho en `ValidacionesTest` → **Run**.

## Entregables
- Informe: [docs/Quishpe_Judith_Informe.pdf](docs/Quishpe_Judith_Informe.pdf)
- Video demostrativo: https://youtu.be/t40ffxsyY6w
