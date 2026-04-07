package com.example.jwtauth.screen


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.jwtauth.MainViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {

            // Background Gradient
            AnimatedGradientBackground()


            // Your UI Content here
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoginCard(navController, viewModel)
            }
        }
}

