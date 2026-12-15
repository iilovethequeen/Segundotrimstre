package com.example.biblioteca

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LibroAdapter(
    private val items: List<Libro>,
    private val onCambiarEstado: (Int) -> Unit
) : RecyclerView.Adapter<LibroAdapter.LibroViewHolder>() {

    class LibroViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView = view.findViewById(R.id.tvTitulo)
        val tvDetalle: TextView = view.findViewById(R.id.tvDetalle)
        val btnEstado: Button = view.findViewById(R.id.btnEstado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_libro, parent, false)
        return LibroViewHolder(v)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val l = items[position]
        holder.tvTitulo.text = l.titulo
        holder.tvDetalle.text = "ISBN ${l.isbn} · ${if (l.disponible) "Disponible" else "Prestado"}"
        holder.btnEstado.text = if (l.disponible) "Prestar" else "Devolver"
        holder.btnEstado.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onCambiarEstado(pos)
        }
    }

    override fun getItemCount(): Int = items.size
}
