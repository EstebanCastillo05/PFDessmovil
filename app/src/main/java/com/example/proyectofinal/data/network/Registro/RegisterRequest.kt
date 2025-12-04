package com.example.proyectofinal.data.network.Registro

data class RegistroRequest(
    val username: String,
    val email: String,
    val password: String,
    val name: String
)