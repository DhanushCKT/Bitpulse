package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.DeviceScreen
import com.example.ui.screens.RecoveryScreen
import com.example.ui.screens.SleepScreen
import com.example.ui.screens.StrainScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.IceBluePrimary
import com.example.ui.theme.PulseBioTheme
import com.example.ui.theme.RecoveryGreen
import com.example.ui.theme.SleepLightLavender
import com.example.ui.theme.StrainBlue
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.HealthViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector, val tag: String) {
    object Today : Screen("today", "Today", Icons.Default.Home, "nav_today")
    object Recovery : Screen("recovery", "Recovery", Icons.Default.Favorite, "nav_recovery")
    object Strain : Screen("strain", "Strain", Icons.Default.DirectionsRun, "nav_strain")
    object Sleep : Screen("sleep", "Sleep", Icons.Default.Bedtime, "nav_sleep")
    object Coach : Screen("coach", "AI Coach", Icons.Default.AutoAwesome, "nav_coach")
    object Devices : Screen("devices", "Sensors", Icons.Default.Sensors, "nav_devices")
    object ActiveWorkout : Screen("active_workout", "Workout", Icons.Default.DirectionsRun, "nav_active_workout")
}

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Permissions handled
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        checkAndRequestHealthPermissions()

        setContent {
            PulseBioTheme {
                val navController = rememberNavController()
                val viewModel: HealthViewModel = viewModel()

                AppNavigationShell(
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }

    private fun checkAndRequestHealthPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            permissions.add(Manifest.permission.BODY_SENSORS)
        }
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)

        val ungranted = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (ungranted.isNotEmpty()) {
            requestPermissionLauncher.launch(ungranted.toTypedArray())
        }
    }
}

@Composable
fun AppNavigationShell(
    navController: NavHostController,
    viewModel: HealthViewModel
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        Screen.Today,
        Screen.Recovery,
        Screen.Strain,
        Screen.Sleep,
        Screen.Coach,
        Screen.Devices
    )

    val showBottomBar = currentRoute != Screen.ActiveWorkout.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBackground)
                ) {
                    NavigationBar(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = DarkBackground,
                        contentColor = TextPrimary,
                        tonalElevation = 0.dp
                    ) {
                        bottomNavItems.forEach { screen ->
                            val isSelected = currentRoute == screen.route
                            val selectedColor = IceBluePrimary

                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = screen.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    )
                                },
                                selected = isSelected,
                                onClick = {
                                    if (currentRoute != screen.route) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = IceBluePrimary,
                                    selectedTextColor = IceBluePrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = DarkSurfaceVariant
                                ),
                                modifier = Modifier.testTag(screen.tag)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Today.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Today.route) {
                TodayScreen(
                    viewModel = viewModel,
                    onNavigateToRecovery = { navController.navigate(Screen.Recovery.route) },
                    onNavigateToStrain = { navController.navigate(Screen.Strain.route) },
                    onNavigateToSleep = { navController.navigate(Screen.Sleep.route) },
                    onNavigateToCoach = { navController.navigate(Screen.Coach.route) },
                    onNavigateToDevices = { navController.navigate(Screen.Devices.route) },
                    onStartWorkout = { navController.navigate(Screen.ActiveWorkout.route) }
                )
            }

            composable(Screen.Recovery.route) {
                RecoveryScreen(viewModel = viewModel)
            }

            composable(Screen.Strain.route) {
                StrainScreen(
                    viewModel = viewModel,
                    onStartWorkout = { navController.navigate(Screen.ActiveWorkout.route) }
                )
            }

            composable(Screen.Sleep.route) {
                SleepScreen(viewModel = viewModel)
            }

            composable(Screen.Coach.route) {
                AiCoachScreen(viewModel = viewModel)
            }

            composable(Screen.Devices.route) {
                DeviceScreen(viewModel = viewModel)
            }

            composable(Screen.ActiveWorkout.route) {
                ActiveWorkoutScreen(
                    viewModel = viewModel,
                    onFinish = { navController.popBackStack() }
                )
            }
        }
    }
}
