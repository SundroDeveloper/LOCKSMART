package com.example.ui.components

import android.app.WallpaperManager
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CustomStickerItem
import com.example.model.LayerPlacement
import com.example.model.StickerCatalog
import com.example.model.StickerPack
import com.example.model.VectorStickerSpec
import com.example.render.VectorStickerEngine

@Composable
fun VectorStickerThumbnail(
  spec: VectorStickerSpec,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  Canvas(modifier = modifier) {
    drawIntoCanvas { canvas ->
      VectorStickerEngine.drawStickerThumbnail(
        context = context,
        canvas = canvas.nativeCanvas,
        vectorId = spec.id,
        primary = spec.defaultPrimary.toInt(),
        secondary = spec.defaultSecondary.toInt(),
        size = size.minDimension
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ColorPickerSheet(
  title: String,
  initialColor: Long,
  onColorSelected: (Long) -> Unit,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val initialHsv = remember(initialColor) {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(initialColor.toInt(), hsv)
    hsv
  }
  var hue by remember { mutableFloatStateOf(initialHsv[0]) }
  var sat by remember { mutableFloatStateOf(initialHsv[1]) }
  var value by remember { mutableFloatStateOf(initialHsv[2]) }

  val currentColorInt = remember(hue, sat, value) {
    android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
  }
  val currentColorLong = remember(currentColorInt) {
    currentColorInt.toLong() and 0xFFFFFFFFL
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 8.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(currentColorInt))
            .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
        )
      }

      Text("Quick Swatches", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        StickerCatalog.swatchColors.forEach { swatch ->
          val isSelected = (swatch and 0xFFFFFFL) == (currentColorLong and 0xFFFFFFL)
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(Color(swatch))
              .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                shape = CircleShape
              )
              .clickable {
                val hsv = FloatArray(3)
                android.graphics.Color.colorToHSV(swatch.toInt(), hsv)
                hue = hsv[0]
                sat = hsv[1]
                value = hsv[2]
                onColorSelected(swatch)
              }
          )
        }
      }

      Column {
        Text("Hue (${hue.toInt()}°)", style = MaterialTheme.typography.labelMedium)
        Slider(
          value = hue,
          onValueChange = {
            hue = it
            onColorSelected(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)).toLong() and 0xFFFFFFFFL)
          },
          valueRange = 0f..360f
        )
        Text("Saturation (${(sat * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
        Slider(
          value = sat,
          onValueChange = {
            sat = it
            onColorSelected(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)).toLong() and 0xFFFFFFFFL)
          },
          valueRange = 0f..1f
        )
        Text("Brightness (${(value * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
        Slider(
          value = value,
          onValueChange = {
            value = it
            onColorSelected(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)).toLong() and 0xFFFFFFFFL)
          },
          valueRange = 0.08f..1f
        )
      }

      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp)
      ) {
        Icon(Icons.Rounded.Check, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Done")
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StickerDrawerSheet(
  customStickers: List<CustomStickerItem>,
  onAddVectorSticker: (VectorStickerSpec, LayerPlacement, Boolean) -> Unit,
  onAddCustomSticker: (CustomStickerItem, LayerPlacement, Boolean) -> Unit,
  onAddTextBadge: (String, LayerPlacement, Boolean) -> Unit,
  onOpenStickerLab: () -> Unit,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedPack by remember { mutableStateOf<StickerPack?>(null) }
  var targetPlacement by remember { mutableStateOf(LayerPlacement.DEPTH_INTERLEAVED) }
  var attachToClock by remember { mutableStateOf(true) }
  var badgeText by remember { mutableStateOf("PURE VIBES") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 580.dp)
        .padding(horizontal = 16.dp)
        .padding(bottom = 20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text("Add Sticker Layer", style = MaterialTheme.typography.titleLarge)
          Text(
            "Choose depth placement relative to the clock",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        OutlinedButton(
          onClick = {
            onDismiss()
            onOpenStickerLab()
          },
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Draw / Cutout")
        }
      }

      // Layer placement & clock attach selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        LayerPlacement.entries.forEach { placement ->
          FilterChip(
            selected = targetPlacement == placement,
            onClick = { targetPlacement = placement },
            label = { Text(placement.shortLabel) },
            modifier = Modifier.weight(1f)
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Attach to Clock Widget", style = MaterialTheme.typography.labelLarge)
          Text(
            "Moves & scales together with your clock",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Switch(checked = attachToClock, onCheckedChange = { attachToClock = it })
      }

      // Pack filter tabs
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedPack == null,
            onClick = { selectedPack = null },
            label = { Text("All Art") }
          )
        }
        items(StickerPack.entries) { pack ->
          FilterChip(
            selected = selectedPack == pack,
            onClick = { selectedPack = pack },
            label = { Text(pack.title) }
          )
        }
      }

      val filteredVectors = remember(selectedPack) {
        if (selectedPack == null) StickerCatalog.vectorStickers
        else StickerCatalog.vectorStickers.filter { it.pack == selectedPack }
      }

      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f)
      ) {
        if (customStickers.isNotEmpty()) {
          item {
            Text("My Custom Stickers", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              items(customStickers, key = { it.id }) { item ->
                val bmp = remember(item.imagePath) {
                  runCatching { BitmapFactory.decodeFile(item.imagePath)?.asImageBitmap() }.getOrNull()
                }
                Column(
                  modifier = Modifier
                    .width(80.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .clickable {
                      onAddCustomSticker(item, targetPlacement, attachToClock)
                      onDismiss()
                    }
                    .padding(8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  if (bmp != null) {
                    Image(
                      bitmap = bmp,
                      contentDescription = item.name,
                      modifier = Modifier.size(48.dp),
                      contentScale = ContentScale.Fit
                    )
                  }
                  Text(
                    item.name,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }
          }
        }

        // Quick Text Badge creator
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = badgeText,
              onValueChange = { badgeText = it.take(24) },
              label = { Text("Badge / Kaomoji Sticker") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
            Button(
              onClick = {
                onAddTextBadge(badgeText, targetPlacement, attachToClock)
                onDismiss()
              },
              modifier = Modifier.height(52.dp)
            ) {
              Text("Add")
            }
          }
        }

        // Vector art grid items in rows of 4
        val rows = filteredVectors.chunked(4)
        items(rows) { rowSpecs ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            rowSpecs.forEach { spec ->
              Column(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(14.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant)
                  .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                  .clickable {
                    onAddVectorSticker(spec, targetPlacement, attachToClock)
                    onDismiss()
                  }
                  .padding(vertical = 10.dp, horizontal = 4.dp)
                  .testTag("sticker_pick_${spec.id}"),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                VectorStickerThumbnail(spec = spec, modifier = Modifier.size(44.dp))
                Spacer(Modifier.height(4.dp))
                Text(
                  spec.name,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
            repeat(4 - rowSpecs.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportApplySheet(
  isExporting: Boolean,
  onApplyWallpaper: (flags: Int, includeClock: Boolean) -> Unit,
  onSaveGallery: (includeClock: Boolean) -> Unit,
  onShareSetup: (includeClock: Boolean) -> Unit,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var includeClock by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text("Apply & Export Setup", style = MaterialTheme.typography.titleLarge)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Bake Custom Clock into Image", style = MaterialTheme.typography.titleMedium)
          Text(
            if (includeClock) "Exports full clock + depth stickers together"
            else "Exports clean wallpaper + stickers (use with system clock)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Switch(checked = includeClock, onCheckedChange = { includeClock = it })
      }

      if (isExporting) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically
        ) {
          CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
          Spacer(Modifier.width(12.dp))
          Text("Rendering 1080×2400 HD+ setup...", style = MaterialTheme.typography.bodyLarge)
        }
      }

      Button(
        onClick = { onApplyWallpaper(WallpaperManager.FLAG_LOCK, includeClock) },
        enabled = !isExporting,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("apply_lock_screen_btn"),
        shape = RoundedCornerShape(14.dp)
      ) {
        Icon(Icons.Rounded.Lock, contentDescription = null)
        Spacer(Modifier.width(10.dp))
        Text("Set as Lock Screen Wallpaper")
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = { onApplyWallpaper(WallpaperManager.FLAG_SYSTEM, includeClock) },
          enabled = !isExporting,
          modifier = Modifier.weight(1f).height(48.dp),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Home")
        }
        OutlinedButton(
          onClick = { onApplyWallpaper(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK, includeClock) },
          enabled = !isExporting,
          modifier = Modifier.weight(1f).height(48.dp),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Both Screens")
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Button(
          onClick = { onSaveGallery(includeClock) },
          enabled = !isExporting,
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
          modifier = Modifier.weight(1f).height(48.dp).testTag("save_png_btn"),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Save PNG")
        }
        Button(
          onClick = { onShareSetup(true) },
          enabled = !isExporting,
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
          modifier = Modifier.weight(1f).height(48.dp).testTag("share_setup_btn"),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Share Setup")
        }
      }
    }
  }
}
