package com.example.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.ClockFontStyle
import com.example.model.StickerKind
import com.example.model.StickerLayer
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

object VectorStickerEngine {
  private val customBitmapCache = mutableMapOf<String, Bitmap>()

  private fun loadCustomBitmap(path: String): Bitmap? {
    customBitmapCache[path]?.let { if (!it.isRecycled) return it }
    val f = File(path)
    if (!f.exists()) return null
    val bmp = runCatching { BitmapFactory.decodeFile(path) }.getOrNull()
    if (bmp != null) customBitmapCache[path] = bmp
    return bmp
  }

  fun drawStickerLayer(
    context: Context,
    canvas: Canvas,
    layer: StickerLayer,
    cx: Float,
    cy: Float,
    baseUnit: Float,
    alphaMultiplier: Float = 1.0f,
    isAodMode: Boolean = false
  ) {
    if (!layer.isVisible) return
    val finalAlpha = (layer.opacity * alphaMultiplier * if (isAodMode) 0.72f else 1.0f)
      .coerceIn(0f, 1f)
    if (finalAlpha <= 0.01f) return

    val size = baseUnit * layer.scale.coerceIn(0.25f, 3.5f)
    val primary = layer.tintColor.toInt()
    val secondary = layer.secondaryTintColor.toInt()
    val outlineCol = layer.outlineColor.toInt()

    canvas.save()
    canvas.translate(cx, cy)
    canvas.rotate(layer.rotation)
    if (layer.flipHorizontal) {
      canvas.scale(-1f, 1f)
    }

    // Soft ambient glow behind sticker
    if (layer.glowIntensity > 0.02f) {
      val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
          0f, 0f, size * 0.88f,
          intArrayOf(
            WallpaperArtEngine.withAlpha(primary, layer.glowIntensity * 0.45f * finalAlpha),
            Color.TRANSPARENT
          ),
          null,
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawCircle(0f, 0f, size * 0.88f, glowPaint)
    }

    // Drop shadow offset
    if (layer.shadowIntensity > 0.05f && !isAodMode) {
      canvas.save()
      canvas.translate(size * 0.045f, size * 0.06f)
      when (layer.kind) {
        StickerKind.VECTOR_ART -> drawVectorContent(
          canvas = canvas,
          vectorId = layer.vectorId ?: "chrome_star",
          size = size,
          primary = Color.BLACK,
          secondary = Color.BLACK,
          alpha = layer.shadowIntensity * 0.45f * finalAlpha,
          outlineColor = Color.BLACK,
          outlineWidth = layer.outlineWidth * (size / 120f)
        )
        StickerKind.TEXT_BADGE -> drawTextBadge(
          context = context,
          canvas = canvas,
          text = layer.textContent ?: "LOCKCRAFT",
          size = size,
          primary = Color.BLACK,
          secondary = Color.BLACK,
          outlineColor = Color.BLACK,
          outlineWidth = 0f,
          alpha = layer.shadowIntensity * 0.4f * finalAlpha
        )
        StickerKind.CUSTOM_IMAGE -> Unit
      }
      canvas.restore()
    }

    when (layer.kind) {
      StickerKind.VECTOR_ART -> {
        drawVectorContent(
          canvas = canvas,
          vectorId = layer.vectorId ?: "chrome_star",
          size = size,
          primary = primary,
          secondary = secondary,
          alpha = finalAlpha,
          outlineColor = outlineCol,
          outlineWidth = layer.outlineWidth * (size / 120f)
        )
      }
      StickerKind.CUSTOM_IMAGE -> {
        val bmp = layer.imagePath?.let { loadCustomBitmap(it) }
        if (bmp != null) {
          val aspect = bmp.width.toFloat() / max(1, bmp.height).toFloat()
          val drawW = if (aspect >= 1f) size * 1.1f else size * 1.1f * aspect
          val drawH = if (aspect >= 1f) size * 1.1f / aspect else size * 1.1f
          val dst = RectF(-drawW / 2f, -drawH / 2f, drawW / 2f, drawH / 2f)
          if (layer.outlineWidth > 0.5f) {
            val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
              style = Paint.Style.STROKE
              strokeWidth = layer.outlineWidth * (size / 120f)
              color = WallpaperArtEngine.withAlpha(outlineCol, finalAlpha)
            }
            canvas.drawRoundRect(dst, drawW * 0.12f, drawH * 0.12f, framePaint)
          }
          val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (finalAlpha * 255).toInt()
          }
          canvas.drawBitmap(bmp, null, dst, paint)
        }
      }
      StickerKind.TEXT_BADGE -> {
        drawTextBadge(
          context = context,
          canvas = canvas,
          text = layer.textContent ?: "LOCKCRAFT",
          size = size,
          primary = primary,
          secondary = secondary,
          outlineColor = outlineCol,
          outlineWidth = layer.outlineWidth * (size / 120f),
          alpha = finalAlpha
        )
      }
    }

    canvas.restore()
  }

  fun drawStickerThumbnail(
    context: Context,
    canvas: Canvas,
    vectorId: String,
    primary: Int,
    secondary: Int,
    size: Float
  ) {
    canvas.save()
    canvas.translate(size / 2f, size / 2f)
    drawVectorContent(
      canvas = canvas,
      vectorId = vectorId,
      size = size * 0.72f,
      primary = primary,
      secondary = secondary,
      alpha = 1f,
      outlineColor = Color.WHITE,
      outlineWidth = 1.5f
    )
    canvas.restore()
  }

  private fun drawTextBadge(
    context: Context,
    canvas: Canvas,
    text: String,
    size: Float,
    primary: Int,
    secondary: Int,
    outlineColor: Int,
    outlineWidth: Float,
    alpha: Float
  ) {
    val clean = text.ifBlank { "VIBES" }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = TypefaceCache.getTypeface(context, ClockFontStyle.SPACE_GROTESK)
      textSize = size * 0.24f
      color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha)
      textAlign = Paint.Align.CENTER
    }
    val textW = textPaint.measureText(clean)
    val padX = size * 0.22f
    val padY = size * 0.15f
    val boxW = max(size * 0.9f, textW + padX * 2f)
    val boxH = size * 0.36f + padY
    val rect = RectF(-boxW / 2f, -boxH / 2f, boxW / 2f, boxH / 2f)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        rect.left, rect.top, rect.right, rect.bottom,
        intArrayOf(
          WallpaperArtEngine.withAlpha(primary, alpha * 0.92f),
          WallpaperArtEngine.withAlpha(secondary, alpha * 0.92f)
        ),
        null,
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRoundRect(rect, boxH / 2f, boxH / 2f, bgPaint)

    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = max(2f, outlineWidth)
      color = WallpaperArtEngine.withAlpha(outlineColor, alpha * 0.85f)
    }
    canvas.drawRoundRect(rect, boxH / 2f, boxH / 2f, border)

    val fm = textPaint.fontMetrics
    val baseline = -(fm.ascent + fm.descent) / 2f
    canvas.drawText(clean, 0f, baseline, textPaint)
  }

  private fun drawVectorContent(
    canvas: Canvas,
    vectorId: String,
    size: Float,
    primary: Int,
    secondary: Int,
    alpha: Float,
    outlineColor: Int,
    outlineWidth: Float
  ) {
    val r = size * 0.5f
    val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        -r, -r, r, r,
        intArrayOf(
          WallpaperArtEngine.withAlpha(primary, alpha),
          WallpaperArtEngine.withAlpha(secondary, alpha)
        ),
        null,
        Shader.TileMode.CLAMP
      )
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeJoin = Paint.Join.ROUND
      strokeCap = Paint.Cap.ROUND
      strokeWidth = max(2f, outlineWidth)
      color = WallpaperArtEngine.withAlpha(outlineColor, alpha)
    }

    fun drawPathWithOptionalOutline(path: Path, fillPaint: Paint = gradPaint) {
      if (outlineWidth > 0.4f) {
        val dieCut = Paint(strokePaint).apply {
          strokeWidth = outlineWidth * 2.2f
        }
        canvas.drawPath(path, dieCut)
      }
      canvas.drawPath(path, fillPaint)
    }

    when (vectorId) {
      "chrome_star" -> {
        val path = starPath(0f, 0f, r * 0.96f, r * 0.42f, 5)
        drawPathWithOptionalOutline(path)
        val inner = starPath(0f, 0f, r * 0.52f, r * 0.22f, 5)
        val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.35f)
        }
        canvas.drawPath(inner, highlight)
      }
      "chrome_prism" -> {
        val path = starPath(0f, 0f, r * 0.96f, r * 0.44f, 5)
        drawPathWithOptionalOutline(path)
        val facetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = max(1.5f, size * 0.025f)
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.72f)
        }
        for (i in 0 until 5) {
          val angle = Math.toRadians((-90 + i * 72).toDouble())
          canvas.drawLine(0f, 0f, (cos(angle) * r * 0.94f).toFloat(), (sin(angle) * r * 0.94f).toFloat(), facetPaint)
        }
      }
      "holo_sparkle" -> {
        val path = starPath(0f, 0f, r, r * 0.22f, 4)
        drawPathWithOptionalOutline(path)
        val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.9f)
        }
        canvas.drawCircle(r * 0.56f, -r * 0.56f, r * 0.1f, dot)
        canvas.drawCircle(-r * 0.58f, r * 0.52f, r * 0.07f, dot)
      }
      "cyber_butterfly" -> {
        val leftWing = Path().apply {
          moveTo(0f, -r * 0.15f)
          cubicTo(-r * 0.95f, -r * 0.95f, -r * 1.05f, -r * 0.05f, -r * 0.2f, r * 0.1f)
          cubicTo(-r * 0.85f, r * 0.35f, -r * 0.65f, r * 0.9f, 0f, r * 0.35f)
          close()
        }
        val rightWing = Path().apply {
          moveTo(0f, -r * 0.15f)
          cubicTo(r * 0.95f, -r * 0.95f, r * 1.05f, -r * 0.05f, r * 0.2f, r * 0.1f)
          cubicTo(r * 0.85f, r * 0.35f, r * 0.65f, r * 0.9f, 0f, r * 0.35f)
          close()
        }
        drawPathWithOptionalOutline(leftWing)
        drawPathWithOptionalOutline(rightWing)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.9f)
          strokeWidth = size * 0.06f
          strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(0f, -r * 0.45f, 0f, r * 0.5f, body)
      }
      "acid_smiley" -> {
        if (outlineWidth > 0.4f) {
          val die = Paint(strokePaint).apply { strokeWidth = outlineWidth * 2f }
          canvas.drawCircle(0f, 0f, r * 0.88f, die)
        }
        canvas.drawCircle(0f, 0f, r * 0.88f, gradPaint)
        val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(0xFF0A0D14.toInt(), alpha)
          style = Paint.Style.FILL
        }
        canvas.drawOval(RectF(-r * 0.34f, -r * 0.34f, -r * 0.14f, -r * 0.05f), facePaint)
        canvas.drawOval(RectF(r * 0.14f, -r * 0.34f, r * 0.34f, -r * 0.05f), facePaint)
        val smile = Paint(facePaint).apply {
          style = Paint.Style.STROKE
          strokeWidth = size * 0.075f
          strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(RectF(-r * 0.48f, -r * 0.2f, r * 0.48f, r * 0.52f), 15f, 150f, false, smile)
      }
      "pixel_heart" -> {
        val path = heartPath(r * 0.92f)
        drawPathWithOptionalOutline(path)
        val shine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.5f)
        }
        canvas.drawCircle(-r * 0.35f, -r * 0.25f, r * 0.12f, shine)
      }
      "lightning_bolt" -> {
        val path = Path().apply {
          moveTo(r * 0.15f, -r * 0.95f)
          lineTo(-r * 0.55f, r * 0.08f)
          lineTo(r * 0.02f, r * 0.08f)
          lineTo(-r * 0.18f, r * 0.95f)
          lineTo(r * 0.58f, -r * 0.12f)
          lineTo(r * 0.0f, -r * 0.12f)
          close()
        }
        drawPathWithOptionalOutline(path)
      }
      "neon_crown" -> {
        val path = Path().apply {
          moveTo(-r * 0.8f, r * 0.55f)
          lineTo(-r * 0.85f, -r * 0.45f)
          lineTo(-r * 0.35f, r * 0.05f)
          lineTo(0f, -r * 0.65f)
          lineTo(r * 0.35f, r * 0.05f)
          lineTo(r * 0.85f, -r * 0.45f)
          lineTo(r * 0.8f, r * 0.55f)
          close()
        }
        drawPathWithOptionalOutline(path)
      }
      "crescent_moon" -> {
        val path = Path().apply {
          val outer = RectF(-r * 0.82f, -r * 0.82f, r * 0.82f, r * 0.82f)
          val inner = RectF(-r * 0.35f, -r * 0.85f, r * 0.98f, r * 0.55f)
          addArc(outer, 45f, 250f)
          arcTo(inner, 250f, -185f)
          close()
        }
        drawPathWithOptionalOutline(path)
      }
      "saturn_planet" -> {
        if (outlineWidth > 0.4f) {
          val die = Paint(strokePaint).apply { strokeWidth = outlineWidth * 2f }
          canvas.drawCircle(0f, 0f, r * 0.52f, die)
        }
        canvas.drawCircle(0f, 0f, r * 0.52f, gradPaint)
        canvas.save()
        canvas.rotate(-22f)
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = size * 0.07f
          color = WallpaperArtEngine.withAlpha(secondary, alpha)
        }
        canvas.drawOval(RectF(-r * 0.95f, -r * 0.25f, r * 0.95f, r * 0.25f), ring)
        canvas.restore()
      }
      "sunburst" -> {
        val path = starPath(0f, 0f, r * 0.96f, r * 0.62f, 12)
        drawPathWithOptionalOutline(path)
        val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.45f)
        }
        canvas.drawCircle(0f, 0f, r * 0.36f, core)
      }
      "cloud_puff" -> {
        val path = Path().apply {
          addCircle(-r * 0.36f, r * 0.1f, r * 0.38f, Path.Direction.CW)
          addCircle(r * 0.36f, r * 0.1f, r * 0.34f, Path.Direction.CW)
          addCircle(0f, -r * 0.18f, r * 0.44f, Path.Direction.CW)
          addRoundRect(RectF(-r * 0.68f, -r * 0.02f, r * 0.68f, r * 0.48f), r * 0.24f, r * 0.24f, Path.Direction.CW)
        }
        drawPathWithOptionalOutline(path)
      }
      "botanical_leaf" -> {
        val path = Path().apply {
          moveTo(0f, -r * 0.9f)
          cubicTo(r * 0.85f, -r * 0.45f, r * 0.78f, r * 0.55f, 0f, r * 0.85f)
          cubicTo(-r * 0.78f, r * 0.55f, -r * 0.85f, -r * 0.45f, 0f, -r * 0.9f)
          close()
        }
        drawPathWithOptionalOutline(path)
        val vein = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.6f)
          strokeWidth = size * 0.03f
          strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(0f, -r * 0.7f, 0f, r * 0.92f, vein)
      }
      "shooting_star" -> {
        val tail = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = size * 0.08f
          strokeCap = Paint.Cap.ROUND
          shader = LinearGradient(
            -r * 0.9f, r * 0.6f, r * 0.35f, -r * 0.35f,
            intArrayOf(Color.TRANSPARENT, WallpaperArtEngine.withAlpha(secondary, alpha)),
            null,
            Shader.TileMode.CLAMP
          )
        }
        canvas.drawLine(-r * 0.9f, r * 0.6f, r * 0.3f, -r * 0.3f, tail)
        val star = starPath(r * 0.35f, -r * 0.35f, r * 0.46f, r * 0.2f, 5)
        drawPathWithOptionalOutline(star)
      }
      "cassette_tape" -> {
        val body = RectF(-r * 0.88f, -r * 0.55f, r * 0.88f, r * 0.55f)
        val path = Path().apply { addRoundRect(body, r * 0.14f, r * 0.14f, Path.Direction.CW) }
        drawPathWithOptionalOutline(path)
        val labelRect = RectF(-r * 0.68f, -r * 0.34f, r * 0.68f, r * 0.16f)
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.82f)
        }
        canvas.drawRoundRect(labelRect, r * 0.08f, r * 0.08f, labelPaint)
        val reel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(0xFF0F172A.toInt(), alpha)
        }
        canvas.drawCircle(-r * 0.34f, -r * 0.09f, r * 0.13f, reel)
        canvas.drawCircle(r * 0.34f, -r * 0.09f, r * 0.13f, reel)
      }
      "vinyl_disc" -> {
        if (outlineWidth > 0.4f) {
          val die = Paint(strokePaint).apply { strokeWidth = outlineWidth * 2f }
          canvas.drawCircle(0f, 0f, r * 0.9f, die)
        }
        val disc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(0xFF111827.toInt(), alpha)
        }
        canvas.drawCircle(0f, 0f, r * 0.9f, disc)
        val groove = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = size * 0.018f
          color = WallpaperArtEngine.withAlpha(primary, alpha * 0.45f)
        }
        canvas.drawCircle(0f, 0f, r * 0.72f, groove)
        canvas.drawCircle(0f, 0f, r * 0.56f, groove)
        canvas.drawCircle(0f, 0f, r * 0.32f, gradPaint)
        canvas.drawCircle(0f, 0f, r * 0.09f, disc)
      }
      "retro_gamepad" -> {
        val body = Path().apply {
          addRoundRect(RectF(-r * 0.88f, -r * 0.46f, r * 0.88f, r * 0.46f), r * 0.34f, r * 0.34f, Path.Direction.CW)
        }
        drawPathWithOptionalOutline(body)
        val btn = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(Color.WHITE, alpha * 0.88f)
        }
        canvas.drawRect(-r * 0.54f, -r * 0.06f, -r * 0.24f, r * 0.06f, btn)
        canvas.drawRect(-r * 0.45f, -r * 0.15f, -r * 0.33f, r * 0.15f, btn)
        canvas.drawCircle(r * 0.48f, -r * 0.08f, r * 0.09f, btn)
        canvas.drawCircle(r * 0.32f, r * 0.09f, r * 0.09f, btn)
      }
      "polaroid_frame" -> {
        val frame = Path().apply {
          addRoundRect(RectF(-r * 0.72f, -r * 0.86f, r * 0.72f, r * 0.86f), r * 0.08f, r * 0.08f, Path.Direction.CW)
        }
        val whiteFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(0xFFF8FAFC.toInt(), alpha)
        }
        drawPathWithOptionalOutline(frame, whiteFill)
        val window = RectF(-r * 0.56f, -r * 0.7f, r * 0.56f, r * 0.42f)
        canvas.drawRoundRect(window, r * 0.04f, r * 0.04f, gradPaint)
      }
      "caution_tape" -> {
        val strip = RectF(-r * 0.95f, -r * 0.26f, r * 0.95f, r * 0.26f)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(primary, alpha)
        }
        canvas.drawRoundRect(strip, r * 0.06f, r * 0.06f, bg)
        val stripe = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(secondary, alpha)
          strokeWidth = size * 0.08f
        }
        canvas.save()
        canvas.clipRect(strip)
        for (i in -4..4) {
          val x = i * r * 0.38f
          canvas.drawLine(x - r * 0.15f, r * 0.3f, x + r * 0.15f, -r * 0.3f, stripe)
        }
        canvas.restore()
      }
      "barcode_tag" -> {
        val card = RectF(-r * 0.92f, -r * 0.34f, r * 0.92f, r * 0.34f)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(0xFF0F172A.toInt(), alpha * 0.85f)
        }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = max(2f, size * 0.025f)
          color = WallpaperArtEngine.withAlpha(primary, alpha)
        }
        canvas.drawRoundRect(card, r * 0.1f, r * 0.1f, bg)
        canvas.drawRoundRect(card, r * 0.1f, r * 0.1f, border)
        val bar = Paint().apply { color = WallpaperArtEngine.withAlpha(primary, alpha * 0.9f) }
        val widths = floatArrayOf(0.05f, 0.02f, 0.07f, 0.03f, 0.05f, 0.02f, 0.08f, 0.03f, 0.04f, 0.06f)
        var bx = -r * 0.72f
        widths.forEachIndexed { idx, wFrac ->
          val bw = size * wFrac
          if (idx % 2 == 0) bar.color = WallpaperArtEngine.withAlpha(primary, alpha)
          else bar.color = WallpaperArtEngine.withAlpha(secondary, alpha)
          canvas.drawRect(bx, -r * 0.18f, bx + bw, r * 0.18f, bar)
          bx += bw + size * 0.035f
        }
      }
      "glass_card" -> {
        val rect = RectF(-r * 0.9f, -r * 0.58f, r * 0.9f, r * 0.58f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = WallpaperArtEngine.withAlpha(primary, alpha * 0.14f)
        }
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = max(2f, size * 0.03f)
          shader = LinearGradient(
            rect.left, rect.top, rect.right, rect.bottom,
            intArrayOf(
              WallpaperArtEngine.withAlpha(primary, alpha * 0.85f),
              WallpaperArtEngine.withAlpha(secondary, alpha * 0.5f)
            ),
            null,
            Shader.TileMode.CLAMP
          )
        }
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, fill)
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, rim)
      }
      "concentric_target" -> {
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = max(2f, size * 0.028f)
        }
        for (i in 1..4) {
          ring.color = if (i % 2 == 0) WallpaperArtEngine.withAlpha(secondary, alpha * 0.8f)
          else WallpaperArtEngine.withAlpha(primary, alpha * 0.85f)
          canvas.drawCircle(0f, 0f, r * (0.22f * i), ring)
        }
        val cross = Paint(ring).apply { strokeWidth = max(1.5f, size * 0.018f) }
        canvas.drawLine(-r * 0.95f, 0f, r * 0.95f, 0f, cross)
        canvas.drawLine(0f, -r * 0.95f, 0f, r * 0.95f, cross)
      }
      "orbital_ring" -> {
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = max(2.5f, size * 0.055f)
          strokeCap = Paint.Cap.ROUND
          shader = LinearGradient(
            -r, -r, r, r,
            intArrayOf(
              WallpaperArtEngine.withAlpha(primary, alpha),
              WallpaperArtEngine.withAlpha(secondary, alpha)
            ),
            null,
            Shader.TileMode.CLAMP
          )
        }
        canvas.drawArc(RectF(-r * 0.85f, -r * 0.45f, r * 0.85f, r * 0.45f), 15f, 300f, false, ring)
        val dash = Paint(ring).apply {
          strokeWidth = max(1.5f, size * 0.022f)
          pathEffect = DashPathEffect(floatArrayOf(size * 0.08f, size * 0.08f), 0f)
        }
        canvas.drawOval(RectF(-r * 0.95f, -r * 0.6f, r * 0.95f, r * 0.6f), dash)
      }
      "aurora_ribbon" -> {
        val path = Path().apply {
          moveTo(-r * 0.95f, r * 0.25f)
          cubicTo(-r * 0.35f, -r * 0.65f, r * 0.35f, r * 0.65f, r * 0.95f, -r * 0.25f)
        }
        val ribbon = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeCap = Paint.Cap.ROUND
          strokeWidth = size * 0.18f
          shader = LinearGradient(
            -r, 0f, r, 0f,
            intArrayOf(
              WallpaperArtEngine.withAlpha(primary, alpha),
              WallpaperArtEngine.withAlpha(secondary, alpha)
            ),
            null,
            Shader.TileMode.CLAMP
          )
        }
        canvas.drawPath(path, ribbon)
      }
      else -> {
        val path = starPath(0f, 0f, r * 0.9f, r * 0.42f, 5)
        drawPathWithOptionalOutline(path)
      }
    }
  }

  private fun starPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int): Path {
    val path = Path()
    val step = PI / points
    for (i in 0 until points * 2) {
      val rad = if (i % 2 == 0) outerR else innerR
      val angle = i * step - PI / 2.0
      val x = cx + (cos(angle) * rad).toFloat()
      val y = cy + (sin(angle) * rad).toFloat()
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
  }

  private fun heartPath(r: Float): Path {
    return Path().apply {
      moveTo(0f, r * 0.78f)
      cubicTo(-r * 1.1f, r * 0.12f, -r * 0.95f, -r * 0.85f, 0f, -r * 0.28f)
      cubicTo(r * 0.95f, -r * 0.85f, r * 1.1f, r * 0.12f, 0f, r * 0.78f)
      close()
    }
  }
}
