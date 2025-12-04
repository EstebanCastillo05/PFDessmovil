package com.example.proyectofinal.data.network.Profile

data class ChangePassRequest(
    val userId: Int,
    val newPassword: String
)