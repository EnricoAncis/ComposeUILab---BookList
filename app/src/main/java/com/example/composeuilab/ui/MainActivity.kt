package com.example.composeuilab.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.composeuilab.ui.navigation.AppNavHost
import com.example.composeuilab.ui.theme.ComposeUILabTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    lateinit var navController: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        //This permit to calculate the right padding in the next inner Scaffold
        // to avoid that element ov the view overlapping on to the camera/notch
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            ComposeUILabTheme{

                //Here is defined the NavController for the Compose Navigation
                navController = rememberNavController()
                //The NavController will be shared through the views
                AppNavHost(navController)
            }
        }
    }
}
