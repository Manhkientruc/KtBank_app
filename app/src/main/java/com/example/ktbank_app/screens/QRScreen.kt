package com.example.ktbank_app.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ktbank_app.api.RetrofitClient
import com.example.ktbank_app.api.SessionManager
import com.example.ktbank_app.models.AccountResponse
import com.example.ktbank_app.utils.generateQRCode

@Composable
fun QRScreen(navController: NavController) {

    val token = SessionManager.token

    var account by remember { mutableStateOf<AccountResponse?>(null) }

    LaunchedEffect(Unit) {
        val response = RetrofitClient.apiService.getMyAccount("Bearer $token")
        if (response.isSuccessful) {
            account = response.body()
        }
    }

    val qrData = account?.let {
        """{"bank":"KTB","account":"${it.account_number}"}"""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "My QR Code",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (qrData != null) {

            val bitmap = generateQRCode(qrData)

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "QR Code",
                modifier = Modifier.size(250.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Account: ${account?.account_number}")

        } else {

            CircularProgressIndicator()

        }
    }
}