package com.example.ktbank_app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ktbank_app.api.RetrofitClient
import com.example.ktbank_app.api.SessionManager
import com.example.ktbank_app.models.TransactionResponse
import kotlinx.coroutines.launch

@Composable
fun HistoryScreen() {

    val token = SessionManager.token

    var transactions by remember {
        mutableStateOf<List<TransactionResponse>>(emptyList())
    }

    var message by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {

        scope.launch {

            try {

                val response =
                    RetrofitClient.apiService.getHistory(
                        "Bearer $token"
                    )

                if (response.isSuccessful) {

                    transactions = response.body() ?: emptyList()

                } else {

                    message = "Cannot load history"

                }

            } catch (e: Exception) {

                message = "Network error"

            }

        }

    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Transaction History",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (transactions.isEmpty()) {

            Text("No transactions yet")

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(transactions) { tx ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text("From: ${tx.from_account}")

                            Text("To: ${tx.to_account}")

                            Text("Amount: ${tx.amount}")

                            Text("Time: ${tx.created_at}")

                        }

                    }

                }

            }

        }

        if (message.isNotEmpty()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )

        }

    }
}