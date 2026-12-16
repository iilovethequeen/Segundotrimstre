package com.example.pmdm

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * El adapter recibe la MISMA lista que tiene la Activity (referencia compartida)
 * y un lambda 'onEliminar' para avisar a la Activity de qué posición se pulsó.
 */
class PedidoAdapter(
    private val pedidos: MutableList<PedidoRegalo>,
    private val onEliminar: (Int) -> Unit
) : RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder>() {

    // ViewHolder: guarda las referencias a las vistas de UNA fila (para no hacer findViewById siempre)
    class PedidoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvComprador: TextView = view.findViewById(R.id.tvComprador)
        val tvRegalo: TextView = view.findViewById(R.id.tvRegalo)
        val tvUnidades: TextView = view.findViewById(R.id.tvUnidades)
        val tvImporte: TextView = view.findViewById(R.id.tvImporte)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminar)
    }

    // MÉTODO 1: crea (infla) el layout de una fila vacía
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_pedido, parent, false)
        return PedidoViewHolder(vista)
    }

    // MÉTODO 2: rellena la fila con los datos del pedido en 'position'
    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        val pedido = pedidos[position]
        holder.tvComprador.text = pedido.comprador
        holder.tvRegalo.text = pedido.regalo
        holder.tvUnidades.text = "Unidades: ${pedido.unidades}"
        holder.tvImporte.text = "Importe: ${formatoEuros(importePedido(pedido))}"

        holder.btnEliminar.setOnClickListener {
            // bindingAdapterPosition = posición ACTUAL (la de 'position' puede estar desfasada tras borrar)
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onEliminar(pos)
        }
    }

    // MÉTODO 3: cuántas filas hay
    override fun getItemCount(): Int = pedidos.size
}
