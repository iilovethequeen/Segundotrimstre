package com.example.pmdm

/** Prioridad 1..5 */
fun prioridadValida(p: Int): Boolean = p in 1..5

/** Código repetido ignorando mayúsculas y espacios extremos (R01 == r01 == " r01 ") */
fun codigoRepetido(envios: List<Envio>, codigo: String): Boolean =
    envios.any { it.codigo.trim().equals(codigo.trim(), ignoreCase = true) }

/** Prioridad DESCENDENTE y, si empatan, nombre del regalo ASCENDENTE (sin distinguir mayúsculas). */
val ordenEnvios: Comparator<Envio> =
    compareByDescending<Envio> { it.prioridad }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.regalo }

fun contarPendientes(envios: List<Envio>): Int = envios.count { !it.entregado }
fun contarEntregados(envios: List<Envio>): Int = envios.count { it.entregado }
