package com.example.pmdm

data class Envio(
    val codigo: String,
    val regalo: String,
    val prioridad: Int,
    val entregado: Boolean   // los envíos nuevos se crean con false (pendientes)
)
