package com.example.projectretrofit.data

import com.google.gson.annotations.SerializedName

/**
 * Respuesta paginada de GET characters: la lista de personajes viene dentro de "items".
 */
data class CharacterResponse(
    @SerializedName("items") val items: List<Character>
)
