package com.mindmatrix.arogyaSahaya

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.mindmatrix.arogyaSahaya.ui.Screen
import com.mindmatrix.arogyaSahaya.ui.screens.*
import com.mindmatrix.arogyaSahaya.ui.theme.ArogyaSahayaTheme
import com.mindmatrix.arogyaSahaya.ui.theme.BluePrimary
import com.mindmatrix.arogyaSahaya.viewmodel.SahayaViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ArogyaSahayaTheme { SahayaMainApp() } }
    }
}

@Composable
fun SahayaMainApp() {
    val navController = rememberNavController()
    val vm: SahayaViewModel = hiltViewModel()
    val context = LocalContext.current

    val profile by vm.profile.collectAsState()
    val medications by vm.medications.collectAsState()
    val recentVitals by vm.recentVitals.collectAsState()
    val upcomingCamps by vm.upcomingCamps.collectAsState()
    val allCamps by vm.allCamps.collectAsState()
    val sevenDayVitals by vm.sevenDayVitals.collectAsState()
    val aiInsight by vm.aiInsight.collectAsState()
    val toast by vm.toastMessage.collectAsState()

    // Toast messages
    LaunchedEffect(toast) {
        toast?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            vm.clearToast()
        }
    }

    // Load AI insight on start
    LaunchedEffect(Unit) { vm.loadAIInsight() }

    val bottomNavItems = listOf(
        Triple("Home", Screen.Home.route, Icons.Default.Home),
        Triple("Medicines", Screen.Medications.route, Icons.Default.Medication),
        Triple("Vitals", Screen.VitalLog.route, Icons.Default.Favorite),
        Triple("ASHA", Screen.ASHAConnect.route, Icons.Default.CalendarMonth),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavItems.map { it.second }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    bottomNavItems.forEach { (label, route, icon) ->
                        NavigationBarItem(
                            icon = { Icon(icon, label) },
                            label = { Text(label) },
                            selected = navBackStackEntry?.destination?.hierarchy
                                ?.any { it.route == route } == true,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true; restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BluePrimary, selectedTextColor = BluePrimary,
                                indicatorColor = BluePrimary.copy(0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    profile = profile,
                    medications = medications,
                    latestVital = recentVitals.firstOrNull(),
                    aiInsight = aiInsight,
                    upcomingCampCount = upcomingCamps.size,
                    onNavigate = { navController.navigate(it) }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    existing = profile,
                    onSave = { vm.saveProfile(it); navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Medications.route) {
                MedicationsScreen(
                    medications = medications,
                    onAdd = { navController.navigate(Screen.AddMed.route) },
                    onRemove = { id, name -> vm.deactivateMedication(id, name) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.AddMed.route) {
                AddMedicationScreen(
                    onSave = { med -> vm.addMedication(med); navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.VitalLog.route) {
                VitalLogScreen(
                    onSave = { vm.logVital(it); navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.VitalChart.route) {
                VitalChartScreen(
                    vitals = sevenDayVitals,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ASHAConnect.route) {
                ASHAConnectScreen(
                    camps = allCamps,
                    onMarkCompleted = { vm.markCampCompleted(it) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.SOS.route) {
                SOSScreen(
                    profile = profile,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
