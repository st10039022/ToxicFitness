package com.example.toxicfitness.models

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val lastSeen: Long = 0L
)
