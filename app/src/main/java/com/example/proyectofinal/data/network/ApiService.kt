package com.example.proyectofinal.data.network

import com.example.proyectofinal.data.models.Destino
import com.example.proyectofinal.data.models.User
import com.example.proyectofinal.data.network.Login.LoginRequest
import com.example.proyectofinal.data.network.Login.LoginResponse
import com.example.proyectofinal.data.network.Registro.RegistroRequest
import com.example.proyectofinal.data.network.Registro.RegistroResponse
import com.example.proyectofinal.data.network.Profile.ChangePassRequest
import com.example.proyectofinal.data.network.Profile.ChangePassResponse
import com.example.proyectofinal.data.network.ChangeAvatar.ChangeAvatarRequest
import com.example.proyectofinal.data.network.ChangeAvatar.ChangeAvatarResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("register")
    suspend fun register(@Body request: RegistroRequest): Response<RegistroResponse>

    @POST("changepass")
    suspend fun changePassword(@Body request: ChangePassRequest): Response<ChangePassResponse>

    @POST("users/avatar")
    suspend fun changeAvatar(@Body request: ChangeAvatarRequest): Response<ChangeAvatarResponse>

    @GET("destinos")
    suspend fun getDestinos(): Response<List<Destino>>
}