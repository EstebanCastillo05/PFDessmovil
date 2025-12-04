package com.example.proyectofinal.data.network.Registro

import com.example.proyectofinal.data.models.User

data class RegistroResponse(
    val message: String,
    val user: User? = null
)