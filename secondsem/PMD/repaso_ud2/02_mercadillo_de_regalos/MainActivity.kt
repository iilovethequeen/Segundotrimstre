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

    private val pedidos = mutableListOf<PedidoRegalo>()

    private lateinit var etComprador: EditText
    private lateinit var etRegalo: EditText
    private lateinit var etUnidades: EditText
    private lateinit var etPrecio: EditText
    private lateinit var btnAgregar: Button
    private lateinit var tvResumen: TextView
    private lateinit var rvPedidos: RecyclerView
    private lateinit var adapter: PedidoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etComprador = findViewById(R.id.etComprador)
        etRegalo = findViewById(R.id.etRegalo)
        etUnidades = findViewById(R.id.etUnidades)
        etPrecio = findViewById(R.id.etPrecio)
        btnAgregar = findViewById(R.id.btnAgregar)
        tvResumen = findViewById(R.id.tvResumen)
        rvPedidos = findViewById(R.id.rvPedidos)

        // RecyclerView necesita SIEMPRE un LayoutManager + un Adapter
        adapter = PedidoAdapter(pedidos) { posicion -> eliminarPedido(posicion) }
        rvPedidos.layoutManager = LinearLayoutManager(this)
        rvPedidos.adapter = adapter

        btnAgregar.setOnClickListener { agregarPedido() }
        actualizarResumen()
    }

    private fun agregarPedido() {
        val comprador = etComprador.text.toString().trim()
        val regalo = etRegalo.text.toString().trim()
        val unidades = etUnidades.text.toString().trim().toIntOrNull()
        val precio = etPrecio.text.toString().trim().replace(',', '.').toDoubleOrNull()

        when {
            comprador.isEmpty() || regalo.isEmpty() -> mostrar("Comprador y regalo no pueden estar vacíos")
            unidades == null || !unidadesValidas(unidades) -> mostrar("Las unidades deben estar entre 1 y 20")
            precio == null || !precioValido(precio) -> mostrar("El precio debe estar entre 0 y 150 €")
            else -> {
                pedidos.add(PedidoRegalo(comprador, regalo, unidades, precio))
                adapter.notifyItemInserted(pedidos.size - 1)   // aviso de UN elemento nuevo al final
                etComprador.text.clear(); etRegalo.text.clear()
                etUnidades.text.clear(); etPrecio.text.clear()
                actualizarResumen()
            }
        }
    }

    private fun eliminarPedido(posicion: Int) {
        pedidos.removeAt(posicion)
        adapter.notifyItemRemoved(posicion)                                   // animación de borrado
        adapter.notifyItemRangeChanged(posicion, pedidos.size - posicion)     // reajusta las posiciones siguientes
        actualizarResumen()
    }

    private fun actualizarResumen() {
        tvResumen.text = "Pedidos: ${pedidos.size} | Total: ${formatoEuros(totalPedidos(pedidos))}"
    }

    private fun mostrar(mensaje: String) = Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
}
