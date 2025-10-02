package com.example.shuttlemanagement.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.shuttlemanagement.ui.theme.screens.SplashScreen
import com.example.shuttlemanagement.ui.theme.screens.dashboard.DashboardScreen
import com.example.shuttlemanagement.ui.theme.screens.login.LoginScreen
import com.example.shuttlemanagement.ui.theme.screens.passengers.AddPassengerScreen
import com.example.shuttlemanagement.ui.theme.screens.passengers.PassengerListScreen
import com.example.shuttlemanagement.ui.theme.screens.passengers.UpdatePassengerScreen

import com.example.shuttlemanagement.ui.theme.screens.register.RegisterScreen

@Composable
fun AppNavHost(navController: NavHostController= rememberNavController(),startDestination:String= ROUTE_SPLASH){
    NavHost(navController=navController, startDestination = startDestination){
        composable(ROUTE_SPLASH) { SplashScreen { navController.navigate(ROUTE_DASHBOARD)
        {popUpTo(ROUTE_SPLASH){inclusive=true} } } }
        composable(ROUTE_REGISTER) { RegisterScreen(navController) }
        composable(ROUTE_LOGIN) { LoginScreen(navController)  }
        composable(ROUTE_DASHBOARD) { DashboardScreen(navController)  }
        composable(ROUTE_ADD_PASSENGER) { AddPassengerScreen(navController)  }
        composable(ROUTE_VIEW_PASSENGER) { PassengerListScreen(navController)  }
        composable(ROUTE_UPDATE_PASSENGER,
            arguments = listOf(navArgument("passengerId")
            {type = NavType.StringType})) {
                backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("passengerId")!!
            UpdatePassengerScreen(navController,patientId)
        }


    }
}