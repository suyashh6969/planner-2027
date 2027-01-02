package com.suyash.planner2027.ui

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.suyash.planner2027.notif.scheduleReminders
import com.suyash.planner2027.ui.screens.*
import com.suyash.planner2027.ui.theme.Planner2027Theme

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

private val BOTTOM = listOf(
    NavItem("home", "Home", Icons.Outlined.Home),
    NavItem("habits", "Habits", Icons.Outlined.CheckCircle),
    NavItem("goals", "Goals", Icons.Outlined.Flag),
    NavItem("progress", "Progress", Icons.Outlined.Insights),
    NavItem("more", "More", Icons.Outlined.GridView)
)

@Composable
fun AppRoot(vm: AppViewModel = viewModel()) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    LaunchedEffect(settings.remindersOn, settings.reminderHour, settings.weeklyReviewOn) {
        scheduleReminders(context, settings.remindersOn, settings.reminderHour, settings.weeklyReviewOn)
    }

    Planner2027Theme(themeMode = settings.themeMode) {
        val nav = rememberNavController()
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar {
                    val current by nav.currentBackStackEntryAsState()
                    val dest = current?.destination
                    BOTTOM.forEach { item ->
                        val selected = dest?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(item.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                DottedBackground(Modifier.matchParentSize())
                NavHost(
                    navController = nav,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = { fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 22 } },
                    exitTransition = { fadeOut(tween(160)) },
                    popEnterTransition = { fadeIn(tween(220)) },
                    popExitTransition = { fadeOut(tween(160)) }
                ) {
                composable("home") { DashboardScreen(vm, nav) }
                composable("habits") { HabitsScreen(vm) }
                composable("goals") { GoalsScreen(vm) }
                composable("progress") { ProgressScreen(vm) }
                composable("more") { MoreScreen(nav) }
                composable("academics") { AcademicsScreen(vm) }
                composable("fitness") { FitnessScreen(vm) }
                composable("skills") { SkillsScreen(vm) }
                composable("finance") { FinanceScreen(vm) }
                composable("journal") { JournalScreen(vm) }
                composable("focus") { FocusScreen(vm) }
                composable("settings") { SettingsScreen(vm) }
                }
            }
        }
    }
}
