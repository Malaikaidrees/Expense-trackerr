package com.student.expensetracker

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
import com.student.expensetracker.ui.AddEditScreen
import com.student.expensetracker.ui.ExpenseTheme
import com.student.expensetracker.ui.ExpenseViewModel
import com.student.expensetracker.ui.HomeScreen
import com.student.expensetracker.ui.SummaryScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ExpenseTheme { AppNavigation() } }
    }
}

/** Three screens: home (list), add/edit form, summary. */
@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val vm: ExpenseViewModel = viewModel()

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                vm = vm,
                onAdd = { nav.navigate("edit/0") },
                onEdit = { id -> nav.navigate("edit/$id") },
                onSummary = { nav.navigate("summary") }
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
