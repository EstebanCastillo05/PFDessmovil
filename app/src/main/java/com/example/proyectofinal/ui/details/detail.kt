package com.example.proyectofinal.ui.detail

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectofinal.R
import com.example.proyectofinal.data.models.Destino
import com.example.proyectofinal.ui.dashboard.DashboardActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class DetailActivity : AppCompatActivity(), OnMapReadyCallback {

    private var destino: Destino? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val destinoId = intent.getIntExtra("destino_id", -1)

        destino = DashboardActivity.destinosGlobal.firstOrNull { d -> d.id == destinoId }

        if (destino == null) {
            Toast.makeText(this, "No se encontró el destino", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupUI()
        setupMap()
    }

    private fun setupUI() {
        val txtTitulo = findViewById<TextView>(R.id.txtTitulo)
        val txtDesc = findViewById<TextView>(R.id.txtDescripcion)
        val txtRating = findViewById<TextView>(R.id.txtRating)
        val imgDetalle = findViewById<ImageView>(R.id.imgDetalle)

        destino?.let { d ->
            txtTitulo.text = d.title
            txtDesc.text = d.description
            txtRating.text = d.rating.toString()

            if (!d.imageUrl.isNullOrEmpty()) {
                try {
                    val clean64 = if (d.imageUrl.contains(",")) d.imageUrl.split(",")[1] else d.imageUrl
                    val bytes = Base64.decode(clean64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    imgDetalle.setImageBitmap(bitmap)
                } catch (e: Exception) { }
            }
        }
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        destino?.let { d ->
            val ubicacion = LatLng(d.latitude, d.longitude)

            googleMap.addMarker(
                MarkerOptions()
                    .position(ubicacion)
                    .title(d.title)
            )

            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacion, 15f))
            googleMap.mapType = GoogleMap.MAP_TYPE_NORMAL
        }
    }
}
