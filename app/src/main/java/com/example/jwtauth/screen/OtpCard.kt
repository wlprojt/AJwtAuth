package com.example.jwtauth.screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.jwtauth.AuthUiEvent
import com.example.jwtauth.MainViewModel
import com.example.jwtauth.auth.AuthResult
import kotlinx.coroutines.flow.collectLatest

@Composable
fun OtpCard(
    navController: NavController,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val state = viewModel.state
    val savedEmail by viewModel.email.collectAsState()
    var otp by remember { mutableStateOf("") }

    // 🔁 Listen to OTP verification result
    LaunchedEffect(Unit) {
        viewModel.authResults.collectLatest { result ->
            when (result) {
                AuthResult.OtpVerified -> {
                    Toast.makeText(context, "OTP Verified", Toast.LENGTH_LONG).show()
                    navController.navigate("profile") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }

                AuthResult.Unauthorized -> {
                    Toast.makeText(context, "Invalid OTP", Toast.LENGTH_LONG).show()
                }

                AuthResult.UnknownError -> {
                    Toast.makeText(context, "Something went wrong", Toast.LENGTH_LONG).show()
                }

                else -> Unit
            }
        }
    }

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.16f)
        ),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.8f),
                    Color(0xFF0d6aa3),
                    Color.White.copy(alpha = 0.3f)
                )
            ),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text ="Verify Email",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text ="Enter the 6-digit code ",
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Otp Field
            OutlinedTextField(
                value = otp,
                onValueChange = {
                    if (it.length <= 6) otp = it
                },
                placeholder = { Text("OTP Code") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.LightGray.copy(alpha = 0.6f),
                    unfocusedIndicatorColor = Color.LightGray.copy(alpha = 0.4f),
                    focusedTextColor = Color.LightGray,
                    unfocusedTextColor = Color.LightGray.copy(alpha = 0.6f),
                    cursorColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val email = savedEmail?.trim().orEmpty()
                    val cleanOtp = otp.trim()
                    viewModel.onEvent(AuthUiEvent.VerifyOtp(email, cleanOtp))
                },
                enabled = otp.length == 6 && !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.12f),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.2f)
                )
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("Verify", color = Color.White)
                }
            }

//            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    val email = savedEmail?.trim().orEmpty()
                    viewModel.onEvent(AuthUiEvent.ResendOtp(email))
                }
            ) {
                Text("Resend OTP", color = Color.White)
            }
        }
    }
}