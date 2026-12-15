package com.example.biblioteca

/** Los libros nuevos siempre se crean disponibles. El ISBN no puede repetirse. */
fun crearLibro(isbn: String, titulo: String, existentes: List<Libro>): Resultado<Libro> {
    val i = isbn.trim()
    val t = titulo.trim()
    if (i.isEmpty()) return Resultado.Error("El ISBN es obligatorio")
    if (t.isEmpty()) return Resultado.Error("El título es obligatorio")
    if (existentes.any { it.isbn.equals(i, ignoreCase = true) }) {
        return Resultado.Error("El ISBN $i ya existe")
    }
    return Resultado.Ok(Libro(i, t, disponible = true))
}

fun contarDisponibles(libros: List<Libro>): Int = libros.count { it.disponible }
fun contarPrestados(libros: List<Libro>): Int = libros.count { !it.disponible }

fun textoResumen(libros: List<Libro>): String =
    "Total: ${libros.size} · Disponibles: ${contarDisponibles(libros)} · Prestados: ${contarPrestados(libros)}"
