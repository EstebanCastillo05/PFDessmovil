package com.example.proyectofinal.data.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: Int,
    val username: String,
    val email: String,
    val name: String?,
    @SerializedName("photoUrl")
    var photoUrl: String? = null,
    val isFirstLogin: Boolean
) : Parcelable