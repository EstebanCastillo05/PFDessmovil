package com.example.proyectofinal.ui.adapters

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectofinal.R
import com.example.proyectofinal.data.models.Destino

class DestinoAdapter(
    private val listaDestinos: List<Destino>,
    private val onClick: (Destino) -> Unit
) : RecyclerView.Adapter<DestinoAdapter.DestinoViewHolder>() {

    class DestinoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgFoto: ImageView = view.findViewById(R.id.imgFoto)
        val txtNombre: TextView = view.findViewById(R.id.txtNombre)
        val txtDescripcion: TextView = view.findViewById(R.id.txtDescripcion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DestinoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_destino, parent, false)
        return DestinoViewHolder(view)
    }

    override fun onBindViewHolder(holder: DestinoViewHolder, position: Int) {
        val destino = listaDestinos[position]

        holder.txtNombre.text = destino.title

        // Mostrar solo una parte de la descripción si es muy larga
        val shortDesc = if (destino.description.length > 50)
            "${destino.description.substring(0, 50)}..."
        else destino.description
        holder.txtDescripcion.text = shortDesc

        // Manejo de Imagen Base64
        if (!destino.imageUrl.isNullOrEmpty()) {
            try {
                // Limpiar cabeceras si vinieran
                val cleanBase64 = if (destino.imageUrl.contains(","))
                    destino.imageUrl.split(",")[1]
                else destino.imageUrl

                val decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                holder.imgFoto.setImageBitmap(bitmap)
            } catch (e: Exception) {
                holder.imgFoto.setImageResource(R.drawable.ic_launcher_background)
            }
        } else {
            holder.imgFoto.setImageResource(R.drawable.ic_launcher_background)
        }

        // Click Listener para ir al Detalle
        holder.itemView.setOnClickListener {
            onClick(destino)
        }
    }

    override fun getItemCount(): Int = listaDestinos.size
}