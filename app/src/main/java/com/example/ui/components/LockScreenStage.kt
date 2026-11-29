package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.LockScreenSetup
import com.example.render.LockScreenRenderEngine
import com.example.ui.viewmodel.SelectionTarget
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun LockScreenStage(
  setup: LockScreenSetup,
  currentTimeMillis: Long,
  selectedTarget: SelectionTarget,
  onSelectTarget: (SelectionTarget) -> Unit,
  onDragSelected: (dxNorm: Float, dyNorm: Float) -> Unit,
  onTransformSelected: (scaleMul: Float, rotationDelta: Float) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var canvasW by remember { mutableFloatStateOf(1f) }
  var canvasH by remember { mutableFloatStateOf(1f) }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center
  ) {
    val maxW = maxWidth
    val maxH = maxHeight
    val aspect = 9f / 19.5f
    val targetModifier = if (maxW / maxH > aspect) {
      Modifier.fillMaxHeight().aspectRatio(aspect)
    } else {
      Modifier.fillMaxSize().aspectRatio(aspect, matchHeightConstraintsFirst = false)
    }

    val shape = RoundedCornerShape(30.dp)
    Box(
      modifier = targetModifier
        .padding(vertical = 4.dp)
        .shadow(18.dp, shape, ambientColor = Color(setup.wallpaperConfig.primaryColor))
        .clip(shape)
        .background(Color.Black)
        .border(2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), shape)
        .testTag("lock_screen_stage")
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(setup.stickers, setup.clockConfig) {
            detectTapGestures { tapOffset ->
              val w = size.width.toFloat().coerceAtLeast(1f)
              val h = size.height.toFloat().coerceAtLeast(1f)
              val baseUnit = w * 0.16f

              // Hit test visible stickers front-to-back
              val sortedDesc = setup.stickers
                .filter { it.isVisible }
                .sortedByDescending { it.zOrder }
              val hitSticker = sortedDesc.firstOrNull { layer ->
                val (sx, sy) = LockScreenRenderEngine.computeStickerPosition(w, h, setup.clockConfig, layer)
                val effScale = if (layer.attachToClock) layer.scale * setup.clockConfig.scale else layer.scale
                val hitR = baseUnit * effScale * 0.65f
                hypot(tapOffset.x - sx, tapOffset.y - sy) <= hitR.coerceAtLeast(36f)
              }

              if (hitSticker != null) {
                onSelectTarget(SelectionTarget.Sticker(hitSticker.id))
                return@detectTapGestures
              }

              // Hit test clock widget
              val (cx, cy) = LockScreenRenderEngine.computeClockCenter(w, h, setup.clockConfig)
              val clockHalfW = w * 0.36f * setup.clockConfig.scale
              val clockHalfH = w * 0.28f * setup.clockConfig.scale
              if (abs(tapOffset.x - cx) <= clockHalfW && abs(tapOffset.y - cy) <= clockHalfH) {
                onSelectTarget(SelectionTarget.Clock)
              } else {
                onSelectTarget(SelectionTarget.None)
              }
            }
          }
          .pointerInput(selectedTarget) {
            detectTransformGestures { _, pan, zoom, rotation ->
              if (selectedTarget != SelectionTarget.None) {
                if (pan != Offset.Zero) {
                  onDragSelected(pan.x / canvasW.coerceAtLeast(1f), pan.y / canvasH.coerceAtLeast(1f))
                }
                if (zoom != 1f || rotation != 0f) {
                  onTransformSelected(zoom, rotation)
                }
              }
            }
          }
      ) {
        canvasW = size.width
        canvasH = size.height
        val selectedStickerId = (selectedTarget as? SelectionTarget.Sticker)?.id
        val isClockSelected = selectedTarget is SelectionTarget.Clock

        drawIntoCanvas { canvas ->
          LockScreenRenderEngine.renderSetup(
            context = context,
            canvas = canvas.nativeCanvas,
            width = size.width,
            height = size.height,
            setup = setup,
            currentTimeMillis = currentTimeMillis,
            includeClock = true,
            includeLockChrome = true,
            selectedStickerId = selectedStickerId,
            isClockSelected = isClockSelected
          )
        }

        // Magnetic center guide line when selected element is centered
        val showCenterLine = when (selectedTarget) {
          is SelectionTarget.Clock -> abs(setup.clockConfig.offsetX) < 0.008f
          is SelectionTarget.Sticker -> {
            val st = setup.stickers.find { it.id == selectedTarget.id }
            st != null && abs(st.normX - 0.5f) < 0.008f
          }
          SelectionTarget.None -> false
        }
        if (showCenterLine) {
          drawLine(
            color = Color(0x8822D3EE),
            start = Offset(size.width / 2f, 0f),
            end = Offset(size.width / 2f, size.height),
            strokeWidth = 2f
          )
        }
      }

      // Subtle punch-hole camera pill at top center of bezel preview
      Box(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = 7.dp)
          .width(10.dp)
          .height(10.dp)
          .clip(CircleShape)
          .background(Color(0xFF06070B))
          .border(0.75.dp, Color(0xFF23293D), CircleShape)
      )
    }
  }
}
