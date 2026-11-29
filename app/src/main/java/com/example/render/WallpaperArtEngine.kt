package com.example.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.R
import com.example.model.EffectsConfig
import com.example.model.WallpaperArtStyle
import com.example.model.WallpaperConfig
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object WallpaperArtEngine {
  private var grainShader: BitmapShader? = null
  private val bitmapCache = mutableMapOf<String, Bitmap>()

  private fun getGrainShader(): BitmapShader {
    grainShader?.let { return it }
    val size = 128
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val rng = Random(918273)
    val pixels = IntArray(size * size)
    for (i in pixels.indices) {
      val v = rng.nextInt(256)
      val alpha = rng.nextInt(40, 140)
      pixels[i] = Color.argb(alpha, v, v, v)
    }
    bmp.setPixels(pixels, 0, size, 0, 0, size, size)
    val shader = BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    grainShader = shader
    return shader
  }

  private fun loadDrawableBitmap(context: Context, key: String, resId: Int): Bitmap? {
    bitmapCache[key]?.let { if (!it.isRecycled) return it }
    val bmp = runCatching { BitmapFactory.decodeResource(context.resources, resId) }.getOrNull()
    if (bmp != null) bitmapCache[key] = bmp
    return bmp
  }

  private fun loadFileBitmap(path: String): Bitmap? {
    bitmapCache[path]?.let { if (!it.isRecycled) return it }
    val file = File(path)
    if (!file.exists()) return null
    val opts = BitmapFactory.Options().apply { inSampleSize = 1 }
    val bmp = runCatching { BitmapFactory.decodeFile(path, opts) }.getOrNull()
    if (bmp != null) bitmapCache[path] = bmp
    return bmp
  }

  fun drawWallpaperAndEffects(
    context: Context,
    canvas: Canvas,
    width: Float,
    height: Float,
    wallpaper: WallpaperConfig,
    effects: EffectsConfig
  ) {
    if (effects.aodPreviewMode) {
      canvas.drawColor(Color.BLACK)
      // Subtle ambient OLED halo in AOD mode
      val c1 = wallpaper.primaryColor.toInt()
      val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
          width * 0.5f,
          height * 0.35f,
          width * 0.65f,
          intArrayOf(withAlpha(c1, 0.16f), Color.TRANSPARENT),
          floatArrayOf(0f, 1f),
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawRect(0f, 0f, width, height, haloPaint)
      return
    }

    // 1. Base Background
    val bg = wallpaper.backgroundColor.toInt()
    canvas.drawColor(bg)

    // 2. Art Mode
    when (wallpaper.artStyle) {
      WallpaperArtStyle.AURORA_MESH -> drawAuroraMesh(canvas, width, height, wallpaper)
      WallpaperArtStyle.NEON_GRID -> drawNeonGrid(canvas, width, height, wallpaper)
      WallpaperArtStyle.TOPOGRAPHIC -> drawTopographic(canvas, width, height, wallpaper)
      WallpaperArtStyle.ORBITAL -> drawOrbital(canvas, width, height, wallpaper)
      WallpaperArtStyle.CYBER_MATRIX -> drawCyberMatrix(canvas, width, height, wallpaper)
      WallpaperArtStyle.STARFIELD -> drawStarfield(canvas, width, height, wallpaper)
      WallpaperArtStyle.VAPOR_ART -> {
        val bmp = loadDrawableBitmap(context, "res_vapor", R.drawable.img_vapor_mountain)
        if (bmp != null) drawBitmapCover(canvas, bmp, width, height)
        else drawNeonGrid(canvas, width, height, wallpaper)
      }
      WallpaperArtStyle.LIQUID_CHROME -> {
        val bmp = loadDrawableBitmap(context, "res_chrome", R.drawable.img_liquid_chrome)
        if (bmp != null) drawBitmapCover(canvas, bmp, width, height)
        else drawAuroraMesh(canvas, width, height, wallpaper)
      }
      WallpaperArtStyle.CUSTOM_PHOTO -> {
        val path = wallpaper.customPhotoUri
        val bmp = path?.let { loadFileBitmap(it) }
        if (bmp != null) drawBitmapCover(canvas, bmp, width, height)
        else drawAuroraMesh(canvas, width, height, wallpaper)
      }
    }

    // 3. Soft Blur / Dim Overlay
    if (wallpaper.blurAmount > 0.01f) {
      val wash = Paint().apply {
        color = withAlpha(wallpaper.backgroundColor.toInt(), wallpaper.blurAmount * 0.35f)
      }
      canvas.drawRect(0f, 0f, width, height, wash)
    }
    if (wallpaper.dimOverlay > 0.01f) {
      val dimPaint = Paint().apply {
        color = Color.argb((wallpaper.dimOverlay.coerceIn(0f, 0.85f) * 255).toInt(), 0, 0, 0)
      }
      canvas.drawRect(0f, 0f, width, height, dimPaint)
    }

    // 4. Post-Processing Effects
    drawPostEffects(canvas, width, height, wallpaper, effects)
  }

  private fun drawBitmapCover(canvas: Canvas, bmp: Bitmap, width: Float, height: Float) {
    val scale = max(width / bmp.width.toFloat(), height / bmp.height.toFloat())
    val dx = (width - bmp.width * scale) / 2f
    val dy = (height - bmp.height * scale) / 2f
    val matrix = Matrix().apply {
      postScale(scale, scale)
      postTranslate(dx, dy)
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(bmp, matrix, paint)
  }

  private fun drawAuroraMesh(canvas: Canvas, w: Float, h: Float, wp: WallpaperConfig) {
    val c1 = wp.primaryColor.toInt()
    val c2 = wp.secondaryColor.toInt()
    val c3 = wp.tertiaryColor.toInt()
    val rng = Random(wp.patternSeed)
    val scale = wp.patternScale.coerceIn(0.6f, 1.8f)

    // Diagonal base gradient
    val rad = Math.toRadians(wp.accentAngle.toDouble())
    val basePaint = Paint().apply {
      shader = LinearGradient(
        0f, 0f,
        (w * cos(rad)).toFloat().coerceAtLeast(1f),
        (h * sin(rad)).toFloat().coerceAtLeast(h * 0.5f),
        intArrayOf(wp.backgroundColor.toInt(), mixColor(wp.backgroundColor.toInt(), c1, 0.35f)),
        null,
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, 0f, w, h, basePaint)

    val blobs = listOf(
      Triple(0.2f + rng.nextFloat() * 0.15f, 0.22f + rng.nextFloat() * 0.12f, c1),
      Triple(0.78f - rng.nextFloat() * 0.15f, 0.38f + rng.nextFloat() * 0.12f, c2),
      Triple(0.32f + rng.nextFloat() * 0.25f, 0.68f + rng.nextFloat() * 0.12f, c3),
      Triple(0.72f - rng.nextFloat() * 0.2f, 0.82f - rng.nextFloat() * 0.1f, c1)
    )
    blobs.forEachIndexed { idx, (nx, ny, col) ->
      val radius = w * (0.62f + idx * 0.08f) * scale
      val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
          w * nx,
          h * ny,
          radius,
          intArrayOf(withAlpha(col, 0.72f), withAlpha(col, 0.22f), Color.TRANSPARENT),
          floatArrayOf(0f, 0.52f, 1f),
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawCircle(w * nx, h * ny, radius, paint)
    }

    // Silk ribbon arcs
    val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = w * 0.008f
      color = withAlpha(Color.WHITE, 0.09f)
    }
    for (i in 0..4) {
      val path = Path()
      val yBase = h * (0.18f + i * 0.16f)
      path.moveTo(-w * 0.1f, yBase)
      path.cubicTo(
        w * 0.3f, yBase - h * 0.09f * scale,
        w * 0.7f, yBase + h * 0.09f * scale,
        w * 1.1f, yBase - h * 0.03f
      )
      canvas.drawPath(path, ribbonPaint)
    }
  }

  private fun drawNeonGrid(canvas: Canvas, w: Float, h: Float, wp: WallpaperConfig) {
    val c1 = wp.primaryColor.toInt()
    val c2 = wp.secondaryColor.toInt()
    val c3 = wp.tertiaryColor.toInt()
    val horizonY = h * 0.56f

    // Sky gradient
    val skyPaint = Paint().apply {
      shader = LinearGradient(
        0f, 0f, 0f, horizonY,
        intArrayOf(wp.backgroundColor.toInt(), mixColor(wp.backgroundColor.toInt(), c1, 0.45f), withAlpha(c3, 0.5f)),
        floatArrayOf(0f, 0.65f, 1f),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, 0f, w, horizonY, skyPaint)

    // Retro sun with horizontal scan cuts
    val sunRadius = w * 0.28f * wp.patternScale.coerceIn(0.7f, 1.3f)
    val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        0f, horizonY - sunRadius * 2f, 0f, horizonY,
        intArrayOf(c3, c2),
        null,
        Shader.TileMode.CLAMP
      )
    }
    canvas.save()
    val sunClip = Path().apply { addCircle(w * 0.5f, horizonY - sunRadius * 0.45f, sunRadius, Path.Direction.CW) }
    canvas.clipPath(sunClip)
    canvas.drawRect(0f, horizonY - sunRadius * 2f, w, horizonY, sunPaint)
    val cutPaint = Paint().apply { color = mixColor(wp.backgroundColor.toInt(), c1, 0.35f) }
    for (i in 0..5) {
      val cutY = horizonY - sunRadius * 0.1f - i * sunRadius * 0.16f
      val cutH = sunRadius * (0.02f + (5 - i) * 0.014f)
      canvas.drawRect(0f, cutY, w, cutY + cutH, cutPaint)
    }
    canvas.restore()

    // Horizon glow
    val glow = Paint().apply {
      shader = RadialGradient(
        w * 0.5f, horizonY, w * 0.7f,
        intArrayOf(withAlpha(c2, 0.45f), Color.TRANSPARENT),
        null,
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, horizonY - h * 0.15f, w, h, glow)

    // Perspective floor grid
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = withAlpha(c2, 0.6f)
      strokeWidth = max(1.5f, w * 0.0025f)
    }
    val vanishX = w * 0.5f
    val numRays = (14 * wp.patternScale).toInt().coerceIn(8, 22)
    for (i in -numRays..numRays) {
      val bottomX = vanishX + i * (w * 0.16f)
      canvas.drawLine(vanishX, horizonY, bottomX, h, linePaint)
    }
    for (i in 0..16) {
      val t = i / 16f
      val y = horizonY + (t * t) * (h - horizonY)
      linePaint.alpha = (65 + t * 170).toInt().coerceIn(0, 255)
      canvas.drawLine(0f, y, w, y, linePaint)
    }
  }

  private fun drawTopographic(canvas: Canvas, w: Float, h: Float, wp: WallpaperConfig) {
    val c1 = wp.primaryColor.toInt()
    val c2 = wp.secondaryColor.toInt()
    val c3 = wp.tertiaryColor.toInt()
    val bgPaint = Paint().apply {
      shader = LinearGradient(
        0f, 0f, w, h,
        intArrayOf(wp.backgroundColor.toInt(), mixColor(wp.backgroundColor.toInt(), c1, 0.24f)),
        null,
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, 0f, w, h, bgPaint)

    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = max(1.5f, w * 0.0032f)
    }
    val lines = (24 * wp.patternScale).toInt().coerceIn(14, 38)
    val seedOffset = wp.patternSeed * 0.37f
    for (i in 0 until lines) {
      val frac = i / lines.toFloat()
      linePaint.color = when {
        frac < 0.45f -> withAlpha(c1, 0.55f)
        frac < 0.8f -> withAlpha(c2, 0.5f)
        else -> withAlpha(c3, 0.48f)
      }
      val path = Path()
      val baseY = h * (-0.05f + frac * 1.15f)
      val steps = 32
      for (s in 0..steps) {
        val sx = (s / steps.toFloat()) * w
        val wave = sin(s * 0.32f + i * 0.28f + seedOffset) * h * 0.045f +
          cos(s * 0.17f - i * 0.19f) * h * 0.03f
        val sy = baseY + wave
        if (s == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
      }
      canvas.drawPath(path, linePaint)
    }
  }

  private fun drawOrbital(canvas: Canvas, w: Float, h: Float, wp: WallpaperConfig) {
    val c1 = wp.primaryColor.toInt()
    val c2 = wp.secondaryColor.toInt()
    val c3 = wp.tertiaryColor.toInt()
    val rng = Random(wp.patternSeed)
    val scale = wp.patternScale.coerceIn(0.6f, 1.6f)

    // Large geometric blocks
    val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    blockPaint.color = withAlpha(c1, 0.25f)
    canvas.drawCircle(w * 0.82f, h * 0.22f, w * 0.38f * scale, blockPaint)

    blockPaint.color = withAlpha(c2, 0.2f)
    canvas.drawCircle(w * 0.16f, h * 0.76f, w * 0.44f * scale, blockPaint)

    // Concentric Swiss rings
    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = max(2f, w * 0.004f)
    }
    val cx = w * (0.45f + rng.nextFloat() * 0.1f)
    val cy = h * 0.42f
    for (r in 1..6) {
      ringPaint.color = if (r % 2 == 0) withAlpha(c2, 0.42f) else withAlpha(c3, 0.38f)
      canvas.drawCircle(cx, cy, w * (0.14f + r * 0.09f) * scale, ringPaint)
    }

    // Bold Bauhaus accent arc & satellite dots
    val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeWidth = w * 0.035f
      color = withAlpha(c1, 0.72f)
    }
    val rect = RectF(cx - w * 0.36f, cy - w * 0.36f, cx + w * 0.36f, cy + w * 0.36f)
    canvas.drawArc(rect, -35f + wp.accentAngle, 130f, false, arcPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c3 }
    canvas.drawCircle(cx + w * 0.25f, cy - w * 0.26f, w * 0.035f, dotPaint)
    dotPaint.color = c2
    canvas.drawCircle(cx - w * 0.31f, cy + w * 0.18f, w * 0.022f, dotPaint)
  }

  private fun drawCyberMatrix(canvas: Canvas, w: Float, h: Float, wp: WallpaperConfig) {
    val c1 = wp.primaryColor.toInt()
    val c2 = wp.secondaryColor.toInt()
    val c3 = wp.tertiaryColor.toInt()
    val cols = (18 * wp.patternScale).toInt().coerceIn(10, 28)
    val step = w / cols
    val rows = (h / step).toInt() + 1
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val rng = Random(wp.patternSeed)

    for (r in 0..rows) {
      for (c in 0..cols) {
        val x = c * step + step * 0.5f
        val y = r * step + step * 0.5f
        val wave = sin(c * 0.35f + r * 0.22f + wp.patternSeed * 0.2f) * 0.5f + 0.5f
        val radius = step * (0.1f + wave * 0.26f)
        dotPaint.color = when {
          rng.nextFloat() < 0.04f -> withAlpha(c3, 0.85f)
          wave > 0.6f -> withAlpha(c2, 0.55f)
          else -> withAlpha(c1, 0.28f)
        }
        canvas.drawCircle(x, y, radius, dotPaint)
      }
    }
  }

  private fun drawStarfield(canvas: Canvas, w: Float, h: Float, wp: WallpaperConfig) {
    val c1 = wp.primaryColor.toInt()
    val c2 = wp.secondaryColor.toInt()
    val c3 = wp.tertiaryColor.toInt()

    // Nebula clouds
    val neb1 = Paint().apply {
      shader = RadialGradient(
        w * 0.3f, h * 0.3f, w * 0.7f,
        intArrayOf(withAlpha(c1, 0.55f), withAlpha(c2, 0.2f), Color.TRANSPARENT),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, 0f, w, h, neb1)

    val neb2 = Paint().apply {
      shader = RadialGradient(
        w * 0.75f, h * 0.65f, w * 0.65f,
        intArrayOf(withAlpha(c3, 0.48f), Color.TRANSPARENT),
        null,
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, 0f, w, h, neb2)

    val rng = Random(wp.patternSeed)
    val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val count = (140 * wp.patternScale).toInt().coerceIn(60, 260)
    val constellationPts = mutableListOf<Pair<Float, Float>>()
    for (i in 0 until count) {
      val sx = rng.nextFloat() * w
      val sy = rng.nextFloat() * h
      val sr = w * (0.0015f + rng.nextFloat() * 0.0045f)
      starPaint.color = when {
        i % 9 == 0 -> withAlpha(c2, 0.9f)
        i % 13 == 0 -> withAlpha(c3, 0.85f)
        else -> withAlpha(Color.WHITE, 0.45f + rng.nextFloat() * 0.55f)
      }
      canvas.drawCircle(sx, sy, sr, starPaint)
      if (i % 18 == 0) constellationPts.add(sx to sy)
    }

    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = withAlpha(c2, 0.22f)
      strokeWidth = max(1f, w * 0.0018f)
    }
    for (i in 0 until constellationPts.size - 1) {
      val a = constellationPts[i]
      val b = constellationPts[i + 1]
      canvas.drawLine(a.first, a.second, b.first, b.second, linePaint)
    }
  }

  private fun drawPostEffects(
    canvas: Canvas,
    w: Float,
    h: Float,
    wp: WallpaperConfig,
    fx: EffectsConfig
  ) {
    // Ambient Glow
    if (fx.ambientGlow > 0.01f) {
      val glowPaint = Paint().apply {
        shader = RadialGradient(
          w * 0.5f, h * 0.36f, w * 0.72f,
          intArrayOf(withAlpha(wp.secondaryColor.toInt(), fx.ambientGlow * 0.32f), Color.TRANSPARENT),
          null,
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawRect(0f, 0f, w, h, glowPaint)
    }

    // Glass Frame overlay
    if (fx.glassFrameEnabled) {
      val margin = w * 0.055f
      val rect = RectF(margin, h * 0.085f, w - margin, h * 0.88f)
      val glassFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(Color.WHITE, 0.06f)
      }
      val glassStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1.5f, w * 0.0028f)
        shader = LinearGradient(
          rect.left, rect.top, rect.right, rect.bottom,
          intArrayOf(withAlpha(Color.WHITE, 0.36f), withAlpha(wp.secondaryColor.toInt(), 0.25f), withAlpha(Color.WHITE, 0.12f)),
          null,
          Shader.TileMode.CLAMP
        )
      }
      val radius = w * 0.07f
      canvas.drawRoundRect(rect, radius, radius, glassFill)
      canvas.drawRoundRect(rect, radius, radius, glassStroke)
    }

    // Halftone dots
    if (fx.halftoneIntensity > 0.01f) {
      val step = w * 0.028f
      val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(Color.BLACK, fx.halftoneIntensity * 0.45f)
      }
      val r = step * 0.22f * fx.halftoneIntensity
      var y = step * 0.5f
      while (y < h) {
        var x = step * 0.5f
        while (x < w) {
          canvas.drawCircle(x, y, r, dotPaint)
          x += step
        }
        y += step
      }
    }

    // CRT Scanlines
    if (fx.scanlineIntensity > 0.01f) {
      val scanPaint = Paint().apply {
        color = withAlpha(Color.BLACK, fx.scanlineIntensity * 0.48f)
        strokeWidth = max(1f, h * 0.0018f)
      }
      val step = max(4f, h * 0.0048f)
      var y = 0f
      while (y < h) {
        canvas.drawLine(0f, y, w, y, scanPaint)
        y += step
      }
    }

    // Chromatic Edge Rim
    if (fx.chromaticRim) {
      val rimWidth = w * 0.012f
      val leftRim = Paint().apply {
        shader = LinearGradient(
          0f, 0f, rimWidth * 4f, 0f,
          intArrayOf(withAlpha(wp.secondaryColor.toInt(), 0.38f), Color.TRANSPARENT),
          null,
          Shader.TileMode.CLAMP
        )
      }
      val rightRim = Paint().apply {
        shader = LinearGradient(
          w, 0f, w - rimWidth * 4f, 0f,
          intArrayOf(withAlpha(wp.tertiaryColor.toInt(), 0.38f), Color.TRANSPARENT),
          null,
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawRect(0f, 0f, rimWidth * 4f, h, leftRim)
      canvas.drawRect(w - rimWidth * 4f, 0f, w, h, rightRim)
    }

    // Vignette
    if (fx.vignetteIntensity > 0.01f) {
      val vigPaint = Paint().apply {
        shader = RadialGradient(
          w * 0.5f, h * 0.48f, max(w, h) * 0.68f,
          intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, withAlpha(Color.BLACK, fx.vignetteIntensity * 0.85f)),
          floatArrayOf(0f, 0.52f, 1f),
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawRect(0f, 0f, w, h, vigPaint)
    }

    // Film Grain
    if (fx.grainIntensity > 0.01f) {
      val grainPaint = Paint().apply {
        shader = getGrainShader()
        alpha = (fx.grainIntensity.coerceIn(0f, 1f) * 62).toInt()
      }
      canvas.drawRect(0f, 0f, w, h, grainPaint)
    }
  }

  fun withAlpha(color: Int, alphaFraction: Float): Int {
    val a = (alphaFraction.coerceIn(0f, 1f) * 255).toInt()
    return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
  }

  fun mixColor(c1: Int, c2: Int, ratio: Float): Int {
    val t = ratio.coerceIn(0f, 1f)
    val r = (Color.red(c1) * (1 - t) + Color.red(c2) * t).toInt()
    val g = (Color.green(c1) * (1 - t) + Color.green(c2) * t).toInt()
    val b = (Color.blue(c1) * (1 - t) + Color.blue(c2) * t).toInt()
    return Color.rgb(r, g, b)
  }
}
