package com.example.gamenight.dto
import com.example.gamenight.api.GameApiService
import com.example.gamenight.models.Game

class GameDao {
    suspend fun getAllGames(): List<Game> {

        return GameApiService.api.getAllGames()
    }
}
