package com.example.ktbank_app.models

data class TransferRequest(
    val from_account: String,
    val to_bank: String,
    val to_account: String,
    val amount: Int
)