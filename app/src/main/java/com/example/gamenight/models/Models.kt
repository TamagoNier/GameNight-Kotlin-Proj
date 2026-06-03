package com.example.gamenight.models

import java.io.Serializable

data class Game(
    val id : Int,
    val name : String
) : Serializable

data class Vote(
    val pairId: Int,
    val winner: String
): Serializable

data class VotingSession(
    val accessCode: String = "",
    val votes: List<Vote> = emptyList(),
    val selectedGames: List<Game> = emptyList(),
    val nbVoters: Int = 0,
    val connectedVoters : Int = 1,
    val finishedVotes : Int = 0,
    val isActive: Boolean = true
): Serializable