package com.example.ud07cp01.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ud07cp01.R
import com.example.ud07cp01.model.Pelicula

class PeliculaAdapter(
    private val peliculas: MutableList<Pelicula>,
    private val onClick: (Pelicula) -> Unit
) : RecyclerView.Adapter<PeliculaAdapter.PeliculaViewHolder>() {

    // Posición del elemento sobre el que se abrió el menú contextual
    var posicionSeleccionada: Int = RecyclerView.NO_POSITION
        private set

    inner class PeliculaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val ivPoster: ImageView = view.findViewById(R.id.ivPoster)
        private val tvNombre: TextView = view.findViewById(R.id.tvNombre)

        fun bind(pelicula: Pelicula) {
            ivPoster.setImageResource(pelicula.imagen)
            tvNombre.text = pelicula.nombre
            itemView.setOnClickListener { onClick(pelicula) }
            itemView.setOnLongClickListener {
                posicionSeleccionada = bindingAdapterPosition
                false // se devuelve false para que se muestre el menú contextual
            }
            itemView.setOnCreateContextMenuListener { menu, _, _ ->
                menu.setHeaderTitle(pelicula.nombre)
                menu.add(0, MENU_ELIMINAR, 0, R.string.eliminar)
                menu.add(0, MENU_EDITAR, 1, R.string.editar)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeliculaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pelicula, parent, false)
        return PeliculaViewHolder(view)
    }

    override fun onBindViewHolder(holder: PeliculaViewHolder, position: Int) =
        holder.bind(peliculas[position])

    override fun getItemCount() = peliculas.size

    companion object {
        const val MENU_ELIMINAR = 1
        const val MENU_EDITAR = 2
    }
}
