package com.example.projectretrofit.main

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.projectretrofit.R
import com.example.projectretrofit.data.CharacterDetail
import com.example.projectretrofit.databinding.DetallepersonajeBinding
import com.example.projectretrofit.services.RetrofitInstance
import com.example.projectretrofit.utils.NetworkUtils
import com.example.projectretrofit.utils.TraductorDatos
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Detalle de un personaje: recibe su id desde el catalogo
 * y consume GET characters/{id} con Retrofit.
 */
class DetallePersonaje : AppCompatActivity() {

    private lateinit var binding: DetallepersonajeBinding
    private val retrofitService = RetrofitInstance.service
    private var idPersonaje = ID_INVALIDO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DetallepersonajeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegresar.setOnClickListener { finish() }
        binding.btnReintentar.setOnClickListener { cargarDetalle() }

        idPersonaje = intent.getIntExtra(EXTRA_ID, ID_INVALIDO)
        if (idPersonaje == ID_INVALIDO) {
            Toast.makeText(this, R.string.error_id_invalido, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        cargarDetalle()
    }

    private fun cargarDetalle() {
        if (!NetworkUtils.hayConexion(this)) {
            mostrarMensaje(getString(R.string.error_sin_conexion))
            return
        }

        mostrarCargando()
        lifecycleScope.launch {
            try {
                val detalle = retrofitService.getCharacterDetail(idPersonaje)
                mostrarDetalle(detalle)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error al cargar el personaje $idPersonaje", e)
                mostrarMensaje(getString(R.string.error_carga))
            }
        }
    }

    private fun mostrarDetalle(detalle: CharacterDetail) {
        val noDisponible = getString(R.string.dato_no_disponible)

        binding.detalleNombre.text = detalle.nombre
        binding.detalleRaza.text = TraductorDatos.raza(this, detalle.raza)
        binding.detalleKi.text = detalle.ki ?: noDisponible
        binding.detalleMaxKi.text = detalle.maxKi ?: noDisponible
        binding.detalleGenero.text = TraductorDatos.genero(this, detalle.genero)
        binding.detalleDescripcion.text = detalle.descripcion?.takeIf { it.isNotBlank() } ?: noDisponible

        binding.detalleFoto.contentDescription = getString(R.string.foto_personaje_desc, detalle.nombre)
        Glide.with(this)
            .load(detalle.imagen)
            .placeholder(R.drawable.ic_logo)
            .error(R.drawable.ic_logo)
            .into(binding.detalleFoto)

        binding.progreso.isVisible = false
        binding.contenedorMensaje.isVisible = false
        binding.contenidoInfo.isVisible = true
    }

    // ----- Estados de la pantalla -----

    private fun mostrarCargando() {
        binding.progreso.isVisible = true
        binding.contenidoInfo.isVisible = false
        binding.contenedorMensaje.isVisible = false
    }

    private fun mostrarMensaje(mensaje: String) {
        binding.progreso.isVisible = false
        binding.contenidoInfo.isVisible = false
        binding.contenedorMensaje.isVisible = true
        binding.txtMensaje.text = mensaje
    }

    companion object {
        const val EXTRA_ID = "extra_id"
        private const val ID_INVALIDO = -1
        private const val TAG = "DetallePersonaje"
    }
}
