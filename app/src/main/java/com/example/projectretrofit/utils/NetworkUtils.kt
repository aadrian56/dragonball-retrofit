package com.example.projectretrofit.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Utilidades de red. Requiere el permiso ACCESS_NETWORK_STATE del AndroidManifest.
 */
object NetworkUtils {

    /** Devuelve true si el dispositivo tiene una red activa con acceso a internet. */
    fun hayConexion(context: Context): Boolean {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        val redActiva = connectivityManager.activeNetwork ?: return false
        val capacidades = connectivityManager.getNetworkCapabilities(redActiva) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
