package com.example.proyectofinal.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.proyectofinal.R
import com.example.proyectofinal.data.network.ApiClient
import com.example.proyectofinal.data.network.Login.LoginRequest
import com.example.proyectofinal.ui.dashboard.DashboardActivity
import com.example.proyectofinal.ui.profile.ProfileActivity
import com.example.proyectofinal.ui.register.RegistroActivity
import kotlinx.coroutines.launch

class Login : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val userEdit = findViewById<EditText>(R.id.user)
        val passwordEdit = findViewById<EditText>(R.id.password)
        val loginButton = findViewById<Button>(R.id.login)
        val toRegister = findViewById<TextView>(R.id.toRegister)

        loginButton.setOnClickListener {
            val username = userEdit.text.toString().trim()
            val password = passwordEdit.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Ingresa usuario y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val request = LoginRequest(username, password)
                    val response = ApiClient.service.login(request)

                    if (response.isSuccessful && response.body()?.user != null) {
                        val user = response.body()!!.user!!
                        Toast.makeText(this@Login, "¡Bienvenido ${user.name}!", Toast.LENGTH_SHORT).show()

                        if (user.isFirstLogin) {
                            // si es primer login manda a Perfil para cambiar contraseña
                            val intent = Intent(this@Login, ProfileActivity::class.java)
                            intent.putExtra("user_data", user)
                            startActivity(intent)
                        } else {
                            // si no es primer login mandaa Dashboard
                            val intent = Intent(this@Login, DashboardActivity::class.java)
                            intent.putExtra("user_data", user)
                            startActivity(intent)
                        }
                        finish()

                    } else {
                        Toast.makeText(this@Login, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@Login, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        toRegister.setOnClickListener {
            startActivity(Intent(this@Login, RegistroActivity::class.java))
        }
    }
}