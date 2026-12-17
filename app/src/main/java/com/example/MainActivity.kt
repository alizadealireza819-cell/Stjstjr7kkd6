package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AtlasColorsRepository
import com.example.data.ThemeMode
import com.example.ui.ColorAtlasViewModel
import com.example.ui.screens.ColorDetailScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.ColorAtlasTheme
import kotlinx.coroutines.launch

object Routes {
  const val EXPLORE = "explore"
  const val STUDIO = "studio"
  const val FAVORITES = "favorites"
  const val DETAIL = "detail/{colorId}"

  fun detailRoute(colorId: String): String = "detail/$colorId"
}

private data class TopLevelDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topDestinations =
  listOf(
    TopLevelDestination(
      route = Routes.EXPLORE,
      label = "گالری",
      selectedIcon = Icons.Filled.Palette,
      unselectedIcon = Icons.Outlined.Palette,
      testTag = "nav_explore",
    ),
    TopLevelDestination(
      route = Routes.STUDIO,
      label = "ترکیب‌ساز",
      selectedIcon = Icons.Filled.ColorLens,
      unselectedIcon = Icons.Outlined.ColorLens,
      testTag = "nav_studio",
    ),
    TopLevelDestination(
      route = Routes.FAVORITES,
      label = "برگزیده‌ها",
      selectedIcon = Icons.Filled.Favorite,
      unselectedIcon = Icons.Outlined.FavoriteBorder,
      testTag = "nav_favorites",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { ColorAtlasApp() }
  }
}

@Composable
fun ColorAtlasApp(viewModel: ColorAtlasViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val systemDark = isSystemInDarkTheme()
  val isDarkTheme =
    when (uiState.themeMode) {
      ThemeMode.SYSTEM -> systemDark
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  ColorAtlasTheme(darkTheme = isDarkTheme) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      val navController = rememberNavController()
      val backStackEntry by navController.currentBackStackEntryAsState()
      val currentRoute = backStackEntry?.destination?.route
      val showNavigation = currentRoute in topDestinations.map { it.route }

      val snackbarHostState = remember { SnackbarHostState() }
      val scope = rememberCoroutineScope()
      val context = LocalContext.current

      val copyWithFeedback: (String, String) -> Unit = { label, value ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        scope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(
            message = "کد $label کپی شد: $value",
            duration = SnackbarDuration.Short,
          )
        }
      }

      val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
          popUpTo(navController.graph.findStartDestination().id) { saveState = true }
          launchSingleTop = true
          restoreState = true
        }
      }

      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          bottomBar = {
            if (showNavigation && !useRail) {
              NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface,
              ) {
                topDestinations.forEach { dest ->
                  val selected = currentRoute == dest.route
                  NavigationBarItem(
                    selected = selected,
                    onClick = { navigateToTopLevel(dest.route) },
                    modifier = Modifier.testTag(dest.testTag),
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                      )
                    },
                    label = { Text(dest.label) },
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (showNavigation && useRail) {
              NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                Spacer(modifier = Modifier.weight(1f))
                topDestinations.forEach { dest ->
                  val selected = currentRoute == dest.route
                  NavigationRailItem(
                    selected = selected,
                    onClick = { navigateToTopLevel(dest.route) },
                    modifier = Modifier.testTag(dest.testTag),
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                      )
                    },
                    label = { Text(dest.label) },
                  )
                }
                Spacer(modifier = Modifier.weight(1f))
              }
            }

            NavHost(
              navController = navController,
              startDestination = Routes.EXPLORE,
              modifier = Modifier.weight(1f).fillMaxSize(),
            ) {
              composable(Routes.EXPLORE) {
                ExploreScreen(
                  uiState = uiState,
                  onSearchQueryChange = viewModel::onSearchQueryChange,
                  onCategorySelected = viewModel::onCategorySelected,
                  onToggleViewMode = viewModel::toggleViewMode,
                  onCycleThemeMode = viewModel::cycleThemeMode,
                  onOpenColorDetail = { color ->
                    navController.navigate(Routes.detailRoute(color.id))
                  },
                  onRandomColor = {
                    val picked = viewModel.randomColor()
                    navController.navigate(Routes.detailRoute(picked.id))
                  },
                  onToggleFavorite = viewModel::toggleFavorite,
                  onCopyHex = { color -> copyWithFeedback(color.persianName, color.hex) },
                )
              }

              composable(Routes.STUDIO) {
                StudioScreen(
                  slots = uiState.studioSlots,
                  onGeneratePalette = viewModel::generateStudioPalette,
                  onToggleLock = viewModel::toggleSlotLock,
                  onReplaceSlot = viewModel::replaceSlotColor,
                  onCopyText = copyWithFeedback,
                  onOpenColorDetail = { color ->
                    navController.navigate(Routes.detailRoute(color.id))
                  },
                )
              }

              composable(Routes.FAVORITES) {
                FavoritesScreen(
                  favorites = uiState.favoriteColors,
                  onOpenColorDetail = { color ->
                    navController.navigate(Routes.detailRoute(color.id))
                  },
                  onToggleFavorite = viewModel::toggleFavorite,
                  onCopyHex = { color -> copyWithFeedback(color.persianName, color.hex) },
                  onNavigateToExplore = { navigateToTopLevel(Routes.EXPLORE) },
                )
              }

              composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("colorId") { type = NavType.StringType }),
              ) { entry ->
                val colorId = entry.arguments?.getString("colorId") ?: "c01"
                val color =
                  AtlasColorsRepository.findById(colorId) ?: AtlasColorsRepository.allColors.first()
                ColorDetailScreen(
                  color = color,
                  isFavorite = color.id in uiState.favoriteIds,
                  onBack = { navController.popBackStack() },
                  onToggleFavorite = { viewModel.toggleFavorite(color.id) },
                  onCopyText = copyWithFeedback,
                  onOpenColor = { target ->
                    navController.navigate(Routes.detailRoute(target.id))
                  },
                  onSendToStudio = { target ->
                    viewModel.loadHarmonyPaletteFromColor(target)
                    navigateToTopLevel(Routes.STUDIO)
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}
