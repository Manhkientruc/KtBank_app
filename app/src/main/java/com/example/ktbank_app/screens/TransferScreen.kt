package com.example.ktbank_app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ktbank_app.api.RetrofitClient
import com.example.ktbank_app.api.SessionManager
import com.example.ktbank_app.models.AccountResponse
import com.example.ktbank_app.models.TransferRequest
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.URLDecoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(navController: NavController, qrData: String?) {

    val token = SessionManager.token

    var account by remember { mutableStateOf<AccountResponse?>(null) }

    var toAccount by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    val banks = listOf("DBK", "KTB", "JAVABK")

    var expanded by remember { mutableStateOf(false) }
    var selectedBank by remember { mutableStateOf("KTB") }

    LaunchedEffect(qrData) {

        if (qrData != null) {

            val decoded = URLDecoder.decode(qrData, "UTF-8")

            if (decoded.startsWith("DARTBANK:")) {

                val account = decoded.substringAfter(":")

                toAccount = account

                selectedBank = when {
                    account.startsWith("DBK") -> "DBK"
                    account.startsWith("KTB") -> "KTB"
                    account.startsWith("JAVABK") -> "JAVABK"
                    else -> "KTB"
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        val response = RetrofitClient.apiService.getMyAccount("Bearer $token")
        if (response.isSuccessful) {
            account = response.body()
        } else {
            message = "Cannot load account info"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Transfer Money",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("From Account")
        Text(account?.account_number ?: "Loading...")

        // Dropdown chọn bank
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {

            OutlinedTextField(
                value = selectedBank,
                onValueChange = {},
                readOnly = true,
                label = { Text("To Bank") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {

                banks.forEach { bank ->
                    DropdownMenuItem(
                        text = { Text(bank) },
                        onClick = {
                            selectedBank = bank
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = toAccount,
            onValueChange = { toAccount = it },
            label = { Text("To Account") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val currentAccount = account?.account_number
                val amountValue = amount.toIntOrNull()

                if (currentAccount.isNullOrBlank()) {
                    message = "Sender account not loaded yet"
                    return@Button
                }

                if (toAccount.isBlank() || amountValue == null || amountValue <= 0) {
                    message = "Please enter valid transfer information"
                    return@Button
                }

                scope.launch {
                    try {

                        val request = TransferRequest(
                            from_account = currentAccount,
                            to_bank = selectedBank,
                            to_account = toAccount,
                            amount = amountValue
                        )

                        val response = RetrofitClient.apiService.transferMoney(
                            "Bearer $token",
                            request
                        )

                        if (response.isSuccessful) {

                            val msg = response.body()?.message ?: "Success"

                            message = msg
                            navController.popBackStack()

                        } else {
                            message = "Transfer failed"
                        }

                    } catch (e: Exception) {
                        message = "Network error"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Money")
        }

        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}