package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.example.model.CuratedSetups
import com.example.model.CustomStickerItem
import com.example.model.LockScreenSetup
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class StudioRepository(
  private val context: Context,
  private val dao: StudioDao
) {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val setupAdapter = moshi.adapter(LockScreenSetup::class.java)

  val setupsFlow: Flow<List<LockScreenSetup>> = dao.observeSetups().map { entities ->
    entities.mapNotNull { entity ->
      runCatching { setupAdapter.fromJson(entity.setupJson) }.getOrNull()
    }
  }

  val customStickersFlow: Flow<List<CustomStickerItem>> = dao.observeCustomStickers().map { entities ->
    entities.map {
      CustomStickerItem(
        id = it.id,
        name = it.name,
        imagePath = it.imagePath,
        createdAt = it.createdAt
      )
    }
  }

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    if (dao.countSetups() == 0) {
      CuratedSetups.createStarterSetups().forEach { setup ->
        saveSetup(setup)
      }
    }
  }

  suspend fun saveSetup(setup: LockScreenSetup) = withContext(Dispatchers.IO) {
    val updated = setup.copy(updatedAt = System.currentTimeMillis())
    val json = setupAdapter.toJson(updated)
    dao.upsertSetup(
      SetupEntity(
        id = updated.id,
        name = updated.name,
        isFavorite = updated.isFavorite,
        updatedAt = updated.updatedAt,
        setupJson = json
      )
    )
  }

  suspend fun deleteSetup(id: String) = withContext(Dispatchers.IO) {
    dao.deleteSetup(id)
  }

  suspend fun saveCustomStickerBitmap(name: String, bitmap: Bitmap): CustomStickerItem =
    withContext(Dispatchers.IO) {
      val id = "stk_${UUID.randomUUID().toString().take(8)}"
      val dir = File(context.filesDir, "stickers").apply { mkdirs() }
      val file = File(dir, "$id.png")
      FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
      }
      val now = System.currentTimeMillis()
      dao.upsertCustomSticker(
        CustomStickerEntity(
          id = id,
          name = name,
          imagePath = file.absolutePath,
          createdAt = now
        )
      )
      CustomStickerItem(id = id, name = name, imagePath = file.absolutePath, createdAt = now)
    }

  suspend fun deleteCustomSticker(item: CustomStickerItem) = withContext(Dispatchers.IO) {
    dao.deleteCustomSticker(item.id)
    runCatching { File(item.imagePath).delete() }
  }

  suspend fun persistPickedPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
      val dir = File(context.filesDir, "wallpapers").apply { mkdirs() }
      val file = File(dir, "wp_${System.currentTimeMillis()}.jpg")
      context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(file).use { output ->
          input.copyTo(output)
        }
      }
      file.absolutePath
    }.getOrNull()
  }
}
