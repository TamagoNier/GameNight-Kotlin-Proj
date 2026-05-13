package com.example.gamenight.services

import androidx.compose.runtime.mutableStateOf
import com.example.gamenight.dto.GameDto
import com.example.gamenight.dto.VoteDto
import com.example.gamenight.dto.VotingSessionDto
import com.example.gamenight.models.Vote
import com.example.gamenight.models.VotingSession
import kotlin.collections.plus

class Services() {

}

class GameService {
    private val gameDao = GameDto()

    fun getGameList(): List<String> {
        return gameDao.getAllGames()
    }
}

class VoteService {
    private val voteDto = VoteDto();
}

class VotingSessionService {
    private val votingSessionDto = VotingSessionDto();
    private val votingSession = mutableStateOf(VotingSession())

    fun setSelectedGames(games: List<String>) {
        votingSession.value = votingSession.value.copy(selectedGames = games)
    }

    fun getSelectedGames(): List<String> {
        return votingSession.value.selectedGames
    }

    fun addVote(pairId: Int, winner: String, loser: String) {
        val newVote = Vote(pairId, winner, loser)
        val updatedVotes = votingSession.value.votes + newVote
        votingSession.value = votingSession.value.copy(votes = updatedVotes)
    }

    fun getVotes(): List<Vote> {
        return votingSession.value.votes
    }

    fun calculateScores(): Map<String, Int> {
        val scores = mutableMapOf<String, Int>()

        votingSession.value.selectedGames.forEach { game ->
            scores[game] = 0
        }

        votingSession.value.votes.forEach { vote ->
            scores[vote.winner] = (scores[vote.winner] ?: 0) + 1
        }

        return scores
    }

    fun resetSession() {
        votingSession.value = VotingSession()
    }
}