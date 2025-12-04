package com.example.proyectofinal.data.network.ChangeAvatar

data class ChangeAvatarRequest(
    val userId: Int,
    val imageBase64: String
)