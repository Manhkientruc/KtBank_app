package com.example.ktbank_app.models

data class TransactionResponse(
    val id: Int,
    val from_account: String,
    val to_account: String,
    val amount: Double,
    val created_at: String
)