package com.example.gamenight.controller

import androidx.compose.runtime.Composable
import com.example.gamenight.JoinScreen
import com.example.gamenight.views.CreateScreen

@Composable
fun CreateOrJoin(action : String)  {
    when(action){
        "Create" -> CreateScreen()
        "Join" ->JoinScreen()
    }
}