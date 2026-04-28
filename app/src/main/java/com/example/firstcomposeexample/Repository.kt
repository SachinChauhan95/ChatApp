package com.example.firstcomposeexample

import kotlinx.coroutines.delay

class Repository {

    suspend fun fetchData(): List<String> {
        delay(2000)
        return listOf("Android", "Kotlin", "Flow")
    }

}