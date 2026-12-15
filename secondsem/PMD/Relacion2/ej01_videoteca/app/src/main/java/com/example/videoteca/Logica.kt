package com.example.videoteca

const val MINUTOS_MIN = 1
const val MINUTOS_MAX = 300
const val MINUTOS_CORTO = 30

/** Valida los textos del formulario y devuelve la película o el motivo del error. No toca widgets. */
fun crearPelicula(titulo: String, genero: String, minutosTexto: String): Resultado<Pelicula> {
    val t = titulo.trim()
    val g = genero.trim()
    if (t.isEmpty()) return Resultado.Error("El título es obligatorio")
    if (g.isEmpty()) return Resultado.Error("El género es obligatorio")
    val minutos = minutosTexto.trim().toIntOrNull()
        ?: return Resultado.Error("Los minutos deben ser un número entero")
    if (minutos !in MINUTOS_MIN..MINUTOS_MAX) {
        return Resultado.Error("Los minutos deben estar entre $MINUTOS_MIN y $MINUTOS_MAX")
    }
    return Resultado.Ok(Pelicula(t, g, minutos))
}

/** Devuelve una lista nueva con los cortos (<= 30 min); la lista original no se modifica. */
fun filtrarCortos(peliculas: List<Pelicula>): List<Pelicula> =
    peliculas.filter { it.minutos <= MINUTOS_CORTO }

fun textoResumen(total: Int, visibles: Int, soloCortos: Boolean): String =
    "Vista: ${if (soloCortos) "Cortos" else "Todos"} · Registros: $total · Visibles: $visibles"
