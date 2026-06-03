package com.example.gamenight.interfaces

import com.example.gamenight.models.Vote


interface IPrefAggregation {
        fun aggregatePreferences(votes: List<Vote>): Map<String, Int>
}