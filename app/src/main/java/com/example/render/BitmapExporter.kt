package com.example.render

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.LockScreenSetup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object BitmapExporter {

  fun renderSetupToBitmap(
    context: Context,
    setup: LockScreenSetup,
    widthPx: Int = 1080,
    heightPx: Int = 2400,
    includeClock: Boolean = true,
    includeLockChrome: Boolean = false
  ): Bitmap {
    val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    LockScreenRenderEngine.renderSetup(
      context = context,
      canvas = canvas,
      width = widthPx.toFloat(),
      height = heightPx.toFloat(),
      setup = setup,
      currentTimeMillis = System.currentTimeMillis(),
      includeClock = includeClock,
      includeLockChrome = includeLockChrome,
      selectedStickerId = null,
      isClockSelected = false
    )
    return bmp
  }

  suspend fun applyWallpaper(
    context: Context,
    setup: LockScreenSetup,
    flags: Int,
    includeClock: Boolean
  ): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val bmp = renderSetupToBitmap(
        context = context,
        setup = setup,
        includeClock = includeClock,
        includeLockChrome = false
      )
      val manager = WallpaperManager.getInstance(context)
      manager.setBitmap(bmp, null, true, flags)
      bmp.recycle()
    }
  }

  suspend fun saveToGallery(
    context: Context,
    setup: LockScreenSetup,
    includeClock: Boolean
  ): Result<Uri> = withContext(Dispatchers.IO) {
    runCatching {
      val bmp = renderSetupToBitmap(
        context = context,
        setup = setup,
        includeClock = includeClock,
        includeLockChrome = false
      )
      val fileName = "LockCraft_${setup.name.replace(Regex("[^A-Za-z0-9_-]"), "_")}_${System.currentTimeMillis()}.png"
      val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LockCraft Studio")
          put(MediaStore.Images.Media.IS_PENDING, 1)
        }
      }
      val resolver = context.contentResolver
      val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: error("Unable to create MediaStore image entry")
      resolver.openOutputStream(uri)?.use { out ->
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
      }
      bmp.recycle()
      uri
    }
  }

  suspend fun shareSetupImage(
    context: Context,
    setup: LockScreenSetup,
    includeClock: Boolean
  ): Result<Intent> = withContext(Dispatchers.IO) {
    runCatching {
      val bmp = renderSetupToBitmap(
        context = context,
        setup = setup,
        includeClock = includeClock,
        includeLockChrome = true
      )
      val dir = File(context.cacheDir, "exports").apply { mkdirs() }
      val file = File(dir, "share_${System.currentTimeMillis()}.png")
      FileOutputStream(file).use { out ->
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
      }
      bmp.recycle()
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "Created with LockCraft Studio — ${setup.name}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    }
  }
}
