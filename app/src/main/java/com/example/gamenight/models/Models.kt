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