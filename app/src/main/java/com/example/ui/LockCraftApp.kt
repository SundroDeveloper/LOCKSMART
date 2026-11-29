package com.example.ui

import android.content.Intent
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.StickerLabScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.viewmodel.StudioViewModel

const val ROUTE_STUDIO = "studio"
const val ROUTE_STICKER_LAB = "sticker_lab"
const val ROUTE_GALLERY = "gallery"

@Composable
fun LockCraftApp(
  viewModel: StudioViewModel = viewModel()
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_STUDIO
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(Unit) {
    viewModel.snackbarMessages.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.shareIntentEvents.collect { shareIntent ->
      runCatching {
        context.startActivity(Intent.createChooser(shareIntent, "Share LockCraft Setup"))
      }
    }
  }

  fun navigateTo(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 700.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (!isExpanded) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            NavigationBarItem(
              selected = currentRoute == ROUTE_STUDIO,
              onClick = { navigateTo(ROUTE_STUDIO) },
              icon = { Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Studio") },
              label = { Text("Studio") },
              modifier = Modifier.testTag("nav_studio")
            )
            NavigationBarItem(
              selected = currentRoute == ROUTE_STICKER_LAB,
              onClick = { navigateTo(ROUTE_STICKER_LAB) },
              icon = { Icon(Icons.Rounded.Brush, contentDescription = "Sticker Lab") },
              label = { Text("Sticker Lab") },
              modifier = Modifier.testTag("nav_sticker_lab")
            )
            NavigationBarItem(
              selected = currentRoute == ROUTE_GALLERY,
              onClick = { navigateTo(ROUTE_GALLERY) },
              icon = { Icon(Icons.Rounded.GridView, contentDescription = "Setups") },
              label = { Text("Setups") },
              modifier = Modifier.testTag("nav_gallery")
            )
          }
        }
      }
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        if (isExpanded) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight()
          ) {
            NavigationRailItem(
              selected = currentRoute == ROUTE_STUDIO,
              onClick = { navigateTo(ROUTE_STUDIO) },
              icon = { Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Studio") },
              label = { Text("Studio") }
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_STICKER_LAB,
              onClick = { navigateTo(ROUTE_STICKER_LAB) },
              icon = { Icon(Icons.Rounded.Brush, contentDescription = "Sticker Lab") },
              label = { Text("Stickers") }
            )
            NavigationRailItem(
              selected = currentRoute == ROUTE_GALLERY,
              onClick = { navigateTo(ROUTE_GALLERY) },
              icon = { Icon(Icons.Rounded.GridView, contentDescription = "Setups") },
              label = { Text("Setups") }
            )
          }
        }

        NavHost(
          navController = navController,
          startDestination = ROUTE_STUDIO,
          modifier = Modifier.weight(1f).fillMaxHeight()
        ) {
          composable(ROUTE_STUDIO) {
            StudioScreen(
              viewModel = viewModel,
              isExpandedWidth = isExpanded,
              onOpenStickerLab = { navigateTo(ROUTE_STICKER_LAB) }
            )
          }
          composable(ROUTE_STICKER_LAB) {
            StickerLabScreen(
              viewModel = viewModel,
              onNavigateToStudio = { navigateTo(ROUTE_STUDIO) }
            )
          }
          composable(ROUTE_GALLERY) {
            GalleryScreen(
              viewModel = viewModel,
              isExpandedWidth = isExpanded,
              onOpenSetupInStudio = { navigateTo(ROUTE_STUDIO) }
            )
          }
        }
      }
    }
  }
}
