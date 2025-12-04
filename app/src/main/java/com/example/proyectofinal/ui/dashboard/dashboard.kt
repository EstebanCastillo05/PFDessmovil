package com.example.proyectofinal.ui.dashboard

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectofinal.R
import com.example.proyectofinal.data.models.Destino
import com.example.proyectofinal.data.models.User
import com.example.proyectofinal.data.network.ApiClient
import com.example.proyectofinal.ui.detail.DetailActivity
import com.example.proyectofinal.ui.login.Login
import com.example.proyectofinal.ui.profile.ProfileActivity
import com.example.proyectofinal.ui.adapters.DestinoAdapter
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    companion object {
        val destinosGlobal = mutableListOf<Destino>()
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DestinoAdapter
    private val destinos = mutableListOf<Destino>()
    private var currentUser: User? = null
    private lateinit var btnProfile: ImageView

    private val profileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val updatedUser: User? = result.data?.getParcelableExtra("updatedUser")
            updatedUser?.let {
                currentUser = it
                updateProfilePicture(it)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        currentUser = intent.getParcelableExtra("user_data")

        btnProfile = findViewById(R.id.btnProfile)
        val btnLogout = findViewById<ImageView>(R.id.btnLogout)
        recyclerView = findViewById(R.id.recyclerDestinos)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = DestinoAdapter(destinos) { destinoSeleccionado ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("destino_id", destinoSeleccionado.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        if (currentUser != null) updateProfilePicture(currentUser!!)

        btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("user_data", currentUser)
            profileLauncher.launch(intent)
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        cargarDestinos()
    }

    private fun updateProfilePicture(user: User) {
        if (!user.photoUrl.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(user.photoUrl, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                btnProfile.setImageBitmap(bitmap)
            } catch (e: Exception) {
                btnProfile.setImageResource(R.drawable.ic_launcher_background)
            }
        } else {
            btnProfile.setImageResource(R.drawable.ic_launcher_background)
        }
    }

    private fun cargarDestinos() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.service.getDestinos()

                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()

                    destinos.clear()
                    destinos.addAll(lista)

                    destinosGlobal.clear()
                    destinosGlobal.addAll(lista)

                    adapter.notifyDataSetChanged()

                } else {
                    Toast.makeText(this@DashboardActivity, "Error al cargar destinos", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@DashboardActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
