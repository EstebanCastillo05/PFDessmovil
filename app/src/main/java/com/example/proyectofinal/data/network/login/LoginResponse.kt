package com.example.proyectofinal.data.network.Login

import com.example.proyectofinal.data.models.User

data class LoginResponse(
    val message: String,
    val user: User? = null

)