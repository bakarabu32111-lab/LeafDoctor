package com.example.leafdoctor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.leafdoctor.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LeafTheme { AppNav() }
        }
    }
}

@Composable
fun AppNav(vm: ScanViewModel = viewModel()) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                vm = vm,
                onResult = { id -> nav.navigate("result/$id") },
                onHistory = { nav.navigate("history") }
            )
        }
        composable("history") {
            HistoryScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onOpen = { id -> nav.navigate("result/$id") }
            )
        }
        composable(
            "result/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            ResultScreen(
                vm = vm,
                id = entry.arguments!!.getLong("id"),
                onBack = { nav.popBackStack() }
            )
        }
    }
}
