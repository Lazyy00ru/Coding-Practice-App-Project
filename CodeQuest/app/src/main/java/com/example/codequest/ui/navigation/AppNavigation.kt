package com.example.codequest.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.codequest.data.repository.ChallengeRepository
import com.example.codequest.ui.screens.*
import com.example.codequest.viewmodel.ChallengeViewModel
import com.example.codequest.viewmodel.ProgressViewModel

@Composable
fun AppNavigation(repository: ChallengeRepository) {
    val navController = rememberNavController()

    val challengeViewModel: ChallengeViewModel = viewModel(
        factory = ChallengeViewModelFactory(repository)
    )

    val progressViewModel: ProgressViewModel = viewModel(
        factory = ProgressViewModelFactory(repository)
    )

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                navController = navController,
                progressViewModel = progressViewModel,
                challengeViewModel = challengeViewModel
            )
        }

        composable("language_select") {
            LanguageSelectScreen(navController = navController)
        }

        composable("challenge_select/{language}") { backStackEntry ->
            val language = backStackEntry.arguments?.getString("language") ?: "Python"
            ChallengeSelectScreen(
                navController = navController,
                challengeViewModel = challengeViewModel,
                language = language
            )
        }

        composable(
            route = "challenge/{language}/{difficulty}/{topic}",
            arguments = listOf(
                navArgument("language") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType },
                navArgument("topic") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val language = backStackEntry.arguments?.getString("language") ?: "Python"
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "Beginner"
            val topic = backStackEntry.arguments?.getString("topic") ?: "General"

            ChallengeScreen(
                navController = navController,
                challengeViewModel = challengeViewModel,
                language = language,
                difficulty = difficulty,
                topic = topic
            )
        }

        composable("progress") {
            ProgressScreen(
                navController = navController,
                progressViewModel = progressViewModel
            )
        }

        composable("settings") {
            SettingsScreen(navController = navController)
        }
    }
}