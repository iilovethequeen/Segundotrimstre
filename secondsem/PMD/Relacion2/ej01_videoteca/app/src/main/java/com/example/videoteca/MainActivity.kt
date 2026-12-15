package com.example.videoteca

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val todas = mutableListOf<Pelicula>()   // lista completa: nunca se borra al filtrar
    private var soloCortos = false
    private val adapter = PeliculaAdapter()

    private lateinit var tvResumen: TextView
    private lateinit var btnFiltrar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etTitulo = findViewById<EditText>(R.id.etTitulo)
        val etGenero = findViewById<EditText>(R.id.etGenero)
        val etMinutos = findViewById<EditText>(R.id.etMinutos)
        val btnAgregar = findViewById<Button>(R.id.btnAgregar)
        btnFiltrar = findViewById(R.id.btnFiltrar)
        tvResumen = findViewById(R.id.tvResumen)
        val rv = findViewById<RecyclerView>(R.id.rvPeliculas)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnAgregar.setOnClickListener {
            when (val r = crearPelicula(
                etTitulo.text.toString(), etGenero.text.toString(), etMinutos.text.toString()
            )) {
                is Resultado.Ok -> {
                    todas.add(r.valor)
                    etTitulo.text.clear(); etGenero.text.clear(); etMinutos.text.clear()
                    refrescar()
                }
                is Resultado.Error -> Toast.makeText(this, r.mensaje, Toast.LENGTH_SHORT).show()
            }
        }

        btnFiltrar.setOnClickListener {
            soloCortos = !soloCortos
            refrescar()
        }
        refrescar()
    }

    private fun refrescar() {
        val visibles = if (soloCortos) filtrarCortos(todas) else todas.toList()
        adapter.actualizar(visibles)
        tvResumen.text = textoResumen(todas.size, visibles.size, soloCortos)
        btnFiltrar.text = if (soloCortos) "Mostrar todos" else "Mostrar cortos"
    }
}
