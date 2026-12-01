package com.example.projectretrofit.data

import com.google.gson.annotations.SerializedName

/**
 * Personaje tal como llega en la lista de GET characters.
 * Se usa para pintar cada tarjeta del catalogo.
 */
data class Character(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val nombre: String,
    @SerializedName("image") val imagen: String,
    @SerializedName("race") val raza: String?,
    @SerializedName("ki") val ki: String?
)
