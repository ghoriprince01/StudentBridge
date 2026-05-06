package com.example.studentbridge.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.*
import com.example.studentbridge.screens.*
import com.example.studentbridge.viewmodel.AuthViewModel

@Composable
fun AppNavigation(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route)   { SplashScreen(navController) }
        composable(Screen.Login.route)    { LoginScreen(navController, authViewModel) }
        composable(Screen.Register.route) { RegisterScreen(navController, authViewModel) }
        composable(Screen.Home.route)     { HomeScreen(navController) }
        composable(Screen.Search.route)   { SearchScreen(navController) }
        composable(Screen.Map.route)      { MapScreen(navController) }
        composable(Screen.Chat.route)     { ChatListScreen(navController) }
        composable(Screen.Profile.route)  { ProfileScreen(navController, authViewModel) }
        composable(Screen.EditProfile.route) { EditProfileScreen(navController, authViewModel) }
        composable(Screen.Journey.route)  { JourneyScreen(navController) }
        composable(Screen.Events.route)   { EventsScreen(navController) }
        composable(Screen.ChatDetail.route) { back ->
            val userId = back.arguments?.getString("userId") ?: ""
            ChatDetailScreen(navController, userId)
        }
        composable(Screen.ChecklistDetail.route) { back ->
            val country = back.arguments?.getString("country") ?: ""
            val itemId  = back.arguments?.getString("itemId") ?: ""
            ChecklistDetailScreen(navController, country, itemId)
        }
        composable(Screen.PostDetail.route) { back ->
            val postId = back.arguments?.getString("postId") ?: ""
            PostDetailScreen(navController, postId)
        }
    }
}