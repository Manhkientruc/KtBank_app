package com.example.ktbank_app.models

data class RegisterRequest(
    val full_name: String,
    val email: String,
    val phone: String,
    val citizen_id: String,
    val password: String
)