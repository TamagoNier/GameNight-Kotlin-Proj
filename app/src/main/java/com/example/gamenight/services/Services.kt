package com.example.gamenight.services

import android.util.Log
import com.example.gamenight.dto.GameDao
import com.example.gamenight.dto.VoteDao
import com.example.gamenight.dto.VotingSessionDao
import com.example.gamenight.interfaces.IAccessCodeGen
import com.example.gamenight.interfaces.IPrefAggregation
import com.example.gamenight.models.Game
import com.example.gamenight.models.Vote
import com.example.gamenight.models.VotingSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

class GameService {
    private val gameDao = GameDao()

    suspend fun getGameList(): List<Game> {
        return gameDao.getAllGames()
    }
}

class VoteService {
    private val voteDao = VoteDao();
}


class AccessCodeService : IAccessCodeGen {

    override fun generateAccessCode(): String {
        val chars = ('A'..'Z') + ('0'..'9')
        return (1..6)
            .map { chars.random() }
            .joinToString("")
    }
}

class PrefAggregationService : IPrefAggregation {

    override fun aggregatePreferences(votes: List<Vote>): Map<String, Int> {
        val scores = mutableMapOf<String, Int>()
        for (vote in votes) {
            scores[vote.winner] = scores.getOrDefault(vote.winner, 0) + 1
        }

        return scores
    }
}

class VotingSessionService {
    private val votingSessionDao = VotingSessionDao()
    private var currentSession : VotingSession? = null;

    fun generateAccessCode(): String {
        return AccessCodeService().generateAccessCode()
    }

    suspend fun setCurrentSession(session: VotingSession) {
        votingSessionDao.createVotingSession(session)
        currentSession = session
    }

    suspend fun isSessionReady(): Boolean {
        return votingSessionDao.isVotingSessionReady(currentSession?.accessCode ?: "")
    }

    suspend fun finishSession() {
        currentSession?.let {
            votingSessionDao.finishVotingSession(it.accessCode)
            currentSession = it.copy(isActive = false)
        }
    }

    fun getCurrentSession(): VotingSession? {
        return currentSession
    }

    fun setSelectedGames(games: List<Game>) {
        currentSession = currentSession?.copy(selectedGames = games)
    }

    fun getSelectedGames(): List<Game> {
        return currentSession?.selectedGames ?: emptyList()
    }

    suspend fun submitVoteToAPI(pairId: Int, winner: String): Boolean {
        return try {
            currentSession?.let {
                val vote = Vote(pairId, winner)
                val response = votingSessionDao.submitVote(it.accessCode, vote)
                Log.d("VotingSessionService", "Vote envoyé avec succès: pairId=$pairId, winner=$winner")
                currentSession = response
                true
            } ?: false
        } catch (e: Exception) {
            Log.e("VotingSessionService", "Erreur lors de l'envoi du vote: ${e.localizedMessage}", e)
            false
        }
    }

    suspend fun joinSession(accessCode: String): VotingSession {
        return try {
            Log.d("VotingSessionService", "joinSession: calling addVoter for $accessCode")
            val session = votingSessionDao.addVoter(accessCode)
            currentSession = session
            Log.d("VotingSessionService", "joinSession success: connectedVoters=${session.connectedVoters}/${session.nbVoters}")
            session
        } catch (e: retrofit2.HttpException) {
            val errorBody = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
            Log.e("VotingSessionService", "joinSession HTTP ${e.code()}: $errorBody")
            throw e
        } catch (e: Exception) {
            Log.e("VotingSessionService", "joinSession error: ${e.localizedMessage}", e)
            throw e
        }
    }

    suspend fun isVotingSessionActive(): Boolean {
        return votingSessionDao.isVotingSessionActive(currentSession?.accessCode ?: "")
    }

    suspend fun calculateScores(): Map<String, Int> {
        val votes = votingSessionDao.getVotes(currentSession?.accessCode ?: "")

        return PrefAggregationService().aggregatePreferences(votes)
    }

    fun resetSession() {
        currentSession = null
    }
}

// Singleton pour exposer une seule instance de chaque service
object AppServices {
    val gameService = GameService()
    val votingSessionService = VotingSessionService()
}
