package com.example

import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun keyboard_settings_defaults_are_enabled() {
    val defaults = KeyboardSettings()
    assertEquals(true, defaults.hapticEnabled)
    assertEquals(true, defaults.autoCapEnabled)
    assertEquals(true, defaults.doubleSpacePeriod)
    assertEquals(true, defaults.soundEnabled)
    assertEquals(0, defaults.soundStyle)
    assertEquals(0, defaults.themeId)
    assertEquals(0, defaults.fontId)
    assertEquals(0, defaults.customBgType)
    assertEquals(35, defaults.customBgDim)
    assertEquals(true, defaults.videoSoundEnabled)
    assertEquals(65, defaults.videoVolume)
  }
}
