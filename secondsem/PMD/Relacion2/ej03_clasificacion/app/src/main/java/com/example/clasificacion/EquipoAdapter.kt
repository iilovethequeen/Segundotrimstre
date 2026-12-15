package com.example.clasificacion

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EquipoAdapter(private val items: List<Equipo>) :
    RecyclerView.Adapter<EquipoAdapter.EquipoViewHolder>() {

    /** Equipo destacado como líder (ampliación); null = no destacar. */
    var destacado: Equipo? = null

    class EquipoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombre)
        val tvPuntos: TextView = view.findViewById(R.id.tvPuntos)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EquipoViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_equipo, parent, false)
        return EquipoViewHolder(v)
    }

    override fun onBindViewHolder(holder: EquipoViewHolder, position: Int) {
        val e = items[position]
        val esLider = e == destacado
        holder.tvNombre.text = "${position + 1}. ${e.nombre}" + if (esLider) "  ★" else ""
        holder.tvNombre.setTypeface(null, if (esLider) Typeface.BOLD else Typeface.NORMAL)
        holder.tvPuntos.text = "${e.puntos} pts (${e.victorias}V ${e.empates}E)"
    }

    override fun getItemCount(): Int = items.size
}
