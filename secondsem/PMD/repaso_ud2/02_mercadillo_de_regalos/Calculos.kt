package com.example.pmdm

import java.util.Locale

/** unidades × precio unitario */
fun importePedido(pedido: PedidoRegalo): Double = pedido.unidades * pedido.precioUnitario

/** Suma de los importes de todos los pedidos */
fun totalPedidos(pedidos: List<PedidoRegalo>): Double = pedidos.sumOf { importePedido(it) }

/** Unidades 1..20 (ambos incluidos) */
fun unidadesValidas(u: Int): Boolean = u in 1..20

/** Precio 0..150 (AMBOS extremos incluidos, así lo dice el enunciado: 0 vale, 150 vale, 151 no) */
fun precioValido(p: Double): Boolean = p >= 0.0 && p <= 150.0

fun formatoEuros(importe: Double): String =
    String.format(Locale("es", "ES"), "%.2f €", importe)
