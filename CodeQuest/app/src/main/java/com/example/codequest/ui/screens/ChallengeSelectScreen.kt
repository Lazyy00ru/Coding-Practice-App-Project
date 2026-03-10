package com.example.codequest.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.codequest.viewmodel.ChallengeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeSelectScreen(
    navController: NavController,
    challengeViewModel: ChallengeViewModel,
    language: String = "Python"
) {
    var selectedDifficulty by remember { mutableStateOf("Beginner") }
    var selectedTopic by remember { mutableStateOf("Arrays") }

    val difficulties = listOf("Beginner", "Intermediate", "Advanced")

    val topics = when(language) {
        "Python" -> listOf("Lists", "Strings", "Loops", "Functions", "Classes", "Dictionaries", "File I/O")
        "C++" -> listOf("Arrays", "Pointers", "Loops", "Functions", "Classes", "STL", "Memory Management")
        "HTML" -> listOf("Tags", "Forms", "Tables", "Semantic HTML", "Attributes", "Links", "Media")
        "CSS" -> listOf("Selectors", "Flexbox", "Grid", "Animations", "Responsive", "Colors", "Typography")
        "JavaScript" -> listOf("Arrays", "Objects", "Functions", "DOM", "Events", "Promises", "ES6")
        else -> listOf("Arrays", "Strings", "Loops", "Functions", "OOP", "Algorithms", "Data Structures")
    }

    LaunchedEffect(language) {
        selectedTopic = topics.first()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Challenge") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        when(language) {
                            "Python" -> "🐍"
                            "C++" -> "⚡"
                            "HTML" -> "🌐"
                            "CSS" -> "🎨"
                            "JavaScript" -> "💛"
                            else -> "💻"
                        },
                        style = MaterialTheme.typography.displaySmall
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "Language: $language",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Choose your challenge parameters",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text("Difficulty", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                difficulties.forEach { difficulty ->
                    FilterChip(
                        selected = selectedDifficulty == difficulty,
                        onClick = { selectedDifficulty = difficulty },
                        label = { Text(difficulty) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Text("Topic", style = MaterialTheme.typography.titleMedium)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(topics) { topic ->
                    FilterChip(
                        selected = selectedTopic == topic,
                        onClick = { selectedTopic = topic },
                        label = { Text(topic) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            AnimatedGameButton(
                text = "Generate Challenge",
                onClick = {
                    navController.navigate("challenge/$language/$selectedDifficulty/$selectedTopic")
                },
                modifier = Modifier.fillMaxWidth(),
                height = 56.dp
            )
        }
    }
}