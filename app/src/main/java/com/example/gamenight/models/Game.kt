package com.example.gamenight.models

import androidx.lifecycle.LiveData


data class Game(
    val id : Int,
    val name : String
)

class GameDao {
    fun getAllGames(): List<String>
    {
        return listOf<String>("Peak", "Lethal Comp.", "Fortnite")
    }
}

