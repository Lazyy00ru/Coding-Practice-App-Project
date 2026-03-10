package com.example.codequest.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.codequest.data.model.Challenge
import com.example.codequest.data.model.ChallengeUiState
import com.example.codequest.data.model.EvaluationResult
import com.example.codequest.viewmodel.ChallengeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(
    navController: NavController,
    challengeViewModel: ChallengeViewModel,
    language: String,
    difficulty: String,
    topic: String
) {
    val uiState by challengeViewModel.uiState.collectAsStateWithLifecycle()
    val hint by challengeViewModel.currentHint.collectAsStateWithLifecycle()

    var userCode by remember { mutableStateOf("") }
    var showCelebration by remember { mutableStateOf(false) }
    var celebrationScore by remember { mutableStateOf(0) }
    var celebrationXp by remember { mutableStateOf(0) }
    var celebrationCoins by remember { mutableStateOf(0) }

    LaunchedEffect(language, difficulty, topic) {
        challengeViewModel.generateChallenge(difficulty, topic, language)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$language Challenge") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is ChallengeUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Generating $language challenge...")
                    }
                }
            }
            is ChallengeUiState.Success -> {
                ChallengeContent(
                    challenge = state.challenge,
                    language = language,
                    userCode = userCode,
                    onCodeChange = { userCode = it },
                    onSubmit = { challengeViewModel.submitSolution(userCode, state.challenge) },
                    onHint = { challengeViewModel.getHint(state.challenge, userCode) },
                    hint = hint,
                    modifier = Modifier.padding(padding)
                )
            }
            is ChallengeUiState.Evaluating -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Evaluating your $language code...")
                    }
                }
            }
            is ChallengeUiState.Evaluated -> {
                LaunchedEffect(state.result) {
                    if (state.result.passed) {
                        celebrationScore = state.result.score
                        celebrationXp = when {
                            state.result.score >= 90 -> 50
                            state.result.score >= 70 -> 30
                            else -> 20
                        }
                        celebrationCoins = when {
                            state.result.score >= 90 -> 10
                            state.result.score >= 70 -> 7
                            else -> 5
                        }
                        showCelebration = true
                    }
                }

                ResultScreen(
                    result = state.result,
                    onTryAgain = { challengeViewModel.reset() },
                    onNewChallenge = { navController.navigate("language_select") },
                    onHome = { navController.navigate("home") },
                    modifier = Modifier.padding(padding)
                )

                CelebrationDialog(
                    show = showCelebration,
                    score = celebrationScore,
                    xpGained = celebrationXp,
                    coinsGained = celebrationCoins,
                    onDismiss = { showCelebration = false }
                )
            }
            is ChallengeUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        AnimatedGameButton(
                            text = "Go Back",
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.fillMaxWidth(0.6f)
                        )
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
fun ChallengeContent(
    challenge: Challenge,
    language: String,
    userCode: String,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onHint: () -> Unit,
    hint: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = challenge.title,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = language,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    FilterChip(
                        selected = false,
                        onClick = { },
                        label = { Text(challenge.difficulty) },
                        enabled = false
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = challenge.description)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Topic: ${challenge.topic}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (hint != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hint", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(hint)
                }
            }
        }

        Text("Your $language Solution", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = userCode,
            onValueChange = onCodeChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            textStyle = TextStyle(fontFamily = FontFamily.Monospace),
            placeholder = { Text(challenge.starterCode) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedOutlinedButton(
                text = "Hint",
                onClick = onHint,
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Info
            )
            AnimatedGameButton(
                text = "Submit",
                onClick = onSubmit,
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Check
            )
        }
    }
}

@Composable
fun ResultScreen(
    result: EvaluationResult,
    onTryAgain: () -> Unit,
    onNewChallenge: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = if (result.passed) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = if (result.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )

        Text(
            text = if (result.passed) "Great Job! 🎉" else "Keep Trying!",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (result.passed)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Score")
                Text(
                    text = "${result.score}/100",
                    style = MaterialTheme.typography.displayMedium
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Feedback", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(result.feedback)
            }
        }

        if (result.suggestions.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Suggestions", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    result.suggestions.forEach { suggestion ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("• ")
                            Text(suggestion)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        AnimatedGameButton(
            text = "New Challenge",
            onClick = onNewChallenge,
            modifier = Modifier.fillMaxWidth()
        )

        if (!result.passed) {
            AnimatedOutlinedButton(
                text = "Try Again",
                onClick = onTryAgain,
                modifier = Modifier.fillMaxWidth()
            )
        }

        TextButton(onClick = onHome) {
            Text("Back to Home")
        }
    }
}