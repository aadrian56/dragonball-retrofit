package com.example.projectretrofit.main

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.projectretrofit.R
import com.example.projectretrofit.adapter.CharacterAdapter
import com.example.projectretrofit.data.Character
import com.example.projectretrofit.databinding.PantallawebBinding
import com.example.projectretrofit.services.RetrofitInstance
import com.example.projectretrofit.utils.NetworkUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Catalogo de personajes: consume GET characters con Retrofit,
 * los muestra en una cuadricula y permite filtrarlos por nombre.
 */
class Pantalla : AppCompatActivity() {

    private lateinit var binding: PantallawebBinding
    private val retrofitService = RetrofitInstance.service
    private val characterAdapter = CharacterAdapter { personaje -> abrirDetalle(personaje) }

    /** Lista completa descargada de la API; el buscador filtra sobre ella sin volver a llamar a la red. */
    private var listaCompleta: List<Character> = emptyList()
    private var cargando = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = PantallawebBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // En horizontal se oculta el subtitulo (res/values-land/bools.xml)
        binding.personajesSubtitulo.isVisible = resources.getBoolean(R.bool.mostrar_subtitulo_catalogo)

        configurarLista()
        configurarBuscador()
        binding.btnReintentar.setOnClickListener { cargarPersonajes() }

        cargarPersonajes()
    }

    private fun configurarLista() {
        // 3 columnas en vertical, 5 en horizontal y 6 en tablet (res/values*/integers.xml)
        val columnas = resources.getInteger(R.integer.columnas_catalogo)
        binding.recycler.layoutManager = GridLayoutManager(this, columnas)
        binding.recycler.setHasFixedSize(true)
        binding.recycler.adapter = characterAdapter
    }

    private fun configurarBuscador() {
        binding.buscador.doAfterTextChanged { texto -> filtrar(texto?.toString().orEmpty()) }
        binding.buscador.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                ocultarTeclado()
                true
            } else {
                false
            }
        }
    }

    private fun cargarPersonajes() {
        if (!NetworkUtils.hayConexion(this)) {
            mostrarMensaje(getString(R.string.error_sin_conexion), mostrarReintentar = true)
            return
        }

        mostrarCargando()
        lifecycleScope.launch {
            try {
                val respuesta = retrofitService.getCharacters(RetrofitInstance.LIMITE_PERSONAJES)
                listaCompleta = respuesta.items
                cargando = false
                filtrar(binding.buscador.text?.toString().orEmpty())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error al cargar los personajes", e)
                mostrarMensaje(getString(R.string.error_carga), mostrarReintentar = true)
            }
        }
    }

    private fun filtrar(texto: String) {
        val busqueda = texto.trim()
        val filtrados = if (busqueda.isEmpty()) {
            listaCompleta
        } else {
            listaCompleta.filter { it.nombre.contains(busqueda, ignoreCase = true) }
        }
        characterAdapter.submitList(filtrados)

        if (cargando) return
        if (filtrados.isEmpty()) {
            mostrarMensaje(getString(R.string.sin_resultados), mostrarReintentar = false)
        } else {
            mostrarLista()
        }
    }

    private fun abrirDetalle(personaje: Character) {
        val intent = Intent(this, DetallePersonaje::class.java)
            .putExtra(DetallePersonaje.EXTRA_ID, personaje.id)
        startActivity(intent)
    }

    // ----- Estados de la pantalla -----

    private fun mostrarCargando() {
        cargando = true
        binding.progreso.isVisible = true
        binding.recycler.isVisible = false
        binding.contenedorMensaje.isVisible = false
    }

    private fun mostrarLista() {
        binding.progreso.isVisible = false
        binding.recycler.isVisible = true
        binding.contenedorMensaje.isVisible = false
    }

    private fun mostrarMensaje(mensaje: String, mostrarReintentar: Boolean) {
        cargando = false
        binding.progreso.isVisible = false
        binding.recycler.isVisible = false
        binding.contenedorMensaje.isVisible = true
        binding.txtMensaje.text = mensaje
        binding.btnReintentar.isVisible = mostrarReintentar
    }

    private fun ocultarTeclado() {
        val teclado = getSystemService(InputMethodManager::class.java)
        teclado.hideSoftInputFromWindow(binding.buscador.windowToken, 0)
        binding.buscador.clearFocus()
    }

    companion object {
        private const val TAG = "Pantalla"
    }
}
