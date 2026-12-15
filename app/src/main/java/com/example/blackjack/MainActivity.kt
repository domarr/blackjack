package com.example.blackjack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.blackjack.ui.theme.BlackjackTheme
import kotlin.random.Random
import kotlin.random.nextInt

enum class Turn { PLAYER, DEALER }

class DataManager : ViewModel() {
    val cardList: MutableList<Int> = mutableListOf<Int>().apply {
        repeat(4) { // 4 suits
            add(1) // ace = 1
            addAll(2..10)
            repeat(3) { add(10) } // J, Q, K
        }
        shuffle()
    }
    val dealerList = mutableListOf<Int>()
    val playerList = mutableListOf<Int>()
    var currentTurn = Turn.PLAYER
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlackjackTheme {
                val dataManager: DataManager = viewModel()
                val navigationController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navigationController,
                        startDestination = "title",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("title") {
                            TitleScreen(
                                navController = navigationController,
                                dataManager = dataManager
                            )
                        }
                        composable("game") {
                            GameScreen(
                                navController = navigationController,
                                dataManager = dataManager
                            )
                        }
                    }
                }
            }
        }
    }
}

fun isBust(score: Int): Boolean = score > 21

@Composable
fun TitleScreen(
    navController: NavController,
    dataManager: DataManager
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Blackjack")
        Button(onClick = { navController.navigate("game") }) {
            Text(text = "Start Game")
        }
    }
}

@Composable
fun GameScreen(
    navController: NavController,
    dataManager: DataManager
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Turn: ${dataManager.currentTurn}")
        Text(text = "Player cards: ${dataManager.playerList}")
        Text(text = "Dealer cards: ${dataManager.dealerList}")
        Text(text = "Deck remaining: ${dataManager.cardList.size}")
        Button(onClick = { navController.navigate("title")}) {
            Text(text = "Back to Title")
        }
        Button(onClick = {
            val r = Random
            val num = r.nextInt(0..dataManager.cardList.size)
            dataManager.playerList.add(dataManager.cardList[num])
            dataManager.cardList.remove(num)
        }) {
            Text(text = "draw")
        }
    }
}