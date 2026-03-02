package com.example.parentingsupport.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.parentingsupport.ui.screens.HomeScreen
import com.example.parentingsupport.ui.screens.LoginScreen
import com.example.parentingsupport.ui.screens.ResetPasswordScreen
import com.example.parentingsupport.ui.screens.WelcomeScreen
import com.example.parentingsupport.ui.screens.RegisterNameScreen
import com.example.parentingsupport.ui.screens.RegisterPhoneScreen
import com.example.parentingsupport.ui.screens.RegisterProfileTypeScreen
import com.example.parentingsupport.ui.screens.RegisterEmailScreen
import com.example.parentingsupport.ui.screens.ParentHomeScreen
import com.example.parentingsupport.ui.screens.ChildCreateScreen
import com.example.parentingsupport.ui.screens.CrisisScreen


@Composable
fun AppNavGraph(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        composable(Routes.WELCOME) { WelcomeScreen(navController) }
        composable(Routes.LOGIN) { LoginScreen(navController) }
        composable(Routes.HOME) { HomeScreen(navController) }
        composable(Routes.RESET_PASSWORD) { ResetPasswordScreen(navController) }

        // ✅ 3 pași register
        composable(Routes.REGISTER_NAME) { RegisterNameScreen(navController) }
        composable(Routes.REGISTER_PHONE) { RegisterPhoneScreen(navController) }
        composable(Routes.REGISTER_EMAIL) { RegisterEmailScreen(navController) }
        composable(Routes.REGISTER_PROFILE) { RegisterProfileTypeScreen(navController) }
        composable(Routes.PARENT_HOME) { ParentHomeScreen(navController) }
        composable(Routes.CHILD_CREATE) { ChildCreateScreen(navController) }
        composable(Routes.CRISIS) { CrisisScreen(navController) }

    }
}