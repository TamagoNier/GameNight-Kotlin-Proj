package com.example.gamenight.controller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gamenight.services.GameService
import com.example.gamenight.services.VotingSessionService
import com.example.gamenight.views.CreateScreen
import com.example.gamenight.views.JoinScreen
import com.example.gamenight.views.OnboardingScreen
import com.example.gamenight.views.VotingScreen
import com.example.gamenight.views.ResultsScreen


@Composable
fun AppNavigation(modifier: Modifier = Modifier){
    val navController = rememberNavController()
    val gameService = GameService()
    val votingSessionService = VotingSessionService()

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
            val gameList = gameService.getGameList()
            CreateScreen(
                modifier = modifier,
                gameList = gameList,
                navController = navController,
                gameService = gameService,
                votingSessionService = votingSessionService
            )
        }
        composable("join") {
            JoinScreen(modifier = modifier)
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
    }
}