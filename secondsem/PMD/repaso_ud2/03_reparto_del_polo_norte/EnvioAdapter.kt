package com.example.pmdm

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EnvioAdapter(
    private val envios: MutableList<Envio>,
    private val onCambiarEstado: (Int) -> Unit
) : RecyclerView.Adapter<EnvioAdapter.EnvioViewHolder>() {

    class EnvioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCodigo: TextView = view.findViewById(R.id.tvCodigo)
        val tvRegalo: TextView = view.findViewById(R.id.tvRegalo)
        val tvPrioridad: TextView = view.findViewById(R.id.tvPrioridad)
        val tvEstado: TextView = view.findViewById(R.id.tvEstado)
        val btnEstado: Button = view.findViewById(R.id.btnEstado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EnvioViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_envio, parent, false)
        return EnvioViewHolder(vista)
    }

    override fun onBindViewHolder(holder: EnvioViewHolder, position: Int) {
        val envio = envios[position]
        holder.tvCodigo.text = envio.codigo
        holder.tvRegalo.text = envio.regalo
        holder.tvPrioridad.text = "Prioridad: ${envio.prioridad}"
        holder.tvEstado.text = if (envio.entregado) "Estado: Entregado" else "Estado: Pendiente"
        // El botón muestra la ACCIÓN que hará (no el estado actual)
        holder.btnEstado.text = if (envio.entregado) "Pendiente" else "Entregar"

        holder.btnEstado.setOnClickListener {
            val pos = holder.bindingAdapterPosition      // posición ACTUAL (sigue valiendo tras ordenar)
            if (pos != RecyclerView.NO_POSITION) onCambiarEstado(pos)
        }
    }

    override fun getItemCount(): Int = envios.size
}
