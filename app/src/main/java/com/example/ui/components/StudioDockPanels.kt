package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ClockConfig
import com.example.model.ClockFillMode
import com.example.model.ClockFontStyle
import com.example.model.ClockLayout
import com.example.model.ColorPalettePreset
import com.example.model.DateDisplayFormat
import com.example.model.DepthSplitStyle
import com.example.model.EffectsConfig
import com.example.model.LayerPlacement
import com.example.model.LockScreenSetup
import com.example.model.StickerCatalog
import com.example.model.StickerLayer
import com.example.model.WallpaperArtStyle
import com.example.model.WallpaperConfig
import com.example.render.TypefaceCache
import com.example.ui.viewmodel.SelectionTarget

@Composable
private fun SectionCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant)
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    content()
  }
}

@Composable
private fun ColorChipButton(
  label: String,
  colorLong: Long,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(MaterialTheme.colorScheme.surfaceContainerHigh)
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Box(
      modifier = Modifier
        .size(20.dp)
        .clip(CircleShape)
        .background(Color(colorLong))
        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
    )
    Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}

@Composable
private fun LabeledSlider(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
    }
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      modifier = Modifier.height(28.dp)
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClockTabPanel(
  clock: ClockConfig,
  onUpdateClock: ((ClockConfig) -> ClockConfig) -> Unit,
  onOpenColorPicker: (title: String, current: Long, onPick: (Long) -> Unit) -> Unit,
  onOpenStickerDrawer: () -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Depth Mode Signature Card
    item {
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Clock Depth Mode", style = MaterialTheme.typography.titleMedium)
            Text(
              "Let stickers weave between & overlap digits",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Switch(
            checked = clock.depthModeEnabled,
            onCheckedChange = { enabled -> onUpdateClock { it.copy(depthModeEnabled = enabled) } },
            modifier = Modifier.testTag("depth_mode_switch")
          )
        }
        if (clock.depthModeEnabled) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            DepthSplitStyle.entries.forEach { mode ->
              FilterChip(
                selected = clock.depthSplitStyle == mode,
                onClick = { onUpdateClock { it.copy(depthSplitStyle = mode) } },
                label = { Text(mode.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.weight(1f)
              )
            }
          }
          Text(
            clock.depthSplitStyle.description,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
          )
        }
        OutlinedButton(
          onClick = onOpenStickerDrawer,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Attach Sticker to Clock")
        }
      }
    }

    // Layout & Font
    item {
      SectionCard {
        Text("Clock Layout", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(ClockLayout.entries) { layout ->
            FilterChip(
              selected = clock.layout == layout,
              onClick = { onUpdateClock { it.copy(layout = layout) } },
              label = { Text(layout.displayName) }
            )
          }
        }

        Text("Clock Font", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(ClockFontStyle.entries) { font ->
            val family = TypefaceCache.getComposeFontFamily(font)
            FilterChip(
              selected = clock.fontStyle == font,
              onClick = { onUpdateClock { it.copy(fontStyle = font) } },
              label = {
                Text(
                  font.displayName,
                  fontFamily = family,
                  fontWeight = FontWeight.Bold
                )
              }
            )
          }
        }
      }
    }

    // Fill Style & Colors
    item {
      SectionCard {
        Text("Fill & Material", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(ClockFillMode.entries) { mode ->
            FilterChip(
              selected = clock.fillMode == mode,
              onClick = { onUpdateClock { it.copy(fillMode = mode) } },
              label = { Text(mode.displayName) }
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ColorChipButton(
            label = "Primary",
            colorLong = clock.primaryColor,
            onClick = {
              onOpenColorPicker("Clock Primary Color", clock.primaryColor) { c ->
                onUpdateClock { it.copy(primaryColor = c) }
              }
            },
            modifier = Modifier.weight(1f)
          )
          ColorChipButton(
            label = "Accent",
            colorLong = clock.secondaryColor,
            onClick = {
              onOpenColorPicker("Clock Accent Color", clock.secondaryColor) { c ->
                onUpdateClock { it.copy(secondaryColor = c) }
              }
            },
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    // Geometry & FX Sliders
    item {
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Position, Scale & Glow", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          OutlinedButton(
            onClick = { onUpdateClock { it.copy(offsetX = 0f, offsetY = -0.14f, scale = 1.0f, rotation = 0f) } },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Center", style = MaterialTheme.typography.labelSmall)
          }
        }

        LabeledSlider("Clock Scale", "${(clock.scale * 100).toInt()}%", clock.scale, 0.65f..1.55f) { v ->
          onUpdateClock { it.copy(scale = v) }
        }
        LabeledSlider("Tilt Angle", "${clock.rotation.toInt()}°", clock.rotation, -30f..30f) { v ->
          onUpdateClock { it.copy(rotation = v) }
        }
        LabeledSlider("Letter Spacing", String.format("%.2f", clock.letterSpacing), clock.letterSpacing, -1.5f..4.0f) { v ->
          onUpdateClock { it.copy(letterSpacing = v) }
        }
        LabeledSlider("Glow & Shadow", "${(clock.glowIntensity * 100).toInt()}%", clock.glowIntensity, 0f..1f) { v ->
          onUpdateClock { it.copy(glowIntensity = v, shadowIntensity = (0.25f + v * 0.6f).coerceAtMost(1f)) }
        }
        if (clock.fillMode == ClockFillMode.NEON_OUTLINE || clock.depthModeEnabled) {
          LabeledSlider("Edge Stroke", "${String.format("%.1f", clock.strokeWidth)}px", clock.strokeWidth, 1.0f..7.0f) { v ->
            onUpdateClock { it.copy(strokeWidth = v) }
          }
        }
      }
    }

    // Time, Date & Status Badge
    item {
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("24-Hour Format", style = MaterialTheme.typography.bodyLarge)
          Switch(checked = clock.use24Hour, onCheckedChange = { v -> onUpdateClock { it.copy(use24Hour = v) } })
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Show Status Badge", style = MaterialTheme.typography.bodyLarge)
          Switch(checked = clock.showStatusBadge, onCheckedChange = { v -> onUpdateClock { it.copy(showStatusBadge = v) } })
        }
        if (clock.showStatusBadge) {
          OutlinedTextField(
            value = clock.statusBadgeText,
            onValueChange = { txt -> onUpdateClock { it.copy(statusBadgeText = txt.take(26)) } },
            label = { Text("Clock Status Pill") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StickerCatalog.badgePresets) { preset ->
              FilterChip(
                selected = clock.statusBadgeText == preset,
                onClick = { onUpdateClock { it.copy(statusBadgeText = preset) } },
                label = { Text(preset) }
              )
            }
          }
        }
        Text("Date Display", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(DateDisplayFormat.entries) { fmt ->
            FilterChip(
              selected = clock.dateFormat == fmt,
              onClick = { onUpdateClock { it.copy(dateFormat = fmt) } },
              label = { Text(fmt.displayName) }
            )
          }
        }
      }
    }
  }
}

@Composable
fun LayersTabPanel(
  setup: LockScreenSetup,
  selectedTarget: SelectionTarget,
  onSelectTarget: (SelectionTarget) -> Unit,
  onOpenStickerDrawer: () -> Unit,
  onUpdateSticker: (id: String, (StickerLayer) -> StickerLayer) -> Unit,
  onMovePlacement: (id: String, LayerPlacement) -> Unit,
  onReorderZ: (id: String, delta: Int) -> Unit,
  onDuplicateSticker: (id: String) -> Unit,
  onDeleteSticker: (id: String) -> Unit,
  onOpenColorPicker: (title: String, current: Long, onPick: (Long) -> Unit) -> Unit
) {
  val selectedStickerId = (selectedTarget as? SelectionTarget.Sticker)?.id
  val selectedSticker = setup.stickers.find { it.id == selectedStickerId }

  val frontLayers = setup.stickers.filter { it.layerPlacement == LayerPlacement.IN_FRONT_OF_CLOCK }.sortedByDescending { it.zOrder }
  val depthLayers = setup.stickers.filter { it.layerPlacement == LayerPlacement.DEPTH_INTERLEAVED }.sortedByDescending { it.zOrder }
  val backLayers = setup.stickers.filter { it.layerPlacement == LayerPlacement.BEHIND_CLOCK }.sortedByDescending { it.zOrder }

  LazyColumn(
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Button(
        onClick = onOpenStickerDrawer,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_sticker_button"),
        shape = RoundedCornerShape(14.dp)
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Add Sticker / Badge Layer")
      }
    }

    if (selectedSticker != null) {
      item {
        SectionCard(
          modifier = Modifier.border(
            1.5.dp,
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
            RoundedCornerShape(16.dp)
          )
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(selectedSticker.label, style = MaterialTheme.typography.titleMedium)
              Text(
                selectedSticker.layerPlacement.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
              )
            }
            Row {
              IconButton(onClick = { onUpdateSticker(selectedSticker.id) { it.copy(flipHorizontal = !it.flipHorizontal) } }) {
                Icon(Icons.Rounded.Flip, contentDescription = "Flip sticker")
              }
              IconButton(onClick = { onDuplicateSticker(selectedSticker.id) }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate sticker")
              }
              IconButton(onClick = { onDeleteSticker(selectedSticker.id) }) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete sticker", tint = MaterialTheme.colorScheme.tertiary)
              }
            }
          }

          Text("Layer Position vs Clock", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            LayerPlacement.entries.forEach { placement ->
              FilterChip(
                selected = selectedSticker.layerPlacement == placement,
                onClick = { onMovePlacement(selectedSticker.id, placement) },
                label = { Text(placement.shortLabel) },
                modifier = Modifier.weight(1f).testTag("placement_${placement.name}")
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
              Text("Part of Clock (Attach)", style = MaterialTheme.typography.bodyMedium)
            }
            Switch(
              checked = selectedSticker.attachToClock,
              onCheckedChange = { attach ->
                onUpdateSticker(selectedSticker.id) { it.copy(attachToClock = attach) }
              }
            )
          }

          LabeledSlider("Scale", "${(selectedSticker.scale * 100).toInt()}%", selectedSticker.scale, 0.3f..2.8f) { v ->
            onUpdateSticker(selectedSticker.id) { it.copy(scale = v) }
          }
          LabeledSlider("Rotation", "${selectedSticker.rotation.toInt()}°", selectedSticker.rotation, -180f..180f) { v ->
            onUpdateSticker(selectedSticker.id) { it.copy(rotation = v) }
          }
          LabeledSlider("Opacity", "${(selectedSticker.opacity * 100).toInt()}%", selectedSticker.opacity, 0.1f..1f) { v ->
            onUpdateSticker(selectedSticker.id) { it.copy(opacity = v) }
          }
          if (selectedSticker.layerPlacement == LayerPlacement.DEPTH_INTERLEAVED) {
            LabeledSlider("Depth Blend", "${(selectedSticker.depthOverlapAmount * 100).toInt()}%", selectedSticker.depthOverlapAmount, 0.1f..1f) { v ->
              onUpdateSticker(selectedSticker.id) { it.copy(depthOverlapAmount = v) }
            }
          }
          LabeledSlider("Sticker Glow", "${(selectedSticker.glowIntensity * 100).toInt()}%", selectedSticker.glowIntensity, 0f..1f) { v ->
            onUpdateSticker(selectedSticker.id) { it.copy(glowIntensity = v) }
          }
          LabeledSlider("Die-Cut Outline", "${String.format("%.1f", selectedSticker.outlineWidth)}px", selectedSticker.outlineWidth, 0f..6f) { v ->
            onUpdateSticker(selectedSticker.id) { it.copy(outlineWidth = v) }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            ColorChipButton(
              label = "Tint 1",
              colorLong = selectedSticker.tintColor,
              onClick = {
                onOpenColorPicker("Sticker Primary Tint", selectedSticker.tintColor) { c ->
                  onUpdateSticker(selectedSticker.id) { it.copy(tintColor = c) }
                }
              },
              modifier = Modifier.weight(1f)
            )
            ColorChipButton(
              label = "Tint 2",
              colorLong = selectedSticker.secondaryTintColor,
              onClick = {
                onOpenColorPicker("Sticker Secondary Tint", selectedSticker.secondaryTintColor) { c ->
                  onUpdateSticker(selectedSticker.id) { it.copy(secondaryTintColor = c) }
                }
              },
              modifier = Modifier.weight(1f)
            )
            ColorChipButton(
              label = "Border",
              colorLong = selectedSticker.outlineColor,
              onClick = {
                onOpenColorPicker("Sticker Outline", selectedSticker.outlineColor) { c ->
                  onUpdateSticker(selectedSticker.id) { it.copy(outlineColor = c) }
                }
              },
              modifier = Modifier.weight(1f)
            )
          }
        }
      }
    }

    // Z-Order Visual Layer Stack
    item {
      Text(
        "Layer Stack (Top to Bottom)",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    if (frontLayers.isNotEmpty()) {
      item {
        Text("IN FRONT OF CLOCK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
      }
      items(frontLayers, key = { it.id }) { layer ->
        LayerRowCard(
          layer = layer,
          isSelected = layer.id == selectedStickerId,
          onSelect = { onSelectTarget(SelectionTarget.Sticker(layer.id)) },
          onMoveUp = { onReorderZ(layer.id, 1) },
          onMoveDown = { onReorderZ(layer.id, -1) },
          onToggleVisible = { onUpdateSticker(layer.id) { it.copy(isVisible = !it.isVisible) } },
          onToggleLock = { onUpdateSticker(layer.id) { it.copy(isLocked = !it.isLocked) } }
        )
      }
    }

    // Depth Mode & Clock Anchor Divider
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
          .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
          .clickable { onSelectTarget(SelectionTarget.Clock) }
          .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Column {
            Text("CLOCK WIDGET (${setup.clockConfig.layout.displayName})", style = MaterialTheme.typography.labelLarge)
            Text(
              if (setup.clockConfig.depthModeEnabled) "Depth Mode Active · ${setup.clockConfig.depthSplitStyle.displayName}"
              else "Standard Flat Clock",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
        Icon(Icons.Rounded.Layers, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
      }
    }

    if (depthLayers.isNotEmpty()) {
      item {
        Text("DEPTH MODE (INTERLEAVED WITH DIGITS)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
      }
      items(depthLayers, key = { it.id }) { layer ->
        LayerRowCard(
          layer = layer,
          isSelected = layer.id == selectedStickerId,
          onSelect = { onSelectTarget(SelectionTarget.Sticker(layer.id)) },
          onMoveUp = { onReorderZ(layer.id, 1) },
          onMoveDown = { onReorderZ(layer.id, -1) },
          onToggleVisible = { onUpdateSticker(layer.id) { it.copy(isVisible = !it.isVisible) } },
          onToggleLock = { onUpdateSticker(layer.id) { it.copy(isLocked = !it.isLocked) } }
        )
      }
    }

    if (backLayers.isNotEmpty()) {
      item {
        Text("BEHIND CLOCK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      items(backLayers, key = { it.id }) { layer ->
        LayerRowCard(
          layer = layer,
          isSelected = layer.id == selectedStickerId,
          onSelect = { onSelectTarget(SelectionTarget.Sticker(layer.id)) },
          onMoveUp = { onReorderZ(layer.id, 1) },
          onMoveDown = { onReorderZ(layer.id, -1) },
          onToggleVisible = { onUpdateSticker(layer.id) { it.copy(isVisible = !it.isVisible) } },
          onToggleLock = { onUpdateSticker(layer.id) { it.copy(isLocked = !it.isLocked) } }
        )
      }
    }
  }
}

@Composable
private fun LayerRowCard(
  layer: StickerLayer,
  isSelected: Boolean,
  onSelect: () -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
  onToggleVisible: () -> Unit,
  onToggleLock: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceVariant)
      .border(
        width = if (isSelected) 1.5.dp else 1.dp,
        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp)
      )
      .clickable(onClick = onSelect)
      .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f)
    ) {
      Box(
        modifier = Modifier
          .size(14.dp)
          .clip(CircleShape)
          .background(Color(layer.tintColor))
      )
      Column {
        Text(layer.label, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
          buildString {
            append(layer.layerPlacement.shortLabel)
            if (layer.attachToClock) append(" · Clock-Linked")
          },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onMoveUp, modifier = Modifier.size(36.dp)) {
        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move layer up", modifier = Modifier.size(16.dp))
      }
      IconButton(onClick = onMoveDown, modifier = Modifier.size(36.dp)) {
        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move layer down", modifier = Modifier.size(16.dp))
      }
      IconButton(onClick = onToggleVisible, modifier = Modifier.size(36.dp)) {
        Icon(
          if (layer.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
          contentDescription = "Toggle visibility",
          modifier = Modifier.size(16.dp)
        )
      }
      IconButton(onClick = onToggleLock, modifier = Modifier.size(36.dp)) {
        Icon(
          if (layer.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
          contentDescription = "Toggle lock",
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}

@Composable
fun ArtTabPanel(
  wallpaper: WallpaperConfig,
  onUpdateWallpaper: ((WallpaperConfig) -> WallpaperConfig) -> Unit,
  onApplyPalette: (ColorPalettePreset) -> Unit,
  onRandomizeSeed: () -> Unit,
  onPickCustomPhoto: () -> Unit,
  onOpenColorPicker: (title: String, current: Long, onPick: (Long) -> Unit) -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Wallpaper Art Engine", style = MaterialTheme.typography.titleMedium)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
              onClick = onRandomizeSeed,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Shuffle", style = MaterialTheme.typography.labelSmall)
            }
            OutlinedButton(
              onClick = onPickCustomPhoto,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Photo", style = MaterialTheme.typography.labelSmall)
            }
          }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(WallpaperArtStyle.entries) { style ->
            FilterChip(
              selected = wallpaper.artStyle == style,
              onClick = {
                if (style == WallpaperArtStyle.CUSTOM_PHOTO && wallpaper.customPhotoUri == null) {
                  onPickCustomPhoto()
                } else {
                  onUpdateWallpaper { it.copy(artStyle = style) }
                }
              },
              label = { Text(style.displayName) }
            )
          }
        }
      }
    }

    item {
      SectionCard {
        Text("Curated Palettes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(StickerCatalog.palettes, key = { it.id }) { palette ->
            Column(
              modifier = Modifier
                .width(106.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .clickable { onApplyPalette(palette) }
                .padding(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(18.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(
                    Brush.horizontalGradient(
                      listOf(Color(palette.primary), Color(palette.secondary), Color(palette.tertiary))
                    )
                  )
              )
              Text(palette.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          ColorChipButton("Node 1", wallpaper.primaryColor, {
            onOpenColorPicker("Art Primary Color", wallpaper.primaryColor) { c ->
              onUpdateWallpaper { it.copy(primaryColor = c) }
            }
          }, Modifier.weight(1f))
          ColorChipButton("Node 2", wallpaper.secondaryColor, {
            onOpenColorPicker("Art Secondary Color", wallpaper.secondaryColor) { c ->
              onUpdateWallpaper { it.copy(secondaryColor = c) }
            }
          }, Modifier.weight(1f))
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          ColorChipButton("Node 3", wallpaper.tertiaryColor, {
            onOpenColorPicker("Art Accent Color", wallpaper.tertiaryColor) { c ->
              onUpdateWallpaper { it.copy(tertiaryColor = c) }
            }
          }, Modifier.weight(1f))
          ColorChipButton("Base BG", wallpaper.backgroundColor, {
            onOpenColorPicker("Canvas Background", wallpaper.backgroundColor) { c ->
              onUpdateWallpaper { it.copy(backgroundColor = c) }
            }
          }, Modifier.weight(1f))
        }
      }
    }

    item {
      SectionCard {
        LabeledSlider("Pattern Scale", "${(wallpaper.patternScale * 100).toInt()}%", wallpaper.patternScale, 0.5f..1.8f) { v ->
          onUpdateWallpaper { it.copy(patternScale = v) }
        }
        LabeledSlider("Gradient Angle", "${wallpaper.accentAngle.toInt()}°", wallpaper.accentAngle, 0f..360f) { v ->
          onUpdateWallpaper { it.copy(accentAngle = v) }
        }
        LabeledSlider("Backdrop Dimming", "${(wallpaper.dimOverlay * 100).toInt()}%", wallpaper.dimOverlay, 0f..0.7f) { v ->
          onUpdateWallpaper { it.copy(dimOverlay = v) }
        }
      }
    }
  }
}

@Composable
fun FxTabPanel(
  effects: EffectsConfig,
  onUpdateEffects: ((EffectsConfig) -> EffectsConfig) -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Always-On Display (AOD) Mode", style = MaterialTheme.typography.titleMedium)
            Text(
              "Preview pure OLED black with luminous clock & sticker outlines",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Switch(
            checked = effects.aodPreviewMode,
            onCheckedChange = { v -> onUpdateEffects { it.copy(aodPreviewMode = v) } }
          )
        }
      }
    }

    item {
      SectionCard {
        Text("Display Post-Processing", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LabeledSlider("Film Grain", "${(effects.grainIntensity * 100).toInt()}%", effects.grainIntensity, 0f..1f) { v ->
          onUpdateEffects { it.copy(grainIntensity = v) }
        }
        LabeledSlider("Halftone Print Dots", "${(effects.halftoneIntensity * 100).toInt()}%", effects.halftoneIntensity, 0f..1f) { v ->
          onUpdateEffects { it.copy(halftoneIntensity = v) }
        }
        LabeledSlider("CRT Scanlines", "${(effects.scanlineIntensity * 100).toInt()}%", effects.scanlineIntensity, 0f..1f) { v ->
          onUpdateEffects { it.copy(scanlineIntensity = v) }
        }
        LabeledSlider("Ambient Bloom", "${(effects.ambientGlow * 100).toInt()}%", effects.ambientGlow, 0f..1f) { v ->
          onUpdateEffects { it.copy(ambientGlow = v) }
        }
        LabeledSlider("Cinema Vignette", "${(effects.vignetteIntensity * 100).toInt()}%", effects.vignetteIntensity, 0f..1f) { v ->
          onUpdateEffects { it.copy(vignetteIntensity = v) }
        }
      }
    }

    item {
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Frosted Glass Frame", style = MaterialTheme.typography.bodyLarge)
            Text("Adds sleek rounded glass border over wallpaper", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Switch(checked = effects.glassFrameEnabled, onCheckedChange = { v -> onUpdateEffects { it.copy(glassFrameEnabled = v) } })
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Chromatic Edge Rim", style = MaterialTheme.typography.bodyLarge)
            Text("Cyan & coral optical glow along display edges", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Switch(checked = effects.chromaticRim, onCheckedChange = { v -> onUpdateEffects { it.copy(chromaticRim = v) } })
        }
      }
    }
  }
}
