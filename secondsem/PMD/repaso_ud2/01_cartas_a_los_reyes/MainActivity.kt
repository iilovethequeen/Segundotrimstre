package com.example.pmdm

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // ---- DATOS ----
    private val regalos = mutableListOf<Regalo>()   // colección ORIGINAL (nunca se borra al filtrar)
    private val visibles = mutableListOf<Regalo>()  // lo que se ve ahora en pantalla (todos o económicos)
    private val textos = mutableListOf<String>()    // los Strings que pinta el ArrayAdapter
    private var verSoloEconomicos = false           // estado del filtro

    // ---- VISTAS ----
    private lateinit var etRegalo: EditText
    private lateinit var etDestinatario: EditText
    private lateinit var etPrecio: EditText
    private lateinit var btnAgregar: Button
    private lateinit var btnFiltrar: Button
    private lateinit var tvResumen: TextView
    private lateinit var lvRegalos: ListView
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1) Localizar controles
        etRegalo = findViewById(R.id.etRegalo)
        etDestinatario = findViewById(R.id.etDestinatario)
        etPrecio = findViewById(R.id.etPrecio)
        btnAgregar = findViewById(R.id.btnAgregar)
        btnFiltrar = findViewById(R.id.btnFiltrar)
        tvResumen = findViewById(R.id.tvResumen)
        lvRegalos = findViewById(R.id.lvRegalos)

        // 2) Conectar ListView + ArrayAdapter con la lista de textos
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, textos)
        lvRegalos.adapter = adapter

        // 3) Eventos
        btnAgregar.setOnClickListener { agregarRegalo() }
        btnFiltrar.setOnClickListener {
            verSoloEconomicos = !verSoloEconomicos           // alterna Todos <-> Económicos
            btnFiltrar.text = if (verSoloEconomicos) "Ver todos" else "Ver económicos"
            refrescar()
        }
        lvRegalos.setOnItemClickListener { _, _, position, _ ->
            // CLAVE: 'position' es la posición en la lista VISIBLE, no en la original.
            // Por eso buscamos el objeto en 'visibles' y ese objeto lo quitamos de 'regalos'.
            val regalo = visibles[position]
            regalos.remove(regalo)
            refrescar()
        }

        refrescar()
    }

    private fun agregarRegalo() {
        val nombre = etRegalo.text.toString().trim()
        val destinatario = etDestinatario.text.toString().trim()
        // replace(',', '.') por si el teclado escribe coma; toDoubleOrNull evita crashes (NO usar !!)
        val precio = etPrecio.text.toString().trim().replace(',', '.').toDoubleOrNull()

        when {
            nombre.isEmpty() || destinatario.isEmpty() -> mostrar("Regalo y destinatario no pueden estar vacíos")
            precio == null || !precioValido(precio) -> mostrar("El precio debe ser mayor que 0 y hasta 300 €")
            esDuplicado(regalos, nombre, destinatario) -> mostrar("Ese regalo ya existe para ese destinatario")
            else -> {
                regalos.add(Regalo(nombre, destinatario, precio))
                etRegalo.text.clear(); etDestinatario.text.clear(); etPrecio.text.clear()
                refrescar()
            }
        }
    }

    /** Recalcula lo visible, actualiza el adapter y el resumen. Se llama tras CUALQUIER cambio. */
    private fun refrescar() {
        visibles.clear()
        visibles.addAll(if (verSoloEconomicos) soloEconomicos(regalos) else regalos)

        textos.clear()
        textos.addAll(visibles.map { textoFila(it) })
        adapter.notifyDataSetChanged()

        tvResumen.text = "Total: ${regalos.size} | Visibles: ${visibles.size} | " +
                "Importe total: ${formatoEuros(precioTotal(regalos))}"
    }

    private fun mostrar(mensaje: String) = Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
}
