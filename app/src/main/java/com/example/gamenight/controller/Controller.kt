package com.example.gamenight.controller

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gamenight.models.VotingSession
import com.example.gamenight.services.AppServices
import com.example.gamenight.views.CreateScreen
import com.example.gamenight.views.JoinScreen
import com.example.gamenight.views.OnboardingScreen
import com.example.gamenight.views.VotingScreen
import com.example.gamenight.views.ResultsScreen
import com.example.gamenight.views.WaitForResultsScreen
import com.example.gamenight.views.WaitScreen


@SuppressLint("UnrememberedMutableState")
@Composable
fun AppNavigation(modifier: Modifier = Modifier){
    val navController = rememberNavController()
    val gameService = AppServices.gameService
    val votingSessionService = AppServices.votingSessionService

    NavHost(
        navController = navController,
        startDestination = "onboarding"
    ){
        composable("onboarding") {
            OnboardingScreen(
                navController = navController,
                modifier = modifier
            )
        }
        composable("create") {
            CreateScreen(
                modifier = modifier,
                navController = navController,
                gameService = gameService,
                votingSessionService = votingSessionService
            )
        }
        composable("wait_screen") {
            WaitScreen(
                modifier = modifier,
                navController = navController,
                votingSessionService = votingSessionService,
            )
        }
        composable("join") {
            JoinScreen(
                modifier = modifier,
                navController = navController,
                votingSessionService = votingSessionService
            )
        }
        composable("voting") {
            val selectedGames = votingSessionService.getSelectedGames()
            if (selectedGames.isNotEmpty()) {
                VotingScreen(
                    modifier = modifier,
                    games = selectedGames,
                    navController = navController,
                    votingSessionService = votingSessionService
                )
            }
        }
        composable("results") {
            ResultsScreen(
                modifier = modifier,
                votingSessionService = votingSessionService,
                navController = navController
            )
        }
        composable("wait_for_results_screen") {
            WaitForResultsScreen(
                modifier = modifier,
                navController = navController,
                votingSessionService = votingSessionService
            )
        }
    }
}