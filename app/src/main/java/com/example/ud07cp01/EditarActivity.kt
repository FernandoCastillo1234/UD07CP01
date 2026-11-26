package com.example.ud07cp01

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class EditarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar)

        val id = intent.getIntExtra(MainActivity.EXTRA_ID, -1)
        val etNombre = findViewById<EditText>(R.id.etNombre)
        etNombre.setText(intent.getStringExtra(MainActivity.EXTRA_NOMBRE))
        findViewById<ImageView>(R.id.ivPoster)
            .setImageResource(intent.getIntExtra(MainActivity.EXTRA_IMAGEN, 0))

        findViewById<Button>(R.id.btnCambiar).setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            if (nombre.isEmpty()) {
                etNombre.error = getString(R.string.nombre_vacio)
                return@setOnClickListener
            }
            val data = Intent()
            data.putExtra(MainActivity.EXTRA_ID, id)
            data.putExtra(MainActivity.EXTRA_NOMBRE, nombre)
            setResult(RESULT_OK, data)
            finish()
        }
        findViewById<Button>(R.id.btnCancelar).setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}
