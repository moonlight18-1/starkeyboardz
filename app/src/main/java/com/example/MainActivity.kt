package com.example

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SurfaceTexture
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.text.InputType
import android.text.TextPaint
import android.text.TextUtils
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewOutlineProvider
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

// ============================================================================
// 1. PREFERENCES, CLIPBOARD STORE & IME STATUS
// ============================================================================

data class KeyboardSettings(
  val hapticEnabled: Boolean = true,
  val autoCapEnabled: Boolean = true,
  val doubleSpacePeriod: Boolean = true,
  val soundEnabled: Boolean = true,
  val soundStyle: Int = 0,
  val themeId: Int = 0,
  val fontId: Int = 0,
  val customBgType: Int = 0,
  val customBgVersion: Long = 0L,
  val customBgDim: Int = 35,
  val videoSoundEnabled: Boolean = true,
  val videoVolume: Int = 65,
  val bgOffsetX: Float = 0f,
  val bgOffsetY: Float = 0f,
  val bgScale: Float = 1f,
  val petId: Int = 0,
)

data class KeyboardThemeColors(
  val bg: Int,
  val key: Int,
  val numKey: Int,
  val modKey: Int,
  val accent: Int,
  val onAccent: Int,
  val pressed: Int,
  val onPressed: Int,
  val text: Int,
  val modText: Int,
  val muted: Int,
  val pill: Int,
  val keyShadow: Int,
  val keyBorder: Int,
  val isDarkSurface: Boolean,
  val animColors: IntArray = intArrayOf(),
)

data class KeyboardThemePreset(
  val id: Int,
  val nameRes: Int,
  val isAnimated: Boolean = false,
)

data class KeyboardFontPreset(
  val id: Int,
  val nameRes: Int,
  val descRes: Int,
)

object KeyboardFonts {
  const val FONT_STAR_SANS = 0
  const val FONT_ROUNDED = 1
  const val FONT_MONO = 2
  const val FONT_GEOMETRIC = 3
  const val FONT_SERIF = 4
  const val FONT_SCRIPT = 5

  val presets = listOf(
    KeyboardFontPreset(FONT_STAR_SANS, R.string.font_star_sans, R.string.font_star_sans_desc),
    KeyboardFontPreset(FONT_ROUNDED, R.string.font_rounded, R.string.font_rounded_desc),
    KeyboardFontPreset(FONT_MONO, R.string.font_mono, R.string.font_mono_desc),
    KeyboardFontPreset(FONT_GEOMETRIC, R.string.font_geometric, R.string.font_geometric_desc),
    KeyboardFontPreset(FONT_SERIF, R.string.font_serif, R.string.font_serif_desc),
    KeyboardFontPreset(FONT_SCRIPT, R.string.font_script, R.string.font_script_desc),
  )

  fun resolveTypeface(ctx: Context, fontId: Int): Typeface {
    val resId = when (fontId.coerceIn(0, presets.lastIndex)) {
      FONT_ROUNDED -> R.font.fredoka
      FONT_MONO -> R.font.jetbrains_mono
      FONT_GEOMETRIC -> R.font.space_grotesk
      FONT_SERIF -> R.font.playfair_display
      FONT_SCRIPT -> R.font.pacifico
      else -> R.font.be_vietnam_pro
    }
    return runCatching { ResourcesCompat.getFont(ctx, resId) }.getOrNull() ?: when (fontId) {
      FONT_MONO -> Typeface.MONOSPACE
      FONT_SERIF -> Typeface.SERIF
      FONT_SCRIPT -> Typeface.create("cursive", Typeface.NORMAL)
      else -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
  }

  fun resolveComposeFamily(fontId: Int): FontFamily = when (fontId.coerceIn(0, presets.lastIndex)) {
    FONT_ROUNDED -> FontFamily(Font(R.font.fredoka, FontWeight.Normal))
    FONT_MONO -> FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
    FONT_GEOMETRIC -> FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
    FONT_SERIF -> FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
    FONT_SCRIPT -> FontFamily(Font(R.font.pacifico, FontWeight.Normal))
    else -> FontFamily(Font(R.font.be_vietnam_pro, FontWeight.Normal))
  }
}

object KeyboardThemes {
  const val THEME_DYNAMIC = 0
  const val THEME_STARLIGHT = 1
  const val THEME_AMOLED = 2
  const val THEME_EMERALD = 3
  const val THEME_CORAL = 4
  const val THEME_VIOLET = 5
  const val THEME_AURORA_WAVE = 6
  const val THEME_STARFIELD = 7
  const val THEME_NEON_PULSE = 8
  const val THEME_SUNSET_GLOW = 9

  val presets = listOf(
    KeyboardThemePreset(THEME_DYNAMIC, R.string.theme_dynamic),
    KeyboardThemePreset(THEME_STARLIGHT, R.string.theme_starlight),
    KeyboardThemePreset(THEME_AMOLED, R.string.theme_amoled),
    KeyboardThemePreset(THEME_EMERALD, R.string.theme_emerald),
    KeyboardThemePreset(THEME_CORAL, R.string.theme_coral),
    KeyboardThemePreset(THEME_VIOLET, R.string.theme_violet),
    KeyboardThemePreset(THEME_AURORA_WAVE, R.string.theme_aurora_wave, isAnimated = true),
    KeyboardThemePreset(THEME_STARFIELD, R.string.theme_starfield, isAnimated = true),
    KeyboardThemePreset(THEME_NEON_PULSE, R.string.theme_neon_pulse, isAnimated = true),
    KeyboardThemePreset(THEME_SUNSET_GLOW, R.string.theme_sunset_glow, isAnimated = true),
  )

  fun isAnimated(themeId: Int): Boolean = presets.getOrNull(themeId)?.isAnimated == true

  fun withAlpha(argb: Int, alpha: Int): Int =
    (argb and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)

  fun resolve(context: Context, themeId: Int, systemDark: Boolean? = null): KeyboardThemeColors {
    val dark = systemDark
      ?: ((context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
    return when (themeId.coerceIn(0, presets.lastIndex)) {
      THEME_DYNAMIC -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        KeyboardThemeColors(
          bg = context.getColor(if (dark) android.R.color.system_neutral1_900 else android.R.color.system_neutral1_100),
          key = context.getColor(if (dark) android.R.color.system_neutral1_700 else android.R.color.system_neutral1_0),
          numKey = context.getColor(if (dark) android.R.color.system_neutral1_800 else android.R.color.system_neutral1_50),
          modKey = context.getColor(if (dark) android.R.color.system_neutral2_800 else android.R.color.system_neutral2_200),
          accent = context.getColor(if (dark) android.R.color.system_accent1_200 else android.R.color.system_accent1_600),
          onAccent = context.getColor(if (dark) android.R.color.system_accent1_900 else android.R.color.system_neutral1_0),
          pressed = context.getColor(if (dark) android.R.color.system_accent1_700 else android.R.color.system_accent1_100),
          onPressed = context.getColor(if (dark) android.R.color.system_accent1_100 else android.R.color.system_accent1_900),
          text = context.getColor(if (dark) android.R.color.system_neutral1_50 else android.R.color.system_neutral1_900),
          modText = context.getColor(if (dark) android.R.color.system_neutral2_100 else android.R.color.system_neutral2_800),
          muted = context.getColor(if (dark) android.R.color.system_neutral2_300 else android.R.color.system_neutral2_600),
          pill = context.getColor(if (dark) android.R.color.system_neutral1_800 else android.R.color.system_neutral1_200),
          keyShadow = if (dark) 0x66000000 else 0x26000000,
          keyBorder = if (dark) 0x1EFFFFFF else 0x16000000,
          isDarkSurface = dark,
        )
      } else {
        starlightColors(dark)
      }
      THEME_STARLIGHT -> starlightColors(dark)
      THEME_AMOLED -> KeyboardThemeColors(
        bg = 0xFF000000.toInt(),
        key = 0xFF1A1E26.toInt(),
        numKey = 0xFF11141B.toInt(),
        modKey = 0xFF232C3D.toInt(),
        accent = 0xFF7CC0FF.toInt(),
        onAccent = 0xFF002D54.toInt(),
        pressed = 0xFF1A4E80.toInt(),
        onPressed = 0xFFE3F1FF.toInt(),
        text = 0xFFF2F5FA.toInt(),
        modText = 0xFFD0E3FF.toInt(),
        muted = 0xFF9AA7BD.toInt(),
        pill = 0xFF141820.toInt(),
        keyShadow = 0x80000000.toInt(),
        keyBorder = 0x28FFFFFF,
        isDarkSurface = true,
      )
      THEME_EMERALD -> if (dark) KeyboardThemeColors(
        bg = 0xFF101915.toInt(),
        key = 0xFF21312A.toInt(),
        numKey = 0xFF18241F.toInt(),
        modKey = 0xFF243D32.toInt(),
        accent = 0xFF74E3A8.toInt(),
        onAccent = 0xFF00391F.toInt(),
        pressed = 0xFF115737.toInt(),
        onPressed = 0xFFD1FFE4.toInt(),
        text = 0xFFE8F5EE.toInt(),
        modText = 0xFFBEEBD2.toInt(),
        muted = 0xFF94B5A3.toInt(),
        pill = 0xFF1A2822.toInt(),
        keyShadow = 0x66000000,
        keyBorder = 0x22FFFFFF,
        isDarkSurface = true,
      ) else KeyboardThemeColors(
        bg = 0xFFE6F1EB.toInt(),
        key = 0xFFFFFFFF.toInt(),
        numKey = 0xFFF3FAF6.toInt(),
        modKey = 0xFFCCE4D7.toInt(),
        accent = 0xFF146C43.toInt(),
        onAccent = 0xFFFFFFFF.toInt(),
        pressed = 0xFFB8EBD0.toInt(),
        onPressed = 0xFF073821.toInt(),
        text = 0xFF102218.toInt(),
        modText = 0xFF113825.toInt(),
        muted = 0xFF4B6B5A.toInt(),
        pill = 0xFFD5E8DD.toInt(),
        keyShadow = 0x24000000,
        keyBorder = 0x16000000,
        isDarkSurface = false,
      )
      THEME_CORAL -> if (dark) KeyboardThemeColors(
        bg = 0xFF1E1417.toInt(),
        key = 0xFF342329.toInt(),
        numKey = 0xFF281B1F.toInt(),
        modKey = 0xFF462B34.toInt(),
        accent = 0xFFFF98AC.toInt(),
        onAccent = 0xFF560A21.toInt(),
        pressed = 0xFF7D243C.toInt(),
        onPressed = 0xFFFFDCE3.toInt(),
        text = 0xFFFBEEF1.toInt(),
        modText = 0xFFFFD1DA.toInt(),
        muted = 0xFFC59EA7.toInt(),
        pill = 0xFF2D1E23.toInt(),
        keyShadow = 0x66000000,
        keyBorder = 0x22FFFFFF,
        isDarkSurface = true,
      ) else KeyboardThemeColors(
        bg = 0xFFF7E9EC.toInt(),
        key = 0xFFFFFFFF.toInt(),
        numKey = 0xFFFFF5F7.toInt(),
        modKey = 0xFFF0D0D7.toInt(),
        accent = 0xFFC23B58.toInt(),
        onAccent = 0xFFFFFFFF.toInt(),
        pressed = 0xFFFFCED8.toInt(),
        onPressed = 0xFF540D20.toInt(),
        text = 0xFF281318.toInt(),
        modText = 0xFF471B25.toInt(),
        muted = 0xFF78515B.toInt(),
        pill = 0xFFEDD6DC.toInt(),
        keyShadow = 0x24000000,
        keyBorder = 0x16000000,
        isDarkSurface = false,
      )
      THEME_VIOLET -> if (dark) KeyboardThemeColors(
        bg = 0xFF171421.toInt(),
        key = 0xFF2A243B.toInt(),
        numKey = 0xFF201B2E.toInt(),
        modKey = 0xFF372F52.toInt(),
        accent = 0xFFCBB5FF.toInt(),
        onAccent = 0xFF2E1266.toInt(),
        pressed = 0xFF4D338A.toInt(),
        onPressed = 0xFFEFE6FF.toInt(),
        text = 0xFFF1ECFA.toInt(),
        modText = 0xFFE0D4FF.toInt(),
        muted = 0xFFAAA0C7.toInt(),
        pill = 0xFF241F33.toInt(),
        keyShadow = 0x66000000,
        keyBorder = 0x22FFFFFF,
        isDarkSurface = true,
      ) else KeyboardThemeColors(
        bg = 0xFFEDE8F7.toInt(),
        key = 0xFFFFFFFF.toInt(),
        numKey = 0xFFF7F4FD.toInt(),
        modKey = 0xFFDBD2F2.toInt(),
        accent = 0xFF6A42C2.toInt(),
        onAccent = 0xFFFFFFFF.toInt(),
        pressed = 0xFFD9C9FF.toInt(),
        onPressed = 0xFF280D5C.toInt(),
        text = 0xFF1D152E.toInt(),
        modText = 0xFF2E1F4D.toInt(),
        muted = 0xFF5D517A.toInt(),
        pill = 0xFFE1DAF2.toInt(),
        keyShadow = 0x24000000,
        keyBorder = 0x16000000,
        isDarkSurface = false,
      )
      THEME_AURORA_WAVE -> KeyboardThemeColors(
        bg = 0xFF071620.toInt(),
        key = 0xCC132838.toInt(),
        numKey = 0xC20E1F2D.toInt(),
        modKey = 0xCC19364B.toInt(),
        accent = 0xFF3EF0B8.toInt(),
        onAccent = 0xFF002B1F.toInt(),
        pressed = 0xE6146F61.toInt(),
        onPressed = 0xFFE5FFF6.toInt(),
        text = 0xFFECFDF9.toInt(),
        modText = 0xFFAEF7E6.toInt(),
        muted = 0xFF8EC5D6.toInt(),
        pill = 0xCC0D2332.toInt(),
        keyShadow = 0x66000000,
        keyBorder = 0x336DF7D8,
        isDarkSurface = true,
        animColors = intArrayOf(0xFF06131D.toInt(), 0xFF0E4D5C.toInt(), 0xFF1B8A7A.toInt(), 0xFF38479E.toInt()),
      )
      THEME_STARFIELD -> KeyboardThemeColors(
        bg = 0xFF0A0D1D.toInt(),
        key = 0xCC161C36.toInt(),
        numKey = 0xC210152B.toInt(),
        modKey = 0xCC21284B.toInt(),
        accent = 0xFFFFD54F.toInt(),
        onAccent = 0xFF2C1E00.toInt(),
        pressed = 0xE66B4F00.toInt(),
        onPressed = 0xFFFFF3C4.toInt(),
        text = 0xFFF9F4E8.toInt(),
        modText = 0xFFFFE599.toInt(),
        muted = 0xFFAAB4D6.toInt(),
        pill = 0xCC131932.toInt(),
        keyShadow = 0x66000000,
        keyBorder = 0x33FFD54F,
        isDarkSurface = true,
        animColors = intArrayOf(0xFF070A18.toInt(), 0xFF141B3A.toInt(), 0xFF241E4E.toInt(), 0xFF0D142C.toInt()),
      )
      THEME_NEON_PULSE -> KeyboardThemeColors(
        bg = 0xFF150E24.toInt(),
        key = 0xCC22163B.toInt(),
        numKey = 0xC219102E.toInt(),
        modKey = 0xCC311E54.toInt(),
        accent = 0xFFFF59B4.toInt(),
        onAccent = 0xFF3A0020.toInt(),
        pressed = 0xE67A196A.toInt(),
        onPressed = 0xFFFFE0F1.toInt(),
        text = 0xFFFBF0FF.toInt(),
        modText = 0xFFFFB8E2.toInt(),
        muted = 0xFF7BE8FF.toInt(),
        pill = 0xCC24153D.toInt(),
        keyShadow = 0x66000000,
        keyBorder = 0x38FF59B4,
        isDarkSurface = true,
        animColors = intArrayOf(0xFF130B24.toInt(), 0xFF541675.toInt(), 0xFFB01E76.toInt(), 0xFF144E8C.toInt()),
      )
      else -> KeyboardThemeColors(
        bg = 0xFF1E1019.toInt(),
        key = 0xCC2E1926.toInt(),
        numKey = 0xC224131E.toInt(),
        modKey = 0xCC412232.toInt(),
        accent = 0xFFFFB259.toInt(),
        onAccent = 0xFF3A1A00.toInt(),
        pressed = 0xE68A3528.toInt(),
        onPressed = 0xFFFFEAD4.toInt(),
        text = 0xFFFFF2EC.toInt(),
        modText = 0xFFFFCFA8.toInt(),
        muted = 0xFFD99AA6.toInt(),
        pill = 0xCC291622.toInt(),
        keyShadow = 0x66000000,
        keyBorder = 0x33FFB259,
        isDarkSurface = true,
        animColors = intArrayOf(0xFF211022.toInt(), 0xFF6E213C.toInt(), 0xFFC2463A.toInt(), 0xFFD97D2E.toInt()),
      )
    }
  }

  private fun starlightColors(dark: Boolean): KeyboardThemeColors = if (dark) KeyboardThemeColors(
    bg = 0xFF131926.toInt(),
    key = 0xFF242E42.toInt(),
    numKey = 0xFF1B2333.toInt(),
    modKey = 0xFF2D3C59.toInt(),
    accent = 0xFF8BB8FF.toInt(),
    onAccent = 0xFF002B5C.toInt(),
    pressed = 0xFF194B8A.toInt(),
    onPressed = 0xFFDDEAFF.toInt(),
    text = 0xFFEDF2FC.toInt(),
    modText = 0xFFD1E2FF.toInt(),
    muted = 0xFF9EB0CC.toInt(),
    pill = 0xFF1D2638.toInt(),
    keyShadow = 0x66000000,
    keyBorder = 0x22FFFFFF,
    isDarkSurface = true,
  ) else KeyboardThemeColors(
    bg = 0xFFE6ECF7.toInt(),
    key = 0xFFFFFFFF.toInt(),
    numKey = 0xFFF4F7FD.toInt(),
    modKey = 0xFFD2DFF2.toInt(),
    accent = 0xFF1D5BA6.toInt(),
    onAccent = 0xFFFFFFFF.toInt(),
    pressed = 0xFFCFE0FF.toInt(),
    onPressed = 0xFF002352.toInt(),
    text = 0xFF141B29.toInt(),
    modText = 0xFF132645.toInt(),
    muted = 0xFF4F5E78.toInt(),
    pill = 0xFFD8E1F0.toInt(),
    keyShadow = 0x26000000,
    keyBorder = 0x16000000,
    isDarkSurface = false,
  )
}

object KeyboardPrefs {
  private const val PREFS = "starkeyboard_prefs"
  private const val CLIP_KEY = "clipboard_history_v1"
  private const val SEP = "\u001E"

  const val CUSTOM_BG_NONE = 0
  const val CUSTOM_BG_IMAGE = 1
  const val CUSTOM_BG_VIDEO = 2

  fun customImageFile(ctx: Context): File = File(ctx.filesDir, "star_custom_bg.jpg")
  fun customVideoFile(ctx: Context): File = File(ctx.filesDir, "star_custom_bg.mp4")
  fun customThumbFile(ctx: Context): File = File(ctx.filesDir, "star_custom_thumb.jpg")

  fun prefs(ctx: Context): SharedPreferences = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

  fun read(ctx: Context): KeyboardSettings = prefs(ctx).let {
    KeyboardSettings(
      hapticEnabled = it.getBoolean("haptic", true),
      autoCapEnabled = it.getBoolean("autocap", true),
      doubleSpacePeriod = it.getBoolean("doublespace", true),
      soundEnabled = it.getBoolean("sound_enabled", true),
      soundStyle = it.getInt("sound_style", 0).coerceIn(0, 3),
      themeId = it.getInt("keyboard_theme", 0).coerceIn(0, KeyboardThemes.presets.lastIndex),
      fontId = it.getInt("keyboard_font", 0).coerceIn(0, KeyboardFonts.presets.lastIndex),
      customBgType = it.getInt("custom_bg_type", CUSTOM_BG_NONE).coerceIn(0, CUSTOM_BG_VIDEO),
      customBgVersion = it.getLong("custom_bg_version", 0L),
      customBgDim = it.getInt("custom_bg_dim", 35).coerceIn(0, 75),
      videoSoundEnabled = it.getBoolean("video_sound_enabled", true),
      videoVolume = it.getInt("video_volume", 65).coerceIn(0, 100),
      bgOffsetX = it.getFloat("bg_offset_x", 0f).coerceIn(-1f, 1f),
      bgOffsetY = it.getFloat("bg_offset_y", 0f).coerceIn(-1f, 1f),
      bgScale = it.getFloat("bg_scale", 1f).coerceIn(1f, 2.5f),
      petId = it.getInt("keyboard_pet", 0).coerceIn(0, KeyboardPets.presets.lastIndex),
    )
  }

  fun update(ctx: Context, s: KeyboardSettings) {
    prefs(ctx).edit()
      .putBoolean("haptic", s.hapticEnabled)
      .putBoolean("autocap", s.autoCapEnabled)
      .putBoolean("doublespace", s.doubleSpacePeriod)
      .putBoolean("sound_enabled", s.soundEnabled)
      .putInt("sound_style", s.soundStyle.coerceIn(0, 3))
      .putInt("keyboard_theme", s.themeId.coerceIn(0, KeyboardThemes.presets.lastIndex))
      .putInt("keyboard_font", s.fontId.coerceIn(0, KeyboardFonts.presets.lastIndex))
      .putInt("custom_bg_type", s.customBgType.coerceIn(0, CUSTOM_BG_VIDEO))
      .putLong("custom_bg_version", s.customBgVersion)
      .putInt("custom_bg_dim", s.customBgDim.coerceIn(0, 75))
      .putBoolean("video_sound_enabled", s.videoSoundEnabled)
      .putInt("video_volume", s.videoVolume.coerceIn(0, 100))
      .putFloat("bg_offset_x", s.bgOffsetX.coerceIn(-1f, 1f))
      .putFloat("bg_offset_y", s.bgOffsetY.coerceIn(-1f, 1f))
      .putFloat("bg_scale", s.bgScale.coerceIn(1f, 2.5f))
      .putInt("keyboard_pet", s.petId.coerceIn(0, KeyboardPets.presets.lastIndex))
      .apply()
  }

  fun readClips(ctx: Context): List<String> {
    val raw = prefs(ctx).getString(CLIP_KEY, "") ?: ""
    if (raw.isEmpty()) return emptyList()
    return raw.split(SEP).filter { it.isNotEmpty() }
  }

  fun saveClips(ctx: Context, clips: List<String>) {
    prefs(ctx).edit().putString(CLIP_KEY, clips.take(16).joinToString(SEP)).apply()
  }
}

object KeyboardMediaHelper {
  private const val MAX_IMAGE_DIM = 1280
  private const val MAX_VIDEO_BYTES = 48L * 1024L * 1024L

  suspend fun importPhoto(ctx: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
    runCatching {
      val bmp: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val src = ImageDecoder.createSource(ctx.contentResolver, uri)
        ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
          decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
          val w = info.size.width.coerceAtLeast(1)
          val h = info.size.height.coerceAtLeast(1)
          val maxSide = max(w, h)
          if (maxSide > MAX_IMAGE_DIM) {
            val scale = MAX_IMAGE_DIM.toFloat() / maxSide
            decoder.setTargetSize((w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1))
          }
        }
      } else {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > MAX_IMAGE_DIM || bounds.outHeight / sample > MAX_IMAGE_DIM) {
          sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
          ?: return@withContext false
      }
      val out = KeyboardPrefs.customImageFile(ctx)
      val tmp = File(ctx.filesDir, "star_custom_bg.tmp")
      FileOutputStream(tmp).use { fos ->
        bmp.compress(Bitmap.CompressFormat.JPEG, 88, fos)
      }
      bmp.recycle()
      if (out.exists()) out.delete()
      tmp.renameTo(out)
      KeyboardPrefs.customVideoFile(ctx).delete()
      KeyboardPrefs.customThumbFile(ctx).delete()
      out.exists() && out.length() > 0L
    }.getOrDefault(false)
  }

  suspend fun importVideo(ctx: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
    runCatching {
      val tmp = File(ctx.filesDir, "star_custom_vid.tmp")
      var totalBytes = 0L
      val copied = ctx.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(tmp).use { output ->
          val buf = ByteArray(16384)
          while (true) {
            val n = input.read(buf)
            if (n <= 0) break
            totalBytes += n
            if (totalBytes > MAX_VIDEO_BYTES) {
              tmp.delete()
              return@withContext false
            }
            output.write(buf, 0, n)
          }
        }
        totalBytes > 0L
      } ?: false
      if (!copied) {
        tmp.delete()
        return@withContext false
      }

      val vidOut = KeyboardPrefs.customVideoFile(ctx)
      if (vidOut.exists()) vidOut.delete()
      tmp.renameTo(vidOut)

      val retriever = MediaMetadataRetriever()
      val thumbBmp = try {
        retriever.setDataSource(vidOut.absolutePath)
        retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
          ?: retriever.frameAtTime
      } finally {
        runCatching { retriever.release() }
      }
      if (thumbBmp == null) {
        vidOut.delete()
        return@withContext false
      }
      val thumbOut = KeyboardPrefs.customThumbFile(ctx)
      val scaled = scaleDown(thumbBmp, 960)
      FileOutputStream(thumbOut).use { fos ->
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, fos)
      }
      if (scaled !== thumbBmp) scaled.recycle()
      thumbBmp.recycle()
      KeyboardPrefs.customImageFile(ctx).delete()
      true
    }.getOrDefault(false)
  }

  fun clearCustomMedia(ctx: Context) {
    KeyboardPrefs.customImageFile(ctx).delete()
    KeyboardPrefs.customVideoFile(ctx).delete()
    KeyboardPrefs.customThumbFile(ctx).delete()
  }

  suspend fun loadPreviewBitmap(ctx: Context, customBgType: Int): Bitmap? = withContext(Dispatchers.IO) {
    val file = when (customBgType) {
      KeyboardPrefs.CUSTOM_BG_IMAGE -> KeyboardPrefs.customImageFile(ctx)
      KeyboardPrefs.CUSTOM_BG_VIDEO -> KeyboardPrefs.customThumbFile(ctx)
      else -> return@withContext null
    }
    if (!file.exists()) return@withContext null
    runCatching {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(file.absolutePath, bounds)
      var sample = 1
      while (bounds.outWidth / sample > 960 || bounds.outHeight / sample > 960) sample *= 2
      BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
    }.getOrNull()
  }

  private fun scaleDown(bmp: Bitmap, maxDim: Int): Bitmap {
    val maxSide = max(bmp.width, bmp.height)
    if (maxSide <= maxDim) return bmp
    val s = maxDim.toFloat() / maxSide
    return Bitmap.createScaledBitmap(bmp, (bmp.width * s).toInt().coerceAtLeast(1), (bmp.height * s).toInt().coerceAtLeast(1), true)
  }
}

class KeySoundPlayer(context: Context) {
  companion object {
    const val STYLE_SYSTEM = 0
    const val STYLE_MECHANICAL = 1
    const val STYLE_POP = 2
    const val STYLE_TYPEWRITER = 3

    const val ROLE_KEY = 0
    const val ROLE_SPACE = 1
    const val ROLE_DELETE = 2
    const val ROLE_ENTER = 3
    private const val SAMPLE_RATE = 22050
    private const val SAMPLE_COUNT = 441 // 20 ms
  }

  private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
  private val audioThread = HandlerThread("StarKeySound").apply { start() }
  private val audioHandler = Handler(audioThread.looper)
  private var loadedStyle = -1
  private val roleTracks = arrayOfNulls<Array<AudioTrack?>>(4)
  private val slotCursor = IntArray(4)

  fun play(role: Int, style: Int, preview: Boolean = false) {
    val safeStyle = style.coerceIn(0, 3)
    val safeRole = role.coerceIn(0, 3)
    if (!preview && audioManager?.ringerMode == AudioManager.RINGER_MODE_SILENT) return
    if (safeStyle == STYLE_SYSTEM) {
      val fx = when (safeRole) {
        ROLE_SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
        ROLE_DELETE -> AudioManager.FX_KEYPRESS_DELETE
        ROLE_ENTER -> AudioManager.FX_KEYPRESS_RETURN
        else -> AudioManager.FX_KEYPRESS_STANDARD
      }
      runCatching { audioManager?.playSoundEffect(fx, if (preview) 0.7f else -1f) }
      return
    }
    audioHandler.post { playSynthesized(safeStyle, safeRole) }
  }

  private fun playSynthesized(style: Int, role: Int) {
    runCatching {
      if (loadedStyle != style) {
        releaseTracks()
        loadedStyle = style
        for (r in 0..3) {
          val pcm = buildPcm(style, r)
          val slots = if (r == ROLE_KEY) 3 else 1
          roleTracks[r] = Array(slots) { createStaticTrack(pcm) }
          slotCursor[r] = 0
        }
      }
      val pool = roleTracks[role] ?: return
      val idx = slotCursor[role] % pool.size
      slotCursor[role] = (idx + 1) % pool.size
      val track = pool[idx] ?: return
      if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
        track.stop()
      }
      track.reloadStaticData()
      track.play()
    }
  }

  private fun createStaticTrack(pcm: ShortArray): AudioTrack {
    val attrs = AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .build()
    val format = AudioFormat.Builder()
      .setSampleRate(SAMPLE_RATE)
      .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
      .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
      .build()
    return AudioTrack.Builder()
      .setAudioAttributes(attrs)
      .setAudioFormat(format)
      .setBufferSizeInBytes(pcm.size * 2)
      .setTransferMode(AudioTrack.MODE_STATIC)
      .build()
      .apply { write(pcm, 0, pcm.size) }
  }

  private fun buildPcm(style: Int, role: Int): ShortArray {
    val out = ShortArray(SAMPLE_COUNT)
    var phase = 0.0
    var phase2 = 0.0
    var seed = 1337 + style * 31 + role * 17
    for (i in 0 until SAMPLE_COUNT) {
      val t = i.toDouble() / SAMPLE_RATE
      seed = (seed * 1103515245 + 12345) and 0x7fffffff
      val noise = (seed / 1073741824.0) - 1.0
      val sample = when (style) {
        STYLE_MECHANICAL -> {
          val clickFreq = when (role) { ROLE_SPACE -> 1150.0; ROLE_DELETE -> 2150.0; ROLE_ENTER -> 1500.0; else -> 1780.0 }
          val bodyFreq = when (role) { ROLE_SPACE -> 180.0; ROLE_DELETE -> 320.0; ROLE_ENTER -> 210.0; else -> 255.0 }
          phase += 2.0 * PI * clickFreq / SAMPLE_RATE
          phase2 += 2.0 * PI * bodyFreq / SAMPLE_RATE
          val env1 = exp(-t * 420.0)
          val env2 = exp(-t * 170.0)
          (sin(phase) * env1 * 0.55 + sin(phase2) * env2 * 0.45 + noise * exp(-t * 650.0) * 0.35) * 0.48
        }
        STYLE_POP -> {
          val fStart = when (role) { ROLE_SPACE -> 440.0; ROLE_DELETE -> 760.0; ROLE_ENTER -> 540.0; else -> 640.0 }
          val fEnd = fStart * 0.52
          val freq = fStart + (fEnd - fStart) * (i.toDouble() / SAMPLE_COUNT)
          phase += 2.0 * PI * freq / SAMPLE_RATE
          val env = sin(PI * (i.toDouble() / SAMPLE_COUNT)) * exp(-t * 110.0)
          sin(phase) * env * 0.52
        }
        else -> {
          val f1 = when (role) { ROLE_SPACE -> 980.0; ROLE_DELETE -> 2400.0; ROLE_ENTER -> 1320.0; else -> 2050.0 }
          val f2 = f1 * 1.48
          phase += 2.0 * PI * f1 / SAMPLE_RATE
          phase2 += 2.0 * PI * f2 / SAMPLE_RATE
          val env = exp(-t * 280.0)
          (sin(phase) * 0.45 + sin(phase2) * 0.25 + noise * exp(-t * 500.0) * 0.42) * env * 0.5
        }
      }
      out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun releaseTracks() {
    for (r in roleTracks.indices) {
      roleTracks[r]?.forEach { t -> runCatching { t?.release() } }
      roleTracks[r] = null
    }
    loadedStyle = -1
  }

  fun release() {
    audioHandler.post {
      releaseTracks()
      audioThread.quitSafely()
    }
  }
}

data class ImeStatus(val isEnabled: Boolean, val isSelected: Boolean)

fun queryImeStatus(ctx: Context): ImeStatus {
  val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
  val comp = ComponentName(ctx, StarKeyboardService::class.java)
  val enabled = imm.enabledInputMethodList.any {
    it.component == comp || (it.packageName == ctx.packageName && it.serviceName == StarKeyboardService::class.java.name)
  }
  val def = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
  return ImeStatus(enabled, def == comp.flattenToShortString() || def == comp.flattenToString() || def.startsWith("${ctx.packageName}/"))
}

// ============================================================================
// 2. FAST ZERO-LAG INPUT METHOD SERVICE (StarKeyboardService)
// ============================================================================

class StarKeyboardContainer(context: Context) : FrameLayout(context) {
  val videoView = TextureView(context).apply {
    visibility = View.GONE
  }
  val keyboardView = KeyboardCanvasView(context)

  private val topCornerPx = 20f * resources.displayMetrics.density
  private var mediaPlayer: MediaPlayer? = null
  private var surface: Surface? = null
  private var currentVideoVersion = -1L
  private var wantVideo = false
  private var videoSoundEnabled = true
  private var videoVolume = 65
  private var videoW = 0
  private var videoH = 0
  private var bgOffsetX = 0f
  private var bgOffsetY = 0f
  private var bgScale = 1f
  private val cropMatrix = Matrix()

  init {
    clipToOutline = true
    outlineProvider = object : ViewOutlineProvider() {
      override fun getOutline(view: View, outline: Outline) {
        val r = topCornerPx
        outline.setRoundRect(0, 0, view.width, view.height + r.toInt(), r)
      }
    }
    addView(videoView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    addView(keyboardView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    videoView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
      override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
        surface?.release()
        surface = Surface(st)
        if (wantVideo) prepareAndStartVideo(forceReload = true)
      }

      override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {
        applyVideoCrop()
      }

      override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
        releasePlayer()
        surface?.release()
        surface = null
        return true
      }

      override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
    }
  }

  override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
    measureChildWithMargins(keyboardView, widthMeasureSpec, 0, heightMeasureSpec, 0)
    val w = keyboardView.measuredWidth
    val h = keyboardView.measuredHeight
    if (videoView.visibility != View.GONE) {
      videoView.measure(
        MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY),
      )
    }
    setMeasuredDimension(
      resolveSize(w, widthMeasureSpec),
      resolveSize(h, heightMeasureSpec),
    )
  }

  override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
    super.onLayout(changed, left, top, right, bottom)
    if (wantVideo && videoView.visibility == View.VISIBLE) {
      applyVideoCrop()
    }
  }

  private fun currentVideoGain(): Float =
    if (videoSoundEnabled) (videoVolume.coerceIn(0, 100) / 100f) else 0f

  fun syncSettings(s: KeyboardSettings) {
    keyboardView.hapticEnabled = s.hapticEnabled
    keyboardView.soundEnabled = s.soundEnabled
    keyboardView.soundStyle = s.soundStyle
    keyboardView.setFont(s.fontId)
    keyboardView.setTheme(s.themeId)
    keyboardView.setPet(s.petId)
    keyboardView.setCustomMedia(s.customBgType, s.customBgVersion, s.customBgDim, s.bgOffsetX, s.bgOffsetY, s.bgScale)
    videoSoundEnabled = s.videoSoundEnabled
    videoVolume = s.videoVolume
    val transformChanged = bgOffsetX != s.bgOffsetX || bgOffsetY != s.bgOffsetY || bgScale != s.bgScale
    bgOffsetX = s.bgOffsetX
    bgOffsetY = s.bgOffsetY
    bgScale = s.bgScale

    val vidFile = KeyboardPrefs.customVideoFile(context)
    if (s.customBgType == KeyboardPrefs.CUSTOM_BG_VIDEO && vidFile.exists()) {
      wantVideo = true
      setBackgroundColor(0xFF0B0E18.toInt())
      if (videoView.visibility != View.VISIBLE) {
        videoView.visibility = View.VISIBLE
        requestLayout()
      }
      val reload = currentVideoVersion != s.customBgVersion || mediaPlayer == null
      currentVideoVersion = s.customBgVersion
      if (transformChanged) {
        applyVideoCrop()
      }
      if (surface != null) {
        if (reload) {
          prepareAndStartVideo(forceReload = true)
        } else {
          val gain = currentVideoGain()
          runCatching { mediaPlayer?.setVolume(gain, gain) }
          resumeVideo()
        }
      }
    } else {
      wantVideo = false
      currentVideoVersion = -1L
      setBackgroundColor(0x00000000)
      if (videoView.visibility != View.GONE) {
        videoView.visibility = View.GONE
        requestLayout()
      }
      releasePlayer()
    }
  }

  private fun prepareAndStartVideo(forceReload: Boolean) {
    val sf = surface ?: return
    val file = KeyboardPrefs.customVideoFile(context)
    if (!file.exists()) return
    if (!forceReload && mediaPlayer != null) {
      val gain = currentVideoGain()
      runCatching { mediaPlayer?.setVolume(gain, gain) }
      resumeVideo()
      return
    }
    releasePlayer()
    runCatching {
      val mp = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
            .build(),
        )
        setDataSource(file.absolutePath)
        setSurface(sf)
        isLooping = true
        val initialGain = currentVideoGain()
        setVolume(initialGain, initialGain)
        setOnVideoSizeChangedListener { _, vw, vh ->
          videoW = vw
          videoH = vh
          applyVideoCrop()
        }
        setOnPreparedListener { player ->
          if (wantVideo) {
            val gain = currentVideoGain()
            runCatching { player.setVolume(gain, gain) }
            applyVideoCrop()
            runCatching { player.start() }
          }
        }
        setOnErrorListener { _, _, _ ->
          releasePlayer()
          true
        }
        prepareAsync()
      }
      mediaPlayer = mp
    }.onFailure {
      releasePlayer()
    }
  }

  private fun applyVideoCrop() {
    val vw = videoW
    val vh = videoH
    val tw = videoView.width
    val th = videoView.height
    if (vw <= 0 || vh <= 0 || tw <= 0 || th <= 0) return
    MediaCropMath.applyTextureTransform(
      cropMatrix,
      vw.toFloat(),
      vh.toFloat(),
      tw.toFloat(),
      th.toFloat(),
      bgOffsetX,
      bgOffsetY,
      bgScale,
    )
    videoView.setTransform(cropMatrix)
  }

  fun resumeVideo() {
    if (!wantVideo) return
    val mp = mediaPlayer
    if (mp != null) {
      runCatching { if (!mp.isPlaying) mp.start() }
    } else if (surface != null) {
      prepareAndStartVideo(forceReload = true)
    }
  }

  fun pauseVideo() {
    runCatching {
      if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
    }
  }

  private fun releasePlayer() {
    runCatching { mediaPlayer?.stop() }
    runCatching { mediaPlayer?.release() }
    mediaPlayer = null
  }

  fun releaseAll() {
    wantVideo = false
    releasePlayer()
    surface?.release()
    surface = null
    keyboardView.releaseAudio()
  }
}

class StarKeyboardService : InputMethodService() {
  private lateinit var containerView: StarKeyboardContainer
  private val keyboardView: KeyboardCanvasView get() = containerView.keyboardView
  private lateinit var clipboardManager: ClipboardManager
  private var settings = KeyboardSettings()
  private var clips = mutableListOf<String>()
  private var isSensitive = false
  private var imeAction = EditorInfo.IME_ACTION_NONE
  private var lastSpaceMs = 0L

  private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
    settings = KeyboardPrefs.read(this)
    if (::containerView.isInitialized) {
      containerView.syncSettings(settings)
      configureImeWindow()
    }
  }

  private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
    captureClipboard()
  }

  override fun onCreate() {
    super.onCreate()
    settings = KeyboardPrefs.read(this)
    clips.clear()
    clips.addAll(KeyboardPrefs.readClips(this))
    clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboardManager.addPrimaryClipChangedListener(clipListener)
    KeyboardPrefs.prefs(this).registerOnSharedPreferenceChangeListener(prefListener)
    captureClipboard()
  }

  override fun onEvaluateFullscreenMode(): Boolean = false
  override fun onEvaluateInputViewShown(): Boolean = true

  override fun onCreateInputView(): View {
    configureImeWindow()
    containerView = StarKeyboardContainer(this).apply {
      syncSettings(settings)
      keyboardView.setClips(clips)
      keyboardView.setFieldState(0, isSensitive, actionLabelFor(imeAction), canSwitchIme())
      keyboardView.onKeyAction = { action -> handleKeyboardAction(action) }
    }
    return containerView
  }

  override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
    super.onStartInput(attribute, restarting)
    val type = attribute?.inputType ?: InputType.TYPE_NULL
    val variation = type and InputType.TYPE_MASK_VARIATION
    val klass = type and InputType.TYPE_MASK_CLASS
    isSensitive = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
      variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
      variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
      variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
    imeAction = (attribute?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
    lastSpaceMs = 0L
    if (::containerView.isInitialized) {
      keyboardView.setFieldState(
        layer = if (klass == InputType.TYPE_CLASS_NUMBER || kClassMatchesPhone(klass)) 1 else 0,
        sensitive = isSensitive,
        actionLabel = actionLabelFor(imeAction),
        canSwitch = canSwitchIme(),
      )
      refreshAutoCaps(attribute)
    }
  }

  private fun kClassMatchesPhone(klass: Int) = klass == InputType.TYPE_CLASS_PHONE

  override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(editorInfo, restarting)
    settings = KeyboardPrefs.read(this)
    captureClipboard()
    configureImeWindow()
    if (::containerView.isInitialized) {
      containerView.syncSettings(settings)
      keyboardView.setClips(clips)
      keyboardView.setFieldState(keyboardView.layer, isSensitive, actionLabelFor(imeAction), canSwitchIme())
      keyboardView.refreshWindowInsets()
      refreshAutoCaps(editorInfo)
    }
  }

  override fun onWindowShown() {
    super.onWindowShown()
    configureImeWindow()
    if (::containerView.isInitialized) {
      containerView.resumeVideo()
      keyboardView.refreshWindowInsets()
      keyboardView.invalidate()
    }
  }

  override fun onWindowHidden() {
    if (::containerView.isInitialized) containerView.pauseVideo()
    super.onWindowHidden()
  }

  override fun onFinishInputView(finishingInput: Boolean) {
    if (::containerView.isInitialized) containerView.pauseVideo()
    super.onFinishInputView(finishingInput)
  }

  private fun configureImeWindow() {
    val w: Window = window?.window ?: return
    WindowCompat.setDecorFitsSystemWindows(w, false)
    @Suppress("DEPRECATION")
    w.navigationBarColor = android.graphics.Color.TRANSPARENT
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      w.isNavigationBarContrastEnforced = false
    }
    val palette = KeyboardThemes.resolve(this, settings.themeId)
    val darkBar = settings.customBgType != KeyboardPrefs.CUSTOM_BG_NONE || palette.isDarkSurface
    WindowCompat.getInsetsController(w, w.decorView).isAppearanceLightNavigationBars = !darkBar
  }

  override fun onDestroy() {
    clipboardManager.removePrimaryClipChangedListener(clipListener)
    KeyboardPrefs.prefs(this).unregisterOnSharedPreferenceChangeListener(prefListener)
    if (::containerView.isInitialized) containerView.releaseAll()
    super.onDestroy()
  }

  private fun canSwitchIme(): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) shouldOfferSwitchingToNextInputMethod() else true

  private fun captureClipboard() {
    val clip: ClipData = clipboardManager.primaryClip ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val sensitive = clip.description.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true
      if (sensitive) return
    }
    if (clip.itemCount <= 0) return
    val text = clip.getItemAt(0).coerceToText(this)?.toString()?.trim() ?: return
    if (text.isEmpty() || text.length > 2000) return
    if (clips.firstOrNull() == text) return
    clips.remove(text)
    clips.add(0, text)
    if (clips.size > 16) clips.removeAt(clips.lastIndex)
    KeyboardPrefs.saveClips(this, clips)
    if (::containerView.isInitialized) keyboardView.setClips(clips)
  }

  private fun refreshAutoCaps(info: EditorInfo?) {
    if (!settings.autoCapEnabled || isSensitive) {
      if (keyboardView.shiftMode == 1) keyboardView.setShift(0)
      return
    }
    if (keyboardView.shiftMode == 2) return
    val ic = currentInputConnection ?: return
    val type = info?.inputType ?: currentInputEditorInfo?.inputType ?: return
    keyboardView.setShift(if (ic.getCursorCapsMode(type) != 0) 1 else 0)
  }

  private fun handleKeyboardAction(action: KeyboardCanvasView.Action) {
    val ic = currentInputConnection ?: return
    when (action) {
      is KeyboardCanvasView.Action.Char -> {
        val ch = if (keyboardView.shiftMode != 0 && action.ch.isLetter()) action.ch.uppercaseChar() else action.ch
        ic.commitText(ch.toString(), 1)
        if (keyboardView.shiftMode == 1) keyboardView.setShift(0)
      }
      is KeyboardCanvasView.Action.Text -> {
        ic.commitText(action.text, 1)
        if (keyboardView.shiftMode == 1) keyboardView.setShift(0)
      }
      is KeyboardCanvasView.Action.DeleteClip -> {
        if (action.index in clips.indices) {
          clips.removeAt(action.index)
          KeyboardPrefs.saveClips(this, clips)
          keyboardView.setClips(clips)
        }
      }
      KeyboardCanvasView.Action.ClearClips -> {
        clips.clear()
        KeyboardPrefs.saveClips(this, clips)
        keyboardView.setClips(clips)
      }
      KeyboardCanvasView.Action.Space -> {
        val now = System.currentTimeMillis()
        if (settings.doubleSpacePeriod && now - lastSpaceMs in 40L..420L) {
          val before = ic.getTextBeforeCursor(2, 0)?.toString() ?: ""
          if (before.length == 2 && before[1] == ' ' && !before[0].isWhitespace() && before[0] != '.') {
            ic.deleteSurroundingText(1, 0); ic.commitText(". ", 1); lastSpaceMs = 0L
          } else { ic.commitText(" ", 1); lastSpaceMs = now }
        } else { ic.commitText(" ", 1); lastSpaceMs = now }
        if (keyboardView.layer != 0) keyboardView.setLayer(0)
        refreshAutoCaps(currentInputEditorInfo)
      }
      KeyboardCanvasView.Action.Backspace -> {
        val sel = ic.getSelectedText(0)
        if (!sel.isNullOrEmpty()) {
          ic.commitText("", 1)
        } else {
          val before = ic.getTextBeforeCursor(2, 0)
          if (!before.isNullOrEmpty() && before.length >= 2 &&
            Character.isLowSurrogate(before[before.length - 1]) &&
            Character.isHighSurrogate(before[before.length - 2])
          ) {
            ic.deleteSurroundingText(2, 0)
          } else {
            ic.deleteSurroundingText(1, 0)
          }
        }
        refreshAutoCaps(currentInputEditorInfo)
      }
      KeyboardCanvasView.Action.Enter -> {
        val info = currentInputEditorInfo
        val multi = info != null && (info.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val noAct = info != null && (info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (!multi && !noAct && imeAction != EditorInfo.IME_ACTION_NONE && imeAction != EditorInfo.IME_ACTION_UNSPECIFIED) {
          ic.performEditorAction(imeAction)
        } else {
          ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
          ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
        refreshAutoCaps(currentInputEditorInfo)
      }
      KeyboardCanvasView.Action.SwitchIme -> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) switchToNextInputMethod(false)
        else (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
      }
      KeyboardCanvasView.Action.ImePicker -> (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
      KeyboardCanvasView.Action.Hide -> requestHideSelf(0)
      KeyboardCanvasView.Action.Settings -> startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
  }

  private fun actionLabelFor(a: Int) = when (a) {
    EditorInfo.IME_ACTION_SEARCH -> "Search"
    EditorInfo.IME_ACTION_SEND -> "Send"
    EditorInfo.IME_ACTION_DONE -> "Done"
    EditorInfo.IME_ACTION_GO -> "Go"
    EditorInfo.IME_ACTION_NEXT -> "Next"
    else -> "ENTER"
  }
}

// ============================================================================
// 3. POLISHED MATERIAL YOU CANVAS KEYBOARD (Keys + Emoji/Icons + Clipboard)
// ============================================================================

class KeyboardCanvasView(context: Context) : View(context) {
  sealed interface Action {
    data class Char(val ch: kotlin.Char) : Action
    data class Text(val text: String) : Action
    data class DeleteClip(val index: Int) : Action
    data object ClearClips : Action
    data object Space : Action
    data object Backspace : Action
    data object Enter : Action
    data object SwitchIme : Action
    data object ImePicker : Action
    data object Hide : Action
    data object Settings : Action
  }

  private enum class PanelMode { KEYS, EMOJI, CLIPBOARD }
  private enum class Kind {
    CHAR, TEXT, SHIFT, BACKSPACE, LAYER, GLOBE, SPACE, ENTER,
    TOGGLE_EMOJI, TOGGLE_CLIP, EMOJI_CAT, CLEAR_CLIPS, PASTE_LATEST, SETTINGS, HIDE,
  }

  private data class KeyRect(
    val rect: RectF,
    val label: String,
    val kind: Kind,
    val ch: kotlin.Char = '\u0000',
    val textValue: String = "",
    val target: Int = 0,
    val isNumber: Boolean = false,
    val isSecondary: Boolean = false,
  )

  private data class ClipCard(val cardRect: RectF, val deleteRect: RectF, val index: Int, val text: String, val preview: String)

  var hapticEnabled = true
  var soundEnabled = true
  var soundStyle = 0
  var themeId = 0; private set
  var fontId = 0; private set
  var petId = 0; private set
  var customBgType = 0; private set
  var customBgVersion = -1L; private set
  var customBgDim = 35; private set
  var customBgOffsetX = 0f; private set
  var customBgOffsetY = 0f; private set
  var customBgScale = 1f; private set
  var onKeyAction: ((Action) -> Unit)? = null
  var layer = 0; private set
  var shiftMode = 0; private set

  private var petMinX = 0f
  private var petMaxX = 0f
  private var petGroundY = 0f
  private var bodyTopY = 0f
  private var listBottomY = 0f
  private var lastPetReactMs = -1000L

  private var mode = PanelMode.KEYS
  private var emojiCat = 0
  private var isSensitive = false
  private var enterLabel = "ENTER"
  private var canSwitchIme = true
  private var bottomInsetPx = 0
  private var sideLeftInsetPx = 0
  private var sideRightInsetPx = 0
  private var lastWindowInsets: WindowInsetsCompat? = null
  private var clipItems = emptyList<String>()
  private var clipScrollY = 0f
  private var maxClipScrollY = 0f

  private var keys = emptyList<KeyRect>()
  private var clipCards = emptyList<ClipCard>()
  private var activeKey: KeyRect? = null
  private var activePointerId = MotionEvent.INVALID_POINTER_ID
  private var activeClipIdx = -1
  private var activeClipDelete = false

  private val dp = resources.displayMetrics.density
  private val handler = Handler(Looper.getMainLooper())
  private var mediaThread: HandlerThread? = null
  private var mediaHandler: Handler? = null
  private var soundPlayer: KeySoundPlayer? = null
  private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
  } else {
    @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
  }

  private var baseCache: Bitmap? = null
  private var baseCanvas: Canvas? = null
  private var baseCacheTransparent = false
  private var baseDirty = true

  private var customPhotoBmp: Bitmap? = null
  private val photoMatrix = Matrix()
  private var photoMatrixW = 0
  private var photoMatrixH = 0
  private var photoMatrixBmp: Bitmap? = null
  private val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

  private val animStartMs = SystemClock.uptimeMillis()
  private var animShaderW = 0
  private var animShaderH = 0
  private var animShaderTheme = -1
  private var animGradientShader: LinearGradient? = null
  private var orbShader1: RadialGradient? = null
  private var orbShader2: RadialGradient? = null
  private val shaderMatrix = Matrix()
  private val animBgPaint = Paint()
  private val orbPaint1 = Paint(Paint.ANTI_ALIAS_FLAG)
  private val orbPaint2 = Paint(Paint.ANTI_ALIAS_FLAG)
  private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val starX = FloatArray(26) { ((it * 37 + 13) % 100) / 100f }
  private val starY = FloatArray(26) { ((it * 53 + 29) % 100) / 100f }
  private val starR = FloatArray(26) { (1.1f + (it % 4) * 0.55f) * dp }
  private val starPhase = FloatArray(26) { it * 0.72f }

  private var downY = 0f
  private var lastY = 0f
  private var isDragging = false
  private var longPressHandled = false

  private val repeatBackspace = object : Runnable {
    override fun run() {
      if (activeKey?.kind == Kind.BACKSPACE) {
        onKeyAction?.invoke(Action.Backspace)
        handler.postDelayed(this, 45L)
      }
    }
  }
  private val spaceLongPress = Runnable {
    if (activeKey?.kind == Kind.SPACE) {
      longPressHandled = true
      vibrateTap()
      onKeyAction?.invoke(Action.ImePicker)
    }
  }

  private var uiTypeface: Typeface = KeyboardFonts.resolveTypeface(context, 0)
  private val monoTypeface: Typeface = runCatching {
    ResourcesCompat.getFont(context, R.font.jetbrains_mono)
  }.getOrNull() ?: Typeface.MONOSPACE
  private var boldTypeface: Typeface = Typeface.create(uiTypeface, Typeface.BOLD)

  private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 0.8f * dp }
  private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
  private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.DITHER_FLAG).apply { textAlign = Paint.Align.CENTER }
  private val navScrimPaint = Paint()
  private var navScrimShader: LinearGradient? = null
  private var navScrimH = 0f
  private val frameRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.15f * dp }
  private val frameRimPath = Path()
  private var frameRimW = 0
  private val tmpRect = RectF()
  private val iconPath = Path()

  private var cBg = 0; private var cKey = 0; private var cNumKey = 0; private var cModKey = 0
  private var cKeyShadow = 0; private var cKeyBorder = 0; private var cAccent = 0; private var cOnAccent = 0
  private var cPressed = 0; private var cOnPressed = 0; private var cText = 0
  private var cModText = 0; private var cMuted = 0; private var cPill = 0
  private var cAnimColors = intArrayOf()

  private val hasLiveBackdrop: Boolean
    get() = customBgType != KeyboardPrefs.CUSTOM_BG_NONE || KeyboardThemes.isAnimated(themeId)

  private val isAnimatedBackdrop: Boolean
    get() = customBgType == KeyboardPrefs.CUSTOM_BG_NONE && KeyboardThemes.isAnimated(themeId)

  private val needsContinuousAnim: Boolean
    get() = isAnimatedBackdrop || petId != KeyboardPets.PET_NONE

  private val emojiCats = listOf("★", "😀", "❤️", "👍", "✨")
  private val emojiSets = listOf(
    listOf("⭐", "🌟", "✨", "💫", "★", "☆", "✦", "✧", "🔥", "❤️", "😂", "😍", "🥰", "😊", "😭", "🙏", "👍", "👏", "🎉", "💯", "👌", "🤝", "😎", "🤔", "🥳", "😴", "⚡", "🌈"),
    listOf("😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "😉", "😊", "😇", "🥰", "😍", "🤩", "😘", "😋", "😜", "🤪", "🤨", "🧐", "🤓", "😎", "🥳", "😔", "😢", "😭", "🤯"),
    listOf("❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🩷", "🩵", "💖", "💝", "💘", "💕", "💞", "💓", "💗", "💔", "❤️‍🔥", "⭐", "🌟", "✨", "🌸", "🌹", "🦋", "🌙", "☀️", "☁️"),
    listOf("👍", "👎", "👌", "🤌", "🤏", "✌️", "🤞", "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇", "☝️", "👋", "🤚", "🖐️", "✋", "👏", "🙌", "🫶", "🙏", "💪", "👀", "🗣️", "👑", "🏆"),
    listOf("✓", "✔", "✕", "✖", "•", "→", "←", "↑", "↓", "↔", "★", "☆", "✦", "◈", "◆", "●", "○", "♪", "♫", "☀", "☁", "☂", "⚡", "❄", "☕", "🎮", "📱", "💻"),
  )

  init {
    refreshColors()
    ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
      lastWindowInsets = insets
      applyInsets(insets)
      insets
    }
  }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    refreshWindowInsets()
  }

  fun refreshWindowInsets() {
    requestApplyInsets()
    post { lastWindowInsets?.let { applyInsets(it) } }
  }

  private fun applyInsets(insets: WindowInsetsCompat) {
    val navCutout = WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout()
    val vis = insets.getInsets(navCutout)
    val tappable = insets.getInsets(WindowInsetsCompat.Type.tappableElement())
    val ignored = insets.getInsetsIgnoringVisibility(navCutout)

    val left = max(vis.left, max(tappable.left, ignored.left))
    val right = max(vis.right, max(tappable.right, ignored.right))
    var bottom = max(vis.bottom, max(tappable.bottom, ignored.bottom))

    if (bottom == 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
      val raw = wm?.currentWindowMetrics?.windowInsets
      if (raw != null) {
        val compat = WindowInsetsCompat.toWindowInsetsCompat(raw)
        bottom = max(
          compat.getInsets(navCutout).bottom,
          compat.getInsetsIgnoringVisibility(navCutout).bottom,
        )
      }
    }

    if (bottom > 0 && isAttachedToWindow && height > 0) {
      val parentTransY = (parent as? View)?.translationY ?: 0f
      val rootTransY = rootView?.translationY ?: 0f
      if (translationY == 0f && abs(parentTransY) < 1f && abs(rootTransY) < 1f) {
        val screenH = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.currentWindowMetrics?.bounds?.height() ?: 0
        } else {
          resources.displayMetrics.heightPixels
        }
        if (screenH > 0) {
          val loc = IntArray(2)
          getLocationOnScreen(loc)
          val viewBottom = loc[1] + height
          if (viewBottom in (screenH / 2)..(screenH + 4)) {
            val gapBelow = (screenH - viewBottom).coerceAtLeast(0)
            bottom = (bottom - gapBelow).coerceAtLeast(0)
          }
        }
      }
    }

    var layoutChanged = false
    if (bottom != bottomInsetPx) {
      bottomInsetPx = bottom
      layoutChanged = true
    }
    if (left != sideLeftInsetPx || right != sideRightInsetPx) {
      sideLeftInsetPx = left
      sideRightInsetPx = right
      rebuildKeys(width)
      layoutChanged = true
    }
    if (layoutChanged) {
      baseDirty = true
      requestLayout()
      invalidate()
    }
  }

  fun setTheme(id: Int) {
    val safeId = id.coerceIn(0, KeyboardThemes.presets.lastIndex)
    if (safeId != themeId || cKey == 0) {
      themeId = safeId
      animShaderTheme = -1
      refreshColors()
      baseDirty = true
      invalidate()
    }
  }

  fun setFont(id: Int) {
    val safeId = id.coerceIn(0, KeyboardFonts.presets.lastIndex)
    if (safeId != fontId) {
      fontId = safeId
      uiTypeface = KeyboardFonts.resolveTypeface(context, safeId)
      boldTypeface = Typeface.create(uiTypeface, Typeface.BOLD)
      baseDirty = true
      invalidate()
    }
  }

  fun setPet(id: Int) {
    val safeId = id.coerceIn(0, KeyboardPets.presets.lastIndex)
    if (safeId != petId) {
      petId = safeId
      lastPetReactMs = SystemClock.uptimeMillis()
      rebuildKeys(width)
      requestLayout()
      invalidate()
    }
  }

  fun setCustomMedia(
    type: Int,
    version: Long,
    dimPercent: Int,
    offsetX: Float = 0f,
    offsetY: Float = 0f,
    scale: Float = 1f,
  ) {
    val safeType = type.coerceIn(0, KeyboardPrefs.CUSTOM_BG_VIDEO)
    val safeDim = dimPercent.coerceIn(0, 75)
    val safeOffX = offsetX.coerceIn(-1f, 1f)
    val safeOffY = offsetY.coerceIn(-1f, 1f)
    val safeScale = scale.coerceIn(1f, 2.5f)
    val mediaChanged = safeType != customBgType || version != customBgVersion
    val dimChanged = safeDim != customBgDim
    val cropChanged = safeOffX != customBgOffsetX || safeOffY != customBgOffsetY || safeScale != customBgScale
    if (!mediaChanged && !dimChanged && !cropChanged) return

    customBgType = safeType
    customBgVersion = version
    customBgDim = safeDim
    customBgOffsetX = safeOffX
    customBgOffsetY = safeOffY
    customBgScale = safeScale
    if (cropChanged) {
      photoMatrixBmp = null
    }
    refreshColors()

    if (mediaChanged) {
      if (safeType == KeyboardPrefs.CUSTOM_BG_IMAGE) {
        val h = mediaHandler ?: HandlerThread("StarMediaLoader").also {
          it.start()
          mediaThread = it
          mediaHandler = Handler(it.looper)
        }.let { mediaHandler!! }
        val file = KeyboardPrefs.customImageFile(context)
        val reqVersion = version
        h.post {
          val bmp = if (file.exists()) {
            runCatching {
              val b = BitmapFactory.Options().apply { inJustDecodeBounds = true }
              BitmapFactory.decodeFile(file.absolutePath, b)
              var sample = 1
              while (b.outWidth / sample > 1280 || b.outHeight / sample > 1280) sample *= 2
              BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
            }.getOrNull()
          } else null
          handler.post {
            if (customBgType == KeyboardPrefs.CUSTOM_BG_IMAGE && customBgVersion == reqVersion) {
              val old = customPhotoBmp
              customPhotoBmp = bmp
              photoMatrixBmp = null
              if (old != null && old !== bmp) old.recycle()
              baseDirty = true
              invalidate()
            } else {
              bmp?.recycle()
            }
          }
        }
      } else {
        customPhotoBmp?.recycle()
        customPhotoBmp = null
        photoMatrixBmp = null
      }
    }
    baseDirty = true
    invalidate()
  }

  fun setClips(list: List<String>) {
    clipItems = list
    if (mode == PanelMode.CLIPBOARD) { rebuildKeys(width); invalidate() }
  }

  fun setFieldState(layer: Int, sensitive: Boolean, actionLabel: String, canSwitch: Boolean) {
    this.layer = layer; this.isSensitive = sensitive; this.enterLabel = actionLabel; this.canSwitchIme = canSwitch
    if (mode == PanelMode.KEYS) { rebuildKeys(width); invalidate() }
  }

  fun setShift(mode: Int) { shiftMode = mode; rebuildKeys(width); invalidate() }
  fun setLayer(next: Int) { layer = next; mode = PanelMode.KEYS; rebuildKeys(width); invalidate() }

  override fun onConfigurationChanged(newConfig: Configuration?) {
    super.onConfigurationChanged(newConfig)
    refreshColors()
    baseDirty = true
    invalidate()
  }

  private fun refreshColors() {
    val p = KeyboardThemes.resolve(context, themeId)
    val customMedia = customBgType != KeyboardPrefs.CUSTOM_BG_NONE
    cBg = p.bg
    cKey = if (customMedia) KeyboardThemes.withAlpha(p.key, 0xC4) else p.key
    cNumKey = if (customMedia) KeyboardThemes.withAlpha(p.numKey, 0xA8) else p.numKey
    cModKey = if (customMedia) KeyboardThemes.withAlpha(p.modKey, 0xCE) else p.modKey
    cAccent = p.accent
    cOnAccent = p.onAccent
    cPressed = p.pressed
    cOnPressed = p.onPressed
    cText = if (customMedia && !p.isDarkSurface) 0xFFFFFFFF.toInt() else p.text
    cModText = if (customMedia && !p.isDarkSurface) 0xFFEAEFF7.toInt() else p.modText
    cMuted = if (customMedia && !p.isDarkSurface) 0xFFD0D8E4.toInt() else p.muted
    cPill = if (customMedia) KeyboardThemes.withAlpha(p.pill, 0xE0) else p.pill
    if (customMedia && !p.isDarkSurface) {
      cKey = 0xC41E222E.toInt()
      cNumKey = 0xA8171B26.toInt()
      cModKey = 0xCE2A3142.toInt()
      cPill = 0xE01A1F2B.toInt()
    }
    cKeyBorder = if (customMedia) 0x20FFFFFF else p.keyBorder
    cKeyShadow = p.keyShadow
    cAnimColors = p.animColors
  }

  override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
    val mw = MeasureSpec.getSize(widthMeasureSpec)
    val w = if (mw > 0) mw else resources.displayMetrics.widthPixels
    val petHeadroomDp = if (petId != KeyboardPets.PET_NONE) 18f else 0f
    val totalDp = 10f + 36f + petHeadroomDp + 7f + 34f + 7f + 46f * 4 + 7f * 3 + 12f
    setMeasuredDimension(w, (totalDp * dp).toInt() + bottomInsetPx)
  }

  override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
    super.onSizeChanged(w, h, oldw, oldh)
    rebuildKeys(w)
  }

  private fun rebuildKeys(totalW: Int) {
    if (totalW <= 0) return
    val out = ArrayList<KeyRect>(56)
    val clipsOut = ArrayList<ClipCard>()
    val safeLeft = sideLeftInsetPx.toFloat()
    val safeRight = (totalW - sideRightInsetPx).toFloat()
    val safeSpan = (safeRight - safeLeft).coerceAtLeast(200f * dp)
    val maxW = min(safeSpan, 640f * dp)
    val startX = safeLeft + (safeSpan - maxW) / 2f + 8f * dp
    val usableW = maxW - 16f * dp
    val gap = 4.5f * dp
    val rowGap = 7f * dp
    var y = 10f * dp

    val tbH = 36f * dp
    val btnW = 36f * dp
    val tbGap = 3f * dp
    val rightEnd = startX + usableW
    val btnStart = rightEnd - btnW * 4 - tbGap * 3 - 2f * dp
    out.add(KeyRect(RectF(btnStart, y + 4f * dp, btnStart + btnW, y + tbH - 4f * dp), "", Kind.TOGGLE_EMOJI, isSecondary = true))
    out.add(KeyRect(RectF(btnStart + btnW + tbGap, y + 4f * dp, btnStart + btnW * 2 + tbGap, y + tbH - 4f * dp), "", Kind.TOGGLE_CLIP, isSecondary = true))
    out.add(KeyRect(RectF(btnStart + (btnW + tbGap) * 2, y + 4f * dp, btnStart + (btnW + tbGap) * 2 + btnW, y + tbH - 4f * dp), "", Kind.SETTINGS, isSecondary = true))
    out.add(KeyRect(RectF(btnStart + (btnW + tbGap) * 3, y + 4f * dp, btnStart + (btnW + tbGap) * 3 + btnW, y + tbH - 4f * dp), "", Kind.HIDE, isSecondary = true))
    y += tbH

    val petHeadroom = if (petId != KeyboardPets.PET_NONE) 18f * dp else 0f
    petMinX = startX + 16f * dp
    petMaxX = rightEnd - 16f * dp
    petGroundY = y + petHeadroom + 3.5f * dp
    y += petHeadroom + rowGap

    val bodyTop = y
    bodyTopY = bodyTop
    listBottomY = bodyTop + (34f + 46f * 3 + 7f * 4) * dp - rowGap
    val keyH = 46f * dp

    when (mode) {
      PanelMode.KEYS -> {
        val numH = 34f * dp
        addUniformRow(out, "1234567890".toList(), startX, y, usableW, numH, gap, isNumber = true)
        y += numH + rowGap

        val upper = shiftMode != 0
        when (layer) {
          0 -> {
            addUniformRow(out, "qwertyuiop".map { if (upper) it.uppercaseChar() else it }, startX, y, usableW, keyH, gap); y += keyH + rowGap
            val p2 = 16f * dp
            addUniformRow(out, "asdfghjkl".map { if (upper) it.uppercaseChar() else it }, startX + p2, y, usableW - p2 * 2, keyH, gap); y += keyH + rowGap
            addSplitActionRow(out, startX, y, usableW, keyH, gap, "", Kind.SHIFT, 0, "zxcvbnm".map { if (upper) it.uppercaseChar() else it }); y += keyH + rowGap
          }
          1 -> {
            addUniformRow(out, "@#\$%&-+()/".toList(), startX, y, usableW, keyH, gap); y += keyH + rowGap
            addUniformRow(out, "*\"':;!?_~`".toList(), startX, y, usableW, keyH, gap); y += keyH + rowGap
            addSplitActionRow(out, startX, y, usableW, keyH, gap, "=\\<", Kind.LAYER, 2, "^|\\{}[]".toList()); y += keyH + rowGap
          }
          else -> {
            addUniformRow(out, "\$€£¥¢©®™°•".toList(), startX, y, usableW, keyH, gap); y += keyH + rowGap
            addUniformRow(out, "<>=≠≈≤≥±×÷".toList(), startX, y, usableW, keyH, gap); y += keyH + rowGap
            addSplitActionRow(out, startX, y, usableW, keyH, gap, "?123", Kind.LAYER, 1, "«»‹›…§¶".toList()); y += keyH + rowGap
          }
        }

        val weights = if (canSwitchIme) floatArrayOf(1.35f, 1.0f, 0.95f, 3.7f, 0.95f, 1.55f) else floatArrayOf(1.35f, 0.95f, 4.7f, 0.95f, 1.55f)
        val avail = usableW - gap * (weights.size - 1); val tw = weights.sum(); var x = startX; var wi = 0
        fun nr(): RectF { val w = avail * (weights[wi++] / tw); val r = RectF(x, y, x + w, y + keyH); x += w + gap; return r }
        out.add(KeyRect(nr(), if (layer == 0) "?123" else "ABC", Kind.LAYER, target = if (layer == 0) 1 else 0, isSecondary = true))
        if (canSwitchIme) out.add(KeyRect(nr(), "", Kind.GLOBE, isSecondary = true))
        out.add(KeyRect(nr(), ",", Kind.CHAR, ch = ',', isSecondary = true))
        out.add(KeyRect(nr(), if (isSensitive) "Password" else "English", Kind.SPACE))
        out.add(KeyRect(nr(), ".", Kind.CHAR, ch = '.', isSecondary = true))
        out.add(KeyRect(nr(), enterLabel, Kind.ENTER))
      }

      PanelMode.EMOJI -> {
        val catH = 34f * dp
        val catW = (usableW - gap * (emojiCats.size - 1)) / emojiCats.size
        emojiCats.forEachIndexed { idx, icon ->
          val x = startX + idx * (catW + gap)
          out.add(KeyRect(RectF(x, y, x + catW, y + catH), icon, Kind.EMOJI_CAT, target = idx, isSecondary = true))
        }
        y += catH + rowGap

        val gridItems = emojiSets[emojiCat]
        val cols = 7; val rows = 4; val cellH = 40f * dp; val cellW = (usableW - gap * (cols - 1)) / cols
        for (r in 0 until rows) {
          for (c in 0 until cols) {
            val idx = r * cols + c
            if (idx < gridItems.size) {
              val em = gridItems[idx]
              val x = startX + c * (cellW + gap)
              val cy = y + r * (cellH + 5f * dp)
              out.add(KeyRect(RectF(x, cy, x + cellW, cy + cellH), em, Kind.TEXT, textValue = em))
            }
          }
        }
        val bottomY = bodyTop + (34f + 46f * 3 + 7f * 4) * dp
        val sideW = 74f * dp
        out.add(KeyRect(RectF(startX, bottomY, startX + sideW, bottomY + keyH), "ABC", Kind.LAYER, target = 0, isSecondary = true))
        out.add(KeyRect(RectF(startX + sideW + gap, bottomY, rightEnd - sideW - gap, bottomY + keyH), "Space", Kind.SPACE))
        out.add(KeyRect(RectF(rightEnd - sideW, bottomY, rightEnd, bottomY + keyH), "", Kind.BACKSPACE, isSecondary = true))
      }

      PanelMode.CLIPBOARD -> {
        val hdrH = 34f * dp
        val actW = 84f * dp
        out.add(KeyRect(RectF(rightEnd - actW * 2 - gap, y, rightEnd - actW - gap, y + hdrH), "Paste", Kind.PASTE_LATEST, isSecondary = true))
        out.add(KeyRect(RectF(rightEnd - actW, y, rightEnd, y + hdrH), "Clear", Kind.CLEAR_CLIPS, isSecondary = true))
        y += hdrH + rowGap

        val listTop = y
        val bottomY = bodyTop + (34f + 46f * 3 + 7f * 4) * dp
        val listHeight = bottomY - listTop - rowGap
        val cardH = 48f * dp; val cardGap = 6f * dp
        maxClipScrollY = max(0f, clipItems.size * (cardH + cardGap) - listHeight)
        clipScrollY = clipScrollY.coerceIn(0f, maxClipScrollY)

        val delW = 40f * dp
        textPaint.typeface = uiTypeface
        textPaint.textSize = 13.5f * dp
        clipItems.forEachIndexed { idx, text ->
          val cy = listTop + idx * (cardH + cardGap) - clipScrollY
          val cardR = RectF(startX, cy, rightEnd, cy + cardH)
          val delR = RectF(rightEnd - delW, cy, rightEnd, cy + cardH)
          val avail = (delR.left - cardR.left - 18f * dp).coerceAtLeast(40f * dp)
          val preview = TextUtils.ellipsize(text.replace('\n', ' '), textPaint, avail, TextUtils.TruncateAt.END).toString()
          clipsOut.add(ClipCard(cardR, delR, idx, text, preview))
        }

        val sideW = 74f * dp
        out.add(KeyRect(RectF(startX, bottomY, startX + sideW, bottomY + keyH), "ABC", Kind.LAYER, target = 0, isSecondary = true))
        out.add(KeyRect(RectF(startX + sideW + gap, bottomY, rightEnd - sideW - gap, bottomY + keyH), "Space", Kind.SPACE))
        out.add(KeyRect(RectF(rightEnd - sideW, bottomY, rightEnd, bottomY + keyH), "", Kind.BACKSPACE, isSecondary = true))
      }
    }

    keys = out
    clipCards = clipsOut
    baseDirty = true
  }

  private fun addUniformRow(out: MutableList<KeyRect>, chars: List<Char>, x0: Float, y: Float, w: Float, h: Float, gap: Float, isNumber: Boolean = false) {
    val kw = (w - gap * (chars.size - 1)) / chars.size
    chars.forEachIndexed { i, ch ->
      val x = x0 + i * (kw + gap)
      out.add(KeyRect(RectF(x, y, x + kw, y + h), ch.toString(), Kind.CHAR, ch = ch.lowercaseChar(), isNumber = isNumber))
    }
  }

  private fun addSplitActionRow(out: MutableList<KeyRect>, x0: Float, y: Float, w: Float, h: Float, gap: Float, leftLabel: String, leftKind: Kind, target: Int, chars: List<Char>) {
    val avail = w - gap * (chars.size + 1)
    val unitW = avail / (1.45f * 2 + chars.size)
    val sideW = unitW * 1.45f
    var x = x0
    out.add(KeyRect(RectF(x, y, x + sideW, y + h), leftLabel, leftKind, target = target, isSecondary = true))
    x += sideW + gap
    chars.forEach { ch ->
      out.add(KeyRect(RectF(x, y, x + unitW, y + h), ch.toString(), Kind.CHAR, ch = ch.lowercaseChar()))
      x += unitW + gap
    }
    out.add(KeyRect(RectF(x, y, x + sideW, y + h), "", Kind.BACKSPACE, isSecondary = true))
  }

  private fun ensureBaseCache() {
    val w = width; val h = height
    if (w <= 0 || h <= 0) return
    val needTransparent = hasLiveBackdrop
    val existing = baseCache
    if (existing == null || existing.width != w || existing.height != h) {
      existing?.recycle()
      val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      baseCache = bmp
      baseCanvas = Canvas(bmp)
      baseDirty = true
    } else if (baseCacheTransparent != needTransparent) {
      baseDirty = true
    }
    if (baseDirty) {
      baseCacheTransparent = needTransparent
      baseCanvas?.let { drawKeyLayer(it, w, h, transparentBg = needTransparent) }
      baseDirty = false
    }
  }

  private fun ensureAnimShaders(w: Int, h: Int) {
    if (animShaderW == w && animShaderH == h && animShaderTheme == themeId && animGradientShader != null) return
    animShaderW = w
    animShaderH = h
    animShaderTheme = themeId
    val paletteColors = if (cAnimColors.size >= 2) cAnimColors else intArrayOf(cBg, cAccent, cBg)
    animGradientShader = LinearGradient(
      0f, 0f, w * 0.9f, h * 1.1f,
      paletteColors,
      null,
      Shader.TileMode.MIRROR,
    )
    animBgPaint.shader = animGradientShader
    val glow1 = KeyboardThemes.withAlpha(cAccent, 0x45)
    val glow2 = KeyboardThemes.withAlpha(cModText, 0x30)
    orbShader1 = RadialGradient(0f, 0f, max(w, h) * 0.45f, glow1, 0, Shader.TileMode.CLAMP)
    orbShader2 = RadialGradient(0f, 0f, max(w, h) * 0.38f, glow2, 0, Shader.TileMode.CLAMP)
    orbPaint1.shader = orbShader1
    orbPaint2.shader = orbShader2
  }

  private fun drawBackdrop(canvas: Canvas, w: Int, h: Int) {
    when (customBgType) {
      KeyboardPrefs.CUSTOM_BG_VIDEO -> {
        if (customBgDim > 0) {
          canvas.drawColor((customBgDim * 255 / 100).coerceIn(0, 210) shl 24)
        }
      }
      KeyboardPrefs.CUSTOM_BG_IMAGE -> {
        bgPaint.color = cBg
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)
        val bmp = customPhotoBmp
        if (bmp != null && !bmp.isRecycled) {
          if (photoMatrixBmp !== bmp || photoMatrixW != w || photoMatrixH != h) {
            photoMatrixBmp = bmp
            photoMatrixW = w
            photoMatrixH = h
            MediaCropMath.applyBitmapMatrix(
              photoMatrix,
              bmp.width.toFloat(),
              bmp.height.toFloat(),
              w.toFloat(),
              h.toFloat(),
              customBgOffsetX,
              customBgOffsetY,
              customBgScale,
            )
          }
          canvas.drawBitmap(bmp, photoMatrix, photoPaint)
        }
        if (customBgDim > 0) {
          canvas.drawColor((customBgDim * 255 / 100).coerceIn(0, 210) shl 24)
        }
      }
      else -> if (KeyboardThemes.isAnimated(themeId)) {
        ensureAnimShaders(w, h)
        val t = ((SystemClock.uptimeMillis() - animStartMs) % 60000L) / 1000f
        val dx = sin(t * 0.55f) * w * 0.34f + t * 18f * dp
        val dy = cos(t * 0.42f) * h * 0.28f
        shaderMatrix.setTranslate(dx, dy)
        animGradientShader?.setLocalMatrix(shaderMatrix)
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), animBgPaint)

        if (themeId == KeyboardThemes.THEME_STARFIELD) {
          for (i in starX.indices) {
            val sx = ((starX[i] + t * (0.008f + (i % 3) * 0.004f)) % 1f) * w
            val sy = starY[i] * h
            val tw = 0.35f + 0.65f * ((sin(t * 2.4f + starPhase[i]) + 1f) * 0.5f)
            val alpha = (tw * 220f).toInt().coerceIn(30, 235)
            starPaint.color = KeyboardThemes.withAlpha(if (i % 4 == 0) 0xFFFFD54F.toInt() else 0xFFFFFFFF.toInt(), alpha)
            canvas.drawCircle(sx, sy, starR[i] * (0.8f + tw * 0.35f), starPaint)
          }
          val cycle = t % 4.5f
          if (cycle < 1.1f) {
            val p = cycle / 1.1f
            val headX = w * (0.15f + p * 0.72f)
            val headY = h * (0.10f + p * 0.48f)
            starPaint.color = KeyboardThemes.withAlpha(0xFFFFE89E.toInt(), ((1f - p) * 200f).toInt().coerceIn(0, 200))
            starPaint.strokeWidth = 1.8f * dp
            canvas.drawLine(headX - 38f * dp, headY - 16f * dp, headX, headY, starPaint)
          }
        } else {
          val ox1 = w * (0.25f + 0.22f * sin(t * 0.65f))
          val oy1 = h * (0.35f + 0.25f * cos(t * 0.52f))
          shaderMatrix.setTranslate(ox1, oy1)
          orbShader1?.setLocalMatrix(shaderMatrix)
          canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), orbPaint1)

          val ox2 = w * (0.75f + 0.20f * cos(t * 0.48f))
          val oy2 = h * (0.65f + 0.22f * sin(t * 0.70f))
          shaderMatrix.setTranslate(ox2, oy2)
          orbShader2?.setLocalMatrix(shaderMatrix)
          canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), orbPaint2)
        }
      } else {
        bgPaint.color = cBg
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)
      }
    }
    if (hasLiveBackdrop && bottomInsetPx > 0) {
      val scrimH = max(bottomInsetPx.toFloat(), 20f * dp)
      val scrimTop = h - scrimH
      if (navScrimShader == null || navScrimH != scrimH) {
        navScrimH = scrimH
        navScrimShader = LinearGradient(0f, 0f, 0f, scrimH, 0x00000000, 0xB8000000.toInt(), Shader.TileMode.CLAMP)
        navScrimPaint.shader = navScrimShader
      }
      canvas.save()
      canvas.translate(0f, scrimTop)
      canvas.drawRect(0f, 0f, w.toFloat(), scrimH, navScrimPaint)
      canvas.restore()
    }
    drawTopFrameRim(canvas, w)
  }

  private fun drawTopFrameRim(canvas: Canvas, w: Int) {
    if (frameRimW != w) {
      frameRimW = w
      val r = 20f * dp
      val inset = 0.6f * dp
      frameRimPath.reset()
      frameRimPath.moveTo(inset, r + inset)
      tmpRect.set(inset, inset, r * 2f + inset, r * 2f + inset)
      frameRimPath.arcTo(tmpRect, 180f, 90f, false)
      frameRimPath.lineTo(w - r - inset, inset)
      tmpRect.set(w - r * 2f - inset, inset, w - inset, r * 2f + inset)
      frameRimPath.arcTo(tmpRect, 270f, 90f, false)
    }
    frameRimPaint.color = if (hasLiveBackdrop) 0x3DFFFFFF else cKeyBorder
    canvas.drawPath(frameRimPath, frameRimPaint)
  }

  private fun drawKeyLayer(canvas: Canvas, w: Int, h: Int, transparentBg: Boolean) {
    if (transparentBg) {
      canvas.drawColor(0, PorterDuff.Mode.CLEAR)
    } else {
      bgPaint.color = cBg
      canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)
      drawTopFrameRim(canvas, w)
    }

    val safeLeft = sideLeftInsetPx.toFloat()
    val safeRight = (w - sideRightInsetPx).toFloat()
    val safeSpan = (safeRight - safeLeft).coerceAtLeast(200f * dp)
    val maxW = min(safeSpan, 640f * dp)
    val startX = safeLeft + (safeSpan - maxW) / 2f + 8f * dp
    val usableW = maxW - 16f * dp
    val rightEnd = startX + usableW
    val tbTop = 13f * dp
    val pillH = 30f * dp
    val pillW = 114f * dp
    tmpRect.set(startX, tbTop, startX + pillW, tbTop + pillH)
    keyPaint.color = cPill
    canvas.drawRoundRect(tmpRect, pillH / 2f, pillH / 2f, keyPaint)
    borderPaint.color = cKeyBorder
    canvas.drawRoundRect(tmpRect, pillH / 2f, pillH / 2f, borderPaint)

    textPaint.typeface = boldTypeface
    textPaint.textSize = 11.5f * dp
    textPaint.color = if (shiftMode == 2) cAccent else cModText
    val pillText = when {
      mode == PanelMode.EMOJI -> "Emoji & Icons"
      mode == PanelMode.CLIPBOARD -> "Clipboard (${clipItems.size})"
      shiftMode == 2 -> "CAPS LOCK"
      isSensitive -> "★ Star · Secure"
      else -> "★ Star · EN"
    }
    drawCenteredText(canvas, pillText, tmpRect)

    val btnW = 36f * dp
    val tbGap = 3f * dp
    val capLeft = rightEnd - btnW * 4 - tbGap * 3 - 4f * dp
    tmpRect.set(capLeft, tbTop, rightEnd, tbTop + pillH)
    keyPaint.color = cPill
    canvas.drawRoundRect(tmpRect, pillH / 2f, pillH / 2f, keyPaint)
    canvas.drawRoundRect(tmpRect, pillH / 2f, pillH / 2f, borderPaint)

    for (k in keys) drawSingleKey(canvas, k, pressed = false)
  }

  private fun drawActivePet(canvas: Canvas) {
    if (petId == KeyboardPets.PET_NONE || petMaxX <= petMinX) return
    val now = SystemClock.uptimeMillis()
    val timeSec = (now - animStartMs) / 1000f
    KeyboardPetRenderer.drawAnimatedPet(
      canvas = canvas,
      petId = petId,
      timeSec = timeSec,
      minX = petMinX,
      maxX = petMaxX,
      groundY = petGroundY,
      petHeightPx = 24f * dp,
      reactElapsedMs = now - lastPetReactMs,
      dp = dp,
    )
  }

  override fun onDraw(canvas: Canvas) {
    val w = width; val h = height
    if (w <= 0 || h <= 0) return

    if (mode != PanelMode.CLIPBOARD) {
      if (hasLiveBackdrop) {
        drawBackdrop(canvas, w, h)
      }
      ensureBaseCache()
      val cache = baseCache
      if (cache != null) {
        canvas.drawBitmap(cache, 0f, 0f, null)
        activeKey?.let { drawSingleKey(canvas, it, pressed = true) }
        drawActivePet(canvas)
        drawFloatingPopup(canvas)
        if (needsContinuousAnim && isShown) {
          postInvalidateOnAnimation()
        }
        return
      }
    }

    drawBackdrop(canvas, w, h)
    drawKeyLayer(canvas, w, h, transparentBg = true)

    if (mode == PanelMode.CLIPBOARD) {
      val safeLeft = sideLeftInsetPx.toFloat()
      val safeRight = (w - sideRightInsetPx).toFloat()
      val safeSpan = (safeRight - safeLeft).coerceAtLeast(200f * dp)
      val maxW = min(safeSpan, 640f * dp)
      val startX = safeLeft + (safeSpan - maxW) / 2f + 8f * dp
      val shadowOffset = 1.6f * dp
      val bodyTop = bodyTopY + 34f * dp + 7f * dp
      val listBottom = listBottomY
      canvas.save()
      canvas.clipRect(0f, bodyTop, w.toFloat(), listBottom)
      if (clipItems.isEmpty()) {
        textPaint.typeface = uiTypeface
        textPaint.textSize = 13.5f * dp
        textPaint.color = cMuted
        tmpRect.set(startX, bodyTop, startX + maxW - 16f * dp, listBottom)
        drawCenteredText(canvas, "Clipboard is empty — copy any text to save here", tmpRect)
      } else {
        for (card in clipCards) {
          if (card.cardRect.bottom < bodyTop || card.cardRect.top > listBottom) continue
          val isCardPressed = activeClipIdx == card.index && !activeClipDelete
          tmpRect.set(card.cardRect.left, card.cardRect.top + shadowOffset, card.cardRect.right, card.cardRect.bottom + shadowOffset)
          shadowPaint.color = cKeyShadow
          canvas.drawRoundRect(tmpRect, 12f * dp, 12f * dp, shadowPaint)

          keyPaint.color = if (isCardPressed) cPressed else cKey
          canvas.drawRoundRect(card.cardRect, 12f * dp, 12f * dp, keyPaint)
          borderPaint.color = cKeyBorder
          canvas.drawRoundRect(card.cardRect, 12f * dp, 12f * dp, borderPaint)

          textPaint.typeface = uiTypeface
          textPaint.textSize = 13.5f * dp
          textPaint.color = if (isCardPressed) cOnPressed else cText
          textPaint.textAlign = Paint.Align.LEFT
          val fm = textPaint.fontMetrics
          canvas.drawText(card.preview, card.cardRect.left + 12f * dp, card.cardRect.centerY() - (fm.ascent + fm.descent) / 2f, textPaint)

          val delPressed = activeClipIdx == card.index && activeClipDelete
          drawCloseIcon(canvas, card.deleteRect.centerX(), card.deleteRect.centerY(), 5.5f * dp, if (delPressed) cAccent else cMuted)
        }
      }
      canvas.restore()
    }

    activeKey?.let { drawSingleKey(canvas, it, pressed = true) }
    drawActivePet(canvas)
    drawFloatingPopup(canvas)
    if (needsContinuousAnim && isShown) {
      postInvalidateOnAnimation()
    }
  }

  private fun drawSingleKey(canvas: Canvas, k: KeyRect, pressed: Boolean) {
    val isToolbarBtn = k.kind == Kind.TOGGLE_EMOJI || k.kind == Kind.TOGGLE_CLIP || k.kind == Kind.SETTINGS || k.kind == Kind.HIDE
    if (isToolbarBtn) {
      val selected = (k.kind == Kind.TOGGLE_EMOJI && mode == PanelMode.EMOJI) || (k.kind == Kind.TOGGLE_CLIP && mode == PanelMode.CLIPBOARD)
      if (pressed || selected) {
        keyPaint.color = if (selected) cPressed else KeyboardThemes.withAlpha(cAccent, 0x38)
        canvas.drawRoundRect(k.rect, k.rect.height() / 2f, k.rect.height() / 2f, keyPaint)
      }
      val ic = if (selected || pressed) cAccent else cModText
      when (k.kind) {
        Kind.TOGGLE_EMOJI -> drawEmojiIcon(canvas, k.rect.centerX(), k.rect.centerY(), 8f * dp, ic)
        Kind.TOGGLE_CLIP -> drawClipboardIcon(canvas, k.rect.centerX(), k.rect.centerY(), 8f * dp, ic)
        Kind.SETTINGS -> drawGearIcon(canvas, k.rect.centerX(), k.rect.centerY(), 8f * dp, ic)
        else -> drawChevronDownIcon(canvas, k.rect.centerX(), k.rect.centerY(), 6.8f * dp, ic)
      }
      return
    }

    if (k.kind == Kind.TEXT && mode == PanelMode.EMOJI) {
      if (pressed) {
        keyPaint.color = cPressed
        canvas.drawRoundRect(k.rect, 11f * dp, 11f * dp, keyPaint)
      }
      textPaint.textSize = 23f * dp
      textPaint.color = cText
      drawCenteredText(canvas, k.label, k.rect)
      return
    }

    val r = 11f * dp
    val shadowOffset = 1.6f * dp
    val keyRadius = if (k.kind == Kind.ENTER || k.kind == Kind.SPACE || k.kind == Kind.EMOJI_CAT || k.kind == Kind.PASTE_LATEST || k.kind == Kind.CLEAR_CLIPS) k.rect.height() / 2f else r
    val activeCat = k.kind == Kind.EMOJI_CAT && k.target == emojiCat

    if (pressed) {
      if (!hasLiveBackdrop) {
        bgPaint.color = cBg
        tmpRect.set(k.rect.left - 1f, k.rect.top - 1f, k.rect.right + 1f, k.rect.bottom + shadowOffset + 1f)
        canvas.drawRect(tmpRect, bgPaint)
      }
    } else {
      tmpRect.set(k.rect.left, k.rect.top + shadowOffset, k.rect.right, k.rect.bottom + shadowOffset)
      shadowPaint.color = cKeyShadow
      canvas.drawRoundRect(tmpRect, keyRadius, keyRadius, shadowPaint)
    }

    val topShift = if (pressed && !hasLiveBackdrop) 1f * dp else 0f
    tmpRect.set(k.rect.left, k.rect.top + topShift, k.rect.right, k.rect.bottom + topShift)

    keyPaint.color = when {
      k.kind == Kind.ENTER -> if (pressed) cPressed else cAccent
      k.kind == Kind.SHIFT && shiftMode != 0 -> cPressed
      activeCat -> cPressed
      pressed -> cPressed
      k.isSecondary -> cModKey
      k.isNumber -> cNumKey
      else -> cKey
    }
    canvas.drawRoundRect(tmpRect, keyRadius, keyRadius, keyPaint)
    if (k.kind != Kind.ENTER || pressed) {
      borderPaint.color = if (pressed) cAccent else cKeyBorder
      canvas.drawRoundRect(tmpRect, keyRadius, keyRadius, borderPaint)
    }

    val fg = when {
      k.kind == Kind.ENTER -> if (pressed) cOnPressed else cOnAccent
      k.kind == Kind.SHIFT && shiftMode != 0 -> cOnPressed
      activeCat -> cOnPressed
      pressed -> cOnPressed
      k.isSecondary -> cModText
      k.kind == Kind.SPACE -> cMuted
      else -> cText
    }

    when (k.kind) {
      Kind.SHIFT -> drawShiftIcon(canvas, tmpRect.centerX(), tmpRect.centerY(), 8.5f * dp, fg, shiftMode)
      Kind.BACKSPACE -> drawBackspaceIcon(canvas, tmpRect.centerX(), tmpRect.centerY(), 9f * dp, fg)
      Kind.GLOBE -> drawGlobeIcon(canvas, tmpRect.centerX(), tmpRect.centerY(), 8f * dp, fg)
      Kind.ENTER -> if (k.label == "ENTER") drawEnterIcon(canvas, tmpRect.centerX(), tmpRect.centerY(), 8f * dp, fg) else {
        textPaint.color = fg; textPaint.typeface = boldTypeface; textPaint.textSize = 13f * dp; drawCenteredText(canvas, k.label, tmpRect)
      }
      else -> {
        textPaint.color = fg
        textPaint.typeface = when {
          k.isNumber && fontId == KeyboardFonts.FONT_STAR_SANS -> monoTypeface
          k.kind == Kind.LAYER || k.kind == Kind.PASTE_LATEST || k.kind == Kind.CLEAR_CLIPS -> boldTypeface
          else -> uiTypeface
        }
        textPaint.textSize = when {
          k.kind == Kind.SPACE -> 12.5f * dp
          k.kind == Kind.LAYER || k.kind == Kind.PASTE_LATEST || k.kind == Kind.CLEAR_CLIPS -> 12.5f * dp
          k.kind == Kind.EMOJI_CAT -> 16.5f * dp
          k.isNumber -> 15.5f * dp
          fontId == KeyboardFonts.FONT_SCRIPT -> 23f * dp
          else -> 21.5f * dp
        }
        drawCenteredText(canvas, k.label, tmpRect)
      }
    }
  }

  private fun drawFloatingPopup(canvas: Canvas) {
    val ak = activeKey ?: return
    if (mode != PanelMode.KEYS || ak.kind != Kind.CHAR || ak.isSecondary) return
    val popW = 52f * dp
    val popH = 50f * dp
    val cx = ak.rect.centerX().coerceIn(popW / 2f + 4f * dp, width - popW / 2f - 4f * dp)
    val top = (ak.rect.top - popH - 6f * dp).coerceAtLeast(2f * dp)
    tmpRect.set(cx - popW / 2f, top + 2f * dp, cx + popW / 2f, top + popH + 2f * dp)
    shadowPaint.color = cKeyShadow
    canvas.drawRoundRect(tmpRect, 15f * dp, 15f * dp, shadowPaint)

    tmpRect.set(cx - popW / 2f, top, cx + popW / 2f, top + popH)
    keyPaint.color = cPressed
    canvas.drawRoundRect(tmpRect, 15f * dp, 15f * dp, keyPaint)
    borderPaint.color = cKeyBorder
    canvas.drawRoundRect(tmpRect, 15f * dp, 15f * dp, borderPaint)
    textPaint.color = cOnPressed
    textPaint.typeface = boldTypeface
    textPaint.textSize = 26f * dp
    drawCenteredText(canvas, ak.label, tmpRect)
  }

  private fun drawCenteredText(canvas: Canvas, text: String, rect: RectF) {
    textPaint.textAlign = Paint.Align.CENTER
    val fm = textPaint.fontMetrics
    canvas.drawText(text, rect.centerX(), rect.centerY() - (fm.ascent + fm.descent) / 2f, textPaint)
  }

  private fun drawEmojiIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    iconPaint.style = Paint.Style.STROKE; iconPaint.strokeWidth = 1.8f * dp; iconPaint.color = color
    c.drawCircle(cx, cy, r, iconPaint)
    iconPaint.style = Paint.Style.FILL
    c.drawCircle(cx - r * 0.34f, cy - r * 0.2f, 1.25f * dp, iconPaint)
    c.drawCircle(cx + r * 0.34f, cy - r * 0.2f, 1.25f * dp, iconPaint)
    iconPaint.style = Paint.Style.STROKE
    tmpRect.set(cx - r * 0.45f, cy - r * 0.1f, cx + r * 0.45f, cy + r * 0.55f)
    c.drawArc(tmpRect, 15f, 150f, false, iconPaint)
  }

  private fun drawClipboardIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    iconPaint.style = Paint.Style.STROKE; iconPaint.strokeWidth = 1.8f * dp; iconPaint.color = color
    tmpRect.set(cx - r * 0.72f, cy - r * 0.72f, cx + r * 0.72f, cy + r * 0.92f)
    c.drawRoundRect(tmpRect, 2.5f * dp, 2.5f * dp, iconPaint)
    tmpRect.set(cx - r * 0.35f, cy - r * 0.95f, cx + r * 0.35f, cy - r * 0.52f)
    c.drawRoundRect(tmpRect, 1.5f * dp, 1.5f * dp, iconPaint)
    c.drawLine(cx - r * 0.36f, cy + r * 0.05f, cx + r * 0.36f, cy + r * 0.05f, iconPaint)
    c.drawLine(cx - r * 0.36f, cy + r * 0.42f, cx + r * 0.2f, cy + r * 0.42f, iconPaint)
  }

  private fun drawGearIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    iconPaint.style = Paint.Style.STROKE; iconPaint.strokeWidth = 1.8f * dp; iconPaint.color = color
    c.drawCircle(cx, cy, r * 0.42f, iconPaint)
    for (i in 0 until 6) {
      val ang = Math.toRadians(i * 60.0)
      c.drawLine((cx + kotlin.math.cos(ang) * r * 0.62f).toFloat(), (cy + kotlin.math.sin(ang) * r * 0.62f).toFloat(), (cx + kotlin.math.cos(ang) * r * 0.9f).toFloat(), (cy + kotlin.math.sin(ang) * r * 0.9f).toFloat(), iconPaint)
    }
  }

  private fun drawChevronDownIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    iconPaint.style = Paint.Style.STROKE; iconPaint.strokeWidth = 2f * dp; iconPaint.color = color
    iconPath.reset(); iconPath.moveTo(cx - r * 0.75f, cy - r * 0.25f); iconPath.lineTo(cx, cy + r * 0.4f); iconPath.lineTo(cx + r * 0.75f, cy - r * 0.25f); c.drawPath(iconPath, iconPaint)
  }

  private fun drawShiftIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int, mode: Int) {
    iconPaint.color = color; iconPaint.strokeWidth = 1.9f * dp
    iconPaint.style = if (mode == 0) Paint.Style.STROKE else Paint.Style.FILL_AND_STROKE
    iconPath.reset()
    iconPath.moveTo(cx, cy - r * 0.85f); iconPath.lineTo(cx + r * 0.82f, cy + r * 0.05f); iconPath.lineTo(cx + r * 0.36f, cy + r * 0.05f)
    iconPath.lineTo(cx + r * 0.36f, cy + r * 0.7f); iconPath.lineTo(cx - r * 0.36f, cy + r * 0.7f); iconPath.lineTo(cx - r * 0.36f, cy + r * 0.05f)
    iconPath.lineTo(cx - r * 0.82f, cy + r * 0.05f); iconPath.close()
    c.drawPath(iconPath, iconPaint)
    if (mode == 2) { iconPaint.style = Paint.Style.FILL; c.drawRect(cx - r * 0.5f, cy + r * 0.9f, cx + r * 0.5f, cy + r * 1.1f, iconPaint) }
  }

  private fun drawBackspaceIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    iconPaint.style = Paint.Style.STROKE; iconPaint.strokeWidth = 1.85f * dp; iconPaint.color = color
    iconPath.reset(); iconPath.moveTo(cx - r * 0.95f, cy); iconPath.lineTo(cx - r * 0.4f, cy - r * 0.62f); iconPath.lineTo(cx + r * 0.88f, cy - r * 0.62f)
    iconPath.lineTo(cx + r * 0.88f, cy + r * 0.62f); iconPath.lineTo(cx - r * 0.4f, cy + r * 0.62f); iconPath.close(); c.drawPath(iconPath, iconPaint)
    c.drawLine(cx - r * 0.1f, cy - r * 0.25f, cx + r * 0.45f, cy + r * 0.25f, iconPaint)
    c.drawLine(cx + r * 0.45f, cy - r * 0.25f, cx - r * 0.1f, cy + r * 0.25f, iconPaint)
  }

  private fun drawGlobeIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    iconPaint.style = Paint.Style.STROKE; iconPaint.strokeWidth = 1.7f * dp; iconPaint.color = color
    c.drawCircle(cx, cy, r, iconPaint); tmpRect.set(cx - r * 0.45f, cy - r, cx + r * 0.45f, cy + r); c.drawOval(tmpRect, iconPaint); c.drawLine(cx - r, cy, cx + r, cy, iconPaint)
  }

  private fun drawEnterIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    iconPaint.style = Paint.Style.STROKE; iconPaint.strokeWidth = 2.1f * dp; iconPaint.color = color
    iconPath.reset(); iconPath.moveTo(cx + r * 0.75f, cy - r * 0.45f); iconPath.lineTo(cx + r * 0.75f, cy + r * 0.22f); iconPath.lineTo(cx - r * 0.65f, cy + r * 0.22f); c.drawPath(iconPath, iconPaint)
    iconPath.reset(); iconPath.moveTo(cx - r * 0.25f, cy - r * 0.18f); iconPath.lineTo(cx - r * 0.72f, cy + r * 0.22f); iconPath.lineTo(cx - r * 0.25f, cy + r * 0.62f); c.drawPath(iconPath, iconPaint)
  }

  private fun drawCloseIcon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    iconPaint.style = Paint.Style.STROKE; iconPaint.strokeWidth = 1.85f * dp; iconPaint.color = color
    c.drawLine(cx - r, cy - r, cx + r, cy + r, iconPaint); c.drawLine(cx + r, cy - r, cx - r, cy + r, iconPaint)
  }

  private fun beginKeyPress(x: Float, y: Float, pointerId: Int) {
    handler.removeCallbacks(repeatBackspace); handler.removeCallbacks(spaceLongPress)
    longPressHandled = false; isDragging = false; downY = y; lastY = y
    activePointerId = pointerId
    activeKey = keys.firstOrNull { it.rect.contains(x, y) }
    activeClipIdx = -1; activeClipDelete = false

    if (activeKey == null && mode == PanelMode.CLIPBOARD) {
      val bodyTop = bodyTopY + 34f * dp + 7f * dp
      val bottomY = listBottomY
      if (y in bodyTop..bottomY) {
        val card = clipCards.firstOrNull { it.cardRect.contains(x, y) }
        if (card != null) {
          activeClipIdx = card.index
          activeClipDelete = card.deleteRect.contains(x, y)
        }
      }
    }

    if (activeKey != null) {
      if (petId != KeyboardPets.PET_NONE) lastPetReactMs = SystemClock.uptimeMillis()
      vibrateTap()
      playTapSound(activeKey?.kind)
      if (activeKey?.kind == Kind.BACKSPACE) {
        onKeyAction?.invoke(Action.Backspace)
        handler.postDelayed(repeatBackspace, 340L)
      } else if (activeKey?.kind == Kind.SPACE) {
        handler.postDelayed(spaceLongPress, 450L)
      }
    } else if (activeClipIdx >= 0) {
      if (petId != KeyboardPets.PET_NONE) lastPetReactMs = SystemClock.uptimeMillis()
      vibrateTap()
      playTapSound(null)
    }
    invalidate()
  }

  private fun finishCurrentPress() {
    handler.removeCallbacks(repeatBackspace); handler.removeCallbacks(spaceLongPress)
    val releasedKey = activeKey
    val relClipIdx = activeClipIdx
    val relClipDel = activeClipDelete
    activeKey = null; activeClipIdx = -1; activeClipDelete = false
    activePointerId = MotionEvent.INVALID_POINTER_ID

    if (!isDragging) {
      if (releasedKey != null && !longPressHandled) {
        dispatchKey(releasedKey)
      } else if (relClipIdx >= 0 && relClipIdx in clipItems.indices) {
        if (relClipDel) onKeyAction?.invoke(Action.DeleteClip(relClipIdx))
        else onKeyAction?.invoke(Action.Text(clipItems[relClipIdx]))
      }
    }
    invalidate()
  }

  override fun onTouchEvent(event: MotionEvent): Boolean {
    when (event.actionMasked) {
      MotionEvent.ACTION_DOWN -> {
        beginKeyPress(event.x, event.y, event.getPointerId(0))
        return true
      }
      MotionEvent.ACTION_POINTER_DOWN -> {
        // Multi-touch roll-over: commit the first thumb's key immediately and start the second thumb's key!
        val idx = event.actionIndex
        if (activeKey != null && !longPressHandled && !isDragging) finishCurrentPress()
        beginKeyPress(event.getX(idx), event.getY(idx), event.getPointerId(idx))
        return true
      }
      MotionEvent.ACTION_MOVE -> {
        val pIdx = event.findPointerIndex(activePointerId)
        if (pIdx < 0) return true
        val mx = event.getX(pIdx); val my = event.getY(pIdx)
        if (mode == PanelMode.CLIPBOARD && activeKey == null && abs(my - downY) > 8f * dp) {
          isDragging = true
          activeClipIdx = -1
          clipScrollY = (clipScrollY - (my - lastY)).coerceIn(0f, maxClipScrollY)
          lastY = my
          rebuildKeys(width)
          invalidate()
          return true
        }
        val hit = keys.firstOrNull { it.rect.contains(mx, my) }
        if (hit !== activeKey && activeKey?.kind != Kind.BACKSPACE && activeKey?.kind != Kind.SPACE) {
          activeKey = hit
          invalidate()
        }
        return true
      }
      MotionEvent.ACTION_POINTER_UP -> {
        val idx = event.actionIndex
        if (event.getPointerId(idx) == activePointerId) finishCurrentPress()
        return true
      }
      MotionEvent.ACTION_UP -> {
        if (activePointerId != MotionEvent.INVALID_POINTER_ID) finishCurrentPress()
        return true
      }
      MotionEvent.ACTION_CANCEL -> {
        handler.removeCallbacks(repeatBackspace); handler.removeCallbacks(spaceLongPress)
        activeKey = null; activeClipIdx = -1; activeClipDelete = false
        activePointerId = MotionEvent.INVALID_POINTER_ID
        invalidate()
        return true
      }
    }
    return super.onTouchEvent(event)
  }

  private fun dispatchKey(k: KeyRect) {
    when (k.kind) {
      Kind.CHAR -> onKeyAction?.invoke(Action.Char(k.ch))
      Kind.TEXT -> onKeyAction?.invoke(Action.Text(k.textValue))
      Kind.SHIFT -> setShift((shiftMode + 1) % 3)
      Kind.LAYER -> setLayer(k.target)
      Kind.TOGGLE_EMOJI -> {
        mode = if (mode == PanelMode.EMOJI) PanelMode.KEYS else PanelMode.EMOJI
        rebuildKeys(width)
      }
      Kind.TOGGLE_CLIP -> {
        mode = if (mode == PanelMode.CLIPBOARD) PanelMode.KEYS else PanelMode.CLIPBOARD
        clipScrollY = 0f
        rebuildKeys(width)
      }
      Kind.EMOJI_CAT -> {
        emojiCat = k.target
        rebuildKeys(width)
      }
      Kind.PASTE_LATEST -> clipItems.firstOrNull()?.let { onKeyAction?.invoke(Action.Text(it)) }
      Kind.CLEAR_CLIPS -> onKeyAction?.invoke(Action.ClearClips)
      Kind.SPACE -> onKeyAction?.invoke(Action.Space)
      Kind.ENTER -> onKeyAction?.invoke(Action.Enter)
      Kind.GLOBE -> onKeyAction?.invoke(Action.SwitchIme)
      Kind.SETTINGS -> onKeyAction?.invoke(Action.Settings)
      Kind.HIDE -> onKeyAction?.invoke(Action.Hide)
      Kind.BACKSPACE -> Unit
    }
  }

  private fun playTapSound(kind: Kind?) {
    if (!soundEnabled) return
    val player = soundPlayer ?: KeySoundPlayer(context.applicationContext).also { soundPlayer = it }
    val role = when (kind) {
      Kind.SPACE -> KeySoundPlayer.ROLE_SPACE
      Kind.BACKSPACE -> KeySoundPlayer.ROLE_DELETE
      Kind.ENTER -> KeySoundPlayer.ROLE_ENTER
      else -> KeySoundPlayer.ROLE_KEY
    }
    player.play(role, soundStyle)
  }

  fun releaseAudio() {
    soundPlayer?.release()
    soundPlayer = null
    mediaThread?.quitSafely()
    mediaThread = null
    mediaHandler = null
    baseCache?.recycle()
    baseCache = null
    baseCanvas = null
    customPhotoBmp?.recycle()
    customPhotoBmp = null
    photoMatrixBmp = null
  }

  private fun vibrateTap() {
    if (!hapticEnabled || vibrator?.hasVibrator() != true) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) vibrator.vibrate(VibrationEffect.createOneShot(10L, VibrationEffect.DEFAULT_AMPLITUDE))
    else @Suppress("DEPRECATION") vibrator.vibrate(10L)
  }
}

// ============================================================================
// 4. COMPANION SETUP & LIVE TEST ACTIVITY (MainActivity)
// ============================================================================

private enum class StudioTab { STUDIO, THEMES, CONTROLS }

private val StarUiFontFamily = FontFamily(Font(R.font.be_vietnam_pro, FontWeight.Normal))
private val StarMonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

private val StarTypography = Typography(
  headlineSmall = Typography().headlineSmall.copy(fontFamily = StarUiFontFamily, fontWeight = FontWeight.Bold),
  titleLarge = Typography().titleLarge.copy(fontFamily = StarUiFontFamily, fontWeight = FontWeight.Bold),
  titleMedium = Typography().titleMedium.copy(fontFamily = StarUiFontFamily, fontWeight = FontWeight.SemiBold),
  bodyLarge = Typography().bodyLarge.copy(fontFamily = StarUiFontFamily),
  bodyMedium = Typography().bodyMedium.copy(fontFamily = StarUiFontFamily),
  labelLarge = Typography().labelLarge.copy(fontFamily = StarUiFontFamily, fontWeight = FontWeight.SemiBold),
  labelMedium = Typography().labelMedium.copy(fontFamily = StarUiFontFamily),
  labelSmall = Typography().labelSmall.copy(fontFamily = StarMonoFontFamily, letterSpacing = 0.4.sp),
)

private val StarDarkColorScheme = darkColorScheme(
  primary = Color(0xFFFFD54F),
  onPrimary = Color(0xFF2C1E00),
  primaryContainer = Color(0xFF4F3800),
  onPrimaryContainer = Color(0xFFFFE89E),
  secondary = Color(0xFFFFC145),
  onSecondary = Color(0xFF2E1E00),
  secondaryContainer = Color(0xFF3E3015),
  onSecondaryContainer = Color(0xFFFFE49A),
  tertiary = Color(0xFF8BE0FF),
  onTertiary = Color(0xFF002735),
  tertiaryContainer = Color(0xFF14384A),
  onTertiaryContainer = Color(0xFFC2EEFF),
  background = Color(0xFF0C101E),
  onBackground = Color(0xFFF9F4E8),
  surface = Color(0xFF0C101E),
  onSurface = Color(0xFFF9F4E8),
  surfaceVariant = Color(0xFF21253B),
  onSurfaceVariant = Color(0xFFCFC8B6),
  surfaceContainerLowest = Color(0xFF080B15),
  surfaceContainerLow = Color(0xFF13172A),
  surfaceContainer = Color(0xFF191E34),
  surfaceContainerHigh = Color(0xFF202640),
  surfaceContainerHighest = Color(0xFF29304E),
  outline = Color(0xFF726A58),
  outlineVariant = Color(0xFF3A3E57),
)

private val StarLightColorScheme = lightColorScheme(
  primary = Color(0xFFB37400),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFFFE28A),
  onPrimaryContainer = Color(0xFF2D1B00),
  secondary = Color(0xFF8E5F0C),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFFFECC0),
  onSecondaryContainer = Color(0xFF2B1C00),
  tertiary = Color(0xFF006783),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFC5EEFF),
  onTertiaryContainer = Color(0xFF002430),
  background = Color(0xFFFFFBF0),
  onBackground = Color(0xFF211B10),
  surface = Color(0xFFFFFBF0),
  onSurface = Color(0xFF211B10),
  surfaceVariant = Color(0xFFF4E7CA),
  onSurfaceVariant = Color(0xFF5D533E),
  surfaceContainerLowest = Color(0xFFFFFFFF),
  surfaceContainerLow = Color(0xFFFFF5DF),
  surfaceContainer = Color(0xFFFEEDCA),
  surfaceContainerHigh = Color(0xFFF7E4BA),
  surfaceContainerHighest = Color(0xFFEFDAA8),
  outline = Color(0xFF86795C),
  outlineVariant = Color(0xFFE2D2AE),
)

@Composable
fun StarAppTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = if (darkTheme) StarDarkColorScheme else StarLightColorScheme,
    typography = StarTypography,
    content = content,
  )
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      window.attributes = window.attributes.apply {
        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
      }
    }
    applyAutoFullScreen()
    setContent {
      StarAppTheme { CompanionSetupScreen() }
    }
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) applyAutoFullScreen()
  }

  private fun applyAutoFullScreen() {
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(WindowInsetsCompat.Type.systemBars())
  }
}

@Composable
fun CompanionSetupScreen() {
  val ctx = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val windowInfo = LocalWindowInfo.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var status by remember { mutableStateOf(queryImeStatus(ctx)) }
  var prevEnabled by remember { mutableStateOf(status.isEnabled) }
  var prevSelected by remember { mutableStateOf(status.isSelected) }
  var settings by remember { mutableStateOf(KeyboardPrefs.read(ctx)) }
  var clipCount by remember { mutableIntStateOf(KeyboardPrefs.readClips(ctx).size) }
  var testText by remember { mutableStateOf("") }
  var activeTab by remember { mutableStateOf(StudioTab.STUDIO) }
  var isImportingMedia by remember { mutableStateOf(false) }
  var customPreviewBmp by remember { mutableStateOf<ImageBitmap?>(null) }
  val soundPreviewer = remember { KeySoundPlayer(ctx.applicationContext) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        isImportingMedia = true
        val ok = KeyboardMediaHelper.importPhoto(ctx, uri)
        isImportingMedia = false
        if (ok) {
          val updated = settings.copy(
            customBgType = KeyboardPrefs.CUSTOM_BG_IMAGE,
            customBgVersion = System.currentTimeMillis(),
            bgOffsetX = 0f,
            bgOffsetY = 0f,
            bgScale = 1f,
          )
          settings = updated
          KeyboardPrefs.update(ctx, updated)
          snackbarHostState.showSnackbar(ctx.getString(R.string.custom_bg_import_ok), duration = SnackbarDuration.Short)
        } else {
          snackbarHostState.showSnackbar(ctx.getString(R.string.custom_bg_import_fail), duration = SnackbarDuration.Short)
        }
      }
    }
  }

  val videoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        isImportingMedia = true
        val ok = KeyboardMediaHelper.importVideo(ctx, uri)
        isImportingMedia = false
        if (ok) {
          val updated = settings.copy(
            customBgType = KeyboardPrefs.CUSTOM_BG_VIDEO,
            customBgVersion = System.currentTimeMillis(),
            bgOffsetX = 0f,
            bgOffsetY = 0f,
            bgScale = 1f,
          )
          settings = updated
          KeyboardPrefs.update(ctx, updated)
          snackbarHostState.showSnackbar(ctx.getString(R.string.custom_bg_import_ok), duration = SnackbarDuration.Short)
        } else {
          snackbarHostState.showSnackbar(ctx.getString(R.string.custom_bg_import_fail), duration = SnackbarDuration.Short)
        }
      }
    }
  }

  LaunchedEffect(settings.customBgType, settings.customBgVersion) {
    customPreviewBmp = if (settings.customBgType != KeyboardPrefs.CUSTOM_BG_NONE) {
      KeyboardMediaHelper.loadPreviewBitmap(ctx, settings.customBgType)?.asImageBitmap()
    } else null
  }

  fun refreshStatusAndNotify() {
    val latest = queryImeStatus(ctx)
    status = latest
    if (latest.isEnabled && latest.isSelected && !(prevEnabled && prevSelected)) {
      scope.launch {
        snackbarHostState.showSnackbar(
          message = ctx.getString(R.string.notice_keyboard_active),
          duration = SnackbarDuration.Short,
        )
      }
    } else if (latest.isEnabled && !prevEnabled && !latest.isSelected) {
      scope.launch {
        snackbarHostState.showSnackbar(
          message = ctx.getString(R.string.notice_keyboard_enabled),
          duration = SnackbarDuration.Short,
        )
      }
    }
    prevEnabled = latest.isEnabled
    prevSelected = latest.isSelected
  }

  DisposableEffect(Unit) {
    onDispose { soundPreviewer.release() }
  }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    refreshStatusAndNotify()
    settings = KeyboardPrefs.read(ctx)
    clipCount = KeyboardPrefs.readClips(ctx).size
  }

  LaunchedEffect(windowInfo.isWindowFocused) {
    if (windowInfo.isWindowFocused) {
      refreshStatusAndNotify()
    }
  }

  BackHandler(enabled = activeTab != StudioTab.STUDIO) {
    activeTab = StudioTab.STUDIO
  }

  val activePalette = remember(settings.themeId) { KeyboardThemes.resolve(ctx, settings.themeId) }
  val starPrimaryGlow = colors.primary.copy(alpha = 0.24f)
  val ambientGlow by animateColorAsState(
    targetValue = Color(activePalette.accent).copy(alpha = 0.12f),
    animationSpec = spring(stiffness = 300f),
    label = "ambientGlow",
  )

  val navItems = remember {
    listOf(
      Triple(StudioTab.STUDIO, R.string.nav_studio, Icons.Filled.Keyboard to Icons.Outlined.Keyboard),
      Triple(StudioTab.THEMES, R.string.nav_themes, Icons.Filled.Palette to Icons.Outlined.Palette),
      Triple(StudioTab.CONTROLS, R.string.nav_controls, Icons.Filled.Tune to Icons.Outlined.Tune),
    )
  }

  BoxWithConstraints(
    Modifier
      .fillMaxSize()
      .background(colors.background)
      .drawBehind {
        val maxDim = max(size.width, size.height)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(starPrimaryGlow, Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.08f),
            radius = maxDim * 0.68f,
          ),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(ambientGlow, Color.Transparent),
            center = Offset(size.width * 0.12f, size.height * 0.88f),
            radius = maxDim * 0.55f,
          ),
        )
        val glints = listOf(
          Triple(0.86f, 0.11f, 18f),
          Triple(0.73f, 0.06f, 10f),
          Triple(0.14f, 0.18f, 11f),
        )
        for ((rx, ry, outerR) in glints) {
          val cx = size.width * rx
          val cy = size.height * ry
          val innerR = outerR * 0.24f
          val starPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(cx, cy - outerR)
            lineTo(cx + innerR, cy - innerR)
            lineTo(cx + outerR, cy)
            lineTo(cx + innerR, cy + innerR)
            lineTo(cx, cy + outerR)
            lineTo(cx - innerR, cy + innerR)
            lineTo(cx - outerR, cy)
            lineTo(cx - innerR, cy - innerR)
            close()
          }
          drawPath(starPath, color = colors.primary.copy(alpha = 0.20f))
        }
      },
  ) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = colors.surfaceContainer.copy(alpha = 0.94f),
            windowInsets = WindowInsets.navigationBars,
          ) {
            navItems.forEach { (tab, labelRes, icons) ->
              val label = stringResource(labelRes)
              val selected = activeTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { activeTab = tab },
                icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = colors.surfaceContainer.copy(alpha = 0.82f),
            modifier = Modifier.fillMaxHeight().padding(vertical = 12.dp),
          ) {
            Spacer(Modifier.height(8.dp))
            navItems.forEach { (tab, labelRes, icons) ->
              val label = stringResource(labelRes)
              val selected = activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { activeTab = tab },
                icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }

        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
          Column(
            Modifier
              .widthIn(max = 680.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            StudioTopBar(
              status = status,
              onStatusClick = {
                if (!status.isEnabled) {
                  ctx.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                } else if (!status.isSelected) {
                  (ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
                } else {
                  activeTab = StudioTab.STUDIO
                }
              },
            )

            Crossfade(
              targetState = activeTab,
              animationSpec = tween(durationMillis = 180),
              label = "studioTabCrossfade",
            ) { tab ->
              when (tab) {
                StudioTab.STUDIO -> StudioHomeTab(
                  status = status,
                  settings = settings,
                  activePalette = activePalette,
                  testText = testText,
                  onTestTextChange = { testText = it },
                  onOpenSettings = { ctx.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                  onOpenPicker = { (ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() },
                  onJumpTab = { activeTab = it },
                )
                StudioTab.THEMES -> ThemesStudioTab(
                  settings = settings,
                  activePalette = activePalette,
                  customPreviewBmp = customPreviewBmp,
                  isImportingMedia = isImportingMedia,
                  onSelectTheme = { themeId ->
                    settings = settings.copy(themeId = themeId)
                    KeyboardPrefs.update(ctx, settings)
                  },
                  onSelectFont = { fontId ->
                    settings = settings.copy(fontId = fontId)
                    KeyboardPrefs.update(ctx, settings)
                  },
                  onSelectPet = { petId ->
                    settings = settings.copy(petId = petId)
                    KeyboardPrefs.update(ctx, settings)
                  },
                  onPickPhoto = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
                  onPickVideo = {
                    videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                  },
                  onClearCustomBg = {
                    KeyboardMediaHelper.clearCustomMedia(ctx)
                    val updated = settings.copy(
                      customBgType = KeyboardPrefs.CUSTOM_BG_NONE,
                      customBgVersion = System.currentTimeMillis(),
                      bgOffsetX = 0f,
                      bgOffsetY = 0f,
                      bgScale = 1f,
                    )
                    settings = updated
                    KeyboardPrefs.update(ctx, updated)
                  },
                  onDimChange = { dim ->
                    val updated = settings.copy(customBgDim = dim)
                    settings = updated
                    KeyboardPrefs.update(ctx, updated)
                  },
                  onBgTransformChange = { ox, oy, scale ->
                    val updated = settings.copy(
                      bgOffsetX = ox.coerceIn(-1f, 1f),
                      bgOffsetY = oy.coerceIn(-1f, 1f),
                      bgScale = scale.coerceIn(1f, 2.5f),
                    )
                    settings = updated
                    KeyboardPrefs.update(ctx, updated)
                  },
                  onVideoSoundToggle = { enabled ->
                    val updated = settings.copy(videoSoundEnabled = enabled)
                    settings = updated
                    KeyboardPrefs.update(ctx, updated)
                  },
                  onVideoVolumeChange = { vol ->
                    val updated = settings.copy(videoVolume = vol)
                    settings = updated
                    KeyboardPrefs.update(ctx, updated)
                  },
                )
                StudioTab.CONTROLS -> ControlsStudioTab(
                  settings = settings,
                  clipCount = clipCount,
                  onUpdateSettings = { updated ->
                    settings = updated
                    KeyboardPrefs.update(ctx, updated)
                  },
                  onPreviewSound = { styleId ->
                    soundPreviewer.play(KeySoundPlayer.ROLE_KEY, styleId, preview = true)
                  },
                  onClearClips = {
                    KeyboardPrefs.saveClips(ctx, emptyList())
                    clipCount = 0
                  },
                )
              }
            }
            Spacer(Modifier.height(8.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun StudioTopBar(status: ImeStatus, onStatusClick: () -> Unit) {
  val colors = MaterialTheme.colorScheme
  val ready = status.isEnabled && status.isSelected
  Row(
    Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Image(
        painter = painterResource(R.drawable.vibekey_icon_1795950439848),
        contentDescription = "Star Keyboard icon",
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)),
      )
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Surface(shape = RoundedCornerShape(50), color = colors.primaryContainer) {
            Text(
              stringResource(R.string.version_badge),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = colors.onPrimaryContainer,
              softWrap = false,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          stringResource(R.string.hero_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    if (ready) {
      Surface(
        onClick = onStatusClick,
        shape = RoundedCornerShape(50),
        color = colors.tertiaryContainer,
        border = BorderStroke(1.dp, colors.tertiary.copy(alpha = 0.35f)),
      ) {
        Row(
          Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = colors.onTertiaryContainer,
            modifier = Modifier.size(14.dp),
          )
          Text(
            stringResource(R.string.status_ready),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onTertiaryContainer,
            softWrap = false,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun StudioHomeTab(
  status: ImeStatus,
  settings: KeyboardSettings,
  activePalette: KeyboardThemeColors,
  testText: String,
  onTestTextChange: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onOpenPicker: () -> Unit,
  onJumpTab: (StudioTab) -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val stepsDone = (if (status.isEnabled) 1 else 0) + (if (status.isSelected) 1 else 0)
  val ready = stepsDone == 2

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    if (!ready) {
      Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f)),
      ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Keyboard, null, tint = colors.primary)
              Text(
                stringResource(R.string.setup_section_title),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Surface(shape = RoundedCornerShape(50), color = colors.primaryContainer) {
              Text(
                stringResource(R.string.setup_progress_label, stepsDone),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onPrimaryContainer,
                softWrap = false,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
          LinearProgressIndicator(
            progress = { stepsDone / 2f },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
          )
          StepRow(
            title = stringResource(R.string.step_1_title),
            desc = stringResource(R.string.step_1_desc),
            done = status.isEnabled,
            doneText = stringResource(R.string.step_1_done),
            btnText = stringResource(R.string.step_1_button),
            enabled = true,
            tag = "enable_keyboard_button",
            onClick = onOpenSettings,
          )
          HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
          StepRow(
            title = stringResource(R.string.step_2_title),
            desc = stringResource(R.string.step_2_desc),
            done = status.isSelected,
            doneText = stringResource(R.string.step_2_done),
            btnText = stringResource(R.string.step_2_button),
            enabled = status.isEnabled,
            tag = "select_keyboard_button",
            onClick = onOpenPicker,
          )
        }
      }
    } else {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.2f)),
      ) {
        Row(
          Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(shape = CircleShape, color = colors.primary, modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Filled.CheckCircle, null, tint = colors.onPrimary, modifier = Modifier.size(20.dp))
            }
          }
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.setup_all_set_title), style = MaterialTheme.typography.titleMedium, color = colors.onPrimaryContainer)
            Text(stringResource(R.string.setup_all_set_desc), style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer.copy(alpha = 0.8f))
          }
          FilledTonalButton(
            onClick = onOpenPicker,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.testTag("select_keyboard_button"),
          ) {
            Icon(Icons.Outlined.SwapHoriz, null, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.switch_keyboard_btn))
          }
        }
      }
    }

    ElevatedCard(
      shape = RoundedCornerShape(26.dp),
      colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow),
    ) {
      Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val wordCount by remember(testText) {
          derivedStateOf { testText.trim().split(Regex("\\s+")).count { it.isNotEmpty() } }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.SpaceBar, null, tint = colors.primary)
            Column {
              Text(stringResource(R.string.playground_title), style = MaterialTheme.typography.titleMedium)
              Text(
                stringResource(R.string.playground_stats, testText.length, wordCount),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
              )
            }
          }
          AnimatedVisibility(testText.isNotEmpty()) {
            IconButton(onClick = { onTestTextChange("") }, modifier = Modifier.testTag("clear_playground_button")) {
              Icon(Icons.Filled.Close, stringResource(R.string.playground_clear))
            }
          }
        }
        OutlinedTextField(
          value = testText,
          onValueChange = onTestTextChange,
          placeholder = { Text(stringResource(R.string.playground_hint)) },
          minLines = 3,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth().testTag("typing_playground_input"),
        )
        val phrases = listOf(
          stringResource(R.string.playground_chip_1),
          stringResource(R.string.playground_chip_2),
          stringResource(R.string.playground_chip_3),
        )
        Row(
          Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          phrases.forEach { sample ->
            AssistChip(
              onClick = {
                onTestTextChange(if (testText.isBlank()) sample else "$testText $sample")
              },
              label = { Text(sample, style = MaterialTheme.typography.labelMedium) },
            )
          }
        }
      }
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      val themePreset = KeyboardThemes.presets.getOrElse(settings.themeId) { KeyboardThemes.presets.first() }
      val themeQuickTitle = when (settings.customBgType) {
        KeyboardPrefs.CUSTOM_BG_IMAGE -> stringResource(R.string.custom_bg_photo_badge)
        KeyboardPrefs.CUSTOM_BG_VIDEO -> stringResource(R.string.custom_bg_video_badge)
        else -> stringResource(themePreset.nameRes)
      }
      Surface(
        onClick = { onJumpTab(StudioTab.THEMES) },
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.weight(1f),
      ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
              Box(Modifier.size(14.dp).clip(CircleShape).background(Color(activePalette.bg)))
              Box(Modifier.size(14.dp).clip(CircleShape).background(Color(activePalette.key)))
              Box(Modifier.size(14.dp).clip(CircleShape).background(Color(activePalette.accent)))
            }
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.quick_theme_label), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text(themeQuickTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }

      val soundLabel = if (!settings.soundEnabled) stringResource(R.string.sound_off_label) else when (settings.soundStyle) {
        KeySoundPlayer.STYLE_MECHANICAL -> stringResource(R.string.sound_mechanical)
        KeySoundPlayer.STYLE_POP -> stringResource(R.string.sound_pop)
        KeySoundPlayer.STYLE_TYPEWRITER -> stringResource(R.string.sound_typewriter)
        else -> stringResource(R.string.sound_system)
      }
      Surface(
        onClick = { onJumpTab(StudioTab.CONTROLS) },
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.weight(1f),
      ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Icon(
              if (settings.soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
              contentDescription = null,
              tint = if (settings.soundEnabled) colors.primary else colors.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.quick_sound_label), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text(soundLabel, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }

    WhatsNewCard()
  }
}

@Composable
private fun WhatsNewCard() {
  val colors = MaterialTheme.colorScheme
  val items = remember {
    listOf(
      Triple(Icons.Outlined.Image, R.string.whats_new_item_1_title, R.string.whats_new_item_1_desc),
      Triple(Icons.Outlined.TextFields, R.string.whats_new_item_2_title, R.string.whats_new_item_2_desc),
      Triple(Icons.Outlined.AutoAwesome, R.string.whats_new_item_3_title, R.string.whats_new_item_3_desc),
      Triple(Icons.Outlined.Layers, R.string.whats_new_item_4_title, R.string.whats_new_item_4_desc),
    )
  }
  ElevatedCard(
    shape = RoundedCornerShape(26.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow),
    modifier = Modifier.fillMaxWidth().testTag("whats_new_card"),
  ) {
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Outlined.NewReleases, null, tint = colors.primary)
          Column {
            Text(stringResource(R.string.whats_new_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.whats_new_subtitle), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
          }
        }
        Surface(shape = RoundedCornerShape(50), color = colors.primaryContainer) {
          Text(
            stringResource(R.string.version_badge),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onPrimaryContainer,
            softWrap = false,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
          )
        }
      }
      items.forEachIndexed { idx, (icon, titleRes, descRes) ->
        if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Surface(shape = RoundedCornerShape(10.dp), color = colors.secondaryContainer.copy(alpha = 0.65f), modifier = Modifier.size(32.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(icon, null, tint = colors.onSecondaryContainer, modifier = Modifier.size(17.dp))
            }
          }
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(titleRes), style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
            Text(stringResource(descRes), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
          }
        }
      }
    }
  }
}

@Composable
private fun ThemesStudioTab(
  settings: KeyboardSettings,
  activePalette: KeyboardThemeColors,
  customPreviewBmp: ImageBitmap?,
  isImportingMedia: Boolean,
  onSelectTheme: (Int) -> Unit,
  onSelectFont: (Int) -> Unit,
  onSelectPet: (Int) -> Unit,
  onPickPhoto: () -> Unit,
  onPickVideo: () -> Unit,
  onClearCustomBg: () -> Unit,
  onDimChange: (Int) -> Unit,
  onBgTransformChange: (Float, Float, Float) -> Unit,
  onVideoSoundToggle: (Boolean) -> Unit,
  onVideoVolumeChange: (Int) -> Unit,
) {
  val ctx = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val dark = isSystemInDarkTheme()
  val resolvedPalettes = remember(dark) {
    KeyboardThemes.presets.associate { it.id to KeyboardThemes.resolve(ctx, it.id) }
  }
  val animatedThemes = remember { KeyboardThemes.presets.filter { it.isAnimated } }
  val colorThemes = remember { KeyboardThemes.presets.filter { !it.isAnimated } }

  Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
    KeyboardFullMiniPreview(
      label = stringResource(R.string.theme_preview_label),
      palette = activePalette,
      themeId = settings.themeId,
      fontId = settings.fontId,
      customBgType = settings.customBgType,
      customPreviewBmp = customPreviewBmp,
      customBgDim = settings.customBgDim,
      bgOffsetX = settings.bgOffsetX,
      bgOffsetY = settings.bgOffsetY,
      bgScale = settings.bgScale,
      petId = settings.petId,
    )

    CustomMediaThemeCard(
      customBgType = settings.customBgType,
      customBgVersion = settings.customBgVersion,
      customPreviewBmp = customPreviewBmp,
      customBgDim = settings.customBgDim,
      bgOffsetX = settings.bgOffsetX,
      bgOffsetY = settings.bgOffsetY,
      bgScale = settings.bgScale,
      videoSoundEnabled = settings.videoSoundEnabled,
      videoVolume = settings.videoVolume,
      isImporting = isImportingMedia,
      onPickPhoto = onPickPhoto,
      onPickVideo = onPickVideo,
      onClear = onClearCustomBg,
      onDimChange = onDimChange,
      onBgTransformChange = onBgTransformChange,
      onVideoSoundToggle = onVideoSoundToggle,
      onVideoVolumeChange = onVideoVolumeChange,
    )

    PetCompanionSection(
      selectedPetId = settings.petId,
      onSelectPet = onSelectPet,
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(R.string.font_section_title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.font_section_desc), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
      }
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (rowFonts in KeyboardFonts.presets.chunked(2)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (fontPreset in rowFonts) {
              val selected = settings.fontId == fontPreset.id
              val sampleFamily = remember(fontPreset.id) { KeyboardFonts.resolveComposeFamily(fontPreset.id) }
              Surface(
                onClick = { onSelectFont(fontPreset.id) },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) colors.primaryContainer.copy(alpha = 0.68f) else colors.surfaceContainer,
                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f).testTag("font_option_${fontPreset.id}"),
              ) {
                Row(
                  Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.primary else colors.surfaceContainerHigh,
                    modifier = Modifier.size(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = "Aa",
                        fontFamily = sampleFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) colors.onPrimary else colors.onSurface,
                      )
                    }
                  }
                  Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                      text = stringResource(fontPreset.nameRes),
                      style = MaterialTheme.typography.labelLarge,
                      color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = stringResource(fontPreset.descRes),
                      style = MaterialTheme.typography.bodySmall,
                      color = if (selected) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Outlined.AutoAwesome, null, tint = colors.primary, modifier = Modifier.size(18.dp))
          Text(stringResource(R.string.theme_animated_title), style = MaterialTheme.typography.titleMedium)
        }
        Text(stringResource(R.string.theme_animated_desc), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
      }
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (rowThemes in animatedThemes.chunked(2)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (preset in rowThemes) {
              val previewColors = resolvedPalettes[preset.id] ?: activePalette
              KeyboardThemeSwatchCard(
                name = stringResource(preset.nameRes),
                palette = previewColors,
                selected = settings.themeId == preset.id,
                isAnimated = true,
                modifier = Modifier.weight(1f).testTag("theme_option_${preset.id}"),
                onClick = { onSelectTheme(preset.id) },
              )
            }
          }
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(R.string.theme_section_title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.theme_section_desc), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
      }
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (rowThemes in colorThemes.chunked(2)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (preset in rowThemes) {
              val previewColors = resolvedPalettes[preset.id] ?: activePalette
              KeyboardThemeSwatchCard(
                name = stringResource(preset.nameRes),
                palette = previewColors,
                selected = settings.themeId == preset.id,
                isAnimated = false,
                modifier = Modifier.weight(1f).testTag("theme_option_${preset.id}"),
                onClick = { onSelectTheme(preset.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PetCompanionSection(
  selectedPetId: Int,
  onSelectPet: (Int) -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val petAnim = rememberInfiniteTransition(label = "petCardCycle")
  val walkPhase by petAnim.animateFloat(
    initialValue = 0f,
    targetValue = (2.0 * PI).toFloat(),
    animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
    label = "petCardWalk",
  )

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Outlined.Pets, null, tint = colors.primary, modifier = Modifier.size(18.dp))
        Text(stringResource(R.string.pet_section_title), style = MaterialTheme.typography.titleMedium)
      }
      Text(stringResource(R.string.pet_section_desc), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      for (rowPets in KeyboardPets.presets.chunked(2)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          for (preset in rowPets) {
            val selected = selectedPetId == preset.id
            Surface(
              onClick = { onSelectPet(preset.id) },
              shape = RoundedCornerShape(18.dp),
              color = if (selected) colors.primaryContainer.copy(alpha = 0.68f) else colors.surfaceContainer,
              border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f)),
              modifier = Modifier.weight(1f).testTag("pet_option_${preset.id}"),
            ) {
              Row(
                Modifier.padding(11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) Color(preset.accentColor).copy(alpha = 0.24f) else colors.surfaceContainerHigh,
                  modifier = Modifier.size(44.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    if (preset.id == KeyboardPets.PET_NONE) {
                      Icon(Icons.Outlined.Pets, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    } else {
                      ComposeCanvas(Modifier.fillMaxSize()) {
                        drawIntoCanvas { canvas ->
                          KeyboardPetRenderer.drawPet(
                            canvas = canvas.nativeCanvas,
                            petId = preset.id,
                            cx = size.width * 0.46f,
                            groundY = size.height * 0.84f,
                            petHeightPx = size.height * 0.68f,
                            walkPhase = walkPhase,
                            walkSpeed = if (selected) 1f else 0.4f,
                            idleTime = walkPhase,
                            facingRight = true,
                          )
                        }
                      }
                    }
                  }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                  Text(
                    text = stringResource(preset.nameRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = stringResource(preset.descRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CustomMediaThemeCard(
  customBgType: Int,
  customBgVersion: Long,
  customPreviewBmp: ImageBitmap?,
  customBgDim: Int,
  bgOffsetX: Float,
  bgOffsetY: Float,
  bgScale: Float,
  videoSoundEnabled: Boolean,
  videoVolume: Int,
  isImporting: Boolean,
  onPickPhoto: () -> Unit,
  onPickVideo: () -> Unit,
  onClear: () -> Unit,
  onDimChange: (Int) -> Unit,
  onBgTransformChange: (Float, Float, Float) -> Unit,
  onVideoSoundToggle: (Boolean) -> Unit,
  onVideoVolumeChange: (Int) -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  var curOx by remember(customBgVersion) { mutableFloatStateOf(bgOffsetX) }
  var curOy by remember(customBgVersion) { mutableFloatStateOf(bgOffsetY) }
  var curScale by remember(customBgVersion) { mutableFloatStateOf(bgScale) }
  LaunchedEffect(bgOffsetX, bgOffsetY, bgScale) {
    curOx = bgOffsetX
    curOy = bgOffsetY
    curScale = bgScale
  }
  val bmpState by rememberUpdatedState(customPreviewBmp)
  val transformCallbackState by rememberUpdatedState(onBgTransformChange)
  val drawMatrix = remember { Matrix() }
  val drawPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG) }
  var frameBoxW by remember { mutableFloatStateOf(0f) }
  var frameBoxH by remember { mutableFloatStateOf(0f) }

  ElevatedCard(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow),
  ) {
    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(stringResource(R.string.custom_bg_title), style = MaterialTheme.typography.titleMedium)
          Text(stringResource(R.string.custom_bg_desc), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        if (isImporting) {
          CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
        } else if (customBgType != KeyboardPrefs.CUSTOM_BG_NONE) {
          OutlinedButton(
            onClick = onClear,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.testTag("clear_custom_bg_button"),
          ) {
            Icon(Icons.Outlined.Refresh, null, Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.custom_bg_reset), style = MaterialTheme.typography.labelMedium)
          }
        }
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilledTonalButton(
          onClick = onPickPhoto,
          enabled = !isImporting,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier.weight(1f).testTag("pick_photo_button"),
        ) {
          Icon(Icons.Outlined.Image, null, Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.custom_bg_pick_photo), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        FilledTonalButton(
          onClick = onPickVideo,
          enabled = !isImporting,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier.weight(1f).testTag("pick_video_button"),
        ) {
          Icon(Icons.Outlined.Movie, null, Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.custom_bg_pick_video), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }

      if (customBgType != KeyboardPrefs.CUSTOM_BG_NONE) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = colors.primaryContainer.copy(alpha = 0.5f),
        ) {
          Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              if (customBgType == KeyboardPrefs.CUSTOM_BG_VIDEO) Icons.Outlined.Movie else Icons.Outlined.Image,
              contentDescription = null,
              tint = colors.onPrimaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(
                if (customBgType == KeyboardPrefs.CUSTOM_BG_VIDEO) R.string.custom_bg_video_active
                else R.string.custom_bg_photo_active,
              ),
              style = MaterialTheme.typography.labelMedium,
              color = colors.onPrimaryContainer,
            )
          }
        }

        if (customPreviewBmp != null) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(stringResource(R.string.custom_bg_frame_title), style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.custom_bg_frame_hint), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
              }
              OutlinedButton(
                onClick = {
                  curOx = 0f
                  curOy = 0f
                  curScale = 1f
                  onBgTransformChange(0f, 0f, 1f)
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("recenter_bg_button"),
              ) {
                Icon(Icons.Outlined.CenterFocusStrong, null, Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.custom_bg_recenter), style = MaterialTheme.typography.labelMedium)
              }
            }

            Surface(
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.2.dp, colors.primary.copy(alpha = 0.55f)),
              color = Color(0xFF0E121D),
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.32f)
                .clip(RoundedCornerShape(18.dp))
                .testTag("bg_framing_box"),
            ) {
              ComposeCanvas(
                Modifier
                  .fillMaxSize()
                  .clipToBounds()
                  .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                      val bmp = bmpState ?: return@detectTransformGestures
                      if (frameBoxW <= 0f || frameBoxH <= 0f) return@detectTransformGestures
                      val nextScale = (curScale * zoom).coerceIn(1f, 2.5f)
                      val (slackX, slackY) = MediaCropMath.computeSlack(
                        bmp.width.toFloat(),
                        bmp.height.toFloat(),
                        frameBoxW,
                        frameBoxH,
                        nextScale,
                      )
                      val nextOx = if (slackX > 1f) (curOx + pan.x / slackX).coerceIn(-1f, 1f) else 0f
                      val nextOy = if (slackY > 1f) (curOy + pan.y / slackY).coerceIn(-1f, 1f) else 0f
                      curOx = nextOx
                      curOy = nextOy
                      curScale = nextScale
                      transformCallbackState(nextOx, nextOy, nextScale)
                    }
                  },
              ) {
                frameBoxW = size.width
                frameBoxH = size.height
                val androidBmp = customPreviewBmp.asAndroidBitmap()
                MediaCropMath.applyBitmapMatrix(
                  drawMatrix,
                  androidBmp.width.toFloat(),
                  androidBmp.height.toFloat(),
                  size.width,
                  size.height,
                  curOx,
                  curOy,
                  curScale,
                )
                drawIntoCanvas { canvas ->
                  canvas.nativeCanvas.drawBitmap(androidBmp, drawMatrix, drawPaint)
                }
                drawRect(Color.Black.copy(alpha = (customBgDim / 100f).coerceIn(0f, 0.75f)))
                val rowY = floatArrayOf(0.24f, 0.42f, 0.60f, 0.78f)
                for (ry in rowY) {
                  drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(size.width * 0.05f, size.height * ry),
                    end = Offset(size.width * 0.95f, size.height * ry),
                    strokeWidth = 1.dp.toPx(),
                  )
                }
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                stringResource(R.string.custom_bg_zoom_label, (curScale * 100f).toInt()),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
              )
              Slider(
                value = curScale,
                onValueChange = { nextScale ->
                  val clamped = nextScale.coerceIn(1f, 2.5f)
                  curScale = clamped
                  onBgTransformChange(curOx, curOy, clamped)
                },
                valueRange = 1f..2.5f,
                modifier = Modifier.testTag("bg_zoom_slider"),
              )
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            stringResource(R.string.custom_bg_dim_label, customBgDim),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
          )
          Slider(
            value = customBgDim.toFloat(),
            onValueChange = { onDimChange(it.toInt().coerceIn(0, 75)) },
            valueRange = 0f..75f,
            modifier = Modifier.testTag("custom_bg_dim_slider"),
          )
        }
        if (customBgType == KeyboardPrefs.CUSTOM_BG_VIDEO) {
          HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
          ToggleRow(
            icon = if (videoSoundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
            title = stringResource(R.string.custom_bg_video_sound_title),
            desc = stringResource(R.string.custom_bg_video_sound_desc),
            checked = videoSoundEnabled,
            tag = "video_sound_switch",
            onChange = onVideoSoundToggle,
          )
          AnimatedVisibility(videoSoundEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                stringResource(R.string.custom_bg_video_volume_label, videoVolume),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
              )
              Slider(
                value = videoVolume.toFloat(),
                onValueChange = { onVideoVolumeChange(it.toInt().coerceIn(0, 100)) },
                valueRange = 0f..100f,
                modifier = Modifier.testTag("video_volume_slider"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ControlsStudioTab(
  settings: KeyboardSettings,
  clipCount: Int,
  onUpdateSettings: (KeyboardSettings) -> Unit,
  onPreviewSound: (Int) -> Unit,
  onClearClips: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    ElevatedCard(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow),
    ) {
      Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ToggleRow(
          icon = Icons.Outlined.VolumeUp,
          title = stringResource(R.string.pref_sound_title),
          desc = stringResource(R.string.pref_sound_desc),
          checked = settings.soundEnabled,
          tag = "sound_switch",
        ) { enabled ->
          val updated = settings.copy(soundEnabled = enabled)
          onUpdateSettings(updated)
          if (enabled) onPreviewSound(updated.soundStyle)
        }

        AnimatedVisibility(settings.soundEnabled) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Outlined.GraphicEq, null, tint = colors.primary, modifier = Modifier.size(16.dp))
              Text(stringResource(R.string.sound_style_label), style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            }
            val soundProfiles = listOf(
              Triple(KeySoundPlayer.STYLE_SYSTEM, R.string.sound_system, R.string.sound_system_desc),
              Triple(KeySoundPlayer.STYLE_MECHANICAL, R.string.sound_mechanical, R.string.sound_mechanical_desc),
              Triple(KeySoundPlayer.STYLE_POP, R.string.sound_pop, R.string.sound_pop_desc),
              Triple(KeySoundPlayer.STYLE_TYPEWRITER, R.string.sound_typewriter, R.string.sound_typewriter_desc),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              for (rowItems in soundProfiles.chunked(2)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  for ((id, titleRes, descRes) in rowItems) {
                    val selected = settings.soundStyle == id
                    Surface(
                      onClick = {
                        onUpdateSettings(settings.copy(soundStyle = id))
                        onPreviewSound(id)
                      },
                      shape = RoundedCornerShape(16.dp),
                      color = if (selected) colors.primaryContainer.copy(alpha = 0.72f) else colors.surfaceContainer,
                      border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f)),
                      modifier = Modifier.weight(1f).testTag("sound_style_chip_$id"),
                    ) {
                      Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                          Text(
                            stringResource(titleRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                          )
                          if (selected) Icon(Icons.Filled.CheckCircle, null, tint = colors.primary, modifier = Modifier.size(16.dp))
                        }
                        Text(
                          stringResource(descRes),
                          style = MaterialTheme.typography.bodySmall,
                          color = if (selected) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    ElevatedCard(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow),
    ) {
      Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Outlined.Tune, null, tint = colors.primary)
          Text(stringResource(R.string.prefs_section_title), style = MaterialTheme.typography.titleMedium)
        }
        ToggleRow(
          icon = Icons.Outlined.Vibration,
          title = stringResource(R.string.pref_haptic_title),
          desc = stringResource(R.string.pref_haptic_desc),
          checked = settings.hapticEnabled,
          tag = "haptic_switch",
        ) { onUpdateSettings(settings.copy(hapticEnabled = it)) }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
        ToggleRow(
          icon = Icons.Outlined.TextFields,
          title = stringResource(R.string.pref_autocap_title),
          desc = stringResource(R.string.pref_autocap_desc),
          checked = settings.autoCapEnabled,
          tag = "autocap_switch",
        ) { onUpdateSettings(settings.copy(autoCapEnabled = it)) }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
        ToggleRow(
          icon = Icons.Filled.SpaceBar,
          title = stringResource(R.string.pref_doublespace_title),
          desc = stringResource(R.string.pref_doublespace_desc),
          checked = settings.doubleSpacePeriod,
          tag = "doublespace_switch",
        ) { onUpdateSettings(settings.copy(doubleSpacePeriod = it)) }
      }
    }

    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.surfaceContainer,
      border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
      Row(
        Modifier.fillMaxWidth().padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(shape = RoundedCornerShape(14.dp), color = colors.secondaryContainer, modifier = Modifier.size(42.dp)) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.ContentPaste, null, tint = colors.onSecondaryContainer, modifier = Modifier.size(20.dp))
          }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(stringResource(R.string.clipboard_vault_title), style = MaterialTheme.typography.titleMedium)
          Text(
            if (clipCount > 0) stringResource(R.string.clipboard_vault_count, clipCount)
            else stringResource(R.string.clipboard_vault_empty),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
        }
        if (clipCount > 0) {
          OutlinedButton(
            onClick = onClearClips,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("clear_clipboard_vault_button"),
          ) {
            Icon(Icons.Outlined.DeleteSweep, null, Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.clipboard_vault_clear))
          }
        }
      }
    }
  }
}

@Composable
private fun KeyboardFullMiniPreview(
  label: String,
  palette: KeyboardThemeColors,
  themeId: Int,
  fontId: Int,
  customBgType: Int,
  customPreviewBmp: ImageBitmap?,
  customBgDim: Int,
  bgOffsetX: Float,
  bgOffsetY: Float,
  bgScale: Float,
  petId: Int,
) {
  val keyFont = remember(fontId) { KeyboardFonts.resolveComposeFamily(fontId) }
  val isAnimated = customBgType == KeyboardPrefs.CUSTOM_BG_NONE && KeyboardThemes.isAnimated(themeId)
  val animPhase = if (isAnimated) {
    val transition = rememberInfiniteTransition(label = "kbPreviewMotion")
    val p by transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
      label = "kbPreviewPhase",
    )
    p
  } else 0f
  val petTimeSec = if (petId != KeyboardPets.PET_NONE) {
    val transition = rememberInfiniteTransition(label = "kbPreviewPetMotion")
    val sec by transition.animateFloat(
      initialValue = 0f,
      targetValue = 16f,
      animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart),
      label = "kbPreviewPetClock",
    )
    sec
  } else 0f

  val previewMatrix = remember { Matrix() }
  val previewPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG) }

  val hasMedia = customBgType != KeyboardPrefs.CUSTOM_BG_NONE && customPreviewBmp != null
  val bg by animateColorAsState(Color(palette.bg), label = "prevBg")
  val key by animateColorAsState(
    if (hasMedia) Color(KeyboardThemes.withAlpha(if (palette.isDarkSurface) palette.key else 0xFF1E222E.toInt(), 0xC4)) else Color(palette.key),
    label = "prevKey",
  )
  val modKey by animateColorAsState(
    if (hasMedia) Color(KeyboardThemes.withAlpha(if (palette.isDarkSurface) palette.modKey else 0xFF2A3142.toInt(), 0xCE)) else Color(palette.modKey),
    label = "prevMod",
  )
  val accent by animateColorAsState(Color(palette.accent), label = "prevAcc")
  val onAccent by animateColorAsState(Color(palette.onAccent), label = "prevOnAcc")
  val text by animateColorAsState(
    if (hasMedia && !palette.isDarkSurface) Color.White else Color(palette.text),
    label = "prevText",
  )
  val modText by animateColorAsState(
    if (hasMedia && !palette.isDarkSurface) Color(0xFFEAEFF7) else Color(palette.modText),
    label = "prevModText",
  )
  val muted by animateColorAsState(
    if (hasMedia && !palette.isDarkSurface) Color(0xFFD0D8E4) else Color(palette.muted),
    label = "prevMuted",
  )
  val pill by animateColorAsState(
    if (hasMedia) Color(KeyboardThemes.withAlpha(if (palette.isDarkSurface) palette.pill else 0xFF1A1F2B.toInt(), 0xE0)) else Color(palette.pill),
    label = "prevPill",
  )
  val border = if (hasMedia) Color(0x20FFFFFF) else Color(palette.keyBorder)
  val badgeLabel = when (customBgType) {
    KeyboardPrefs.CUSTOM_BG_IMAGE -> "★ $label · ${stringResource(R.string.custom_bg_photo_badge)}"
    KeyboardPrefs.CUSTOM_BG_VIDEO -> "★ $label · ${stringResource(R.string.custom_bg_video_badge)}"
    else -> "★ $label"
  }

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = bg,
    border = BorderStroke(1.dp, border),
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)),
  ) {
    Box(Modifier.fillMaxWidth()) {
      if (hasMedia && customPreviewBmp != null) {
        ComposeCanvas(Modifier.matchParentSize().clipToBounds()) {
          val androidBmp = customPreviewBmp.asAndroidBitmap()
          MediaCropMath.applyBitmapMatrix(
            previewMatrix,
            androidBmp.width.toFloat(),
            androidBmp.height.toFloat(),
            size.width,
            size.height,
            bgOffsetX,
            bgOffsetY,
            bgScale,
          )
          drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawBitmap(androidBmp, previewMatrix, previewPaint)
          }
          drawRect(Color.Black.copy(alpha = (customBgDim / 100f).coerceIn(0f, 0.75f)))
        }
      } else if (isAnimated && palette.animColors.size >= 2) {
        val gradColors = remember(palette) { palette.animColors.map { Color(it) } }
        Box(
          Modifier
            .matchParentSize()
            .drawBehind {
              drawRect(
                brush = Brush.linearGradient(
                  colors = gradColors,
                  start = Offset(size.width * (-0.2f + animPhase * 0.6f), 0f),
                  end = Offset(size.width * (0.8f + animPhase * 0.4f), size.height),
                ),
              )
              if (themeId == KeyboardThemes.THEME_STARFIELD) {
                for (i in 0 until 14) {
                  val sx = (((i * 29 + 11) % 100) / 100f + animPhase * 0.12f) % 1f * size.width
                  val sy = (((i * 47 + 19) % 100) / 100f) * size.height
                  drawCircle(
                    color = if (i % 3 == 0) Color(0xFFFFD54F).copy(alpha = 0.75f) else Color.White.copy(alpha = 0.65f),
                    radius = (1.4f + (i % 3) * 0.7f).dp.toPx(),
                    center = Offset(sx, sy),
                  )
                }
              }
            },
        )
      }

      Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Surface(shape = RoundedCornerShape(50), color = pill) {
            Text(
              text = badgeLabel,
              style = MaterialTheme.typography.labelSmall,
              color = modText,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(key))
            Box(Modifier.size(9.dp).clip(CircleShape).background(modKey))
            Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
          }
        }
        if (petId != KeyboardPets.PET_NONE) {
          ComposeCanvas(Modifier.fillMaxWidth().height(22.dp)) {
            drawIntoCanvas { canvas ->
              KeyboardPetRenderer.drawAnimatedPet(
                canvas = canvas.nativeCanvas,
                petId = petId,
                timeSec = petTimeSec,
                minX = 18.dp.toPx(),
                maxX = size.width - 18.dp.toPx(),
                groundY = size.height - 1.dp.toPx(),
                petHeightPx = 20.dp.toPx(),
                reactElapsedMs = -1L,
                dp = density,
              )
            }
          }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P").forEach { letter ->
            PreviewKeyCap(letter, key, border, text, keyFont, Modifier.weight(1f))
          }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").forEach { letter ->
            PreviewKeyCap(letter, key, border, text, keyFont, Modifier.weight(1f))
          }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          PreviewKeyCap("⇧", modKey, border, modText, keyFont, Modifier.weight(1.35f))
          listOf("Z", "X", "C", "V", "B", "N", "M").forEach { letter ->
            PreviewKeyCap(letter, key, border, text, keyFont, Modifier.weight(1f))
          }
          PreviewKeyCap("⌫", modKey, border, modText, keyFont, Modifier.weight(1.35f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
          PreviewKeyCap("?123", modKey, border, modText, keyFont, Modifier.weight(1.4f))
          PreviewKeyCap(",", modKey, border, modText, keyFont, Modifier.weight(0.8f))
          Surface(
            shape = RoundedCornerShape(15.dp),
            color = key,
            border = BorderStroke(0.5.dp, border),
            modifier = Modifier.weight(3.8f).height(30.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("English", style = MaterialTheme.typography.labelSmall, fontFamily = keyFont, color = muted)
            }
          }
          PreviewKeyCap(".", modKey, border, modText, keyFont, Modifier.weight(0.8f))
          Surface(
            shape = RoundedCornerShape(15.dp),
            color = accent,
            modifier = Modifier.weight(1.5f).height(30.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("Go", style = MaterialTheme.typography.labelSmall, fontFamily = keyFont, fontWeight = FontWeight.Bold, color = onAccent)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PreviewKeyCap(
  label: String,
  bgColor: Color,
  borderColor: Color,
  fgColor: Color,
  fontFamily: FontFamily,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(7.dp),
    color = bgColor,
    border = BorderStroke(0.5.dp, borderColor),
    modifier = modifier.height(30.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(label, style = MaterialTheme.typography.labelMedium, fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, color = fgColor, maxLines = 1)
    }
  }
}

@Composable
private fun KeyboardThemeSwatchCard(
  name: String,
  palette: KeyboardThemeColors,
  selected: Boolean,
  isAnimated: Boolean = false,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    color = if (selected) colors.primaryContainer.copy(alpha = 0.65f) else colors.surfaceContainer,
    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f)),
    modifier = modifier,
  ) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(palette.bg),
        border = BorderStroke(0.8.dp, Color(palette.keyBorder)),
        modifier = Modifier.fillMaxWidth().height(42.dp),
      ) {
        Box(Modifier.fillMaxSize()) {
          if (isAnimated && palette.animColors.size >= 2) {
            val bgGrad = remember(palette) { Brush.linearGradient(palette.animColors.map { Color(it) }) }
            Box(Modifier.fillMaxSize().background(bgGrad))
          }
          Row(
            Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Box(Modifier.weight(1f).height(18.dp).clip(RoundedCornerShape(5.dp)).background(Color(palette.key)))
            Box(Modifier.weight(1f).height(18.dp).clip(RoundedCornerShape(5.dp)).background(Color(palette.modKey)))
            Box(Modifier.weight(1.3f).height(18.dp).clip(RoundedCornerShape(9.dp)).background(Color(palette.accent)))
          }
        }
      }
      Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = name,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color = if (selected) colors.onPrimaryContainer else colors.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (isAnimated && !selected) {
          Surface(shape = RoundedCornerShape(50), color = colors.secondaryContainer) {
            Text(
              stringResource(R.string.theme_motion_badge),
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSecondaryContainer,
              softWrap = false,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
        if (selected) {
          Icon(Icons.Filled.CheckCircle, null, tint = colors.primary, modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}

@Composable
private fun StepRow(title: String, desc: String, done: Boolean, doneText: String, btnText: String, enabled: Boolean, tag: String, onClick: () -> Unit) {
  val colors = MaterialTheme.colorScheme
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Icon(if (done) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, null, tint = if (done) colors.tertiary else colors.onSurfaceVariant)
      Column(Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(if (done) doneText else desc, style = MaterialTheme.typography.bodyMedium, color = if (done) colors.tertiary else colors.onSurfaceVariant)
      }
    }
    if (!done) Button(onClick = onClick, enabled = enabled, contentPadding = PaddingValues(12.dp), modifier = Modifier.fillMaxWidth().testTag(tag)) { Text(btnText) }
    else FilledTonalButton(onClick = onClick, contentPadding = PaddingValues(10.dp), modifier = Modifier.fillMaxWidth().testTag(tag)) { Text(btnText) }
  }
}

@Composable
private fun ToggleRow(icon: ImageVector, title: String, desc: String, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
  val colors = MaterialTheme.colorScheme
  Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
    Row(Modifier.weight(1f).padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Surface(shape = RoundedCornerShape(12.dp), color = colors.secondaryContainer.copy(alpha = 0.65f), modifier = Modifier.size(38.dp)) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, null, tint = colors.onSecondaryContainer, modifier = Modifier.size(19.dp))
        }
      }
      Column {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(desc, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
      }
    }
    Switch(checked = checked, onCheckedChange = onChange, modifier = Modifier.testTag(tag))
  }
}
