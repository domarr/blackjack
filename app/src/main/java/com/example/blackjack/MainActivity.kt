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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
    val cardList = mutableStateListOf<Int>().apply {
        addAll(createDeck())
    }
    val dealerList = mutableStateListOf<Int>()
    var turnCount by mutableIntStateOf(0)
    val playerList = mutableStateListOf<Int>()
    var currentTurn by mutableStateOf(Turn.DEALER)
        private set
    var isStanding by mutableStateOf(false)
        private set

    private fun createDeck(): List<Int> = buildList {
        repeat(4) { // 4 suits
            add(1) // ace = 1
            addAll(2..10)
            repeat(3) { add(10) } // J, Q, K
        }
        shuffle()
    }

    fun drawPlayerCard() {
        if (cardList.isEmpty() || isStanding) return
        val index = Random.nextInt(cardList.indices)
        val drawnCard = cardList.removeAt(index)
        playerList.add(drawnCard)
        turnCount += 1
    }

    fun drawDealerCard(start: Boolean) {
        if (cardList.isEmpty()) return
        val index = Random.nextInt(cardList.indices)
        val drawnCard = cardList.removeAt(index)
        dealerList.add(drawnCard)
        turnCount += 1
        if (!start || turnCount >= 2) {
            if (!isStanding) {
                currentTurn = Turn.PLAYER
            }
        }
    }

    fun reset() {
        cardList.clear()
        cardList.addAll(createDeck())
        dealerList.clear()
        playerList.clear()
        turnCount = 0
        isStanding = false
        currentTurn = Turn.DEALER
    }

    fun stand() {
        isStanding = true
        currentTurn = Turn.DEALER
    }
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
                        composable("dealerloss") {
                            DealerLossScreen(
                                navController = navigationController,
                                dataManager = dataManager
                            )
                        }
                        composable("playerloss") {
                            PlayerLossScreen(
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

fun readnicely(list: List<Any>): String {
    if (list.isEmpty()) return ""
    return list.joinToString(", ")
}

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
        Button(onClick = {
            dataManager.reset()
            navController.navigate("game")
        }) {
            Text(text = "Start Game")
        }
    }
}

@Composable
fun GameScreen(
    navController: NavController,
    dataManager: DataManager
) {
    val playerScore = dataManager.playerList.sum()
    val dealerScore = dataManager.dealerList.sum()
    val dealerFirstCard = dataManager.dealerList.firstOrNull()
    val dealerCardsText = if (dealerFirstCard != null) "$dealerFirstCard, ?" else "?"
    val visibleDealerScore = dealerFirstCard ?: 0

    LaunchedEffect(dataManager.turnCount) {
        if (dataManager.turnCount == 0 || dataManager.turnCount == 1) {
            dataManager.drawDealerCard(start = true)
        }
    }

    LaunchedEffect(dataManager.currentTurn, dataManager.isStanding, dealerScore) {
        if (dataManager.currentTurn == Turn.DEALER && dataManager.turnCount >= 2) {
            if (dataManager.isStanding) {
                if (dealerScore < 17 && !isBust(dealerScore) && !isBust(playerScore)) {
                    dataManager.drawDealerCard(start = false)
                }
            } else {
                if (!isBust(playerScore)) {
                    dataManager.drawDealerCard(start = false)
                }
            }
        }
    }

    LaunchedEffect(playerScore, dealerScore, dataManager.currentTurn, dataManager.isStanding) {
        if (navController.currentDestination?.route != "game") return@LaunchedEffect

        if (isBust(playerScore)) {
            navController.navigate("playerloss") {
                popUpTo("game") { inclusive = true }
            }
        } else if (isBust(dealerScore)) {
            navController.navigate("dealerloss") {
                popUpTo("game") { inclusive = true }
            }
        } else if (dataManager.isStanding && (dealerScore >= 17 || dataManager.cardList.isEmpty())) {
            if (playerScore > dealerScore) {
                navController.navigate("dealerloss") {
                    popUpTo("game") { inclusive = true }
                }
            } else {
                navController.navigate("playerloss") {
                    popUpTo("game") { inclusive = true }
                }
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Turn: ${dataManager.currentTurn} ${dataManager.turnCount}")
        Text(text = "Player cards: ${readnicely(dataManager.playerList)} (Total: $playerScore)")
        Text(text = "Dealer cards: $dealerCardsText (Total: $visibleDealerScore)")
        Text(text = "Deck remaining: ${dataManager.cardList.size}")
        Button(onClick = { navController.navigate("title") }) {
            Text(text = "Back to Title")
        }
        Button(
            onClick = { dataManager.drawPlayerCard() },
            enabled = dataManager.currentTurn == Turn.PLAYER && !dataManager.isStanding
        ) {
            Text(text = "draw")
        }
        Button(
            onClick = { dataManager.stand() },
            enabled = dataManager.currentTurn == Turn.PLAYER && !dataManager.isStanding
        ) {
            Text(text = "stand")
        }
    }
}

@Composable
fun PlayerLossScreen(
    navController: NavController,
    dataManager: DataManager
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Player Lost!")
        Text(text = "Player hand: ${dataManager.playerList.sum()} (${readnicely(dataManager.playerList)})")
        Text(text = "Dealer hand: ${dataManager.dealerList.sum()} (${readnicely(dataManager.dealerList)})")
        Button(
            onClick = {
                dataManager.reset()
                navController.navigate("game") {
                    popUpTo("playerloss") { inclusive = true }
                }
            }
        ) {
            Text(text = "Play Again")
        }
    }
}

@Composable
fun DealerLossScreen(
    navController: NavController,
    dataManager: DataManager
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Dealer Lost!")
        Text(text = "Player hand: ${dataManager.playerList.sum()} (${readnicely(dataManager.playerList)})")
        Text(text = "Dealer hand: ${dataManager.dealerList.sum()} (${readnicely(dataManager.dealerList)})")
        Button(
            onClick = {
                dataManager.reset()
                navController.navigate("game") {
                    popUpTo("dealerloss") { inclusive = true }
                }
            }
        ) {
            Text(text = "Play Again")
        }
    }
}
