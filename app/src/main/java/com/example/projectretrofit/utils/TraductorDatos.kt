package com.example.projectretrofit.utils

import android.content.Context
import com.example.projectretrofit.R

/**
 * Traduce al espanol los valores que la API devuelve en ingles (raza y genero).
 * Si llega un valor que no esta en la tabla, se muestra tal como viene de la API.
 */
object TraductorDatos {

    private val razas = mapOf(
        "saiyan" to R.string.raza_saiyan,
        "namekian" to R.string.raza_namekian,
        "human" to R.string.raza_human,
        "majin" to R.string.raza_majin,
        "frieza race" to R.string.raza_frieza,
        "android" to R.string.raza_android,
        "jiren race" to R.string.raza_jiren,
        "god" to R.string.raza_god,
        "angel" to R.string.raza_angel,
        "evil" to R.string.raza_evil,
        "unknown" to R.string.raza_desconocida
    )

    private val generos = mapOf(
        "male" to R.string.genero_masculino,
        "female" to R.string.genero_femenino,
        "unknown" to R.string.genero_desconocido
    )

    fun raza(context: Context, valor: String?): String = traducir(context, valor, razas)

    fun genero(context: Context, valor: String?): String = traducir(context, valor, generos)

    private fun traducir(context: Context, valor: String?, tabla: Map<String, Int>): String {
        if (valor.isNullOrBlank()) return context.getString(R.string.dato_no_disponible)
        val idTexto = tabla[valor.trim().lowercase()] ?: return valor
        return context.getString(idTexto)
    }
}
