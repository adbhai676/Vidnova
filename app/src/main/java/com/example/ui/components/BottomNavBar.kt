package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.DarkGray
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.TextGray
import com.example.ui.theme.White

@Composable
fun VidNovaBottomNavigation(currentRoute: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        NavBarItem("home", "Home", Icons.Default.Home),
        NavBarItem("downloads", "Downloads", Icons.Default.Download),
        NavBarItem("audio", "Audio", Icons.Default.AudioFile),
        NavBarItem("saved", "Saved", Icons.Default.Star),
        NavBarItem("settings", "Settings", Icons.Default.Settings)
    )

    NavigationBar(
        containerColor = DarkGray,
        contentColor = White
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricBlue,
                    selectedTextColor = ElectricBlue,
                    unselectedIconColor = TextGray,
                    unselectedTextColor = TextGray,
                    indicatorColor = DarkGray
                )
            )
        }
    }
}

data class NavBarItem(val route: String, val title: String, val icon: ImageVector)
