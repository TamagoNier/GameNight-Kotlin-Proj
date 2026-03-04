package com.example.gamenight.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.graphics.Color.Companion.Cyan
import androidx.compose.ui.graphics.Color.Companion.DarkGray
import androidx.compose.ui.graphics.Color.Companion.Green
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.gamenight.R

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
    modifier: Modifier = Modifier
) {
    val fakeGames = List(8) {
        "Jeu ${it + 1}"
    }

    Column(Modifier.fillMaxSize()) {

        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Rechercher un jeu") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(fakeGames.size) { game ->
                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .height(150.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomStart) {
                        Image(
                            painter = painterResource(id = R.drawable.peak),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = fakeGames[game],
                            color = Color.White,
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f))
                                .padding(8.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Confirmer la liste")
        }
    }
}

@Composable
fun JoinScreen(modifier: Modifier = Modifier){
    Text(text = "Y a R mon rai")
}
