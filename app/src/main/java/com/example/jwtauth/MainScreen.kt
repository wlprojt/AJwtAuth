package com.example.jwtauth


import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.jwtauth.screen.ForgotPasswordScreen
import com.example.jwtauth.screen.HomeScreen
import com.example.jwtauth.screen.LoginScreen
import com.example.jwtauth.screen.OtpScreen
import com.example.jwtauth.screen.ProfileScreen
import com.example.jwtauth.screen.SignupScreen
import com.google.firebase.auth.FirebaseAuth


@Composable
fun MainScreen(viewModel: MainViewModel) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
        enterTransition = {
            fadeIn(
                animationSpec = tween(durationMillis = 1000)
            ) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up
            )
        },
        exitTransition = {
            fadeOut(
                animationSpec = tween(durationMillis = 1000)
            ) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down
            )
        }
    ) {

        composable("login") {
            LoginScreen(
                navController = navController,
                viewModel = viewModel
            )
        }


        composable("home") {
            HomeScreen(navController = navController, viewModel = viewModel)
        }

        composable(
            route = "profile"
        ) {
            ProfileScreen(
                navController = navController,
                viewModel = viewModel
            )
        }


        composable("signup") {
            SignupScreen(navController = navController, viewModel = viewModel)
        }

        composable("otp") {
            OtpScreen(navController = navController, viewModel = viewModel)
        }

        composable("forgot") {
            ForgotPasswordScreen(navController, viewModel)
        }
    }
}