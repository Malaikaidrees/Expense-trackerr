package com.student.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.student.expensetracker.ui.AddEditScreen
import com.student.expensetracker.ui.ExpenseTheme
import com.student.expensetracker.ui.ExpenseViewModel
import com.student.expensetracker.ui.HomeScreen
import com.student.expensetracker.ui.SummaryScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Dark mode choice is saved in SharedPreferences so it survives app restarts.
            // Until the user picks one, the phone's system setting is used.
            val prefs = remember { getSharedPreferences("settings", MODE_PRIVATE) }
            val systemDark = isSystemInDarkTheme()
            var darkMode by remember {
                mutableStateOf(if (prefs.contains("dark")) prefs.getBoolean("dark", false) else systemDark)
            }
            ExpenseTheme(darkTheme = darkMode) {
                AppNavigation(
                    darkMode = darkMode,
                    onToggleDark = {
                        darkMode = !darkMode
                        prefs.edit().putBoolean("dark", darkMode).apply()
                    }
                )
            }
        }
    }
}

/** Three screens: home (list), add/edit form, summary. */
@Composable
fun AppNavigation(darkMode: Boolean, onToggleDark: () -> Unit) {
    val nav = rememberNavController()
    val vm: ExpenseViewModel = viewModel()

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                vm = vm,
                onAdd = { nav.navigate("edit/0") },
                onEdit = { id -> nav.navigate("edit/$id") },
                onSummary = { nav.navigate("summary") },
                darkMode = darkMode,
                onToggleDark = onToggleDark
            )
        }
        composable(
            route = "edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            AddEditScreen(
                vm = vm,
                expenseId = entry.arguments?.getLong("id") ?: 0L,
                onDone = { nav.popBackStack() }
            )
        }
        composable("summary") {
            SummaryScreen(vm = vm, onBack = { nav.popBackStack() })
        }
    }
}
