package com.example.videoteca

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PeliculaAdapter(private var items: List<Pelicula> = emptyList()) :
    RecyclerView.Adapter<PeliculaAdapter.PeliculaViewHolder>() {

    class PeliculaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTituloGenero: TextView = view.findViewById(R.id.tvTituloGenero)
        val tvDuracion: TextView = view.findViewById(R.id.tvDuracion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeliculaViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_pelicula, parent, false)
        return PeliculaViewHolder(v)
    }

    override fun onBindViewHolder(holder: PeliculaViewHolder, position: Int) {
        val p = items[position]
        holder.tvTituloGenero.text = "${p.titulo} (${p.genero})"
        holder.tvDuracion.text = "${p.minutos} min"
    }

    override fun getItemCount(): Int = items.size

    /** Cambia la lista visible (la Activity conserva la lista completa). */
    fun actualizar(nuevos: List<Pelicula>) {
        items = nuevos
        notifyDataSetChanged()
    }
}
