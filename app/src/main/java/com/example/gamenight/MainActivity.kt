package com.example.gamenight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
//Permet de definir un style pour les fonctions composables
import com.example.gamenight.ui.theme.GameNightTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ElevatedButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import com.example.gamenight.controller.CreateOrJoin
import com.example.gamenight.views.OnboardingScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GameNightTheme() {
                MyApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

//Par défaut le modificateur ne fait rien c'est pour ça qu'on
//fait  Modifier = Modifier
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val extraPadding by animateDpAsState(
        if (expanded) 48.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    Surface(
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Row(modifier = Modifier.padding(24.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = extraPadding.coerceAtLeast(0.dp))
            ) {
                Text(text = "Hello")
                Text(text = "$name !")
            }
            ElevatedButton(
                onClick = { expanded = !expanded }
            ) {
                Text(if(expanded) "Ratio Less" else "Ratio More")
            }
        }
    }
}

@Composable
fun Greetings(
    modifier: Modifier = Modifier,
    names: List<String> = List(1000) { "$it" }
) {
    LazyColumn(
        modifier = modifier.padding(vertical = 4.dp)
    ) {
        items(items = names) { name ->
            Greeting(name = name)
        }
    }
}

@Composable
fun JoinScreen(
    modifier: Modifier = Modifier
){
    Greeting(name = "Join")
}

@Composable
fun MyApp(modifier: Modifier = Modifier) {
    var shouldShowOnboarding by rememberSaveable { mutableStateOf(true) }
    var action by rememberSaveable { mutableStateOf("ActionLess") }

    Surface(modifier) {
        if (shouldShowOnboarding) {
            OnboardingScreen({
                shouldShowOnboarding = false
                action  = "Create"
            },
                {
                    shouldShowOnboarding = false
                    action = "Join"
                }
            )
        } else {
            CreateOrJoin(action)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GameNightTheme {
        MyApp()
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 320)
@Composable
fun OnboardingPreview() {
    GameNightTheme() {
        OnboardingScreen({}, {})
    }
}

@Preview(showBackground = true, widthDp = 320)
@Composable
fun GreetingsPreview() {
    GameNightTheme {
        Greetings()
    }
}

@Preview
@Composable
fun MyAppPreview() {
    GameNightTheme {
        MyApp(Modifier.fillMaxSize())
    }
}