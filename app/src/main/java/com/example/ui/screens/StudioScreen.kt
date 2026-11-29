package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ArtTabPanel
import com.example.ui.components.ClockTabPanel
import com.example.ui.components.ColorPickerSheet
import com.example.ui.components.ExportApplySheet
import com.example.ui.components.FxTabPanel
import com.example.ui.components.LayersTabPanel
import com.example.ui.components.LockScreenStage
import com.example.ui.components.StickerDrawerSheet
import com.example.ui.viewmodel.StudioTab
import com.example.ui.viewmodel.StudioViewModel

private data class ColorPickerRequest(
  val title: String,
  val initialColor: Long,
  val onPick: (Long) -> Unit
)

@Composable
fun StudioScreen(
  viewModel: StudioViewModel,
  isExpandedWidth: Boolean,
  onOpenStickerLab: () -> Unit,
  modifier: Modifier = Modifier
) {
  val setup by viewModel.currentSetup.collectAsStateWithLifecycle()
  val customStickers by viewModel.customStickers.collectAsStateWithLifecycle()
  val selectedTarget by viewModel.selectedTarget.collectAsStateWithLifecycle()
  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val timeMillis by viewModel.currentTimeMillis.collectAsStateWithLifecycle()
  val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
  val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
  val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()

  var showStickerDrawer by remember { mutableStateOf(false) }
  var showExportSheet by remember { mutableStateOf(false) }
  var showRenameDialog by remember { mutableStateOf(false) }
  var colorPickerReq by remember { mutableStateOf<ColorPickerRequest?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri -> uri?.let { viewModel.importCustomWallpaperPhoto(it) } }
  )

  Column(modifier = modifier.fillMaxSize()) {
    // Top Studio Toolbar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(14.dp))
          .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
          .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
          .clickable { showRenameDialog = true }
          .padding(horizontal = 8.dp, vertical = 6.dp)
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_app_emblem),
          contentDescription = "LockCraft Studio logo",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
        )
        Spacer(Modifier.width(8.dp))
        Text(
          setup.name,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(Modifier.width(4.dp))
        Icon(
          Icons.Rounded.Edit,
          contentDescription = "Rename setup",
          modifier = Modifier.size(14.dp),
          tint = MaterialTheme.colorScheme.secondary
        )
      }

      Spacer(Modifier.width(6.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        IconButton(onClick = { viewModel.undo() }, enabled = canUndo, modifier = Modifier.size(38.dp)) {
          Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", modifier = Modifier.size(19.dp))
        }
        IconButton(onClick = { viewModel.redo() }, enabled = canRedo, modifier = Modifier.size(38.dp)) {
          Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo", modifier = Modifier.size(19.dp))
        }
        FilledTonalIconButton(
          onClick = { viewModel.toggleAodPreview() },
          modifier = Modifier.size(38.dp).testTag("aod_toggle_button")
        ) {
          Icon(
            Icons.Rounded.DarkMode,
            contentDescription = "Toggle AOD Preview",
            modifier = Modifier.size(18.dp),
            tint = if (setup.effectsConfig.aodPreviewMode) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
          )
        }
        IconButton(onClick = { viewModel.saveCurrentSetup() }, modifier = Modifier.size(38.dp).testTag("save_setup_btn")) {
          Icon(Icons.Rounded.Bookmark, contentDescription = "Save setup", modifier = Modifier.size(19.dp))
        }
        Box(
          modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              Brush.horizontalGradient(
                listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.primary)
              )
            )
            .clickable { showExportSheet = true }
            .padding(horizontal = 12.dp)
            .testTag("apply_export_button"),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color.White)
            Text("Apply", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Adaptive Layout: Side-by-side on Expanded screens, Vertical Split on Compact phones
    if (isExpandedWidth) {
      Row(
        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Box(modifier = Modifier.weight(0.48f).fillMaxHeight(), contentAlignment = Alignment.Center) {
          LockScreenStage(
            setup = setup,
            currentTimeMillis = timeMillis,
            selectedTarget = selectedTarget,
            onSelectTarget = viewModel::selectTarget,
            onDragSelected = viewModel::dragSelected,
            onTransformSelected = viewModel::transformSelected
          )
        }
        StudioControlPanel(
          modifier = Modifier.weight(0.52f).fillMaxHeight(),
          activeTab = activeTab,
          onSelectTab = viewModel::selectTab,
          setup = setup,
          selectedTarget = selectedTarget,
          viewModel = viewModel,
          onOpenStickerDrawer = { showStickerDrawer = true },
          onPickCustomPhoto = {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          onOpenColorPicker = { title, current, onPick ->
            colorPickerReq = ColorPickerRequest(title, current, onPick)
          }
        )
      }
    } else {
      Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
        Box(
          modifier = Modifier
            .weight(0.48f)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
          contentAlignment = Alignment.Center
        ) {
          LockScreenStage(
            setup = setup,
            currentTimeMillis = timeMillis,
            selectedTarget = selectedTarget,
            onSelectTarget = viewModel::selectTarget,
            onDragSelected = viewModel::dragSelected,
            onTransformSelected = viewModel::transformSelected
          )
        }
        StudioControlPanel(
          modifier = Modifier.weight(0.52f).fillMaxWidth(),
          activeTab = activeTab,
          onSelectTab = viewModel::selectTab,
          setup = setup,
          selectedTarget = selectedTarget,
          viewModel = viewModel,
          onOpenStickerDrawer = { showStickerDrawer = true },
          onPickCustomPhoto = {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          onOpenColorPicker = { title, current, onPick ->
            colorPickerReq = ColorPickerRequest(title, current, onPick)
          }
        )
      }
    }
  }

  if (showStickerDrawer) {
    StickerDrawerSheet(
      customStickers = customStickers,
      onAddVectorSticker = { spec, placement, attach ->
        viewModel.addVectorSticker(spec, placement, attach)
      },
      onAddCustomSticker = { item, placement, attach ->
        viewModel.addCustomStickerToSetup(item, placement, attach)
      },
      onAddTextBadge = { txt, placement, attach ->
        viewModel.addTextBadgeSticker(txt, placement, attach)
      },
      onOpenStickerLab = onOpenStickerLab,
      onDismiss = { showStickerDrawer = false }
    )
  }

  if (showExportSheet) {
    ExportApplySheet(
      isExporting = isExporting,
      onApplyWallpaper = { flags, includeClock -> viewModel.applyWallpaper(flags, includeClock) },
      onSaveGallery = { includeClock -> viewModel.saveSetupToGallery(includeClock) },
      onShareSetup = { includeClock -> viewModel.shareSetup(includeClock) },
      onDismiss = { showExportSheet = false }
    )
  }

  colorPickerReq?.let { req ->
    ColorPickerSheet(
      title = req.title,
      initialColor = req.initialColor,
      onColorSelected = req.onPick,
      onDismiss = { colorPickerReq = null }
    )
  }

  if (showRenameDialog) {
    var draftName by remember(setup.name) { mutableStateOf(setup.name) }
    AlertDialog(
      onDismissRequest = { showRenameDialog = false },
      title = { Text("Rename Setup") },
      text = {
        OutlinedTextField(
          value = draftName,
          onValueChange = { draftName = it.take(32) },
          singleLine = true,
          label = { Text("Setup Name") }
        )
      },
      confirmButton = {
        Button(onClick = {
          viewModel.renameCurrentSetup(draftName)
          showRenameDialog = false
        }) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
      }
    )
  }
}

@Composable
private fun StudioControlPanel(
  modifier: Modifier,
  activeTab: StudioTab,
  onSelectTab: (StudioTab) -> Unit,
  setup: com.example.model.LockScreenSetup,
  selectedTarget: com.example.ui.viewmodel.SelectionTarget,
  viewModel: StudioViewModel,
  onOpenStickerDrawer: () -> Unit,
  onPickCustomPhoto: () -> Unit,
  onOpenColorPicker: (String, Long, (Long) -> Unit) -> Unit
) {
  val dockShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
  Surface(
    modifier = modifier
      .clip(dockShape)
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), dockShape),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 8.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f))
          .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
          .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        StudioTab.entries.forEach { tab ->
          val selected = activeTab == tab
          val icon = when (tab) {
            StudioTab.CLOCK -> Icons.Rounded.Schedule
            StudioTab.LAYERS -> Icons.Rounded.Layers
            StudioTab.ART -> Icons.Rounded.Palette
            StudioTab.FX -> Icons.Rounded.AutoAwesome
          }
          Row(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .then(
                if (selected) {
                  Modifier
                    .background(
                      Brush.horizontalGradient(
                        listOf(
                          MaterialTheme.colorScheme.secondaryContainer,
                          MaterialTheme.colorScheme.primaryContainer
                        )
                      )
                    )
                    .border(
                      1.dp,
                      MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
                      RoundedCornerShape(12.dp)
                    )
                } else Modifier
              )
              .clickable { onSelectTab(tab) }
              .padding(vertical = 8.dp, horizontal = 4.dp)
              .testTag("studio_tab_${tab.name.lowercase()}"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              icon,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            Text(
              tab.label,
              style = MaterialTheme.typography.labelMedium,
              color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        when (activeTab) {
          StudioTab.CLOCK -> ClockTabPanel(
            clock = setup.clockConfig,
            onUpdateClock = { transform -> viewModel.updateClock(true, transform) },
            onOpenColorPicker = onOpenColorPicker,
            onOpenStickerDrawer = onOpenStickerDrawer
          )
          StudioTab.LAYERS -> LayersTabPanel(
            setup = setup,
            selectedTarget = selectedTarget,
            onSelectTarget = viewModel::selectTarget,
            onOpenStickerDrawer = onOpenStickerDrawer,
            onUpdateSticker = { id, transform -> viewModel.updateSticker(id, true, transform) },
            onMovePlacement = viewModel::moveStickerPlacement,
            onReorderZ = viewModel::reorderStickerZ,
            onDuplicateSticker = viewModel::duplicateSticker,
            onDeleteSticker = viewModel::deleteSticker,
            onOpenColorPicker = onOpenColorPicker
          )
          StudioTab.ART -> ArtTabPanel(
            wallpaper = setup.wallpaperConfig,
            onUpdateWallpaper = { transform -> viewModel.updateWallpaper(true, transform) },
            onApplyPalette = viewModel::applyPalette,
            onRandomizeSeed = viewModel::randomizeSeed,
            onPickCustomPhoto = onPickCustomPhoto,
            onOpenColorPicker = onOpenColorPicker
          )
          StudioTab.FX -> FxTabPanel(
            effects = setup.effectsConfig,
            onUpdateEffects = { transform -> viewModel.updateEffects(true, transform) }
          )
        }
      }
    }
  }
}
