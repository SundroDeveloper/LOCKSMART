package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.LockScreenSetup
import com.example.render.LockScreenRenderEngine
import com.example.ui.viewmodel.StudioViewModel

@Composable
fun GalleryScreen(
  viewModel: StudioViewModel,
  isExpandedWidth: Boolean,
  onOpenSetupInStudio: () -> Unit,
  modifier: Modifier = Modifier
) {
  val setups by viewModel.savedSetups.collectAsStateWithLifecycle()
  val timeMillis by viewModel.currentTimeMillis.collectAsStateWithLifecycle()
  var favoritesOnly by remember { mutableStateOf(false) }

  val filtered = remember(setups, favoritesOnly) {
    if (favoritesOnly) setups.filter { it.isFavorite } else setups
  }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("My Setups", style = MaterialTheme.typography.headlineMedium)
        Text(
          "Saved lock screen art & starter presets",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Button(
        onClick = {
          viewModel.createNewSetup()
          onOpenSetupInStudio()
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.testTag("new_blank_setup_btn")
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("New")
      }
    }

    Row(
      modifier = Modifier.padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = !favoritesOnly,
        onClick = { favoritesOnly = false },
        label = { Text("All (${setups.size})") }
      )
      FilterChip(
        selected = favoritesOnly,
        onClick = { favoritesOnly = true },
        label = { Text("Favorites") }
      )
    }

    if (filtered.isEmpty()) {
      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
          Text("No setups found", style = MaterialTheme.typography.titleMedium)
          Text("Create a fresh setup or tap Save in Studio", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(if (isExpandedWidth) 3 else 2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f)
      ) {
        items(filtered, key = { it.id }) { setup ->
          SetupPreviewCard(
            setup = setup,
            timeMillis = timeMillis,
            onOpen = {
              viewModel.loadSetup(setup)
              onOpenSetupInStudio()
            },
            onFavorite = { viewModel.toggleFavorite(setup) },
            onDuplicate = { viewModel.duplicateSavedSetup(setup) },
            onDelete = { viewModel.deleteSavedSetup(setup.id) }
          )
        }
      }
    }
  }
}

@Composable
private fun SetupPreviewCard(
  setup: LockScreenSetup,
  timeMillis: Long,
  onOpen: () -> Unit,
  onFavorite: () -> Unit,
  onDuplicate: () -> Unit,
  onDelete: () -> Unit
) {
  val context = LocalContext.current
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant)
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
      .clickable(onClick = onOpen)
      .padding(8.dp)
      .testTag("setup_card_${setup.id}"),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(9f / 16f)
        .clip(RoundedCornerShape(14.dp))
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawIntoCanvas { canvas ->
          LockScreenRenderEngine.renderSetup(
            context = context,
            canvas = canvas.nativeCanvas,
            width = size.width,
            height = size.height,
            setup = setup,
            currentTimeMillis = timeMillis,
            includeClock = true,
            includeLockChrome = true
          )
        }
      }
    }

    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
      Text(setup.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text(
        buildString {
          append("${setup.stickers.size} stickers")
          if (setup.clockConfig.depthModeEnabled) append(" · Depth")
        },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = onFavorite, modifier = Modifier.size(36.dp)) {
        Icon(
          if (setup.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = "Favorite setup",
          tint = if (setup.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp)
        )
      }
      IconButton(onClick = onDuplicate, modifier = Modifier.size(36.dp)) {
        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate setup", modifier = Modifier.size(18.dp))
      }
      IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
        Icon(Icons.Rounded.Delete, contentDescription = "Delete setup", modifier = Modifier.size(18.dp))
      }
    }
  }
}
