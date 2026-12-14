package com.easystudy.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.easystudy.app.domain.ReviewMode
import com.easystudy.app.ui.screens.HomeScreen
import com.easystudy.app.ui.screens.PracticeScreen
import com.easystudy.app.ui.screens.QuestionDetailScreen
import com.easystudy.app.ui.screens.QuestionFormScreen
import com.easystudy.app.ui.screens.QuestionListScreen
import com.easystudy.app.ui.screens.ReviewHubScreen
import com.easystudy.app.ui.screens.ReviewSessionScreen
import com.easystudy.app.ui.screens.SettingsScreen

private data class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val tabs = listOf(
    Tab("home", "首页", Icons.Default.Home),
    Tab("questions", "错题", Icons.AutoMirrored.Filled.List),
    Tab("review", "复习", Icons.Default.Book),
    Tab("settings", "设置", Icons.Default.Settings),
)

@Composable
fun EasyStudyNav() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding),
        ) {
            composable("home") {
                HomeScreen(
                    onAddQuestion = { navController.navigate("question/new") },
                    onOpenReview = { navController.navigate("review") },
                    onOpenQuestions = { navController.navigate("questions") },
                )
            }
            composable("questions") {
                QuestionListScreen(
                    onOpenQuestion = { id -> navController.navigate("question/$id") },
                    onAddQuestion = { navController.navigate("question/new") },
                )
            }
            composable("review") {
                ReviewHubScreen(
                    onStart = { mode -> navController.navigate("review/session/${mode.key}") },
                )
            }
            composable("settings") { SettingsScreen() }
            composable("question/new") {
                QuestionFormScreen(
                    questionId = null,
                    onDone = { id ->
                        navController.navigate("question/$id") {
                            popUpTo("question/new") { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = "question/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments!!.getLong("id")
                QuestionDetailScreen(
                    questionId = id,
                    onEdit = { navController.navigate("question/$id/edit") },
                    onPractice = { navController.navigate("practice/$id") },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = "question/{id}/edit",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments!!.getLong("id")
                QuestionFormScreen(
                    questionId = id,
                    onDone = {
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = "review/session/{mode}",
                arguments = listOf(navArgument("mode") { type = NavType.StringType }),
            ) { entry ->
                val mode = ReviewMode.fromKey(entry.arguments!!.getString("mode")!!)
                ReviewSessionScreen(mode = mode, onDone = { navController.popBackStack() })
            }
            composable(
                route = "practice/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments!!.getLong("id")
                PracticeScreen(questionId = id, onBack = { navController.popBackStack() })
            }
        }
    }
}
