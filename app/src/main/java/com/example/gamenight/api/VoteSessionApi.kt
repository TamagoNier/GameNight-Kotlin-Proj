package com.example.gamenight.api

import com.example.gamenight.BuildConfig
import com.example.gamenight.models.Game
import com.example.gamenight.models.Vote
import com.example.gamenight.models.VotingSession
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

private val BASE_URL = BuildConfig.API_BASE_URL
private val retrofit = Retrofit.Builder()
    .addConverterFactory(GsonConverterFactory.create())
    .addConverterFactory(ScalarsConverterFactory.create())
    .baseUrl(BASE_URL)
    .build()

interface VoteSessionApi {

    @GET("vote-session/{access_code}/")
    suspend fun getVoteSessionByAccessCode(
        @Path("access_code") accessCode: String
    ): VotingSession

    @POST("vote-session")
    suspend fun createVoteSession(@Body votingSession: VotingSession): VotingSession

    @PUT("vote-session/{access_code}/vote")
    suspend fun submitVote(
        @Path("access_code") accessCode: String,
        @Body request: Vote
    ): VotingSession

    @GET("vote-session/{access_code}/vote")
    suspend fun getVotes(
        @Path("access_code") accessCode: String
    ): List<Vote>

    @PUT("vote-session/{access_code}/voter")
    suspend fun addVoter(
        @Path("access_code") accessCode: String
    ): VotingSession

    @PUT("vote-session/{access_code}/finish")
    suspend fun finishVotingSession(
        @Path("access_code") accessCode: String
    ): VotingSession

    @GET("vote-session/{access_code}/is-ready")
    suspend fun isVotingSessionReady(
        @Header("Cache-Control") cacheControl: String = "no-cache, no-store",
        @Path("access_code") accessCode: String
    ): Boolean

    @GET("vote-session/{access_code}/is-active")
    suspend fun isVotingSessionActive(
        @Header("Cache-Control") cacheControl: String = "no-cache, no-store",
        @Path("access_code") accessCode: String
    ): Boolean
}

object VoteSessionApiService {
        val api: VoteSessionApi by lazy {
            retrofit.create(VoteSessionApi::class.java)
    }
}