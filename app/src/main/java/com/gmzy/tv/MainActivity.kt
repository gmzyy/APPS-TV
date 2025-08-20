package com.gmzy.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gmzy.tv.ui.theme.JuegoScreen
import com.gmzy.tv.ui.theme.MenuScreen
import com.gmzy.tv.ui.theme.MusicApp
import com.gmzy.tv.ui.theme.Salvapantallas
import com.gmzy.tv.ui.theme.TVTheme
import com.gmzy.tv.TVApp
import com.gmzy.tv.ui.theme.AppClima
import com.gmzy.tv.ui.theme.NanoBotGame
import com.gmzy.tv.ui.theme.NewsApp
import com.gmzy.tv.ui.theme.QuantumLinkScreen
import com.gmzy.tv.ui.theme.VideoApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TVTheme {
                TVApp()
            }
        }
    }
}

@Composable
fun TVApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "screensaver") {
        composable("screensaver") {
            Salvapantallas(onGoToMenu = {
                navController.navigate("menu")
            })
        }
        composable("menu") {
            MenuScreen(navController = navController) // Pasa el navController a MenuScreen
        }
        composable("musicapp") {
            MusicApp() // Asegúrate de que MusicApp esté definido en ui.theme
        }
        composable("game") {
            JuegoScreen() // Asegúrate de que MusicApp esté definido en ui.theme
        }
        composable  ("noticias"){
            NewsApp()
        }
        composable ("clima"){
            AppClima()
        }
    composable("videoapp"){
        VideoApp()
    }
        composable("juegopuzzle"){
            QuantumLinkScreen()
        }
        composable("nanobot") {
            NanoBotGame(onExit = { navController.popBackStack("menu", inclusive = false) })
        }



    }
}