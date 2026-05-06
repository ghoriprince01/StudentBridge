package com.example.studentbridge.navigation

sealed class Screen(val route: String) {
    object Splash        : Screen("splash")
    object Login         : Screen("login")
    object Register      : Screen("register")
    object Home          : Screen("home")
    object Search        : Screen("search")
    object Map           : Screen("map")
    object Chat          : Screen("chat_list")
    object Profile       : Screen("profile")
    object ChatDetail    : Screen("chat_detail/{userId}") {
        fun create(userId: String) = "chat_detail/$userId"
    }
    object Journey       : Screen("journey")
    object Events        : Screen("events")
    object EditProfile   : Screen("edit_profile")
    object ChecklistDetail : Screen("checklist_detail/{country}/{itemId}") {
        fun create(country: String, itemId: String) = "checklist_detail/$country/$itemId"
    }
    object PostDetail : Screen("post_detail/{postId}") {
        fun create(postId: String) = "post_detail/$postId"
    }
}
