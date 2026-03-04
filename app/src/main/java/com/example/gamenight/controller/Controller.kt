package com.example.gamenight.controller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gamenight.services.GameService
import com.example.gamenight.views.CreateScreen
import com.example.gamenight.views.JoinScreen
import com.example.gamenight.views.OnboardingScreen


@Composable
fun AppNavigation(modifier: Modifier = Modifier){
    val navController = rememberNavController()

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

            val gameList = GameService().getGameList()
            CreateScreen(modifier = modifier,
                gameList = gameList)
        }
        composable("join") {
            JoinScreen(modifier = modifier)
        }
    }
}