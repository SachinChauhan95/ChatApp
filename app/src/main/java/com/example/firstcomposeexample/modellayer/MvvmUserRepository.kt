package com.example.firstcomposeexample.modellayer


class MvvmUserRepository(
        private val api: MvvmUserApiService
    ) {
        suspend fun getUsers(): List<MvvmUser> {
            return api.getUsers()
        }
    }