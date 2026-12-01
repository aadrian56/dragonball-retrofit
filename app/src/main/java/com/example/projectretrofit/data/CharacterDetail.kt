package com.example.projectretrofit.data

import com.google.gson.annotations.SerializedName

/**
 * Detalle completo de un personaje (GET characters/{id}).
 * Los campos opcionales aceptan null porque la API no siempre los envia.
 */
data class CharacterDetail(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val nombre: String,
    @SerializedName("image") val imagen: String,
    @SerializedName("ki") val ki: String?,
    @SerializedName("maxKi") val maxKi: String?,
    @SerializedName("race") val raza: String?,
    @SerializedName("gender") val genero: String?,
    @SerializedName("description") val descripcion: String?
)
