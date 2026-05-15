package com.example.gamenight.api

import com.example.gamenight.BuildConfig
import com.example.gamenight.models.Game
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET

private val BASE_URL = BuildConfig.API_BASE_URL
private val retrofit = Retrofit.Builder()
    .addConverterFactory(GsonConverterFactory.create())
    .addConverterFactory(ScalarsConverterFactory.create())
    .baseUrl(BASE_URL)
    .build()

interface GameApi {
    @GET("/game/")
    suspend fun getAllGames(): List<Game>
}

object GameApiService {
    val api: GameApi by lazy {
        retrofit.create(GameApi::class.java)
    }
}