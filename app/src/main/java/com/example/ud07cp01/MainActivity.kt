package com.example.ud07cp01

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.ud07cp01.adapter.PeliculaAdapter
import com.example.ud07cp01.model.Pelicula
import com.example.ud07cp01.provider.PeliculaProvider
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private val peliculas = mutableListOf<Pelicula>()
    private lateinit var adapter: PeliculaAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefresh: SwipeRefreshLayout

    // Recibe el nuevo nombre desde EditarActivity y actualiza la lista
    private val editarLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data
            if (result.resultCode == RESULT_OK && data != null) {
                val id = data.getIntExtra(EXTRA_ID, -1)
                val nombre = data.getStringExtra(EXTRA_NOMBRE)
                val posicion = peliculas.indexOfFirst { it.id == id }
                if (nombre != null && posicion != -1) {
                    peliculas[posicion].nombre = nombre
                    adapter.notifyItemChanged(posicion)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        swipeRefresh = findViewById(R.id.swipeRefresh)

        adapter = PeliculaAdapter(peliculas) { pelicula ->
            val intent = Intent(this, DetalleActivity::class.java)
            intent.putExtra(EXTRA_ID, pelicula.id)
            intent.putExtra(EXTRA_NOMBRE, pelicula.nombre)
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Deslizar hacia abajo recarga la lista
        swipeRefresh.setOnRefreshListener {
            recargar()
            swipeRefresh.isRefreshing = false
        }

        recargar()
    }

    private fun recargar() {
        peliculas.clear()
        // Copias para que editar un nombre no modifique los datos originales
        peliculas.addAll(PeliculaProvider.listaCarga.map { it.copy() })
        adapter.notifyDataSetChanged()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_recargar -> {
            recargar()
            Snackbar.make(recyclerView, R.string.lista_recargada, Snackbar.LENGTH_SHORT).show()
            true
        }
        R.id.action_limpiar -> {
            confirmarLimpiar()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    private fun confirmarLimpiar() {
        AlertDialog.Builder(this)
            .setTitle(R.string.eliminar_todas)
            .setMessage(R.string.confirmar_limpiar)
            .setNegativeButton(R.string.cerrar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                val total = peliculas.size
                peliculas.clear()
                adapter.notifyItemRangeRemoved(0, total)
                Snackbar.make(recyclerView, R.string.lista_eliminada, Snackbar.LENGTH_SHORT).show()
            }
            .show()
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val posicion = adapter.posicionSeleccionada
        if (posicion !in peliculas.indices) return super.onContextItemSelected(item)
        val pelicula = peliculas[posicion]
        return when (item.itemId) {
            PeliculaAdapter.MENU_ELIMINAR -> {
                confirmarEliminar(pelicula)
                true
            }
            PeliculaAdapter.MENU_EDITAR -> {
                val intent = Intent(this, EditarActivity::class.java)
                intent.putExtra(EXTRA_ID, pelicula.id)
                intent.putExtra(EXTRA_NOMBRE, pelicula.nombre)
                intent.putExtra(EXTRA_IMAGEN, pelicula.imagen)
                editarLauncher.launch(intent)
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun confirmarEliminar(pelicula: Pelicula) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_titulo, pelicula.nombre))
            .setMessage(getString(R.string.confirmar_eliminar, pelicula.nombre))
            .setNegativeButton(R.string.cerrar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                val posicion = peliculas.indexOf(pelicula)
                if (posicion != -1) {
                    peliculas.removeAt(posicion)
                    adapter.notifyItemRemoved(posicion)
                }
            }
            .show()
    }

    companion object {
        const val EXTRA_ID = "id"
        const val EXTRA_NOMBRE = "nombre"
        const val EXTRA_IMAGEN = "imagen"
    }
}
