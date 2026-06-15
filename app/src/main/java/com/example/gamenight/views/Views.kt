package com.example.gamenight.views

import ads_mobile_sdk.h4
import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.graphics.Color.Companion.Cyan
import androidx.compose.ui.graphics.Color.Companion.Green
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.gamenight.R
import com.example.gamenight.models.Game
import com.example.gamenight.models.VotingSession
import com.example.gamenight.services.GameService
import com.example.gamenight.services.VotingSessionService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.delay
import kotlinx.coroutines.withContext

fun Context.getDrawableResIdForGame(gameName: String): Int? {
    val drawableName = gameName.lowercase().replace(" ", "").replace("-", "_")
    val resId = resources.getIdentifier(drawableName, "drawable", packageName)
    return if (resId != 0) resId else null
}

@Composable
fun OnboardingText() {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    brush = Brush.linearGradient(
                        colors = listOf(Blue, Cyan, Green)
                    )
                )
            ) {
                append("GameNight")
            }
        }, style = MaterialTheme.typography.headlineLarge, fontSize = 65.sp
    )
}

@Composable
fun OnboardingScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnboardingText()
        Button(
            modifier = Modifier
                .padding(vertical = 24.dp),
            onClick = { navController.navigate("create") }
        ) {
            Text(text = "Créer", fontSize = 30.sp)
        }
        Button(
            modifier = Modifier,
            onClick = { navController.navigate("join") }
        ) {
            Text("Rejoindre", fontSize = 30.sp)
        }
    }
}


@Composable
fun CreateScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    gameService: GameService,
    votingSessionService: VotingSessionService
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    var selectedGames by remember { mutableStateOf(setOf<Game>())}
    var gameList by remember { mutableStateOf<List<Game>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var nbVoters by rememberSaveable { mutableStateOf("") }

    // Charger les jeux depuis l'API
    LaunchedEffect(Unit) {
        try {
            gameList = gameService.getGameList()
            isLoading = false
        } catch (e: Exception) {
            errorMessage = "Erreur lors du chargement des jeux: ${e.localizedMessage}"
            isLoading = false
        }
    }

    val filteredGames = gameList.filter {
        it.name
            .contains(searchText, ignoreCase = true)
    }

    Column(Modifier.fillMaxSize()) {
        // Header
        Text(
            text = "Sélectionner les jeux",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )

        // Search bar
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Rechercher un jeu") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Grid of games
        if (isLoading) {
            // Show loading indicator
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Chargement des jeux...", style = MaterialTheme.typography.bodyLarge)
            }
        } else if (errorMessage != null) {
            // Show error message
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Red
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier.weight(1f)
                    .padding(0.dp)
            ) {
                items(filteredGames.size) { index ->
                    val game = filteredGames[index]
                    GameCard(
                        game = game,  // ← Passer l'objet Game au lieu de juste le nom
                        isSelected = game in selectedGames,
                        onToggle = {
                            selectedGames = if (game in selectedGames) {
                                selectedGames - game
                            } else {
                                selectedGames + game
                            }
                        }
                    )
                }
            }
        }

        // Number of voters
        OutlinedTextField(
            value = nbVoters,
            onValueChange = {
                nbVoters = it.filter { char -> char.isDigit() }
            },
            label = { Text("Nombre de joueurs") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            enabled = votingSessionService.getCurrentSession() == null
        )
        // Confirm button
        Button(
            onClick = {
                if (selectedGames.size >= 3) {
                    votingSessionService.setSelectedGames(selectedGames.toList())

                    //On passe au vote uniquement si 2 ou plus joueurs sont connectés
                    //Il faut donc creer un ecran d'attente pour les joueurs qui rejoignent la session
                    var votingSession = VotingSession(
                        accessCode = votingSessionService.generateAccessCode(),
                        votes = emptyList(),
                        selectedGames = selectedGames.toList(),
                        nbVoters = nbVoters.toIntOrNull() ?: 0,
                        connectedVoters = 1,
                        finishedVotes = 0,
                        isActive = true
                    )

                    // Coroutine scope afin de ne pas passer à la page suivante avant que la session ne soit créée dans la base de données
                    CoroutineScope(Dispatchers.IO).launch {
                        votingSessionService.setCurrentSession(votingSession)

                        withContext(Dispatchers.Main) {
                            // Si la partie ne nécessite qu'un seul joueur, on passe directement à l'écran de vote
                            val required = votingSession.nbVoters
                            Log.d("CreateScreen", "Session créée code=${votingSession.accessCode} nbVoters=$required")
                            if (required <= 1) {
                                // Naviguer vers le vote directement
                                navController.navigate("voting") {
                                    popUpTo("create") { inclusive = true }
                                }
                            } else {
                                navController.navigate("wait_screen")
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 16.dp),
            enabled = selectedGames.size >= 3
        ) {
            Text("Confirmer (${selectedGames.size} jeux sélectionnés)")
        }
    }
}

@Composable
fun GameThumbLocal(@DrawableRes resId: Int, contentDescription: String?) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        modifier = Modifier
            .size(120.dp)
            .clip(RoundedCornerShape(8.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun GameThumbnail(game: Game) {
    val context = LocalContext.current
    val resId = context.getDrawableResIdForGame(game.name)

    if (resId != null) {
        GameThumbLocal(resId, game.name)
    } else {
        Image(
            painter = painterResource(R.drawable.peak),
            contentDescription = "placeholder",
            modifier = Modifier.size(120.dp)
        )
    }
}

@Composable
fun GameCard(
    game: Game,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    val context = LocalContext.current
    val resId = context.getDrawableResIdForGame(game.name)

    Card(
        modifier = Modifier
            .padding(8.dp)
            .height(150.dp)
            .clickable { onToggle() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isSelected) Color.Green.copy(alpha = 0.3f)
                    else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            // Utiliser l'image du jeu si disponible
            if (resId != null) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = game.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.peak),
                    contentDescription = "placeholder",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
            ) {
                if (isSelected) {
                    Text(
                        text = "✓",
                        color = Color.Green,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
                Text(
                    text = game.name,  // ← CORRECTION ICI
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(8.dp)
                        .fillMaxWidth()
                )
            }
        }
    }
}

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun WaitScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    votingSessionService: VotingSessionService
){
    val votingSession = votingSessionService.getCurrentSession()
    val accessCode = votingSession?.accessCode.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Code d'accès",
            style = MaterialTheme.typography.labelMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = accessCode.ifBlank { "—" },
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "En attente de joueurs...",
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(16.dp))
        CircularProgressIndicator()
    }

    LaunchedEffect(votingSession?.accessCode) {
        val accessCode = votingSession?.accessCode
        if (accessCode.isNullOrBlank()) {
            Log.e("WaitScreen", "No access code available, aborting wait loop")
            return@LaunchedEffect
        }

        while (true) {
            try {
                val ready = votingSessionService.isSessionReady()
                if (ready) {
                    navController.navigate("voting") {
                        popUpTo("wait_screen") { inclusive = true }
                    }
                    break
                }
            } catch (e: Exception) {
                Log.e("WaitScreen", "Erreur lors de la vérification isSessionReady: ${e.localizedMessage}", e)
            }
            delay(1000)
        }
    }
}

@Composable
fun WaitForResultsScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    votingSessionService: VotingSessionService
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = "En attente de joueurs...",
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(16.dp))
        CircularProgressIndicator()
    }

    LaunchedEffect(Unit) {
        while (true) {
            try {
                val isActive = votingSessionService.isVotingSessionActive()
                if (isActive == false) {
                    navController.navigate("results") {
                        popUpTo("wait_screen") { inclusive = true }
                    }
                    break
                }
            } catch (e: Exception) {
                Log.e("WaitForResultsScreen", "Erreur lors de la vérification de la fin du vote: ${e.localizedMessage}", e)
            }
            delay(1000)
        }
    }
}

@Composable
fun JoinScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    votingSessionService: VotingSessionService
) {
    var accessCode by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var sessionInfo by remember { mutableStateOf<VotingSession?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            text = "Rejoindre une session",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Input field for access code
        OutlinedTextField(
            value = accessCode,
            onValueChange = {
                accessCode = it.uppercase().take(6)  // Max 6 caractères, uppercase
                errorMessage = null  // Effacer erreur précédente
            },
            label = { Text("Code d'accès") },
            placeholder = { Text("ex: AB12CD") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            enabled = !isLoading,
            singleLine = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_dialog_info),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        Text(
            text = "Entrez le code à 6 caractères fourni par l'hôte",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Afficher les infos de session si rejointe
        if (sessionInfo != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Infos de la session",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Code : ${sessionInfo!!.accessCode}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Joueurs connectés : ${sessionInfo!!.connectedVoters}/${sessionInfo!!.nbVoters}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Jeux : ${sessionInfo!!.selectedGames.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Status : ${if (sessionInfo!!.isActive) "Actif" else "Terminé"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (sessionInfo!!.isActive) Color.Green else Color.Red
                    )
                }
            }
        }

        // Messages d'erreur
        if (errorMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Red.copy(alpha = 0.1f)
                )
            ) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Red,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Boutons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bouton retour
            Button(
                onClick = {
                    navController.popBackStack()
                },
                modifier = Modifier.weight(1f),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("Retour")
            }

            // Bouton rejoindre
            Button(
                onClick = {
                    if (accessCode.isBlank()) {
                        errorMessage = "Veuillez entrer un code d'accès"
                        return@Button
                    }
                    if (accessCode.length != 6) {
                        errorMessage = "Le code doit contenir 6 caractères"
                        return@Button
                    }

                    // Appel API
                    isLoading = true
                    errorMessage = null
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            Log.d("JoinScreen", "Attempting to join session with code=$accessCode")
                            val session = votingSessionService.joinSession(accessCode)
                            Log.d("JoinScreen", "Successfully joined session: $session")

                            withContext(Dispatchers.Main) {
                                isLoading = false
                                sessionInfo = session

                                // Naviguer après rejointe (petit délai pour afficher le feedback)
                                delay(1000)
                                navController.navigate("wait_screen") {
                                    popUpTo("join") { inclusive = true }
                                }
                            }
                        } catch (e: retrofit2.HttpException) {
                            val errorBody = try {
                                e.response()?.errorBody()?.string()
                            } catch (_: Exception) {
                                null
                            }
                            Log.e("JoinScreen", "HTTP ${e.code()} joining session: $errorBody")

                            withContext(Dispatchers.Main) {
                                isLoading = false
                                errorMessage = when (e.code()) {
                                    404 -> "Code d'accès introuvable ou session terminée"
                                    400 -> "Code d'accès invalide"
                                    409 -> "Session complète (nombre max de joueurs atteint)"
                                    else -> "Erreur serveur : ${e.code()}"
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("JoinScreen", "Error joining session: ${e.localizedMessage}", e)
                            withContext(Dispatchers.Main) {
                                isLoading = false
                                errorMessage = "Erreur réseau : ${e.localizedMessage}"
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = !isLoading && accessCode.length == 6
            ) {
                if (isLoading) {
                    Text("Connexion...")
                } else {
                    Text("Rejoindre")
                }
            }
        }
    }
}

@Composable
fun ResultsScreen(
    modifier: Modifier = Modifier,
    votingSessionService: VotingSessionService,
    navController: androidx.navigation.NavController
) {

    var scores by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Récupérer la session avec tous les votes du serveur
    LaunchedEffect(Unit) {
        try {
            val session = votingSessionService.getCurrentSession();
            if (session != null) {
                scores = votingSessionService.calculateScores()
            } else {
                errorMessage = "Impossible de récupérer les résultats"
            }
        } catch (e: Exception) {
            Log.e("ResultsScreen", "Error fetching results: ${e.localizedMessage}", e)
            errorMessage = "Erreur : ${e.localizedMessage}"
        } finally {
            isLoading = false
        }
    }

    if (isLoading) {
        // Afficher un écran de chargement
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Chargement des résultats...", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    val sortedResults = scores.toList().sortedByDescending { it.second }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Résultats",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Top 3 podium
        if (sortedResults.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (sortedResults.size > 1) {
                        PodiumPlace(
                            rank = 2,
                            game = sortedResults[1].first,
                            score = sortedResults[1].second,
                            height = 120.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (sortedResults.isNotEmpty()) {
                        PodiumPlace(
                            rank = 1,
                            game = sortedResults[0].first,
                            score = sortedResults[0].second,
                            height = 200.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (sortedResults.size > 2) {
                        PodiumPlace(
                            rank = 3,
                            game = sortedResults[2].first,
                            score = sortedResults[2].second,
                            height = 80.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Full ranking table
        Text(
            text = "Classement complet",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .background(Color.LightGray, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Rang", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f))
                    Text(text = "Jeu", fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                    Text(text = "Points", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }
            }
            items(sortedResults.size) { index ->
                val (game, score) = sortedResults[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 0.dp)
                        .background(
                            if (index % 2 == 0) Color.White else Color(0xFFF5F5F5),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.5f)
                    )
                    Text(
                        text = game,
                        modifier = Modifier.weight(2f)
                    )
                    Text(
                        text = score.toString(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    votingSessionService.resetSession()
                    navController.navigate("create") {
                        popUpTo("onboarding") { inclusive = false }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Nouveau vote")
            }
            Button(
                onClick = {
                    votingSessionService.resetSession()
                    navController.navigate("onboarding") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Accueil")
            }
        }
    }
}

@Composable
fun PodiumPlace(
    rank: Int,
    game: String,
    score: Int,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(height)
            .background(
                when (rank) {
                    1 -> Color.Yellow.copy(alpha = 0.7f)
                    2 -> Color.Gray
                    else -> Color(0xFFCD7F32) // Bronze color
                },
                RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = when (rank) {
                1 -> "🥇"
                2 -> "🥈"
                else -> "🥉"
            },
            fontSize = 20.sp
        )
        Text(
            text = game,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Text(
            text = "$score pts",
            fontSize = 12.sp
        )
    }
}

@Composable
fun VotingScreen(
    modifier: Modifier = Modifier,
    games: List<Game>,
    navController: NavController,
    votingSessionService: VotingSessionService
) {
    // TODO : Factoriser la creation de pairs
    val pairs = remember(games) {
        val list = mutableListOf<Pair<Game, Game>>()
        for (i in games.indices) {
            for (j in i + 1 until games.size) {
                list.add(Pair(games[i], games[j]))
            }
        }
        list
    }

    var currentIndex by rememberSaveable { mutableStateOf(0) }

    if (currentIndex < pairs.size) {
        val currentPair = pairs[currentIndex]
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress indicator
            Text(
                text = "Duel ${currentIndex + 1}/${pairs.size}",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 30.dp)
            )

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .height(8.dp)
                    .background(Color.LightGray, RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(((currentIndex + 1) / pairs.size.toFloat()))
                        .background(Color.Blue, RoundedCornerShape(4.dp))
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Voting buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            val success = votingSessionService.submitVoteToAPI(currentIndex, currentPair.first.name)
                            withContext(Dispatchers.Main) {
                                if (success) {
                                    currentIndex++
                                } else {
                                    // Erreur : afficher un message (optionnel, ou juste log)
                                    Log.e("VotingScreen", "Erreur lors de l'envoi du vote pour ${currentPair.first.name}")
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(text = currentPair.first.name, fontSize = 20.sp, textAlign = TextAlign.Center)
                }

                Text(text = "VS", fontSize = 24.sp, fontWeight = FontWeight.Bold)

                Button(
                    onClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            val success = votingSessionService.submitVoteToAPI(currentIndex, currentPair.second.name)
                            withContext(Dispatchers.Main) {
                                if (success) {
                                    currentIndex++
                                } else {
                                    Log.e("VotingScreen", "Erreur lors de l'envoi du vote pour ${currentPair.second.name}")
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(text = currentPair.second.name, fontSize = 20.sp, textAlign = TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    } else {
        // Tous les duels fini on affiche les resultats
        LaunchedEffect(Unit) {
            votingSessionService.finishSession();
            navController.navigate("wait_for_results_screen") {
                popUpTo("voting") { inclusive = true }
            }
        }
    }
}
