package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StudioDatabase
import com.example.data.StudioRepository
import com.example.model.ClockConfig
import com.example.model.ColorPalettePreset
import com.example.model.CuratedSetups
import com.example.model.CustomStickerItem
import com.example.model.EffectsConfig
import com.example.model.LayerPlacement
import com.example.model.LockScreenSetup
import com.example.model.StickerKind
import com.example.model.StickerLayer
import com.example.model.VectorStickerSpec
import com.example.model.WallpaperArtStyle
import com.example.model.WallpaperConfig
import com.example.render.BitmapExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

enum class StudioTab(val label: String) {
  CLOCK("Clock"),
  LAYERS("Layers"),
  ART("Art & BG"),
  FX("Display FX")
}

sealed class SelectionTarget {
  data object None : SelectionTarget()
  data object Clock : SelectionTarget()
  data class Sticker(val id: String) : SelectionTarget()
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = StudioRepository(
    context = application,
    dao = StudioDatabase.getInstance(application).studioDao()
  )

  val savedSetups: StateFlow<List<LockScreenSetup>> = repository.setupsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val customStickers: StateFlow<List<CustomStickerItem>> = repository.customStickersFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _currentSetup = MutableStateFlow(CuratedSetups.createStarterSetups().first())
  val currentSetup: StateFlow<LockScreenSetup> = _currentSetup.asStateFlow()

  private val _selectedTarget = MutableStateFlow<SelectionTarget>(SelectionTarget.None)
  val selectedTarget: StateFlow<SelectionTarget> = _selectedTarget.asStateFlow()

  private val _activeTab = MutableStateFlow(StudioTab.CLOCK)
  val activeTab: StateFlow<StudioTab> = _activeTab.asStateFlow()

  private val _currentTimeMillis = MutableStateFlow(System.currentTimeMillis())
  val currentTimeMillis: StateFlow<Long> = _currentTimeMillis.asStateFlow()

  private val _isExporting = MutableStateFlow(false)
  val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

  private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val snackbarMessages = _snackbarMessages.asSharedFlow()

  private val _shareIntentEvents = MutableSharedFlow<Intent>(extraBufferCapacity = 2)
  val shareIntentEvents = _shareIntentEvents.asSharedFlow()

  private val undoStack = ArrayDeque<LockScreenSetup>()
  private val redoStack = ArrayDeque<LockScreenSetup>()
  private val _canUndo = MutableStateFlow(false)
  val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
  private val _canRedo = MutableStateFlow(false)
  val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
    viewModelScope.launch {
      while (true) {
        _currentTimeMillis.value = System.currentTimeMillis()
        delay(1000L)
      }
    }
  }

  private fun mutateSetup(recordHistory: Boolean = true, transform: (LockScreenSetup) -> LockScreenSetup) {
    val prev = _currentSetup.value
    val next = transform(prev)
    if (next == prev) return
    if (recordHistory) {
      if (undoStack.size >= 25) undoStack.removeFirst()
      undoStack.addLast(prev)
      redoStack.clear()
      syncUndoRedoFlags()
    }
    _currentSetup.value = next
  }

  private fun syncUndoRedoFlags() {
    _canUndo.value = undoStack.isNotEmpty()
    _canRedo.value = redoStack.isNotEmpty()
  }

  fun undo() {
    if (undoStack.isEmpty()) return
    val prev = undoStack.removeLast()
    redoStack.addLast(_currentSetup.value)
    _currentSetup.value = prev
    syncUndoRedoFlags()
  }

  fun redo() {
    if (redoStack.isEmpty()) return
    val next = redoStack.removeLast()
    undoStack.addLast(_currentSetup.value)
    _currentSetup.value = next
    syncUndoRedoFlags()
  }

  fun selectTab(tab: StudioTab) {
    _activeTab.value = tab
  }

  fun selectTarget(target: SelectionTarget) {
    _selectedTarget.value = target
    when (target) {
      is SelectionTarget.Clock -> _activeTab.value = StudioTab.CLOCK
      is SelectionTarget.Sticker -> _activeTab.value = StudioTab.LAYERS
      SelectionTarget.None -> Unit
    }
  }

  fun updateWallpaper(recordHistory: Boolean = true, transform: (WallpaperConfig) -> WallpaperConfig) {
    mutateSetup(recordHistory) { it.copy(wallpaperConfig = transform(it.wallpaperConfig)) }
  }

  fun applyPalette(palette: ColorPalettePreset) {
    mutateSetup(true) { setup ->
      setup.copy(
        wallpaperConfig = setup.wallpaperConfig.copy(
          primaryColor = palette.primary,
          secondaryColor = palette.secondary,
          tertiaryColor = palette.tertiary,
          backgroundColor = palette.background
        ),
        clockConfig = setup.clockConfig.copy(
          secondaryColor = palette.secondary
        )
      )
    }
  }

  fun randomizeSeed() {
    updateWallpaper(true) {
      it.copy(
        patternSeed = Random.nextInt(1, 9999),
        accentAngle = Random.nextInt(0, 360).toFloat()
      )
    }
  }

  fun importCustomWallpaperPhoto(uri: Uri) {
    viewModelScope.launch {
      val path = repository.persistPickedPhoto(uri)
      if (path != null) {
        updateWallpaper(true) {
          it.copy(artStyle = WallpaperArtStyle.CUSTOM_PHOTO, customPhotoUri = path)
        }
        _snackbarMessages.tryEmit("Photo loaded into wallpaper canvas")
      } else {
        _snackbarMessages.tryEmit("Could not read selected photo")
      }
    }
  }

  fun updateEffects(recordHistory: Boolean = true, transform: (EffectsConfig) -> EffectsConfig) {
    mutateSetup(recordHistory) { it.copy(effectsConfig = transform(it.effectsConfig)) }
  }

  fun toggleAodPreview() {
    updateEffects(false) { it.copy(aodPreviewMode = !it.aodPreviewMode) }
  }

  fun updateClock(recordHistory: Boolean = true, transform: (ClockConfig) -> ClockConfig) {
    mutateSetup(recordHistory) { it.copy(clockConfig = transform(it.clockConfig)) }
  }

  fun addVectorSticker(
    spec: VectorStickerSpec,
    placement: LayerPlacement = LayerPlacement.DEPTH_INTERLEAVED,
    attachToClock: Boolean = false
  ) {
    val id = "stk_${UUID.randomUUID().toString().take(8)}"
    val nextZ = (_currentSetup.value.stickers.maxOfOrNull { it.zOrder } ?: -1) + 1
    val layer = StickerLayer(
      id = id,
      label = spec.name,
      kind = StickerKind.VECTOR_ART,
      vectorId = spec.id,
      layerPlacement = placement,
      zOrder = nextZ,
      attachToClock = attachToClock,
      normX = if (attachToClock) 0.62f else 0.5f,
      normY = if (attachToClock) 0.38f else 0.56f,
      scale = 1.0f,
      tintColor = spec.defaultPrimary,
      secondaryTintColor = spec.defaultSecondary,
      outlineColor = 0xFFFFFFFF,
      outlineWidth = 1.5f
    )
    mutateSetup(true) { it.copy(stickers = it.stickers + layer) }
    _selectedTarget.value = SelectionTarget.Sticker(id)
    _activeTab.value = StudioTab.LAYERS
  }

  fun addCustomStickerToSetup(
    item: CustomStickerItem,
    placement: LayerPlacement = LayerPlacement.DEPTH_INTERLEAVED,
    attachToClock: Boolean = false
  ) {
    val id = "stk_${UUID.randomUUID().toString().take(8)}"
    val nextZ = (_currentSetup.value.stickers.maxOfOrNull { it.zOrder } ?: -1) + 1
    val layer = StickerLayer(
      id = id,
      label = item.name,
      kind = StickerKind.CUSTOM_IMAGE,
      imagePath = item.imagePath,
      layerPlacement = placement,
      zOrder = nextZ,
      attachToClock = attachToClock,
      normX = 0.5f,
      normY = if (attachToClock) 0.36f else 0.58f,
      scale = 1.15f,
      useOriginalColors = true
    )
    mutateSetup(true) { it.copy(stickers = it.stickers + layer) }
    _selectedTarget.value = SelectionTarget.Sticker(id)
    _activeTab.value = StudioTab.LAYERS
  }

  fun addTextBadgeSticker(
    text: String,
    placement: LayerPlacement = LayerPlacement.IN_FRONT_OF_CLOCK,
    attachToClock: Boolean = false
  ) {
    val id = "stk_${UUID.randomUUID().toString().take(8)}"
    val nextZ = (_currentSetup.value.stickers.maxOfOrNull { it.zOrder } ?: -1) + 1
    val wp = _currentSetup.value.wallpaperConfig
    val layer = StickerLayer(
      id = id,
      label = text.take(16).ifBlank { "Badge" },
      kind = StickerKind.TEXT_BADGE,
      textContent = text.ifBlank { "LOCKCRAFT" },
      layerPlacement = placement,
      zOrder = nextZ,
      attachToClock = attachToClock,
      normX = 0.5f,
      normY = if (attachToClock) 0.44f else 0.7f,
      scale = 1.0f,
      tintColor = wp.primaryColor,
      secondaryTintColor = wp.secondaryColor,
      outlineColor = 0xFFFFFFFF,
      outlineWidth = 1.8f
    )
    mutateSetup(true) { it.copy(stickers = it.stickers + layer) }
    _selectedTarget.value = SelectionTarget.Sticker(id)
    _activeTab.value = StudioTab.LAYERS
  }

  fun updateSticker(id: String, recordHistory: Boolean = true, transform: (StickerLayer) -> StickerLayer) {
    mutateSetup(recordHistory) { setup ->
      setup.copy(
        stickers = setup.stickers.map { if (it.id == id) transform(it) else it }
      )
    }
  }

  fun moveStickerPlacement(id: String, placement: LayerPlacement) {
    updateSticker(id, true) { it.copy(layerPlacement = placement) }
    if (placement == LayerPlacement.DEPTH_INTERLEAVED && !_currentSetup.value.clockConfig.depthModeEnabled) {
      updateClock(false) { it.copy(depthModeEnabled = true) }
    }
  }

  fun reorderStickerZ(id: String, delta: Int) {
    mutateSetup(true) { setup ->
      val sorted = setup.stickers.sortedBy { it.zOrder }.toMutableList()
      val idx = sorted.indexOfFirst { it.id == id }
      if (idx == -1) return@mutateSetup setup
      val targetIdx = (idx + delta).coerceIn(0, sorted.lastIndex)
      if (idx == targetIdx) return@mutateSetup setup
      val item = sorted.removeAt(idx)
      sorted.add(targetIdx, item)
      val reindexed = sorted.mapIndexed { index, layer -> layer.copy(zOrder = index) }
      setup.copy(stickers = reindexed)
    }
  }

  fun duplicateSticker(id: String) {
    val src = _currentSetup.value.stickers.find { it.id == id } ?: return
    val newId = "stk_${UUID.randomUUID().toString().take(8)}"
    val nextZ = (_currentSetup.value.stickers.maxOfOrNull { it.zOrder } ?: 0) + 1
    val copy = src.copy(
      id = newId,
      label = "${src.label} Copy",
      zOrder = nextZ,
      normX = (src.normX + 0.05f).coerceIn(0.08f, 0.92f),
      normY = (src.normY + 0.04f).coerceIn(0.08f, 0.92f)
    )
    mutateSetup(true) { it.copy(stickers = it.stickers + copy) }
    _selectedTarget.value = SelectionTarget.Sticker(newId)
  }

  fun deleteSticker(id: String) {
    mutateSetup(true) { setup ->
      setup.copy(stickers = setup.stickers.filterNot { it.id == id })
    }
    if ((_selectedTarget.value as? SelectionTarget.Sticker)?.id == id) {
      _selectedTarget.value = SelectionTarget.None
    }
  }

  fun dragSelected(dxNorm: Float, dyNorm: Float) {
    when (val sel = _selectedTarget.value) {
      is SelectionTarget.Clock -> {
        updateClock(recordHistory = false) { c ->
          val nx = (c.offsetX + dxNorm).coerceIn(-0.36f, 0.36f)
          val ny = (c.offsetY + dyNorm).coerceIn(-0.32f, 0.42f)
          // Subtle magnetic center snap on X
          val snappedX = if (kotlin.math.abs(nx) < 0.014f) 0f else nx
          c.copy(offsetX = snappedX, offsetY = ny)
        }
      }
      is SelectionTarget.Sticker -> {
        val layer = _currentSetup.value.stickers.find { it.id == sel.id } ?: return
        if (layer.isLocked) return
        val scaleFactor = if (layer.attachToClock) _currentSetup.value.clockConfig.scale else 1f
        updateSticker(sel.id, recordHistory = false) { st ->
          val nx = (st.normX + dxNorm / scaleFactor).coerceIn(0.05f, 0.95f)
          val ny = (st.normY + dyNorm / scaleFactor).coerceIn(0.05f, 0.95f)
          val snappedX = if (kotlin.math.abs(nx - 0.5f) < 0.012f) 0.5f else nx
          st.copy(normX = snappedX, normY = ny)
        }
      }
      SelectionTarget.None -> Unit
    }
  }

  fun transformSelected(scaleMul: Float, rotationDelta: Float) {
    when (val sel = _selectedTarget.value) {
      is SelectionTarget.Clock -> {
        updateClock(recordHistory = false) { c ->
          c.copy(
            scale = (c.scale * scaleMul).coerceIn(0.65f, 1.55f),
            rotation = ((c.rotation + rotationDelta) % 360f)
          )
        }
      }
      is SelectionTarget.Sticker -> {
        val layer = _currentSetup.value.stickers.find { it.id == sel.id } ?: return
        if (layer.isLocked) return
        updateSticker(sel.id, recordHistory = false) { st ->
          st.copy(
            scale = (st.scale * scaleMul).coerceIn(0.3f, 3.0f),
            rotation = ((st.rotation + rotationDelta) % 360f)
          )
        }
      }
      SelectionTarget.None -> Unit
    }
  }

  fun renameCurrentSetup(name: String) {
    val clean = name.trim().take(32)
    if (clean.isNotEmpty()) {
      mutateSetup(true) { it.copy(name = clean) }
    }
  }

  fun saveCurrentSetup() {
    viewModelScope.launch {
      repository.saveSetup(_currentSetup.value)
      _snackbarMessages.tryEmit("Saved \"${_currentSetup.value.name}\"")
    }
  }

  fun loadSetup(setup: LockScreenSetup) {
    undoStack.clear()
    redoStack.clear()
    syncUndoRedoFlags()
    _currentSetup.value = setup
    _selectedTarget.value = SelectionTarget.None
    _snackbarMessages.tryEmit("Loaded \"${setup.name}\"")
  }

  fun createNewSetup() {
    val id = "setup_${UUID.randomUUID().toString().take(8)}"
    val count = savedSetups.value.size + 1
    val fresh = LockScreenSetup(
      id = id,
      name = "Custom Setup $count"
    )
    loadSetup(fresh)
  }

  fun duplicateSavedSetup(setup: LockScreenSetup) {
    viewModelScope.launch {
      val copy = setup.copy(
        id = "setup_${UUID.randomUUID().toString().take(8)}",
        name = "${setup.name} Remix",
        isFavorite = false,
        updatedAt = System.currentTimeMillis()
      )
      repository.saveSetup(copy)
      _snackbarMessages.tryEmit("Duplicated as \"${copy.name}\"")
    }
  }

  fun toggleFavorite(setup: LockScreenSetup) {
    viewModelScope.launch {
      val updated = setup.copy(isFavorite = !setup.isFavorite)
      repository.saveSetup(updated)
      if (_currentSetup.value.id == updated.id) {
        _currentSetup.value = updated
      }
    }
  }

  fun deleteSavedSetup(id: String) {
    viewModelScope.launch {
      repository.deleteSetup(id)
      _snackbarMessages.tryEmit("Setup deleted")
    }
  }

  fun saveCustomSticker(name: String, bitmap: Bitmap, alsoAddToSetup: Boolean = true) {
    viewModelScope.launch {
      val cleanName = name.trim().ifBlank { "My Sticker" }
      val saved = repository.saveCustomStickerBitmap(cleanName, bitmap)
      if (alsoAddToSetup) {
        addCustomStickerToSetup(saved, LayerPlacement.DEPTH_INTERLEAVED, attachToClock = false)
      }
      _snackbarMessages.tryEmit("Sticker \"$cleanName\" saved to library")
    }
  }

  fun deleteCustomSticker(item: CustomStickerItem) {
    viewModelScope.launch {
      repository.deleteCustomSticker(item)
      _snackbarMessages.tryEmit("Removed sticker \"${item.name}\"")
    }
  }

  fun applyWallpaper(flags: Int, includeClock: Boolean) {
    viewModelScope.launch {
      _isExporting.value = true
      val res = BitmapExporter.applyWallpaper(getApplication(), _currentSetup.value, flags, includeClock)
      _isExporting.value = false
      res.onSuccess {
        _snackbarMessages.tryEmit("Wallpaper applied successfully!")
      }.onFailure { err ->
        _snackbarMessages.tryEmit("Could not apply wallpaper: ${err.localizedMessage ?: "unknown error"}")
      }
    }
  }

  fun saveSetupToGallery(includeClock: Boolean) {
    viewModelScope.launch {
      _isExporting.value = true
      val res = BitmapExporter.saveToGallery(getApplication(), _currentSetup.value, includeClock)
      _isExporting.value = false
      res.onSuccess {
        _snackbarMessages.tryEmit("Saved PNG to Pictures/LockCraft Studio")
      }.onFailure { err ->
        _snackbarMessages.tryEmit("Save failed: ${err.localizedMessage ?: "error"}")
      }
    }
  }

  fun shareSetup(includeClock: Boolean) {
    viewModelScope.launch {
      _isExporting.value = true
      val res = BitmapExporter.shareSetupImage(getApplication(), _currentSetup.value, includeClock)
      _isExporting.value = false
      res.onSuccess { intent ->
        _shareIntentEvents.tryEmit(intent)
      }.onFailure { err ->
        _snackbarMessages.tryEmit("Share failed: ${err.localizedMessage ?: "error"}")
      }
    }
  }
}
