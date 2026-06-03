package com.example.gamenight.dto

import com.example.gamenight.api.VoteSessionApiService
import com.example.gamenight.models.Vote
import com.example.gamenight.models.VotingSession

class VotingSessionDao {


    suspend fun createVotingSession(votingSession: VotingSession): VotingSession {
        return VoteSessionApiService.api.createVoteSession(votingSession)
    }

    suspend fun getVotingSession(accessCode: String): VotingSession {
        return VoteSessionApiService.api.getVoteSessionByAccessCode(accessCode)
    }

    suspend fun getVotes(accessCode: String): List<Vote> {
        return VoteSessionApiService.api.getVotes(accessCode = accessCode)
    }

    suspend fun submitVote(accessCode: String, vote: Vote): VotingSession {
        return VoteSessionApiService.api.submitVote(accessCode, vote)
    }

    suspend fun addVoter(accessCode: String): VotingSession {
        return VoteSessionApiService.api.addVoter(accessCode)
    }

    suspend fun finishVotingSession(accessCode: String): VotingSession {
        return VoteSessionApiService.api.finishVotingSession(accessCode)
    }

    suspend fun isVotingSessionReady(accessCode: String): Boolean {
        return VoteSessionApiService.api.isVotingSessionReady(accessCode = accessCode)
    }

    suspend fun isVotingSessionActive(accessCode: String): Boolean {
        return VoteSessionApiService.api.isVotingSessionActive(accessCode = accessCode)
    }
}
