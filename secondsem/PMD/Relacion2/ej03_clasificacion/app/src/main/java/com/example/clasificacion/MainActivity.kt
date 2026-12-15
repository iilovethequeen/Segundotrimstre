package com.example.clasificacion

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val equipos = mutableListOf<Equipo>()
    private lateinit var adapter: EquipoAdapter
    private lateinit var tvEstado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etEquipo = findViewById<EditText>(R.id.etEquipo)
        val etVictorias = findViewById<EditText>(R.id.etVictorias)
        val etEmpates = findViewById<EditText>(R.id.etEmpates)
        val btnAgregar = findViewById<Button>(R.id.btnAgregar)
        val btnOrdenar = findViewById<Button>(R.id.btnOrdenar)
        tvEstado = findViewById(R.id.tvEstado)
        val rv = findViewById<RecyclerView>(R.id.rvEquipos)

        adapter = EquipoAdapter(equipos)   // misma lista que la Activity: no hay copias desincronizadas
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnAgregar.setOnClickListener {
            when (val r = crearEquipo(
                etEquipo.text.toString(), etVictorias.text.toString(),
                etEmpates.text.toString(), equipos
            )) {
                is Resultado.Ok -> {
                    equipos.add(r.valor)
                    adapter.notifyItemInserted(equipos.size - 1)
                    etEquipo.text.clear(); etVictorias.text.clear(); etEmpates.text.clear()
                    actualizarEstado("Equipo añadido")
                }
                is Resultado.Error -> Toast.makeText(this, r.mensaje, Toast.LENGTH_SHORT).show()
            }
        }

        btnOrdenar.setOnClickListener {
            equipos.sortWith(ORDEN_CLASIFICACION)   // ordena la lista in situ
            adapter.notifyDataSetChanged()          // cambian muchas posiciones a la vez
            actualizarEstado("Clasificación ordenada")
        }
        actualizarEstado("Añade equipos")
    }

    private fun actualizarEstado(mensaje: String) {
        adapter.destacado = lider(equipos)
        adapter.notifyDataSetChanged()
        val media = String.format(Locale.forLanguageTag("es-ES"), "%.2f", mediaPuntos(equipos))
        tvEstado.text = "$mensaje · Equipos: ${equipos.size} · Media: $media pts"
    }
}
