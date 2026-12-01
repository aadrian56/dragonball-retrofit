package com.example.projectretrofit.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projectretrofit.databinding.InicioBinding

/**
 * Pantalla de bienvenida (actividad LAUNCHER).
 * Muestra la presentacion de la app y un boton que abre el catalogo de personajes.
 */
class Inicio : AppCompatActivity() {

    private lateinit var binding: InicioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = InicioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnVerPersonajes.setOnClickListener {
            startActivity(Intent(this, Pantalla::class.java))
        }
    }
}
