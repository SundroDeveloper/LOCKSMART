package com.example

import com.example.model.CuratedSetups
import com.example.model.LayerPlacement
import com.example.model.LockScreenSetup
import com.example.model.StickerCatalog
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun curated_setups_roundtrip_moshi() {
    val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    val adapter = moshi.adapter(LockScreenSetup::class.java)
    val starters = CuratedSetups.createStarterSetups()
    assertTrue(starters.size >= 4)

    starters.forEach { setup ->
      val json = adapter.toJson(setup)
      val decoded = adapter.fromJson(json)
      assertNotNull(decoded)
      assertEquals(setup, decoded)
    }
  }

  @Test
  fun sticker_catalog_and_depth_layers_valid() {
    assertTrue(StickerCatalog.vectorStickers.size >= 24)
    val cyberSetup = CuratedSetups.createStarterSetups().first()
    assertTrue(cyberSetup.clockConfig.depthModeEnabled)
    assertTrue(cyberSetup.stickers.any { it.layerPlacement == LayerPlacement.DEPTH_INTERLEAVED })
    assertTrue(cyberSetup.stickers.any { it.attachToClock })
  }
}
