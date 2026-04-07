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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun SignupCard(
    navController: NavController,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val state = viewModel.state
    val coroutineScope = rememberCoroutineScope()
    var googleLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    /* ---------------- GOOGLE CONFIG ---------------- */

    val googleOptions = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("381229423049-142ii35a802l95mc2vmfr474h9ngo59f.apps.googleusercontent.com")   // WEB GOOGLE_CLIENT_ID
            .requestEmail()
            .build()
    }

    val googleClient = remember {
        GoogleSignIn.getClient(context, googleOptions)
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken

            if (idToken != null) {
                viewModel.onEvent(AuthUiEvent.GoogleSignIn(idToken))
            } else {
                Toast.makeText(context, "Failed to get ID Token", Toast.LENGTH_SHORT).show()
            }
        } catch (e: ApiException) {
            googleLoading = false
            Toast.makeText(context, "Google Sign Up Failed", Toast.LENGTH_SHORT).show()
        }
    }

    /* ---------------- AUTH RESULT LISTENER ---------------- */

    LaunchedEffect(Unit) {
        viewModel.authResults.collectLatest { result ->

            googleLoading = false

            when (result) {

                is AuthResult.OtpSent -> {
                    navController.navigate("otp") {
                        popUpTo("signup") { inclusive = true }
                    }
                }

//                is AuthResult.GoogleSuccess -> {
//                    navController.navigate("profile") {
//                        popUpTo(0) { inclusive = true }
//                    }
//                }

                is AuthResult.Success -> {
                    navController.navigate("profile") {
                        popUpTo("signup") { inclusive = true }
                    }
                }

                is AuthResult.Unauthorized -> {
                    Toast.makeText(context, "Signup failed", Toast.LENGTH_LONG).show()
                }

                is AuthResult.UnknownError -> {
                    Toast.makeText(context, "Something went wrong", Toast.LENGTH_LONG).show()
                }

                else -> Unit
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
                text ="Create account",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text ="Sign up to get started",
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Google Sign-In Button
            Button(
                onClick = {
                    googleLoading = true
                    launcher.launch(googleClient.signInIntent)
                },
                enabled = !googleLoading,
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
                if (googleLoading) {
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
                            text = "Sign up with Google",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            OrDivider()

            // Name Field
            OutlinedTextField(
                value = state.signUpName,
                onValueChange = {
                    viewModel.onEvent(AuthUiEvent.SignUpNameChanged(it))
                },
                placeholder = { Text("Name") },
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

            // Email Field
            OutlinedTextField(
                value = state.signUpUsername,
                onValueChange = {
                    viewModel.onEvent(AuthUiEvent.SignUpUsernameChanged(it))
                },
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
                value = state.signUpPassword,
                onValueChange = {
                    viewModel.onEvent(AuthUiEvent.SignUpPasswordChanged(it))
                },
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

            Spacer(modifier = Modifier.height(20.dp))

            // Signup Button
            Button(
                onClick = { viewModel.onEvent(AuthUiEvent.SignUp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp),
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                elevation = ButtonDefaults.buttonElevation(4.dp)
            ) {
                if (state.isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                else Text(
                    text ="Create Account",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Already have an account? ", color = Color.LightGray.copy(alpha = 0.6f))
                TextButton(onClick = { navController.navigate("login") }) {
                    Text("Login", color = Color.White)
                }
            }
        }
    }
}