package com.example.ktbank_app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ktbank_app.api.RetrofitClient
import com.example.ktbank_app.models.AccountResponse
import kotlinx.coroutines.launch
import com.example.ktbank_app.api.SessionManager

@Composable
fun HomeScreen(navController: NavController) {

    val token = SessionManager.token

    var account by remember { mutableStateOf<AccountResponse?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(true) {

        scope.launch {

            val response = RetrofitClient.apiService.getMyAccount(
                "Bearer $token"
            )

            if (response.isSuccessful) {
                account = response.body()
            }

        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "KtBank",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(modifier = Modifier.padding(20.dp)) {

                Text("Account Number")

                Text(account?.account_number ?: "Loading...")

                Spacer(modifier = Modifier.height(10.dp))

                Text("Balance")

                Text("${account?.balance ?: 0} VND")
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            Button(onClick = { navController.navigate("transfer/none") }) {
                Text("Transfer")
            }

            Button(onClick = { navController.navigate("qr") }) {
                Text("QR")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            Button(onClick = { navController.navigate("history") }) {
                Text("History")
            }

            Button(onClick = { navController.navigate("scanqr") }) {
                Text("Scan QR")
            }
        }
    }
}