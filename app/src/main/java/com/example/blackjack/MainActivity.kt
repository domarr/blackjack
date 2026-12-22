package com.example.blackjack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    var gameOver by mutableStateOf(false)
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
        if (cardList.isEmpty() || gameOver) return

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
        gameOver = false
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
                        composable(
                            route = "game",
                            enterTransition = {
                                if (initialState.destination.route == "playerloss" || initialState.destination.route == "dealerloss") {
                                    EnterTransition.None
                                } else {
                                    null
                                }
                            }
                        ) {
                            GameScreen(
                                navController = navigationController,
                                dataManager = dataManager
                            )
                        }
                        composable(
                            route = "dealerloss",
                            exitTransition = {
                                if (targetState.destination.route == "game") {
                                    ExitTransition.None
                                } else {
                                    null
                                }
                            }
                        ) {
                            DealerLossScreen(
                                navController = navigationController,
                                dataManager = dataManager
                            )
                        }
                        composable(
                            route = "playerloss",
                            exitTransition = {
                                if (targetState.destination.route == "game") {
                                    ExitTransition.None
                                } else {
                                    null
                                }
                            }
                        ) {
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


@Composable
fun PlayingCard(
    value: String,
    modifier: Modifier = Modifier,
    isHidden: Boolean = false
) {
    Surface(
        modifier = modifier
            .width(48.dp)
            .height(68.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = if (isHidden) "?" else value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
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
        Text(text = "Blackjack", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Button(
            onClick = {
                dataManager.reset()
                navController.navigate("game")
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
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
            dataManager.gameOver = true
            navController.navigate("playerloss") {
            }
        } else if (isBust(dealerScore)) {
            dataManager.gameOver = true
            navController.navigate("dealerloss") {
            }
        } else if (dataManager.isStanding && (dealerScore >= 17 || dataManager.cardList.isEmpty())) {
            if (playerScore > dealerScore) {
                dataManager.gameOver = true
                navController.navigate("dealerloss") {
                }
            } else {
                dataManager.gameOver = true
                navController.navigate("playerloss") {
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Row
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(
                text = "Dealer ($visibleDealerScore)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dataManager.dealerList.isEmpty()) {
                    PlayingCard(value = "?", isHidden = true)
                } else {
                    dataManager.dealerList.forEachIndexed { index, card ->
                        if (index == 0) {
                            PlayingCard(value = "$card")
                        } else {
                            PlayingCard(value = "?", isHidden = true)
                        }
                    }
                }
            }
        }

        // Middle Info
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Deck: ${dataManager.cardList.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Bottom Row: Player Section
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text(
                text = "Player ($playerScore)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dataManager.playerList.isEmpty()) {
                    Text(
                        text = "No cards",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    dataManager.playerList.forEach { card ->
                        PlayingCard(value = "$card")
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { dataManager.drawPlayerCard() },
                    enabled = dataManager.currentTurn == Turn.PLAYER && !dataManager.isStanding
                ) {
                    Text(text = "Draw")
                }
                Button(
                    onClick = { dataManager.stand() },
                    enabled = dataManager.currentTurn == Turn.PLAYER && !dataManager.isStanding
                ) {
                    Text(text = "Stand")
                }
            }
        }
    }
}

@Composable
fun PlayerLossScreen(
    navController: NavController,
    dataManager: DataManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Player Lost!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = "Dealer Hand (${dataManager.dealerList.sum()})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dataManager.dealerList.forEach { card ->
                PlayingCard(value = "$card")
            }
        }
        Text(
            text = "Player Hand (${dataManager.playerList.sum()})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dataManager.playerList.forEach { card ->
                PlayingCard(value = "$card")
            }
        }
        Button(
            onClick = {
                dataManager.reset()
                navController.navigate("game") {
                }
            },
            modifier = Modifier.padding(top = 32.dp)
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
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Dealer Lost!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Dealer Hand (${dataManager.dealerList.sum()})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dataManager.dealerList.forEach { card ->
                PlayingCard(value = "$card")
            }
        }
        Text(
            text = "Player Hand (${dataManager.playerList.sum()})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dataManager.playerList.forEach { card ->
                PlayingCard(value = "$card")
            }
        }
        Button(
            onClick = {
                dataManager.reset()
                navController.navigate("game") {
                }
            },
            modifier = Modifier.padding(top = 32.dp)
        ) {
            Text(text = "Play Again")
        }
    }
}
