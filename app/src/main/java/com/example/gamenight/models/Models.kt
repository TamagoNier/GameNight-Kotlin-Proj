package com.example.gamenight.models

data class Game(
    val id : Int,
    val name : String
)

data class Vote(
    val pairId: Int,
    val winner: String
)

data class VotingSession(
    val accessCode: String = "",
    val votes: List<Vote> = emptyList(),
    val selectedGames: List<Game> = emptyList(),
    val nbVoters: Int = 0,
    val connectedVoters : Int = 1,
    val finishedVotes : Int = 0,
    val isActive: Boolean = true
){
    fun isReady(): Boolean
    {
        return connectedVoters >= nbVoters
    }

}