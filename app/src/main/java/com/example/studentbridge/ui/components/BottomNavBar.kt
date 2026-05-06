package com.example.studentbridge.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.example.studentbridge.navigation.Screen
import com.example.studentbridge.ui.theme.PrimaryBlue

@Composable
fun BottomNavBar(navController: NavController) {
    val items = listOf(
        Triple(Screen.Home.route,    Icons.Default.Home,    "Home"),
        Triple(Screen.Search.route,  Icons.Default.Search,  "Search"),
        Triple(Screen.Map.route,     Icons.Default.Map,     "Map"),
        Triple(Screen.Chat.route,    Icons.Default.Chat,    "Chat"),
        Triple(Screen.Profile.route, Icons.Default.Person,  "Profile"),
    )
    val current by navController.currentBackStackEntryAsState()
    val currentRoute = current?.destination?.route

    NavigationBar(containerColor = Color.White) {
        items.forEach { (route, icon, label) ->
            NavigationBarItem(
                icon = { Icon(icon, label) },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                selected = currentRoute == route,
                onClick = {
                    navController.navigate(route) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(Screen.Home.route) { saveState = true }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}