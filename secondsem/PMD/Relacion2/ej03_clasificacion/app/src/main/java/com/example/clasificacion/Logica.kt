package com.example.clasificacion

/** Puntos descendentes; a igualdad, nombre ascendente (sin distinguir mayúsculas). */
val ORDEN_CLASIFICACION: Comparator<Equipo> =
    compareByDescending<Equipo> { it.puntos }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.nombre }

fun crearEquipo(
    nombre: String, victoriasTexto: String, empatesTexto: String, existentes: List<Equipo>
): Resultado<Equipo> {
    val n = nombre.trim()
    if (n.isEmpty()) return Resultado.Error("El nombre es obligatorio")
    if (existentes.any { it.nombre.equals(n, ignoreCase = true) }) {
        return Resultado.Error("Ya existe un equipo llamado $n")
    }
    val v = victoriasTexto.trim().toIntOrNull()
        ?: return Resultado.Error("Las victorias deben ser un número entero")
    val e = empatesTexto.trim().toIntOrNull()
        ?: return Resultado.Error("Los empates deben ser un número entero")
    if (v !in 0..40) return Resultado.Error("Las victorias deben estar entre 0 y 40")
    if (e !in 0..40) return Resultado.Error("Los empates deben estar entre 0 y 40")
    return Resultado.Ok(Equipo(n, v, e))
}

/** Ampliación: media de puntos y líder. */
fun mediaPuntos(equipos: List<Equipo>): Double =
    if (equipos.isEmpty()) 0.0 else equipos.sumOf { it.puntos }.toDouble() / equipos.size

fun lider(equipos: List<Equipo>): Equipo? = equipos.minWithOrNull(ORDEN_CLASIFICACION)
