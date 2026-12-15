package com.example.biblioteca

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val libros = mutableListOf<Libro>()
    private lateinit var adapter: LibroAdapter
    private lateinit var tvResumen: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etIsbn = findViewById<EditText>(R.id.etIsbn)
        val etTitulo = findViewById<EditText>(R.id.etTitulo)
        val btnAgregar = findViewById<Button>(R.id.btnAgregar)
        tvResumen = findViewById(R.id.tvResumen)
        val rv = findViewById<RecyclerView>(R.id.rvLibros)

        adapter = LibroAdapter(libros) { posicion -> cambiarEstado(posicion) }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnAgregar.setOnClickListener {
            when (val r = crearLibro(etIsbn.text.toString(), etTitulo.text.toString(), libros)) {
                is Resultado.Ok -> {
                    libros.add(r.valor)
                    adapter.notifyItemInserted(libros.size - 1)
                    etIsbn.text.clear(); etTitulo.text.clear()
                    actualizarResumen()
                }
                is Resultado.Error -> Toast.makeText(this, r.mensaje, Toast.LENGTH_SHORT).show()
            }
        }
        actualizarResumen()
    }

    private fun cambiarEstado(posicion: Int) {
        val libro = libros[posicion]
        libros[posicion] = libro.copy(disponible = !libro.disponible)  // data class inmutable: se sustituye
        adapter.notifyItemChanged(posicion)                            // solo se redibuja esa fila
        actualizarResumen()
    }

    private fun actualizarResumen() {
        tvResumen.text = textoResumen(libros)
    }
}
