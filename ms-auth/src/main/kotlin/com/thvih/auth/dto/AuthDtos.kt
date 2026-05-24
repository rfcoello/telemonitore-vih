package com.thvih.auth.dto

data class AuthRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val username: String,
    val rol: String
)

data class RegisterRequest(
    val username: String,
    val password: String,
    val rol: String
)
