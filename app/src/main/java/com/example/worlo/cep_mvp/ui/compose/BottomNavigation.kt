package com.example.worlo.cep_mvp.ui.compose

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Bottom navigation bar for the app
 */
@Composable
fun AppBottomNavigation(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            label = { Text("Search") },
            selected = selectedIndex == 0,
            onClick = { onItemSelected(0) }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
            label = { Text("Favorites") },
            selected = selectedIndex == 1,
            onClick = { onItemSelected(1) }
        )
    }
}

/**
 * Sealed class for navigation destinations
 */
sealed class NavDestination(val route: String, val icon: ImageVector, val label: String) {
    object Search : NavDestination("search", Icons.Default.Search, "Search")
    object Favorites : NavDestination("favorites", Icons.Default.Favorite, "Favorites")
}
