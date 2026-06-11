package com.example.parentingsupport.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.parentingsupport.ui.screens.ActivitiesScreen
import com.example.parentingsupport.ui.screens.AiCoachScreen
import com.example.parentingsupport.ui.screens.ChildCreateScreen
import com.example.parentingsupport.ui.screens.DiscoverScreen
import com.example.parentingsupport.ui.screens.HelpMeNowScreen
import com.example.parentingsupport.ui.screens.GamesScreen
import com.example.parentingsupport.ui.screens.JournalEntryScreen
import com.example.parentingsupport.ui.screens.HomeScreen
import com.example.parentingsupport.ui.screens.LoginScreen
import com.example.parentingsupport.ui.screens.RegisterEmailScreen
import com.example.parentingsupport.ui.screens.RegisterNameScreen
import com.example.parentingsupport.ui.screens.RegisterPhoneScreen
import com.example.parentingsupport.ui.screens.JournalScreen
import com.example.parentingsupport.ui.screens.ResetPasswordScreen
import com.example.parentingsupport.ui.screens.StoriesScreen
import com.example.parentingsupport.ui.screens.WelcomeScreen
import com.example.parentingsupport.ui.screens.RecommendationsScreen
import com.example.parentingsupport.ui.screens.JournalEntryScreen2
import com.example.parentingsupport.ui.screens.JournalEntryScreen3
import com.example.parentingsupport.ui.screens.JournalEntryScreen4
import com.example.parentingsupport.ui.screens.JournalEntryDetailScreen
import com.example.parentingsupport.ui.screens.JournalAllEntriesScreen
import com.example.parentingsupport.ui.screens.RegisterOtpScreen
import com.example.parentingsupport.ui.screens.MomentActivitiesScreen
import com.example.parentingsupport.ui.screens.BrainDevelopmentScreen
import com.example.parentingsupport.ui.screens.ProfileScreen
import com.example.parentingsupport.viewmodel.RegisterViewModel

@Composable
fun AppNavGraph(navController: NavHostController) {
    val registerViewModel: RegisterViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        composable(Routes.WELCOME) { WelcomeScreen(navController) }
        composable(Routes.LOGIN) { LoginScreen(navController) }
        composable(Routes.HOME) { HomeScreen(navController) }

        composable(Routes.RESET_PASSWORD) { ResetPasswordScreen(navController) }
        composable(Routes.REGISTER_NAME) { RegisterNameScreen(navController, registerViewModel) }
        composable(Routes.REGISTER_PHONE) { RegisterPhoneScreen(navController, registerViewModel) }
        composable("${Routes.REGISTER_OTP}/{phone}") { backStackEntry ->
            val phone = backStackEntry.arguments?.getString("phone") ?: ""

            RegisterOtpScreen(navController = navController, phoneNumber = phone)
        }
        composable(Routes.REGISTER_EMAIL) { RegisterEmailScreen(navController, registerViewModel) }
        composable(Routes.BRAIN_DEVELOPMENT) { BrainDevelopmentScreen(navController) }
        composable(Routes.CHILD_CREATE) { ChildCreateScreen(navController) }
        composable(Routes.DISCOVER) { DiscoverScreen(navController) }
        composable(Routes.CRISIS) { HelpMeNowScreen(navController) }
        composable(Routes.STORIES) { StoriesScreen(navController) }
        composable(Routes.GAMES) { GamesScreen(navController) }
        composable(Routes.ACTIVITIES) { ActivitiesScreen(navController) }
        composable(Routes.AI_COACH) { AiCoachScreen(navController) }
        composable(Routes.MOMENT_ACTIVITIES) { MomentActivitiesScreen(navController) }
        composable(Routes.JOURNAL) { JournalScreen(navController) }
        composable(Routes.PROFILE) { ProfileScreen(navController) }
        composable(Routes.RECOMMENDATIONS) { RecommendationsScreen(navController) }
        composable(Routes.JOURNAL_ENTRY) { JournalEntryScreen(navController) }
        composable(Routes.JOURNAL_ENTRY_2) { JournalEntryScreen2(navController) }
        composable(Routes.JOURNAL_ENTRY_3) { JournalEntryScreen3(navController) }
        composable(Routes.JOURNAL_ENTRY_4) { JournalEntryScreen4(navController) }
        composable(
            route = "${Routes.JOURNAL_ENTRY_DETAIL}/{entryId}",
            arguments = listOf(navArgument("entryId") { type = NavType.StringType })
        ) { backStackEntry ->
            JournalEntryDetailScreen(
                navController = navController,
                entryId = backStackEntry.arguments?.getString("entryId").orEmpty()
            )
        }
        composable(Routes.JOURNAL_ALL_ENTRIES) { JournalAllEntriesScreen(navController) }

    }
}
