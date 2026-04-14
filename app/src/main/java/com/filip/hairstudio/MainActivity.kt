package com.filip.hairstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.filip.hairstudio.ui.screens.LoginScreen
import com.filip.hairstudio.ui.screens.RegisterScreen
import com.filip.hairstudio.ui.screens.MainBottomBarScreen
import com.filip.hairstudio.ui.screens.admin.AdminDashboardScreen
import com.filip.hairstudio.ui.screens.admin.AdminDaysScreen
import com.filip.hairstudio.ui.screens.admin.AdminDayDetailsScreen
import com.filip.hairstudio.ui.screens.admin.AdminDaysOffScreen
import com.filip.hairstudio.ui.screens.admin.AdminTodayScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val navController = rememberNavController()

            Surface(color = MaterialTheme.colorScheme.background) {

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {

                    composable("login") {
                        LoginScreen(navController)
                    }

                    composable("register") {
                        RegisterScreen(onNavigateToLogin = { navController.navigate("login") })
                    }

                    composable("main") {
                        MainBottomBarScreen(navController)
                    }

                    composable("admin_dashboard") {
                        AdminDashboardScreen(navController)
                    }

                    composable("admin_days") {
                        AdminDaysScreen(navController)
                    }

                    composable(
                        route = "admin_day_details/{date}",
                        arguments = listOf(
                            navArgument("date") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val date = backStackEntry.arguments?.getString("date") ?: ""
                        AdminDayDetailsScreen(navController, date)
                    }

                    composable("admin_days_off") {
                        AdminDaysOffScreen(navController)
                    }

                    composable("admin_today") {
                        AdminTodayScreen(navController)
                    }

                }
            }
        }
    }
}
