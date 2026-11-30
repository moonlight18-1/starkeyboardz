package com.example

import android.content.Context
import android.graphics.Matrix
import android.view.View
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Star Keyboard", context.getString(R.string.app_name))
    assertEquals("v1.4", context.getString(R.string.version_badge))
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
  fun `keyboard canvas view adds runway height when pet is enabled`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val view = KeyboardCanvasView(context)
    val wSpec = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY)
    val hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
    view.measure(wSpec, hSpec)
    val baseHeight = view.measuredHeight

    view.setPet(KeyboardPets.PET_STAR_CAT)
    view.measure(wSpec, hSpec)
    assertTrue(view.measuredHeight > baseHeight)
  }

  @Test
  fun `star keyboard container keeps compact height when video view is visible`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val container = StarKeyboardContainer(context)
    container.videoView.visibility = View.VISIBLE
    val wSpec = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY)
    val hSpec = View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.AT_MOST)
    container.measure(wSpec, hSpec)
    container.layout(0, 0, container.measuredWidth, container.measuredHeight)

    assertEquals(container.keyboardView.measuredHeight, container.measuredHeight)
    assertEquals(container.keyboardView.measuredHeight, container.videoView.measuredHeight)
    assertTrue(container.measuredHeight < 2400)
    container.releaseAll()
  }

  @Test
  fun `clipboard history persists in prefs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    KeyboardPrefs.saveClips(context, listOf("Hello world", "Star Keyboard"))
    assertEquals(listOf("Hello world", "Star Keyboard"), KeyboardPrefs.readClips(context))
  }

  @Test
  fun `v1_4 sound font and animated theme preferences persist`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val updated = KeyboardSettings(
      hapticEnabled = false,
      autoCapEnabled = true,
      doubleSpacePeriod = false,
      soundEnabled = true,
      soundStyle = KeySoundPlayer.STYLE_MECHANICAL,
      themeId = KeyboardThemes.THEME_STARFIELD,
      fontId = KeyboardFonts.FONT_GEOMETRIC,
      customBgType = KeyboardPrefs.CUSTOM_BG_IMAGE,
      customBgVersion = 42L,
      customBgDim = 50,
      videoSoundEnabled = false,
      videoVolume = 35,
      bgOffsetX = 0.4f,
      bgOffsetY = -0.35f,
      bgScale = 1.6f,
      petId = KeyboardPets.PET_CORGI,
    )
    KeyboardPrefs.update(context, updated)
    assertEquals(updated, KeyboardPrefs.read(context))

    val (slackX, slackY) = MediaCropMath.computeSlack(1000f, 1000f, 800f, 400f, 1.5f)
    assertTrue(slackX > 0f && slackY > 0f)
    val mCentered = Matrix()
    val mShifted = Matrix()
    MediaCropMath.applyBitmapMatrix(mCentered, 1000f, 1000f, 800f, 400f, 0f, 0f, 1.5f)
    MediaCropMath.applyBitmapMatrix(mShifted, 1000f, 1000f, 800f, 400f, 0.5f, -0.5f, 1.5f)
    assertNotEquals(mCentered, mShifted)

    val starfield = KeyboardThemes.resolve(context, KeyboardThemes.THEME_STARFIELD, systemDark = false)
    val emerald = KeyboardThemes.resolve(context, KeyboardThemes.THEME_EMERALD, systemDark = false)
    assertTrue(KeyboardThemes.isAnimated(KeyboardThemes.THEME_STARFIELD))
    assertTrue(starfield.isDarkSurface)
    assertTrue(starfield.animColors.isNotEmpty())
    assertNotEquals(starfield.bg, emerald.bg)
    assertTrue(KeyboardFonts.resolveTypeface(context, KeyboardFonts.FONT_GEOMETRIC) != null)

    val player = KeySoundPlayer(context)
    player.play(KeySoundPlayer.ROLE_KEY, KeySoundPlayer.STYLE_MECHANICAL, preview = true)
    player.release()
  }

  @Test
  fun `studio navigation tabs switch between studio themes and controls`() {
    composeRule.setContent {
      StarAppTheme { CompanionSetupScreen() }
    }
    composeRule.onNodeWithText("Not enabled").assertDoesNotExist()
    composeRule.onNodeWithTag("enable_keyboard_button").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("typing_playground_input").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("whats_new_card").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("nav_tab_themes").performClick()
    composeRule.onNodeWithTag("pick_photo_button").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("pick_video_button").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("pet_option_${KeyboardPets.PET_STAR_CAT}").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("font_option_${KeyboardFonts.FONT_GEOMETRIC}").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("theme_option_${KeyboardThemes.THEME_STARFIELD}").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("theme_option_${KeyboardThemes.THEME_AMOLED}").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("nav_tab_controls").performClick()
    composeRule.onNodeWithTag("sound_switch").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("haptic_switch").performScrollTo().assertIsDisplayed()
  }
}
