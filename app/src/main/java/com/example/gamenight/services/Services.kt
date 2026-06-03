package com.example.gamenight.services

import android.util.Log
import com.example.gamenight.dto.GameDao
import com.example.gamenight.dto.VoteDao
import com.example.gamenight.dto.VotingSessionDao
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

class VotingSessionService {
    private val votingSessionDao = VotingSessionDao()
    private var currentSession : VotingSession? = null;

    //TODO : Creer une interface pour générer un code d'accès unique à 6 caractères
    fun generateAccessCode(): String {
        val chars = ('A'..'Z') + ('0'..'9')
        return (1..6)
            .map { chars.random() }
            .joinToString("")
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

    // Méthode pour ajouter un vote à la session actuelle
    fun addVote(pairId: Int, winner: String) {
        val newVote = Vote(pairId, winner)
        currentSession = currentSession?.copy(votes = currentSession?.votes.orEmpty() + newVote)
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

    fun getVotes(): List<Vote> {
        return currentSession?.votes ?: emptyList()
    }

    //TODO : Creer une interface pour calculer les scores en fonction des votes
    fun calculateScores(): Map<String, Int> {
        val scores = mutableMapOf<String, Int>()

        currentSession?.selectedGames?.forEach { game ->
            scores[game.name] = 0
        }

        currentSession?.votes?.forEach { vote ->
            scores[vote.winner] = (scores[vote.winner] ?: 0) + 1
        }

        return scores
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
