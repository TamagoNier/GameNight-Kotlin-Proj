package com.example.gamenight.services

import com.example.gamenight.models.GameDao

class GameService(){

    fun getGameList() : List<String>{
        val gameDao = GameDao()

        return gameDao.getAllGames();
    }
}