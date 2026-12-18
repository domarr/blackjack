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
import kotlin.ranges.until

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

    private fun createDeck(): List<Int> = buildList {
        repeat(4) { // 4 suits
            add(1) // ace = 1
            addAll(2..10)
            repeat(3) { add(10) } // J, Q, K
        }
        shuffle()
    }

    fun drawPlayerCard() {
        if (cardList.isEmpty()) return
        val index = Random.nextInt(0 until cardList.size)
        val drawnCard = cardList.removeAt(index)
        playerList.add(drawnCard)
        turnCount += 1
    }

    fun drawDealerCard(){
        if (cardList.isEmpty()) return
        val index = Random.nextInt(0 until cardList.size)
        val drawnCard = cardList.removeAt(index)
        dealerList.add(drawnCard)
        turnCount += 1
    }

    fun reset(){
        cardList.clear()
        cardList.addAll(createDeck())
        dealerList.clear()
        playerList.clear()
        turnCount = 0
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
        Text(text = "Turn: ${dataManager.currentTurn} ${dataManager.turnCount}")
        Text(text = "Player cards: ${dataManager.playerList}")
        Text(text = "Dealer cards: ${dataManager.dealerList}")
        Text(text = "Deck remaining: ${dataManager.cardList.size}")
        Button(onClick = { navController.navigate("title") }) {
            Text(text = "Back to Title")
        }
        Button(onClick = { dataManager.drawPlayerCard() }) {
            Text(text = "draw")
        }
        Button(onClick = {dataManager.reset()}) {
            Text(text = "reset")
        }
        if (dataManager.turnCount == 0 || dataManager.turnCount == 1){
            dataManager.drawDealerCard()
        }
    }
}