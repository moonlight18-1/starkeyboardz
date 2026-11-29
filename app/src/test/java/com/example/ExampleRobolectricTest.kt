package com.example

import android.content.Context
import android.view.View
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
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
    assertEquals("Star Keyboard", context.getString(R.string.app_name))
  }

  @Test
  fun `keyboard canvas view measures non-zero size`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val view = KeyboardCanvasView(context)
    val wSpec = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY)
    val hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
    view.measure(wSpec, hSpec)
    view.layout(0, 0, view.measuredWidth, view.measuredHeight)
    assertEquals(1080, view.measuredWidth)
    assertTrue(view.measuredHeight > 200)
  }

  @Test
  fun `keyboard canvas view reserves space for 3-button navigation bar`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val view = KeyboardCanvasView(context)
    val wSpec = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY)
    val hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
    view.measure(wSpec, hSpec)
    val baseHeight = view.measuredHeight

    val insets = WindowInsetsCompat.Builder()
      .setInsetsIgnoringVisibility(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, 144))
      .build()
    ViewCompat.dispatchApplyWindowInsets(view, insets)
    view.measure(wSpec, hSpec)
    assertEquals(baseHeight + 144, view.measuredHeight)
  }

  @Test
  fun `clipboard history persists in prefs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    KeyboardPrefs.saveClips(context, listOf("Hello world", "Star Keyboard"))
    assertEquals(listOf("Hello world", "Star Keyboard"), KeyboardPrefs.readClips(context))
  }

  @Test
  fun `v1_1 sound and theme preferences persist`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val updated = KeyboardSettings(
      hapticEnabled = false,
      autoCapEnabled = true,
      doubleSpacePeriod = false,
      soundEnabled = true,
      soundStyle = KeySoundPlayer.STYLE_MECHANICAL,
      themeId = KeyboardThemes.THEME_EMERALD,
    )
    KeyboardPrefs.update(context, updated)
    assertEquals(updated, KeyboardPrefs.read(context))

    val amoled = KeyboardThemes.resolve(context, KeyboardThemes.THEME_AMOLED, systemDark = false)
    val emerald = KeyboardThemes.resolve(context, KeyboardThemes.THEME_EMERALD, systemDark = false)
    assertTrue(amoled.isDarkSurface)
    assertNotEquals(amoled.bg, emerald.bg)

    val player = KeySoundPlayer(context)
    player.play(KeySoundPlayer.ROLE_KEY, KeySoundPlayer.STYLE_MECHANICAL, preview = true)
    player.release()
  }
}
