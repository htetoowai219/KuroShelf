package com.kuroshelf.app.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kuroshelf.app.AppContainer
import com.kuroshelf.app.domain.SharedWishlistDraft
import com.kuroshelf.app.domain.model.ThemeMode
import com.kuroshelf.app.ui.backup.BackupViewModel
import com.kuroshelf.app.ui.reminders.RemindersViewModel
import com.kuroshelf.app.ui.routines.RoutinesScreen
import com.kuroshelf.app.ui.routines.RoutinesViewModel
import com.kuroshelf.app.ui.shelf.ShelfScreen
import com.kuroshelf.app.ui.shelf.ShelfViewModel
import com.kuroshelf.app.ui.theme.KuroColors
import com.kuroshelf.app.ui.wishlist.WishlistScreen
import com.kuroshelf.app.ui.wishlist.WishlistViewModel

enum class KuroTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    ROUTINES("routines", "Routines", Icons.Rounded.Checklist),
    SHELF("shelf", "Shelf", Icons.Rounded.Inventory2),
    WISHLIST("wishlist", "Wishlist", Icons.Rounded.BookmarkBorder)
}

@Composable
fun KuroShelfNavHost(
    container: AppContainer,
    themeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    pendingIntent: PendingAppIntent? = null,
    onPendingIntentConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val routinesViewModel: RoutinesViewModel = viewModel(
        factory = RoutinesViewModel.Factory(container.repository)
    )
    val remindersViewModel: RemindersViewModel = viewModel(
        factory = RemindersViewModel.Factory(
            preferences = container.reminderPreferences,
            scheduler = container.notificationScheduler
        )
    )
    val backupViewModel: BackupViewModel = viewModel(
        factory = BackupViewModel.Factory(container.repository)
    )
    val shelfViewModel: ShelfViewModel = viewModel(
        factory = ShelfViewModel.Factory(container.repository)
    )
    val wishlistViewModel: WishlistViewModel = viewModel(
        factory = WishlistViewModel.Factory(container.repository)
    )

    var pendingShareDraft by remember { mutableStateOf<SharedWishlistDraft?>(null) }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(pendingIntent) {
        when (pendingIntent) {
            is PendingAppIntent.ShareToWishlist -> {
                pendingShareDraft = pendingIntent.draft
                navigateToTab(KuroTab.WISHLIST.route)
                onPendingIntentConsumed()
            }
            is PendingAppIntent.OpenTab -> {
                if (pendingIntent.routinePeriod != null) {
                    routinesViewModel.selectPeriod(pendingIntent.routinePeriod)
                }
                navigateToTab(pendingIntent.tab.route)
                onPendingIntentConsumed()
            }
            null -> Unit
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = KuroColors.Background,
        bottomBar = {
            androidx.compose.foundation.layout.Column {
                HorizontalDivider(thickness = 1.dp, color = KuroColors.OutlineVariant)
                NavigationBar(
                    containerColor = KuroColors.SurfaceContainerLowest,
                    tonalElevation = 0.dp
                ) {
                    KuroTab.entries.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = KuroColors.Primary,
                                selectedTextColor = KuroColors.Primary,
                                indicatorColor = KuroColors.SurfaceContainerLow,
                                unselectedIconColor = KuroColors.TextMuted,
                                unselectedTextColor = KuroColors.TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = KuroTab.ROUTINES.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(KuroTab.ROUTINES.route) {
                RoutinesScreen(
                    viewModel = routinesViewModel,
                    remindersViewModel = remindersViewModel,
                    backupViewModel = backupViewModel,
                    themeMode = themeMode,
                    onSelectThemeMode = onSelectThemeMode,
                    onNavigateToShelf = { navigateToTab(KuroTab.SHELF.route) }
                )
            }
            composable(KuroTab.SHELF.route) {
                ShelfScreen(viewModel = shelfViewModel)
            }
            composable(KuroTab.WISHLIST.route) {
                WishlistScreen(
                    viewModel = wishlistViewModel,
                    pendingShareDraft = pendingShareDraft,
                    onShareDraftConsumed = { pendingShareDraft = null }
                )
            }
        }
    }
}
