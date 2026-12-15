package com.example.mercadillo

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val pedidos = mutableListOf<Pedido>()
    private lateinit var adapter: PedidoAdapter
    private lateinit var tvResumen: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etCliente = findViewById<EditText>(R.id.etCliente)
        val etUnidades = findViewById<EditText>(R.id.etUnidades)
        val etPrecio = findViewById<EditText>(R.id.etPrecio)
        val btnAgregar = findViewById<Button>(R.id.btnAgregar)
        tvResumen = findViewById(R.id.tvResumen)
        val rv = findViewById<RecyclerView>(R.id.rvPedidos)

        adapter = PedidoAdapter(pedidos) { posicion -> eliminar(posicion) }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnAgregar.setOnClickListener {
            when (val r = crearPedido(
                etCliente.text.toString(), etUnidades.text.toString(), etPrecio.text.toString()
            )) {
                is Resultado.Ok -> {
                    pedidos.add(r.valor)
                    adapter.notifyItemInserted(pedidos.size - 1)
                    etCliente.text.clear(); etUnidades.text.clear(); etPrecio.text.clear()
                    actualizarResumen()
                }
                is Resultado.Error -> Toast.makeText(this, r.mensaje, Toast.LENGTH_SHORT).show()
            }
        }
        actualizarResumen()
    }

    private fun eliminar(posicion: Int) {
        pedidos.removeAt(posicion)
        adapter.notifyItemRemoved(posicion)
        adapter.notifyItemRangeChanged(posicion, pedidos.size - posicion)
        actualizarResumen()
    }

    private fun actualizarResumen() {
        tvResumen.text = textoResumen(pedidos)
    }
}
