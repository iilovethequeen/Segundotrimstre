package com.example.clasificacion

data class Equipo(val nombre: String, val victorias: Int, val empates: Int) {
    val puntos: Int get() = 3 * victorias + empates
}
