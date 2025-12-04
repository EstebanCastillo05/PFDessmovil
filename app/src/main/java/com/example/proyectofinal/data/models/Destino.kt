package com.example.proyectofinal.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Destino(
    val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val latitude: Double,
    val longitude: Double,
    val rating: Double
) : Parcelable