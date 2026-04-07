package com.example.jwtauth.screen

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jwtauth.AuthUiEvent
import com.example.jwtauth.MainViewModel
import com.example.jwtauth.R
import com.example.jwtauth.auth.AuthResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

@Composable
fun LoginCard(
    navController: NavController,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    var passwordVisible by remember { mutableStateOf(false) }
    val state = viewModel.state
    val coroutineScope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    val email by viewModel.email.collectAsState()

    // ---------------- Google Sign-In Setup ----------------
    val googleSignInOptions = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("381229423049-142ii35a802l95mc2vmfr474h9ngo59f.apps.googleusercontent.com")  // WEB GOOGLE_CLIENT_ID
            .requestEmail()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, googleSignInOptions) }

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken != null) {
                loading = true
                coroutineScope.launch {
                    try {
                        viewModel.onEvent(AuthUiEvent.GoogleSignIn(idToken))
                    } catch (e: Exception) {
                        Toast.makeText(context, "Backend login failed", Toast.LENGTH_SHORT).show()
                    } finally {
                        loading = false
                    }
                }
            } else {
                Toast.makeText(context, "Failed to get ID token", Toast.LENGTH_SHORT).show()
            }
        } catch (e: ApiException) {
            Toast.makeText(context, "Google Sign-In failed", Toast.LENGTH_SHORT).show()
        }
    }

    // ---------------- Listen to Auth Results ----------------
    LaunchedEffect(Unit) {
        viewModel.authResults.collect { result ->
            when (result) {
                is AuthResult.Success -> {
                    if (email != null) {
                        Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                        navController.navigate("profile") { popUpTo("home") { inclusive = true } }
                    }
                }
                AuthResult.Unauthorized -> Toast.makeText(context, "Invalid email or password", Toast.LENGTH_LONG).show()
                AuthResult.Forbidden -> Toast.makeText(context, "Please verify your email", Toast.LENGTH_LONG).show()
                AuthResult.UnknownError -> Toast.makeText(context, "Backend login failed", Toast.LENGTH_LONG).show()
                else -> {}
            }
        }
    }

    // ---------------- UI ----------------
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
                text ="Welcome back",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text ="Login to continue",
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Google Sign-In Button
            Button(
                onClick = { googleLauncher.launch(googleSignInClient.signInIntent) },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth(),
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
                if (loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.gicon),
                            contentDescription = "Google Logo",
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(25.dp)
                        )
                        Text(
                            text = "Sign in with Google",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            OrDivider()

            // Email Field
            OutlinedTextField(
                value = state.signInUsername,
                onValueChange = { viewModel.onEvent(AuthUiEvent.SignInUsernameChanged(it)) },
                placeholder = { Text("Email") },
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

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            OutlinedTextField(
                value = state.signInPassword,
                onValueChange = { viewModel.onEvent(AuthUiEvent.SignInPasswordChanged(it)) },
                placeholder = { Text("Password") },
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
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = null
                        )
                    }
                }
            )

            TextButton(
                onClick = { navController.navigate("forgot") },
                modifier = Modifier
                    .align(Alignment.End)
                    .offset(x = 0.dp, y = (-8).dp)
            ) {
                Text("Forgot Password?", color = Color.White)
            }

            // Login Button
            Button(
                onClick = { viewModel.onEvent(AuthUiEvent.SignIn) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp),
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                elevation = ButtonDefaults.buttonElevation(4.dp)
            ) {
                if (state.isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                else Text(
                    text ="Login",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Don’t have an account? ", color = Color.LightGray.copy(alpha = 0.6f))
                TextButton(onClick = { navController.navigate("signup") }) {
                    Text("Sign up", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun OrDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        HorizontalDivider(
            modifier = Modifier
                .weight(1f),
            thickness = 1.dp,
            color = Color.LightGray.copy(alpha = 0.4f)
        )

        Text(
            text = "OR",
            modifier = Modifier.padding(horizontal = 12.dp),
            color = Color.LightGray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        HorizontalDivider(
            modifier = Modifier
                .weight(1f),
            thickness = 1.dp,
            color = Color.LightGray.copy(alpha = 0.4f)
        )
    }
}
