package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.CustomStickerItem
import com.example.model.CutoutShape
import com.example.model.LayerPlacement
import com.example.model.StickerCatalog
import com.example.ui.viewmodel.StudioViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private enum class SymmetryMode(val label: String) {
  SINGLE("Single"),
  MIRROR_X("Mirror X"),
  RADIAL_4("4-Way")
}

private data class DrawStroke(
  val pointsNorm: List<Offset>,
  val colorLong: Long,
  val widthNorm: Float,
  val neonGlow: Boolean,
  val symmetry: SymmetryMode
)

@Composable
fun StickerLabScreen(
  viewModel: StudioViewModel,
  onNavigateToStudio: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val customStickers by viewModel.customStickers.collectAsStateWithLifecycle()
  var labTab by remember { mutableIntStateOf(0) } // 0 = Draw Pad, 1 = Photo Cutout

  // Draw Pad state
  val strokes = remember { mutableStateListOf<DrawStroke>() }
  var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
  var brushColor by remember { mutableStateOf(0xFF22D3EE) }
  var brushWidthNorm by remember { mutableFloatStateOf(0.032f) }
  var neonGlow by remember { mutableStateOf(true) }
  var symmetry by remember { mutableStateOf(SymmetryMode.SINGLE) }
  var drawName by remember { mutableStateOf("Cyber Doodle") }

  // Photo Cutout state
  var pickedBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var cutoutShape by remember { mutableStateOf(CutoutShape.SQUIRCLE) }
  var borderColor by remember { mutableStateOf(0xFFFFFFFF) }
  var borderWidth by remember { mutableFloatStateOf(16f) }
  var cutoutName by remember { mutableStateOf("Photo Badge") }

  val cutoutPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri: Uri? ->
      uri?.let {
        runCatching {
          context.contentResolver.openInputStream(it)?.use { stream ->
            BitmapFactory.decodeStream(stream)
          }
        }.getOrNull()?.let { bmp ->
          pickedBitmap = bmp
        }
      }
    }
  )

  Column(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
      Text("Sticker Maker Lab", style = MaterialTheme.typography.headlineMedium)
      Text(
        "Draw custom glow stickers or cut out photos for your lock screen",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    TabRow(selectedTabIndex = labTab, containerColor = MaterialTheme.colorScheme.surface) {
      Tab(
        selected = labTab == 0,
        onClick = { labTab = 0 },
        icon = { Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(18.dp)) },
        text = { Text("Draw Sticker") }
      )
      Tab(
        selected = labTab == 1,
        onClick = { labTab = 1 },
        icon = { Icon(Icons.Rounded.ContentCut, contentDescription = null, modifier = Modifier.size(18.dp)) },
        text = { Text("Photo Cutout") }
      )
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      if (labTab == 0) {
        item {
          // Checkerboard Draw Canvas
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1.15f)
              .clip(RoundedCornerShape(20.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .border(1.5.dp, MaterialTheme.colorScheme.outlineBrightIfValid(), RoundedCornerShape(20.dp))
          ) {
            Canvas(
              modifier = Modifier
                .fillMaxSize()
                .pointerInput(brushColor, brushWidthNorm, neonGlow, symmetry) {
                  detectDragGestures(
                    onDragStart = { start ->
                      val nx = (start.x / size.width).coerceIn(0f, 1f)
                      val ny = (start.y / size.height).coerceIn(0f, 1f)
                      activePoints = listOf(Offset(nx, ny))
                    },
                    onDrag = { change, _ ->
                      change.consume()
                      val nx = (change.position.x / size.width).coerceIn(0f, 1f)
                      val ny = (change.position.y / size.height).coerceIn(0f, 1f)
                      activePoints = activePoints + Offset(nx, ny)
                    },
                    onDragEnd = {
                      if (activePoints.isNotEmpty()) {
                        strokes.add(
                          DrawStroke(
                            pointsNorm = activePoints,
                            colorLong = brushColor,
                            widthNorm = brushWidthNorm,
                            neonGlow = neonGlow,
                            symmetry = symmetry
                          )
                        )
                        activePoints = emptyList()
                      }
                    }
                  )
                }
            ) {
              // Subtle dark checkerboard grid
              val cell = size.minDimension / 14f
              val cols = (size.width / cell).toInt() + 1
              val rows = (size.height / cell).toInt() + 1
              for (r in 0..rows) {
                for (c in 0..cols) {
                  val bgCol = if ((r + c) % 2 == 0) Color(0xFF141824) else Color(0xFF191F2E)
                  drawRect(
                    color = bgCol,
                    topLeft = Offset(c * cell, r * cell),
                    size = androidx.compose.ui.geometry.Size(cell, cell)
                  )
                }
              }

              // Symmetry guide hairlines
              if (symmetry != SymmetryMode.SINGLE) {
                drawLine(Color(0x4422D3EE), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1.5f)
              }
              if (symmetry == SymmetryMode.RADIAL_4) {
                drawLine(Color(0x4422D3EE), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1.5f)
              }

              val allStrokes = if (activePoints.isNotEmpty()) {
                strokes + DrawStroke(activePoints, brushColor, brushWidthNorm, neonGlow, symmetry)
              } else strokes

              drawIntoCanvas { canvas ->
                allStrokes.forEach { stroke ->
                  drawStrokeToNativeCanvas(canvas.nativeCanvas, size.width, size.height, stroke)
                }
              }
            }
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            SymmetryMode.entries.forEach { mode ->
              FilterChip(
                selected = symmetry == mode,
                onClick = { symmetry = mode },
                label = { Text(mode.label) },
                modifier = Modifier.weight(1f)
              )
            }
            IconButton(
              onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
              enabled = strokes.isNotEmpty()
            ) {
              Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo stroke")
            }
            IconButton(onClick = { strokes.clear() }, enabled = strokes.isNotEmpty()) {
              Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear canvas")
            }
          }
        }

        item {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              items(StickerCatalog.swatchColors) { c ->
                val isSelected = brushColor == c
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(c))
                    .border(
                      width = if (isSelected) 2.5.dp else 1.dp,
                      color = if (isSelected) Color.White else MaterialTheme.colorScheme.outline,
                      shape = CircleShape
                    )
                    .clickable { brushColor = c }
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("Neon Glow Brush", style = MaterialTheme.typography.bodyMedium)
              Switch(checked = neonGlow, onCheckedChange = { neonGlow = it })
            }
            Text("Brush Thickness", style = MaterialTheme.typography.labelMedium)
            Slider(value = brushWidthNorm, onValueChange = { brushWidthNorm = it }, valueRange = 0.012f..0.08f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              OutlinedTextField(
                value = drawName,
                onValueChange = { drawName = it.take(24) },
                label = { Text("Sticker Name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
              )
              Button(
                onClick = {
                  val bmp = renderDrawingBitmap(strokes, 512)
                  viewModel.saveCustomSticker(drawName, bmp, alsoAddToSetup = true)
                  strokes.clear()
                  onNavigateToStudio()
                },
                enabled = strokes.isNotEmpty(),
                modifier = Modifier.height(52.dp).testTag("save_drawn_sticker_btn")
              ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Save & Use")
              }
            }
          }
        }
      } else {
        // Photo Cutout Sticker Tab
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1.2f)
              .clip(RoundedCornerShape(20.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
              .clickable {
                cutoutPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
            contentAlignment = Alignment.Center
          ) {
            val bmp = pickedBitmap
            if (bmp == null) {
              Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Pick photo", modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.secondary)
                Text("Tap to Pick a Photo for Cutout Sticker", style = MaterialTheme.typography.titleMedium)
                Text("Zero permissions needed via Android Photo Picker", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            } else {
              val previewBmp = remember(bmp, cutoutShape, borderColor, borderWidth) {
                renderCutoutStickerBitmap(bmp, cutoutShape, borderColor.toInt(), borderWidth, 512)
              }
              Image(
                bitmap = previewBmp.asImageBitmap(),
                contentDescription = "Cutout preview",
                modifier = Modifier.fillMaxSize().padding(18.dp),
                contentScale = ContentScale.Fit
              )
            }
          }
        }

        item {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("Die-Cut Shape", style = MaterialTheme.typography.labelMedium)
              OutlinedButton(onClick = {
                cutoutPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              }) {
                Text("Change Photo")
              }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(CutoutShape.entries) { shape ->
                FilterChip(
                  selected = cutoutShape == shape,
                  onClick = { cutoutShape = shape },
                  label = { Text(shape.displayName) }
                )
              }
            }
            Text("Die-Cut Border Color", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              items(StickerCatalog.swatchColors) { c ->
                val isSelected = borderColor == c
                Box(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(c))
                    .border(if (isSelected) 2.5.dp else 1.dp, Color.White, CircleShape)
                    .clickable { borderColor = c }
                )
              }
            }
            Text("Border Thickness", style = MaterialTheme.typography.labelMedium)
            Slider(value = borderWidth, onValueChange = { borderWidth = it }, valueRange = 0f..36f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              OutlinedTextField(
                value = cutoutName,
                onValueChange = { cutoutName = it.take(24) },
                label = { Text("Sticker Name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
              )
              Button(
                onClick = {
                  val src = pickedBitmap ?: return@Button
                  val out = renderCutoutStickerBitmap(src, cutoutShape, borderColor.toInt(), borderWidth, 512)
                  viewModel.saveCustomSticker(cutoutName, out, alsoAddToSetup = true)
                  onNavigateToStudio()
                },
                enabled = pickedBitmap != null,
                modifier = Modifier.height(52.dp)
              ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Save & Use")
              }
            }
          }
        }
      }

      // Personal Custom Sticker Library
      if (customStickers.isNotEmpty()) {
        item {
          Text("My Saved Stickers (${customStickers.size})", style = MaterialTheme.typography.titleMedium)
          Spacer(Modifier.height(8.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(customStickers, key = { it.id }) { item ->
              CustomStickerCard(
                item = item,
                onUse = {
                  viewModel.addCustomStickerToSetup(item, LayerPlacement.DEPTH_INTERLEAVED, attachToClock = false)
                  onNavigateToStudio()
                },
                onDelete = { viewModel.deleteCustomSticker(item) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CustomStickerCard(
  item: CustomStickerItem,
  onUse: () -> Unit,
  onDelete: () -> Unit
) {
  val bmp = remember(item.imagePath) {
    runCatching { BitmapFactory.decodeFile(item.imagePath)?.asImageBitmap() }.getOrNull()
  }
  Column(
    modifier = Modifier
      .width(106.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant)
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
      .clickable(onClick = onUse)
      .padding(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      if (bmp != null) {
        Image(
          bitmap = bmp,
          contentDescription = item.name,
          modifier = Modifier.size(64.dp).align(Alignment.Center),
          contentScale = ContentScale.Fit
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.size(26.dp).align(Alignment.TopEnd)
      ) {
        Icon(Icons.Rounded.Delete, contentDescription = "Delete custom sticker", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
      }
    }
    Text(item.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}

@Composable
private fun androidx.compose.material3.ColorScheme.outlineBrightIfValid(): Color = this.outlineVariant

private fun drawStrokeToNativeCanvas(
  canvas: Canvas,
  width: Float,
  height: Float,
  stroke: DrawStroke
) {
  if (stroke.pointsNorm.isEmpty()) return
  val baseColor = stroke.colorLong.toInt()
  val strokePx = stroke.widthNorm * min(width, height)

  fun buildPath(transformX: (Float) -> Float, transformY: (Float) -> Float): Path {
    val path = Path()
    stroke.pointsNorm.forEachIndexed { idx, pt ->
      val x = transformX(pt.x) * width
      val y = transformY(pt.y) * height
      if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    return path
  }

  val paths = buildList {
    add(buildPath({ it }, { it }))
    if (stroke.symmetry == SymmetryMode.MIRROR_X || stroke.symmetry == SymmetryMode.RADIAL_4) {
      add(buildPath({ 1f - it }, { it }))
    }
    if (stroke.symmetry == SymmetryMode.RADIAL_4) {
      add(buildPath({ it }, { 1f - it }))
      add(buildPath({ 1f - it }, { 1f - it }))
    }
  }

  if (stroke.neonGlow) {
    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
      strokeWidth = strokePx * 2.2f
      color = AndroidColor.argb(85, AndroidColor.red(baseColor), AndroidColor.green(baseColor), AndroidColor.blue(baseColor))
    }
    paths.forEach { canvas.drawPath(it, glowPaint) }
  }

  val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
    strokeWidth = strokePx
    color = if (stroke.neonGlow) AndroidColor.WHITE else baseColor
  }
  paths.forEach { canvas.drawPath(it, mainPaint) }
}

private fun renderDrawingBitmap(strokes: List<DrawStroke>, sizePx: Int): Bitmap {
  val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
  val canvas = Canvas(bmp)
  strokes.forEach { stroke ->
    drawStrokeToNativeCanvas(canvas, sizePx.toFloat(), sizePx.toFloat(), stroke)
  }
  return bmp
}

private fun renderCutoutStickerBitmap(
  source: Bitmap,
  shape: CutoutShape,
  borderColor: Int,
  borderWidth: Float,
  sizePx: Int
): Bitmap {
  val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
  val canvas = Canvas(out)
  val pad = sizePx * 0.08f
  val innerRect = RectF(pad, pad, sizePx - pad, sizePx - pad)

  val maskPath = when (shape) {
    CutoutShape.CIRCLE -> Path().apply { addOval(innerRect, Path.Direction.CW) }
    CutoutShape.SQUIRCLE -> Path().apply { addRoundRect(innerRect, sizePx * 0.22f, sizePx * 0.22f, Path.Direction.CW) }
    CutoutShape.STAR -> {
      val path = Path()
      val cx = sizePx / 2f
      val cy = sizePx / 2f
      val outerR = sizePx * 0.42f
      val innerR = sizePx * 0.2f
      for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = i * PI / 5.0 - PI / 2.0
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
      }
      path.close()
      path
    }
    CutoutShape.HEART -> {
      val cx = sizePx / 2f
      val cy = sizePx / 2f
      val r = sizePx * 0.4f
      Path().apply {
        moveTo(cx, cy + r * 0.78f)
        cubicTo(cx - r * 1.1f, cy + r * 0.12f, cx - r * 0.95f, cy - r * 0.85f, cx, cy - r * 0.28f)
        cubicTo(cx + r * 0.95f, cy - r * 0.85f, cx + r * 1.1f, cy + r * 0.12f, cx, cy + r * 0.78f)
        close()
      }
    }
    CutoutShape.HEXAGON -> {
      val path = Path()
      val cx = sizePx / 2f
      val cy = sizePx / 2f
      val r = sizePx * 0.42f
      for (i in 0 until 6) {
        val a = i * PI / 3.0 - PI / 2.0
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
      }
      path.close()
      path
    }
    CutoutShape.POLAROID -> Path().apply {
      addRoundRect(RectF(pad * 1.2f, pad, sizePx - pad * 1.2f, sizePx - pad * 1.8f), 20f, 20f, Path.Direction.CW)
    }
  }

  // Die-cut background / polaroid card
  if (shape == CutoutShape.POLAROID) {
    val cardRect = RectF(pad * 0.75f, pad * 0.65f, sizePx - pad * 0.75f, sizePx - pad * 0.55f)
    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = borderColor }
    canvas.drawRoundRect(cardRect, 26f, 26f, cardPaint)
  } else if (borderWidth > 1f) {
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = borderWidth * 2f
      strokeJoin = Paint.Join.ROUND
      color = borderColor
    }
    canvas.drawPath(maskPath, borderPaint)
  }

  val layerId = canvas.saveLayer(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), null)
  val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE }
  canvas.drawPath(maskPath, maskPaint)

  val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
    xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
  }
  val scale = max(innerRect.width() / source.width, innerRect.height() / source.height)
  val drawW = source.width * scale
  val drawH = source.height * scale
  val dx = (sizePx - drawW) / 2f
  val dy = (sizePx - drawH) / 2f
  canvas.drawBitmap(source, null, RectF(dx, dy, dx + drawW, dy + drawH), imgPaint)
  canvas.restoreToCount(layerId)

  return out
}
