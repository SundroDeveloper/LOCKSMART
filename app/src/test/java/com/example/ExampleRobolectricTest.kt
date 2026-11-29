package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.CuratedSetups
import com.example.render.BitmapExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("LockCraft Studio", appName)
  }

  @Test
  fun `render curated depth mode setup to bitmap`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val setup = CuratedSetups.createStarterSetups().first()
    val bitmap = BitmapExporter.renderSetupToBitmap(
      context = context,
      setup = setup,
      widthPx = 360,
      heightPx = 780,
      includeClock = true,
      includeLockChrome = true
    )
    assertEquals(360, bitmap.width)
    assertEquals(780, bitmap.height)
    assertTrue(setup.clockConfig.depthModeEnabled)
    bitmap.recycle()
  }
}
