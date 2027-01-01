package com.example.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.ui.graphics.vector.ImageVector

enum class MainTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    PROJECTS("projects", "Proyek", Icons.Rounded.Folder, Icons.Outlined.Folder),
    CALCULATE("calculate", "Hitung", Icons.Rounded.Calculate, Icons.Outlined.Calculate),
    RAB("rab", "RAB", Icons.Rounded.Description, Icons.Outlined.Description),
    ACCOUNT("account", "Akun", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle)
}

object AppRoutes {
    const val HOME = "home"
    const val PROJECTS = "projects"
    const val CALCULATE = "calculate"
    const val RAB = "rab"
    const val ACCOUNT = "account"

    // Sub-screens accessible from Dashboard, Project Detail, Smart Calculator, Account
    const val PROJECT_DETAIL = "project_detail/{projectId}"
    const val FLOOR_PLAN = "floor_plan"
    const val CATALOG = "catalog"
    const val AI_ASSISTANT = "ai_assistant"
    const val TECHNICIANS = "technicians"
    const val REPORTS = "reports"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"

    fun projectDetail(projectId: String) = "project_detail/$projectId"
}
