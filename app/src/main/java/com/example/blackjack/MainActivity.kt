package com.example.blackjack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.blackjack.ui.theme.BlackjackTheme
enum class turn { player, dealer}
class DataManager : ViewModel()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlackjackTheme {
                val dataManager: DataManager = viewModel()
                val navigationController = rememberNavController()
                NavHost(
                    navController = navigationController,
                    startDestination = "title"
                ) {
                    composable("title") {
                        TitleScreen(
                            navController = navigationController,
                            dataManager = dataManager
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun check(int: Int): Boolean {
    return int>21
}

@Composable
fun TitleScreen(){}

@Composable
fun GameScreen(){
    val cardList = arrayListOf<Int>().apply {
        repeat(4) { // 4 suits
            add(1) // ace is one cuz im not doing that
            addAll(2..10)
            repeat(3) { add(10) }
        }
    }
    val dealerList = arrayListOf<Int>()
    val playerList = arrayListOf<Int>()
    // player turn
    when (turn.player){

        turn.dealer -> TODO()
        turn.player -> TODO()
    }

}

