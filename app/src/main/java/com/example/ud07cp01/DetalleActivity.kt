package com.example.ud07cp01

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ud07cp01.provider.PeliculaProvider

class DetalleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val id = intent.getIntExtra(MainActivity.EXTRA_ID, -1)
        val pelicula = PeliculaProvider.listaCarga.firstOrNull { it.id == id }
        if (pelicula == null) {
            finish()
            return
        }
        // El nombre puede haberse editado en la lista
        val nombre = intent.getStringExtra(MainActivity.EXTRA_NOMBRE) ?: pelicula.nombre

        findViewById<TextView>(R.id.tvTitulo).text = nombre
        findViewById<ImageView>(R.id.ivPoster).setImageResource(pelicula.imagen)
        findViewById<TextView>(R.id.tvDescripcion).text =
            getString(R.string.descripcion, pelicula.descripcion)
        findViewById<TextView>(R.id.tvAnho).text = getString(R.string.anho, pelicula.anho)
        findViewById<TextView>(R.id.tvDuracion).text = getString(R.string.duracion, pelicula.duracion)
        findViewById<TextView>(R.id.tvNacionalidad).text =
            getString(R.string.nacionalidad, pelicula.nacionalidad)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
