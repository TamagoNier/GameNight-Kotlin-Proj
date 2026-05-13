package com.example.gamenight.models

data class Game(
    val id : Int,
    val name : String
)

data class Vote(
    val pairId: Int,
    val winner: String,
    val loser: String
)

data class VotingSession(
    val selectedGames: List<String> = emptyList(),
    val votes: List<Vote> = emptyList()
)

class GameDao {
    fun getAllGames(): List<String> {
        return listOf(
            "Peak",
            "Lethal Comp.",
            "Fortnite",
            "Valorant",
            "CS2",
            "Dota 2",
            "LoL",
            "Minecraft"
        )
    }
}

