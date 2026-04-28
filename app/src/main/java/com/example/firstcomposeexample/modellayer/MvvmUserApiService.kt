package com.example.firstcomposeexample.modellayer

import kotlinx.coroutines.delay

class MvvmUserApiService {

    suspend fun getUsers(): List<MvvmUser> {
        delay(2000) // simulate network
        return listOf(
            MvvmUser(1, "Sachin",25),
            MvvmUser(2, "Rahul",34),
            MvvmUser(3, "Amit",34)
        )
    }
}