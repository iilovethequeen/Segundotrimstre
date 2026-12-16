package com.example.pmdm

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val envios = mutableListOf<Envio>()

    private lateinit var etCodigo: EditText
    private lateinit var etRegalo: EditText
    private lateinit var etPrioridad: EditText
    private lateinit var btnAgregar: Button
    private lateinit var btnOrdenar: Button
    private lateinit var tvResumen: TextView
    private lateinit var rvEnvios: RecyclerView
    private lateinit var adapter: EnvioAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etCodigo = findViewById(R.id.etCodigo)
        etRegalo = findViewById(R.id.etRegalo)
        etPrioridad = findViewById(R.id.etPrioridad)
        btnAgregar = findViewById(R.id.btnAgregar)
        btnOrdenar = findViewById(R.id.btnOrdenar)
        tvResumen = findViewById(R.id.tvResumen)
        rvEnvios = findViewById(R.id.rvEnvios)

        adapter = EnvioAdapter(envios) { posicion -> cambiarEstado(posicion) }
        rvEnvios.layoutManager = LinearLayoutManager(this)
        rvEnvios.adapter = adapter

        btnAgregar.setOnClickListener { agregarEnvio() }
        btnOrdenar.setOnClickListener { ordenarEnvios() }
        actualizarResumen()
    }

    private fun agregarEnvio() {
        val codigo = etCodigo.text.toString().trim()
        val regalo = etRegalo.text.toString().trim()
        val prioridad = etPrioridad.text.toString().trim().toIntOrNull()

        when {
            codigo.isEmpty() || regalo.isEmpty() -> mostrar("Código y regalo no pueden estar vacíos")
            prioridad == null || !prioridadValida(prioridad) -> mostrar("La prioridad debe estar entre 1 y 5")
            codigoRepetido(envios, codigo) -> mostrar("Ya existe un envío con ese código")
            else -> {
                envios.add(Envio(codigo, regalo, prioridad, entregado = false))  // nuevo = pendiente
                adapter.notifyItemInserted(envios.size - 1)
                etCodigo.text.clear(); etRegalo.text.clear(); etPrioridad.text.clear()
                actualizarResumen()
            }
        }
    }

    private fun cambiarEstado(posicion: Int) {
        val envio = envios[posicion]
        // data class es inmutable (val): creamos una COPIA con el estado invertido y la ponemos en su sitio
        envios[posicion] = envio.copy(entregado = !envio.entregado)
        adapter.notifyItemChanged(posicion)       // solo se repinta esa fila
        actualizarResumen()
    }

    private fun ordenarEnvios() {
        envios.sortWith(ordenEnvios)              // ordena la MISMA lista (el adapter la comparte)
        adapter.notifyDataSetChanged()            // cambia el orden de todo -> aviso general
        // Los botones siguen bien porque usamos bindingAdapterPosition (posición actual, no la vieja)
    }

    private fun actualizarResumen() {
        tvResumen.text = "Total: ${envios.size} | Pendientes: ${contarPendientes(envios)} | " +
                "Entregados: ${contarEntregados(envios)}"
    }

    private fun mostrar(mensaje: String) = Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
}
