package com.example.render

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.ClockConfig
import com.example.model.ClockFillMode
import com.example.model.ClockFontStyle
import com.example.model.ClockLayout
import com.example.model.DateDisplayFormat
import com.example.model.DepthSplitStyle
import com.example.model.LayerPlacement
import com.example.model.LockScreenSetup
import com.example.model.StickerLayer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

object LockScreenRenderEngine {

  data class ClockBounds(
    val centerX: Float,
    val centerY: Float,
    val halfW: Float,
    val halfH: Float
  )

  fun computeClockCenter(width: Float, height: Float, clock: ClockConfig): Pair<Float, Float> {
    val cx = width * (0.5f + clock.offsetX)
    val cy = height * (0.42f + clock.offsetY)
    return cx to cy
  }

  fun computeStickerPosition(
    width: Float,
    height: Float,
    clock: ClockConfig,
    layer: StickerLayer
  ): Pair<Float, Float> {
    if (!layer.attachToClock) {
      return (layer.normX * width) to (layer.normY * height)
    }
    // When attached to clock, normX/normY store relative normalized offset from clock center
    // shifted around (0.5, 0.35) default reference so toggling attach stays intuitive
    val (clockCx, clockCy) = computeClockCenter(width, height, clock)
    val relX = (layer.normX - 0.5f) * width * clock.scale
    val relY = (layer.normY - 0.35f) * height * clock.scale
    return (clockCx + relX) to (clockCy + relY)
  }

  fun renderSetup(
    context: Context,
    canvas: Canvas,
    width: Float,
    height: Float,
    setup: LockScreenSetup,
    currentTimeMillis: Long,
    includeClock: Boolean = true,
    includeLockChrome: Boolean = true,
    selectedStickerId: String? = null,
    isClockSelected: Boolean = false
  ) {
    val baseUnit = width * 0.16f
    val isAod = setup.effectsConfig.aodPreviewMode

    // 1. Wallpaper + Post-Processing FX
    WallpaperArtEngine.drawWallpaperAndEffects(
      context = context,
      canvas = canvas,
      width = width,
      height = height,
      wallpaper = setup.wallpaperConfig,
      effects = setup.effectsConfig
    )

    val stickers = setup.stickers.sortedBy { it.zOrder }
    val behindStickers = stickers.filter { it.layerPlacement == LayerPlacement.BEHIND_CLOCK }
    val depthStickers = stickers.filter { it.layerPlacement == LayerPlacement.DEPTH_INTERLEAVED }
    val frontStickers = stickers.filter { it.layerPlacement == LayerPlacement.IN_FRONT_OF_CLOCK }

    // 2. Behind-Clock Sticker Layer
    behindStickers.forEach { layer ->
      drawStickerAtResolvedPos(context, canvas, width, height, setup.clockConfig, layer, baseUnit, 1f, isAod, selectedStickerId)
    }

    // 3. Depth-Interleaved Clock + Depth Stickers
    if (includeClock) {
      renderDepthInterleavedClock(
        context = context,
        canvas = canvas,
        width = width,
        height = height,
        clock = setup.clockConfig,
        depthStickers = depthStickers,
        baseUnit = baseUnit,
        currentTimeMillis = currentTimeMillis,
        isAod = isAod,
        selectedStickerId = selectedStickerId,
        isClockSelected = isClockSelected
      )
    } else {
      depthStickers.forEach { layer ->
        drawStickerAtResolvedPos(context, canvas, width, height, setup.clockConfig, layer, baseUnit, 1f, isAod, selectedStickerId)
      }
    }

    // 4. In-Front-of-Clock Sticker Layer
    frontStickers.forEach { layer ->
      drawStickerAtResolvedPos(context, canvas, width, height, setup.clockConfig, layer, baseUnit, 1f, isAod, selectedStickerId)
    }

    // 5. Lock Screen Chrome (status bar, padlock, bottom shortcuts / AOD fingerprint)
    if (includeLockChrome) {
      drawLockChrome(context, canvas, width, height, currentTimeMillis, isAod, setup.clockConfig.primaryColor.toInt())
    }
  }

  private fun drawStickerAtResolvedPos(
    context: Context,
    canvas: Canvas,
    width: Float,
    height: Float,
    clock: ClockConfig,
    layer: StickerLayer,
    baseUnit: Float,
    alphaMul: Float,
    isAod: Boolean,
    selectedStickerId: String?
  ) {
    val (sx, sy) = computeStickerPosition(width, height, clock, layer)
    val effectiveLayer = if (layer.attachToClock) {
      layer.copy(scale = layer.scale * clock.scale.coerceIn(0.65f, 1.45f))
    } else {
      layer
    }
    VectorStickerEngine.drawStickerLayer(
      context = context,
      canvas = canvas,
      layer = effectiveLayer,
      cx = sx,
      cy = sy,
      baseUnit = baseUnit,
      alphaMultiplier = alphaMul,
      isAodMode = isAod
    )

    if (selectedStickerId != null && selectedStickerId == layer.id) {
      val radius = baseUnit * effectiveLayer.scale.coerceIn(0.3f, 3.2f) * 0.62f
      val selPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(2f, width * 0.0045f)
        color = Color.argb(220, 34, 211, 238)
      }
      val rect = RectF(sx - radius, sy - radius, sx + radius, sy + radius)
      canvas.drawRoundRect(rect, radius * 0.2f, radius * 0.2f, selPaint)
      val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
      canvas.drawCircle(rect.right, rect.bottom, width * 0.013f, handlePaint)
    }
  }

  private enum class ClockPass {
    FULL,
    BACK_HALF,
    FRONT_HALF,
    EDGE_RIM_OVERLAY
  }

  private fun renderDepthInterleavedClock(
    context: Context,
    canvas: Canvas,
    width: Float,
    height: Float,
    clock: ClockConfig,
    depthStickers: List<StickerLayer>,
    baseUnit: Float,
    currentTimeMillis: Long,
    isAod: Boolean,
    selectedStickerId: String?,
    isClockSelected: Boolean
  ) {
    if (!clock.depthModeEnabled || depthStickers.isEmpty()) {
      depthStickers.forEach { layer ->
        drawStickerAtResolvedPos(context, canvas, width, height, clock, layer, baseUnit, 1f, isAod, selectedStickerId)
      }
      drawClockWidget(context, canvas, width, height, clock, currentTimeMillis, ClockPass.FULL, 1f, isAod, isClockSelected)
      return
    }

    when (clock.depthSplitStyle) {
      DepthSplitStyle.BETWEEN_HOURS_MINUTES -> {
        // Pass 1: Back digit half (Hours + Dial ring)
        drawClockWidget(context, canvas, width, height, clock, currentTimeMillis, ClockPass.BACK_HALF, 1f, isAod, false)
        // Pass 2: Depth stickers weave cleanly between hours & minutes
        depthStickers.forEach { layer ->
          drawStickerAtResolvedPos(context, canvas, width, height, clock, layer, baseUnit, 1f, isAod, selectedStickerId)
        }
        // Pass 3: Front digit half (Minutes + Date + Status Badge)
        drawClockWidget(context, canvas, width, height, clock, currentTimeMillis, ClockPass.FRONT_HALF, 1f, isAod, isClockSelected)
      }
      DepthSplitStyle.PARTIAL_EDGE_CUTOUT -> {
        // Pass 1: Full clock body
        drawClockWidget(context, canvas, width, height, clock, currentTimeMillis, ClockPass.FULL, 1f, isAod, false)
        // Pass 2: Depth stickers partially overlapping clock digits
        depthStickers.forEach { layer ->
          drawStickerAtResolvedPos(context, canvas, width, height, clock, layer, baseUnit, 1f, isAod, selectedStickerId)
        }
        // Pass 3: Crisp luminous rim/cutout edge of the clock digits overlaid in front of the stickers
        drawClockWidget(context, canvas, width, height, clock, currentTimeMillis, ClockPass.EDGE_RIM_OVERLAY, 1f, isAod, isClockSelected)
      }
      DepthSplitStyle.TRANSLUCENT_WEAVE -> {
        // Pass 1: Base clock at partial opacity
        drawClockWidget(context, canvas, width, height, clock, currentTimeMillis, ClockPass.FULL, 0.52f, isAod, false)
        // Pass 2: Depth stickers shine through
        depthStickers.forEach { layer ->
          val weaveAlpha = 0.72f + layer.depthOverlapAmount * 0.28f
          drawStickerAtResolvedPos(context, canvas, width, height, clock, layer, baseUnit, weaveAlpha, isAod, selectedStickerId)
        }
        // Pass 3: Crisp ghosted outline over stickers
        drawClockWidget(context, canvas, width, height, clock, currentTimeMillis, ClockPass.EDGE_RIM_OVERLAY, 0.85f, isAod, isClockSelected)
      }
    }
  }

  private fun drawClockWidget(
    context: Context,
    canvas: Canvas,
    width: Float,
    height: Float,
    clock: ClockConfig,
    currentTimeMillis: Long,
    pass: ClockPass,
    alphaMul: Float,
    isAod: Boolean,
    drawSelectionBox: Boolean
  ) {
    val dateObj = Date(currentTimeMillis)
    val hourPattern = if (clock.use24Hour) "HH" else "hh"
    val hourStr = SimpleDateFormat(hourPattern, Locale.getDefault()).format(dateObj)
    val minStr = SimpleDateFormat("mm", Locale.getDefault()).format(dateObj)
    val secStr = SimpleDateFormat("ss", Locale.getDefault()).format(dateObj)
    val dateStr = when (clock.dateFormat) {
      DateDisplayFormat.DAY_MONTH_DATE -> SimpleDateFormat("EEE, MMM dd", Locale.getDefault()).format(dateObj).uppercase(Locale.getDefault())
      DateDisplayFormat.NUMERIC_DOTS -> SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(dateObj)
      DateDisplayFormat.FULL_DAY -> SimpleDateFormat("EEEE · MMM d", Locale.getDefault()).format(dateObj)
      DateDisplayFormat.MINIMAL_HIDDEN -> ""
    }

    val (cx, cy) = computeClockCenter(width, height, clock)
    val typeface = TypefaceCache.getTypeface(context, clock.fontStyle)
    val scale = clock.scale.coerceIn(0.6f, 1.6f)
    val c1 = clock.primaryColor.toInt()
    val c2 = clock.secondaryColor.toInt()
    val effectiveAlpha = alphaMul * if (isAod) 0.85f else 1f

    canvas.save()
    canvas.translate(cx, cy)
    canvas.rotate(clock.rotation)

    fun buildTextPaint(textSizePx: Float, isEdgePass: Boolean, useSecondary: Boolean = false): Paint {
      val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        this.textSize = textSizePx
        this.textAlign = Paint.Align.CENTER
        this.letterSpacing = clock.letterSpacing * 0.05f
      }
      if (isEdgePass || clock.fillMode == ClockFillMode.NEON_OUTLINE || isAod) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = max(2f, clock.strokeWidth * (width / 420f))
        paint.color = WallpaperArtEngine.withAlpha(if (useSecondary) c2 else c1, effectiveAlpha * if (isEdgePass) 0.88f else 1f)
      } else {
        paint.style = Paint.Style.FILL
        when (clock.fillMode) {
          ClockFillMode.SOLID -> {
            paint.color = WallpaperArtEngine.withAlpha(if (useSecondary) c2 else c1, effectiveAlpha)
          }
          ClockFillMode.GRADIENT -> {
            paint.shader = LinearGradient(
              -width * 0.25f, -textSizePx, width * 0.25f, textSizePx * 0.4f,
              intArrayOf(
                WallpaperArtEngine.withAlpha(c1, effectiveAlpha),
                WallpaperArtEngine.withAlpha(c2, effectiveAlpha)
              ),
              null,
              Shader.TileMode.CLAMP
            )
          }
          ClockFillMode.GLASS -> {
            paint.color = WallpaperArtEngine.withAlpha(c1, effectiveAlpha * 0.48f)
          }
          ClockFillMode.CHROME -> {
            paint.shader = LinearGradient(
              0f, -textSizePx, 0f, textSizePx * 0.2f,
              intArrayOf(
                WallpaperArtEngine.withAlpha(Color.WHITE, effectiveAlpha),
                WallpaperArtEngine.withAlpha(c2, effectiveAlpha * 0.85f),
                WallpaperArtEngine.withAlpha(0xFF1E293B.toInt(), effectiveAlpha),
                WallpaperArtEngine.withAlpha(c1, effectiveAlpha)
              ),
              floatArrayOf(0f, 0.45f, 0.62f, 1f),
              Shader.TileMode.CLAMP
            )
          }
          ClockFillMode.NEON_OUTLINE -> Unit
        }
        if (clock.shadowIntensity > 0.05f) {
          paint.setShadowLayer(
            width * 0.022f * clock.shadowIntensity,
            0f,
            width * 0.01f * clock.shadowIntensity,
            WallpaperArtEngine.withAlpha(Color.BLACK, 0.65f * clock.shadowIntensity * effectiveAlpha)
          )
        }
      }
      return paint
    }

    val isEdge = pass == ClockPass.EDGE_RIM_OVERLAY
    val drawBack = pass == ClockPass.FULL || pass == ClockPass.BACK_HALF || isEdge
    val drawFront = pass == ClockPass.FULL || pass == ClockPass.FRONT_HALF || isEdge

    // Glow aura behind clock on back/full pass
    if (!isEdge && pass != ClockPass.FRONT_HALF && clock.glowIntensity > 0.05f) {
      val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = WallpaperArtEngine.withAlpha(c2, clock.glowIntensity * 0.22f * effectiveAlpha)
      }
      canvas.drawCircle(0f, 0f, width * 0.28f * scale, glowPaint)
    }

    var approxHalfW = width * 0.34f * scale
    var approxHalfH = width * 0.22f * scale

    when (clock.layout) {
      ClockLayout.STACKED -> {
        val digitSize = width * 0.275f * scale
        val pHours = buildTextPaint(digitSize, isEdge, useSecondary = false)
        val pMinutes = buildTextPaint(digitSize, isEdge, useSecondary = false)
        if (drawBack) {
          canvas.drawText(hourStr, 0f, -digitSize * 0.08f, pHours)
        }
        if (drawFront) {
          canvas.drawText(minStr, 0f, digitSize * 0.84f, pMinutes)
        }
        approxHalfW = width * 0.28f * scale
        approxHalfH = digitSize * 1.08f
      }
      ClockLayout.INLINE -> {
        val digitSize = width * 0.205f * scale
        val timeText = if (clock.showSeconds) "$hourStr:$minStr:$secStr" else "$hourStr:$minStr"
        val p = buildTextPaint(digitSize, isEdge)
        if (isEdge || pass == ClockPass.FULL) {
          canvas.drawText(timeText, 0f, digitSize * 0.32f, p)
        } else if (pass == ClockPass.BACK_HALF) {
          canvas.save()
          canvas.clipRect(-width, -digitSize, width, 0f)
          canvas.drawText(timeText, 0f, digitSize * 0.32f, p)
          canvas.restore()
        } else if (pass == ClockPass.FRONT_HALF) {
          canvas.save()
          canvas.clipRect(-width, 0f, width, digitSize)
          canvas.drawText(timeText, 0f, digitSize * 0.32f, p)
          canvas.restore()
        }
        approxHalfW = width * 0.38f * scale
        approxHalfH = digitSize * 0.72f
      }
      ClockLayout.EDITORIAL -> {
        val digitSize = width * 0.24f * scale
        val pH = buildTextPaint(digitSize, isEdge, useSecondary = false)
        val pM = buildTextPaint(digitSize, isEdge, useSecondary = true)
        if (drawBack) {
          canvas.drawText(hourStr, -width * 0.08f * scale, -digitSize * 0.05f, pH)
        }
        if (drawFront) {
          canvas.drawText(minStr, width * 0.09f * scale, digitSize * 0.82f, pM)
          if (!isEdge) {
            val rule = Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = WallpaperArtEngine.withAlpha(c2, 0.85f * effectiveAlpha)
              strokeWidth = max(2f, width * 0.006f)
            }
            canvas.drawLine(-width * 0.22f * scale, digitSize * 0.05f, width * 0.22f * scale, digitSize * 0.05f, rule)
          }
        }
        approxHalfW = width * 0.34f * scale
        approxHalfH = digitSize * 1.05f
      }
      ClockLayout.RADIAL_DIAL -> {
        val ringR = width * 0.27f * scale
        if (drawBack) {
          val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, width * 0.007f)
            color = WallpaperArtEngine.withAlpha(c2, 0.72f * effectiveAlpha)
          }
          canvas.drawCircle(0f, 0f, ringR, ringPaint)
          for (t in 0 until 24) {
            val a = (t / 24.0) * 2.0 * PI
            val rIn = ringR * if (t % 6 == 0) 0.84f else 0.91f
            val rOut = ringR * 0.96f
            canvas.drawLine(
              (cos(a) * rIn).toFloat(), (sin(a) * rIn).toFloat(),
              (cos(a) * rOut).toFloat(), (sin(a) * rOut).toFloat(),
              ringPaint
            )
          }
        }
        if (drawFront) {
          val digitSize = width * 0.14f * scale
          val p = buildTextPaint(digitSize, isEdge)
          canvas.drawText("$hourStr:$minStr", 0f, digitSize * 0.35f, p)
        }
        approxHalfW = ringR * 1.08f
        approxHalfH = ringR * 1.08f
      }
      ClockLayout.SPLIT_DUOTONE -> {
        val digitSize = width * 0.26f * scale
        val pH = buildTextPaint(digitSize, isEdgePass = true, useSecondary = false)
        val pM = buildTextPaint(digitSize, isEdgePass = isEdge, useSecondary = true)
        if (drawBack) {
          canvas.drawText(hourStr, 0f, -digitSize * 0.06f, pH)
        }
        if (drawFront) {
          canvas.drawText(minStr, 0f, digitSize * 0.82f, pM)
        }
        approxHalfW = width * 0.28f * scale
        approxHalfH = digitSize * 1.05f
      }
      ClockLayout.MINIMAL_PILL -> {
        val pillW = width * 0.62f * scale
        val pillH = width * 0.21f * scale
        val rect = RectF(-pillW / 2f, -pillH / 2f, pillW / 2f, pillH / 2f)
        if (drawBack && !isEdge) {
          val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = WallpaperArtEngine.withAlpha(0xFF0F172A.toInt(), 0.52f * effectiveAlpha)
          }
          val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, width * 0.0045f)
            color = WallpaperArtEngine.withAlpha(c2, 0.78f * effectiveAlpha)
          }
          canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, bg)
          canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, rim)
        }
        if (drawFront) {
          val digitSize = width * 0.13f * scale
          val p = buildTextPaint(digitSize, isEdge)
          canvas.drawText("$hourStr:$minStr", 0f, digitSize * 0.34f, p)
        }
        approxHalfW = pillW * 0.54f
        approxHalfH = pillH * 0.7f
      }
    }

    // Glass outline polish when fillMode == GLASS
    if (clock.fillMode == ClockFillMode.GLASS && !isEdge && pass != ClockPass.BACK_HALF) {
      // Subtle top reflection already achieved via translucent fill + rim
    }

    // Date & Status Badge (drawn on front/full pass only, not edge rim overlay)
    if (drawFront && !isEdge) {
      val dateY = when (clock.layout) {
        ClockLayout.STACKED, ClockLayout.EDITORIAL, ClockLayout.SPLIT_DUOTONE -> -approxHalfH * 1.02f
        ClockLayout.RADIAL_DIAL -> -approxHalfH * 1.15f
        else -> -approxHalfH * 1.18f
      }
      if (dateStr.isNotEmpty()) {
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          setTypeface(TypefaceCache.getTypeface(context, ClockFontStyle.PLUS_JAKARTA))
          textSize = width * 0.036f * scale.coerceIn(0.8f, 1.25f)
          textAlign = Paint.Align.CENTER
          letterSpacing = 0.12f
          color = WallpaperArtEngine.withAlpha(c1, 0.9f * effectiveAlpha)
        }
        canvas.drawText(dateStr, 0f, dateY, datePaint)
      }

      if (clock.showStatusBadge && clock.statusBadgeText.isNotBlank()) {
        val badgeY = when (clock.layout) {
          ClockLayout.STACKED, ClockLayout.EDITORIAL, ClockLayout.SPLIT_DUOTONE -> approxHalfH * 1.05f
          ClockLayout.RADIAL_DIAL -> approxHalfH * 1.18f
          else -> approxHalfH * 1.28f
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          setTypeface(TypefaceCache.getUiMonoTypeface(context))
          textSize = width * 0.026f * scale.coerceIn(0.85f, 1.2f)
          textAlign = Paint.Align.CENTER
          color = WallpaperArtEngine.withAlpha(Color.WHITE, 0.95f * effectiveAlpha)
        }
        val tw = badgePaint.measureText(clock.statusBadgeText)
        val bw = tw + width * 0.07f
        val bh = width * 0.056f
        val rect = RectF(-bw / 2f, badgeY - bh * 0.72f, bw / 2f, badgeY + bh * 0.28f)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(c2, 0.22f * effectiveAlpha)
        }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = max(1.2f, width * 0.0025f)
          color = WallpaperArtEngine.withAlpha(c2, 0.72f * effectiveAlpha)
        }
        canvas.drawRoundRect(rect, bh / 2f, bh / 2f, bg)
        canvas.drawRoundRect(rect, bh / 2f, bh / 2f, border)
        canvas.drawText(clock.statusBadgeText, 0f, badgeY - bh * 0.1f, badgePaint)
      }
    }

    if (drawSelectionBox) {
      val box = RectF(-approxHalfW, -approxHalfH, approxHalfW, approxHalfH)
      val selPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(2f, width * 0.0042f)
        color = Color.argb(215, 139, 107, 255)
      }
      canvas.drawRoundRect(box, width * 0.03f, width * 0.03f, selPaint)
    }

    canvas.restore()
  }

  private fun drawLockChrome(
    context: Context,
    canvas: Canvas,
    width: Float,
    height: Float,
    currentTimeMillis: Long,
    isAod: Boolean,
    accentColor: Int
  ) {
    val alpha = if (isAod) 0.55f else 0.85f
    val statusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      setTypeface(TypefaceCache.getTypeface(context, ClockFontStyle.PLUS_JAKARTA))
      textSize = width * 0.032f
      color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha)
    }
    if (!isAod) {
      val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(currentTimeMillis))
      canvas.drawText(timeStr, width * 0.08f, height * 0.042f, statusPaint)
      statusPaint.textAlign = Paint.Align.RIGHT
      canvas.drawText("5G  92%", width * 0.92f, height * 0.042f, statusPaint)
    }

    // Minimal top lock icon
    val lockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = max(1.8f, width * 0.0045f)
      color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.85f)
    }
    val lx = width * 0.5f
    val ly = height * 0.09f
    val lw = width * 0.024f
    canvas.drawRoundRect(RectF(lx - lw, ly, lx + lw, ly + lw * 1.45f), lw * 0.28f, lw * 0.28f, lockPaint)
    canvas.drawArc(RectF(lx - lw * 0.62f, ly - lw * 0.85f, lx + lw * 0.62f, ly + lw * 0.3f), 180f, 180f, false, lockPaint)

    // Bottom fingerprint icon (AOD / Lock) & subtle home indicator
    val fpPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = max(1.5f, width * 0.0035f)
      color = WallpaperArtEngine.withAlpha(if (isAod) accentColor else Color.WHITE, if (isAod) 0.72f else 0.4f)
    }
    val fpY = height * 0.875f
    for (i in 1..3) {
      canvas.drawCircle(width * 0.5f, fpY, width * 0.016f * i, fpPaint)
    }

    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = WallpaperArtEngine.withAlpha(Color.WHITE, if (isAod) 0.2f else 0.45f)
    }
    canvas.drawRoundRect(
      RectF(width * 0.36f, height * 0.968f, width * 0.64f, height * 0.975f),
      width * 0.01f, width * 0.01f, barPaint
    )
  }
}
