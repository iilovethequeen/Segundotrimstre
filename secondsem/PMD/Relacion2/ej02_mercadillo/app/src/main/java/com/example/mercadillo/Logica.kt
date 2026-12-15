package com.example.mercadillo

import java.util.Locale

private val LOCALE_ES = Locale.forLanguageTag("es-ES")

fun crearPedido(cliente: String, unidadesTexto: String, precioTexto: String): Resultado<Pedido> {
    val c = cliente.trim()
    if (c.isEmpty()) return Resultado.Error("El cliente es obligatorio")
    val unidades = unidadesTexto.trim().toIntOrNull()
        ?: return Resultado.Error("Las unidades deben ser un número entero")
    if (unidades !in 1..50) return Resultado.Error("Las unidades deben estar entre 1 y 50")
    // Se admite coma o punto decimal
    val precio = precioTexto.trim().replace(',', '.').toDoubleOrNull()
        ?: return Resultado.Error("El precio debe ser un número")
    if (precio !in 0.0..200.0) return Resultado.Error("El precio debe estar entre 0 y 200")
    return Resultado.Ok(Pedido(c, unidades, precio))
}

fun importePedido(pedido: Pedido): Double = pedido.unidades * pedido.precioUnitario

fun totalPedidos(pedidos: List<Pedido>): Double = pedidos.sumOf { importePedido(it) }

fun formatearEuros(importe: Double): String = String.format(LOCALE_ES, "%.2f €", importe)

/** Ampliación: total por cliente (sin modificar los registros). */
fun totalesPorCliente(pedidos: List<Pedido>): Map<String, Double> =
    pedidos.groupBy { it.cliente.lowercase() }
        .values
        .associate { grupo -> grupo.first().cliente to totalPedidos(grupo) }

fun textoResumen(pedidos: List<Pedido>): String {
    val base = "Pedidos: ${pedidos.size} · Total ${formatearEuros(totalPedidos(pedidos))}"
    val porCliente = totalesPorCliente(pedidos)
    val hayRepetidos = porCliente.size < pedidos.size
    return if (hayRepetidos) {
        base + "\n" + porCliente.entries.joinToString("\n") { "${it.key}: ${formatearEuros(it.value)}" }
    } else base
}
