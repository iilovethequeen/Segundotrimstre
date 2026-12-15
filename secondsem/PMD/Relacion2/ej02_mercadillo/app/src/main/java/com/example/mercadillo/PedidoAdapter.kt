package com.example.mercadillo

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PedidoAdapter(
    private val items: List<Pedido>,
    private val onEliminar: (Int) -> Unit
) : RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder>() {

    class PedidoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCliente: TextView = view.findViewById(R.id.tvCliente)
        val tvDetalle: TextView = view.findViewById(R.id.tvDetalle)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_pedido, parent, false)
        return PedidoViewHolder(v)
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        val p = items[position]
        holder.tvCliente.text = p.cliente
        holder.tvDetalle.text = "${p.unidades} uds · ${formatearEuros(importePedido(p))}"
        holder.btnEliminar.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onEliminar(pos)
        }
    }

    override fun getItemCount(): Int = items.size
}
