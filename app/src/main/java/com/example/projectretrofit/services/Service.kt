package com.example.projectretrofit.services

import com.example.projectretrofit.data.CharacterDetail
import com.example.projectretrofit.data.CharacterResponse
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Endpoints de la API de Dragon Ball que consume la app.
 */
interface RetrofitService {

    @GET("characters")
    suspend fun getCharacters(@Query("limit") limite: Int): CharacterResponse

    @GET("characters/{id}")
    suspend fun getCharacterDetail(@Path("id") id: Int): CharacterDetail
}

/**
 * Cliente unico de Retrofit para toda la app.
 * "by lazy" crea el cliente una sola vez, la primera vez que se usa.
 */
object RetrofitInstance {

    private const val BASE_URL = "https://dragonball-api.com/api/"
    private const val TIEMPO_ESPERA_SEGUNDOS = 15L

    /** Cantidad de personajes que se piden en el catalogo. */
    const val LIMITE_PERSONAJES = 100

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(TIEMPO_ESPERA_SEGUNDOS, TimeUnit.SECONDS)
            .readTimeout(TIEMPO_ESPERA_SEGUNDOS, TimeUnit.SECONDS)
            .build()
    }

    val service: RetrofitService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RetrofitService::class.java)
    }
}
