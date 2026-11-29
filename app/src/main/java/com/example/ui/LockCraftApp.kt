package com.example.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

  val primaryGlow = MaterialTheme.colorScheme.primary
  val secondaryGlow = MaterialTheme.colorScheme.secondary

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(primaryGlow.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(size.width * 0.15f, size.height * 0.08f),
            radius = size.width * 0.8f
          ),
          radius = size.width * 0.8f,
          center = Offset(size.width * 0.15f, size.height * 0.08f)
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(secondaryGlow.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(size.width * 0.88f, size.height * 0.25f),
            radius = size.width * 0.72f
          ),
          radius = size.width * 0.72f,
          center = Offset(size.width * 0.88f, size.height * 0.25f)
        )
      }
  ) {
    val isExpanded = maxWidth >= 700.dp

    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (!isExpanded) {
          Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
              tonalElevation = 0.dp
            ) {
              val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.secondary,
                selectedTextColor = MaterialTheme.colorScheme.secondary,
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
              )
              NavigationBarItem(
                selected = currentRoute == ROUTE_STUDIO,
                onClick = { navigateTo(ROUTE_STUDIO) },
                icon = { Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Studio") },
                label = { Text("Studio") },
                colors = itemColors,
                modifier = Modifier.testTag("nav_studio")
              )
              NavigationBarItem(
                selected = currentRoute == ROUTE_STICKER_LAB,
                onClick = { navigateTo(ROUTE_STICKER_LAB) },
                icon = { Icon(Icons.Rounded.Brush, contentDescription = "Sticker Lab") },
                label = { Text("Sticker Lab") },
                colors = itemColors,
                modifier = Modifier.testTag("nav_sticker_lab")
              )
              NavigationBarItem(
                selected = currentRoute == ROUTE_GALLERY,
                onClick = { navigateTo(ROUTE_GALLERY) },
                icon = { Icon(Icons.Rounded.GridView, contentDescription = "Setups") },
                label = { Text("Setups") },
                colors = itemColors,
                modifier = Modifier.testTag("nav_gallery")
              )
            }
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
