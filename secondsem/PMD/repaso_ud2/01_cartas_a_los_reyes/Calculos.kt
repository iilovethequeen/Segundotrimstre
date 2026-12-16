package com.example.pmdm

import java.util.Locale

// ---------- FUNCIONES PURAS (no tocan vistas, fáciles de probar) ----------

const val PRECIO_MAXIMO = 300.0
const val LIMITE_ECONOMICO = 25.0

/** Suma el precio de todos los regalos de la lista que se le pase. */
fun precioTotal(regalos: List<Regalo>): Double = regalos.sumOf { it.precio }

/** Filtra los económicos (<= 25 €). Devuelve una lista NUEVA, no toca la original. */
fun soloEconomicos(regalos: List<Regalo>): List<Regalo> =
    regalos.filter { it.precio <= LIMITE_ECONOMICO }

/** Mismo regalo + mismo destinatario, ignorando mayúsculas y espacios extremos. */
fun esDuplicado(regalos: List<Regalo>, nombre: String, destinatario: String): Boolean =
    regalos.any {
        it.nombre.trim().equals(nombre.trim(), ignoreCase = true) &&
        it.destinatario.trim().equals(destinatario.trim(), ignoreCase = true)
    }

/** Precio válido: mayor que 0 y hasta 300 (el 300 SÍ vale, el 0 NO). */
fun precioValido(precio: Double): Boolean = precio > 0 && precio <= PRECIO_MAXIMO

/** 18.0 -> "18,00 €" (siempre coma y 2 decimales, sin depender del idioma del móvil). */
fun formatoEuros(importe: Double): String =
    String.format(Locale("es", "ES"), "%.2f €", importe)

/** Formato de la fila: "Destinatario - Regalo - 18,00 €" */
fun textoFila(r: Regalo): String = "${r.destinatario} - ${r.nombre} - ${formatoEuros(r.precio)}"
