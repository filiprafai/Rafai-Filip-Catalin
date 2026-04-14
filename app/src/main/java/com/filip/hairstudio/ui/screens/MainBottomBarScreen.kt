package com.filip.hairstudio.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.*

@Composable
fun MainBottomBarScreen(rootNav: NavController) {

    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val current = navController.currentBackStackEntryAsState().value?.destination?.route

                NavigationBarItem(
                    selected = current == "programare",
                    onClick = { navController.navigate("programare") },
                    label = { Text("Programare") },
                    icon = { Icon(Icons.Filled.DateRange, contentDescription = null) }
                )

                NavigationBarItem(
                    selected = current == "appointments",
                    onClick = { navController.navigate("appointments") },
                    label = { Text("Programări") },
                    icon = { Icon(Icons.Filled.List, contentDescription = null) }
                )

                NavigationBarItem(
                    selected = current == "profile",
                    onClick = { navController.navigate("profile") },
                    label = { Text("Profil") },
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) }
                )

                NavigationBarItem(
                    selected = current == "info",
                    onClick = { navController.navigate("info") },
                    label = { Text("Salon") },
                    icon = { Icon(Icons.Filled.Info, contentDescription = null) }
                )
            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "programare",
            modifier = Modifier.padding(padding)
        ) {

            composable("programare") {
                HomeScreen(
                    onNavigateToLogin = {
                        rootNav.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    },
                    navController = rootNav
                )
            }

            composable("appointments") {
                MyAppointmentsScreen()
            }

            composable(route = "profile") {
                ProfileScreen(navController = navController)
            }


            composable("info") {
                SalonInfoScreen()
            }
        }
    }
}
