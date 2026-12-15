# Relación 2 – Modelos y RecyclerView (PMDM)

## Cómo usarlo
1. Por cada ejercicio: Android Studio > New Project > **Empty Views Activity** (Kotlin, compileSdk 35+).
   Pon el package indicado en la tabla (o cambia la línea `package` y los `import`/`R` si usas otro).
2. Borra el `MainActivity.kt` y `activity_main.xml` que genera el asistente y copia el contenido de
   `app/src/main/java/...` y `app/src/main/res/layout/` del ejercicio.
3. En `app/build.gradle.kts` añade `implementation("androidx.recyclerview:recyclerview:1.4.0")`.

| Ejercicio | Carpeta | Package |
|---|---|---|
| 01 Videoteca | ej01_videoteca | com.example.videoteca |
| 02 Mercadillo | ej02_mercadillo | com.example.mercadillo |
| 03 Clasificación | ej03_clasificacion | com.example.clasificacion |
| 04 Biblioteca | ej04_biblioteca | com.example.biblioteca |

## Estructura común
- Modelo (`data class`), `Logica.kt` (funciones puras: validan/calculan y devuelven `Resultado`, sin widgets),
  Adapter + ViewHolder, `item_*.xml` y `MainActivity` (solo une UI y lógica).
- Sin `!!`: todo dato escrito por el usuario pasa por `toIntOrNull()` / `toDoubleOrNull()`.

## Explicaciones breves (para la evidencia)
- **01** `crearPelicula` valida y construye; `filtrarCortos` devuelve una lista nueva, así que `todas`
  nunca pierde registros. El Adapter solo recibe la lista visible (`actualizar`).
- **02** `importePedido` = unidades × precio; `totalPedidos` suma con `sumOf`. El botón Eliminar está en
  `item_pedido.xml` y avisa a la Activity con un callback `(Int) -> Unit`; ésta borra, llama a
  `notifyItemRemoved` y `notifyItemRangeChanged` para reajustar las posiciones. Ampliación: `totalesPorCliente`.
- **03** `puntos` es una propiedad calculada (3·V + E). `ORDEN_CLASIFICACION` ordena por puntos desc y nombre asc.
  La lista de la Activity y la del Adapter son la misma, por eso tras `sortWith` basta `notifyDataSetChanged`.
  Nombre repetido se detecta ignorando mayúsculas. Ampliación: media y líder (★).
- **04** `copy(disponible = !disponible)` crea un libro nuevo que sustituye al anterior en la lista y se notifica
  con `notifyItemChanged(posicion)`. Si reordenaras (ampliación), cambiarían varias posiciones: habría que usar
  `notifyItemMoved` o `notifyDataSetChanged`/DiffUtil en lugar de `notifyItemChanged`.

## Casos de prueba del enunciado
01: Corto 20 + Largo 100 → 2 visibles; filtrar → 1; volver → 2; minutos 0 → rechazado.
02: Ana/3/2.50 → 7,50 €; Luis/2/4.00 → total 15,50 €; borrar Ana → 8,00 €; unidades 0 → rechazado.
03: Azul/2/1 → 7; Rojo/3/0 → 9; Ordenar → Rojo primero; "azul" repetido → rechazado.
04: A1/El viaje → 1 disponible; Prestar → 0 disp./1 prestado; Devolver → 1 disp.; A1 repetido → rechazado.
