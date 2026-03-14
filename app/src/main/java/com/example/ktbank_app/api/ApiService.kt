package com.example.ktbank_app.api

import com.example.ktbank_app.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("users/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("transfer")
    suspend fun transferMoney(
        @Header("Authorization") token: String,
        @Body request: TransferRequest
    ): Response<TransferResponse>

    @GET("accounts/me")
    suspend fun getMyAccount(
        @Header("Authorization") token: String
    ): Response<AccountResponse>

    @GET("transactions")
    suspend fun getHistory(
        @Header("Authorization") token: String
    ): Response<List<TransactionResponse>>
}