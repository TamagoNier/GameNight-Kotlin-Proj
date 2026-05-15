package com.example.gamenight.services

import com.example.gamenight.dto.GameDto
import com.example.gamenight.dto.VoteDto
import com.example.gamenight.dto.VotingSessionDto
import com.example.gamenight.models.Game
import com.example.gamenight.models.Vote
import com.example.gamenight.models.VotingSession

class GameService {
    private val gameDao = GameDto()

    suspend fun getGameList(): List<Game> {
        return gameDao.getAllGames()
    }
}

class VoteService {
    private val voteDto = VoteDto();
}

class VotingSessionService {
    private val votingSessionDto = VotingSessionDto()
    private var votingSession = VotingSession()

    fun setSelectedGames(games: List<Game>) {
        votingSession = votingSession.copy(selectedGames = games)
    }

    fun getSelectedGames(): List<Game> {
        return votingSession.selectedGames
    }

    fun addVote(pairId: Int, winner: String) {
        val newVote = Vote(pairId, winner)
        val updatedVotes = votingSession.votes + newVote
        votingSession = votingSession.copy(votes = updatedVotes)
    }

    fun getVotes(): List<Vote> {
        return votingSession.votes
    }

    fun calculateScores(): Map<String, Int> {
        val scores = mutableMapOf<String, Int>()

        votingSession.selectedGames.forEach { game ->
            scores[game.name] = 0
        }

        votingSession.votes.forEach { vote ->
            scores[vote.winner] = (scores[vote.winner] ?: 0) + 1
        }

        return scores
    }

    fun resetSession() {
        votingSession = VotingSession()
    }
}

// Singleton pour exposer une seule instance de chaque service
object AppServices {
    val gameService = GameService()
    val votingSessionService = VotingSessionService()
}
