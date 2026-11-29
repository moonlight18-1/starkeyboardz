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
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.text.InputType
import android.text.TextPaint
import android.text.TextUtils
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlin.math.PI
import kotlin.math.abs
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
)

object KeyboardPrefs {
  private const val PREFS = "starkeyboard_prefs"
  private const val CLIP_KEY = "clipboard_history_v1"
  private const val SEP = "\u001E"

  fun prefs(ctx: Context): SharedPreferences = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

  fun read(ctx: Context): KeyboardSettings = prefs(ctx).let {
    KeyboardSettings(
      hapticEnabled = it.getBoolean("haptic", true),
      autoCapEnabled = it.getBoolean("autocap", true),
      doubleSpacePeriod = it.getBoolean("doublespace", true),
      soundEnabled = it.getBoolean("sound_enabled", true),
      soundStyle = it.getInt("sound_style", 0).coerceIn(0, 3),
    )
  }

  fun update(ctx: Context, s: KeyboardSettings) {
    prefs(ctx).edit()
      .putBoolean("haptic", s.hapticEnabled)
      .putBoolean("autocap", s.autoCapEnabled)
      .putBoolean("doublespace", s.doubleSpacePeriod)
      .putBoolean("sound_enabled", s.soundEnabled)
      .putInt("sound_style", s.soundStyle.coerceIn(0, 3))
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

class StarKeyboardService : InputMethodService() {
  private lateinit var keyboardView: KeyboardCanvasView
  private lateinit var clipboardManager: ClipboardManager
  private var settings = KeyboardSettings()
  private var clips = mutableListOf<String>()
  private var isSensitive = false
  private var imeAction = EditorInfo.IME_ACTION_NONE
  private var lastSpaceMs = 0L

  private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
    settings = KeyboardPrefs.read(this)
    if (::keyboardView.isInitialized) {
      keyboardView.hapticEnabled = settings.hapticEnabled
      keyboardView.soundEnabled = settings.soundEnabled
      keyboardView.soundStyle = settings.soundStyle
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
    keyboardView = KeyboardCanvasView(this).apply {
      hapticEnabled = settings.hapticEnabled
      soundEnabled = settings.soundEnabled
      soundStyle = settings.soundStyle
      setClips(clips)
      setFieldState(0, isSensitive, actionLabelFor(imeAction), canSwitchIme())
      onKeyAction = { action -> handleKeyboardAction(action) }
    }
    return keyboardView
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
    if (::keyboardView.isInitialized) {
      keyboardView.setFieldState(
        layer = if (klass == InputType.TYPE_CLASS_NUMBER || klass == InputType.TYPE_CLASS_PHONE) 1 else 0,
        sensitive = isSensitive,
        actionLabel = actionLabelFor(imeAction),
        canSwitch = canSwitchIme(),
      )
      refreshAutoCaps(attribute)
    }
  }

  override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(editorInfo, restarting)
    settings = KeyboardPrefs.read(this)
    captureClipboard()
    if (::keyboardView.isInitialized) {
      keyboardView.hapticEnabled = settings.hapticEnabled
      keyboardView.soundEnabled = settings.soundEnabled
      keyboardView.soundStyle = settings.soundStyle
      keyboardView.setClips(clips)
      keyboardView.setFieldState(keyboardView.layer, isSensitive, actionLabelFor(imeAction), canSwitchIme())
      refreshAutoCaps(editorInfo)
    }
  }

  override fun onDestroy() {
    clipboardManager.removePrimaryClipChangedListener(clipListener)
    KeyboardPrefs.prefs(this).unregisterOnSharedPreferenceChangeListener(prefListener)
    if (::keyboardView.isInitialized) keyboardView.releaseAudio()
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
    if (::keyboardView.isInitialized) keyboardView.setClips(clips)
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
  var onKeyAction: ((Action) -> Unit)? = null
  var layer = 0; private set
  var shiftMode = 0; private set

  private var mode = PanelMode.KEYS
  private var emojiCat = 0
  private var isSensitive = false
  private var enterLabel = "ENTER"
  private var canSwitchIme = true
  private var bottomInsetPx = 0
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
  private var soundPlayer: KeySoundPlayer? = null
  private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
  } else {
    @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
  }

  private var baseCache: Bitmap? = null
  private var baseCanvas: Canvas? = null
  private var baseDirty = true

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

  private val uiTypeface: Typeface = runCatching {
    ResourcesCompat.getFont(context, R.font.be_vietnam_pro)
  }.getOrNull() ?: Typeface.create("sans-serif-medium", Typeface.NORMAL)

  private val monoTypeface: Typeface = runCatching {
    ResourcesCompat.getFont(context, R.font.jetbrains_mono)
  }.getOrNull() ?: Typeface.MONOSPACE

  private val boldTypeface: Typeface = Typeface.create(uiTypeface, Typeface.BOLD)

  private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 0.8f * dp }
  private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
  private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.DITHER_FLAG).apply { textAlign = Paint.Align.CENTER }
  private val tmpRect = RectF()
  private val iconPath = Path()

  private var cBg = 0; private var cKey = 0; private var cNumKey = 0; private var cModKey = 0
  private var cKeyShadow = 0; private var cKeyBorder = 0; private var cAccent = 0; private var cOnAccent = 0
  private var cPressed = 0; private var cOnPressed = 0; private var cText = 0
  private var cModText = 0; private var cMuted = 0; private var cPill = 0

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
      val nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
      if (nav != bottomInsetPx) { bottomInsetPx = nav; requestLayout() }
      insets
    }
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
    val dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      cBg = context.getColor(if (dark) android.R.color.system_neutral1_900 else android.R.color.system_neutral1_100)
      cKey = context.getColor(if (dark) android.R.color.system_neutral1_700 else android.R.color.system_neutral1_0)
      cNumKey = context.getColor(if (dark) android.R.color.system_neutral1_800 else android.R.color.system_neutral1_50)
      cModKey = context.getColor(if (dark) android.R.color.system_neutral2_800 else android.R.color.system_neutral2_200)
      cAccent = context.getColor(if (dark) android.R.color.system_accent1_200 else android.R.color.system_accent1_600)
      cOnAccent = context.getColor(if (dark) android.R.color.system_accent1_900 else android.R.color.system_neutral1_0)
      cPressed = context.getColor(if (dark) android.R.color.system_accent1_700 else android.R.color.system_accent1_100)
      cOnPressed = context.getColor(if (dark) android.R.color.system_accent1_100 else android.R.color.system_accent1_900)
      cText = context.getColor(if (dark) android.R.color.system_neutral1_50 else android.R.color.system_neutral1_900)
      cModText = context.getColor(if (dark) android.R.color.system_neutral2_100 else android.R.color.system_neutral2_800)
      cMuted = context.getColor(if (dark) android.R.color.system_neutral2_300 else android.R.color.system_neutral2_600)
      cPill = context.getColor(if (dark) android.R.color.system_neutral1_800 else android.R.color.system_neutral1_200)
    } else {
      cBg = if (dark) 0xFF181A1E.toInt() else 0xFFE9EEF4.toInt()
      cKey = if (dark) 0xFF30343B.toInt() else 0xFFFFFFFF.toInt()
      cNumKey = if (dark) 0xFF24272D.toInt() else 0xFFF5F7FB.toInt()
      cModKey = if (dark) 0xFF394454.toInt() else 0xFFD9E3F4.toInt()
      cAccent = if (dark) 0xFFA9C7FF.toInt() else 0xFF1D5BA6.toInt()
      cOnAccent = if (dark) 0xFF003063.toInt() else 0xFFFFFFFF.toInt()
      cPressed = if (dark) 0xFF00468C.toInt() else 0xFFD6E3FF.toInt()
      cOnPressed = if (dark) 0xFFD6E3FF.toInt() else 0xFF001B3D.toInt()
      cText = if (dark) 0xFFECEFF4.toInt() else 0xFF15181C.toInt()
      cModText = if (dark) 0xFFD7E3F7.toInt() else 0xFF101C2B.toInt()
      cMuted = if (dark) 0xFFB8BDC8.toInt() else 0xFF525864.toInt()
      cPill = if (dark) 0xFF252930.toInt() else 0xFFDCE2EC.toInt()
    }
    cKeyShadow = if (dark) 0x66000000 else 0x26000000
    cKeyBorder = if (dark) 0x1EFFFFFF else 0x16000000
  }

  override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
    val mw = MeasureSpec.getSize(widthMeasureSpec)
    val w = if (mw > 0) mw else resources.displayMetrics.widthPixels
    val totalDp = 40f + 38f + 46f * 4 + 7f * 5 + 14f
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
    val maxW = min(totalW.toFloat(), 640f * dp)
    val startX = (totalW - maxW) / 2f + 5f * dp
    val usableW = maxW - 10f * dp
    val gap = 4.5f * dp
    val rowGap = 7f * dp
    var y = 6f * dp

    val tbH = 38f * dp
    val btnW = 38f * dp
    val rightEnd = startX + usableW
    out.add(KeyRect(RectF(rightEnd - btnW * 4 - gap * 3, y + 2f * dp, rightEnd - btnW * 3 - gap * 3, y + tbH - 2f * dp), "", Kind.TOGGLE_EMOJI, isSecondary = true))
    out.add(KeyRect(RectF(rightEnd - btnW * 3 - gap * 2, y + 2f * dp, rightEnd - btnW * 2 - gap * 2, y + tbH - 2f * dp), "", Kind.TOGGLE_CLIP, isSecondary = true))
    out.add(KeyRect(RectF(rightEnd - btnW * 2 - gap, y + 2f * dp, rightEnd - btnW - gap, y + tbH - 2f * dp), "", Kind.SETTINGS, isSecondary = true))
    out.add(KeyRect(RectF(rightEnd - btnW, y + 2f * dp, rightEnd, y + tbH - 2f * dp), "", Kind.HIDE, isSecondary = true))
    y += tbH + rowGap

    val bodyTop = y
    val keyH = 46f * dp

    when (mode) {
      PanelMode.KEYS -> {
        val numH = 38f * dp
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
        val bottomY = bodyTop + (38f + 46f * 3 + 7f * 4) * dp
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
        val bottomY = bodyTop + (38f + 46f * 3 + 7f * 4) * dp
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
    val existing = baseCache
    if (existing == null || existing.width != w || existing.height != h) {
      existing?.recycle()
      val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      baseCache = bmp
      baseCanvas = Canvas(bmp)
      baseDirty = true
    }
    if (baseDirty) {
      baseCanvas?.let { drawStaticKeyboard(it, w, h) }
      baseDirty = false
    }
  }

  private fun drawStaticKeyboard(canvas: Canvas, w: Int, h: Int) {
    bgPaint.color = cBg
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    val maxW = min(w.toFloat(), 640f * dp)
    val startX = (w - maxW) / 2f + 6f * dp
    val pillW = 104f * dp
    val pillH = 26f * dp
    tmpRect.set(startX, 12f * dp, startX + pillW, 12f * dp + pillH)
    keyPaint.color = cPill
    canvas.drawRoundRect(tmpRect, pillH / 2f, pillH / 2f, keyPaint)
    textPaint.typeface = boldTypeface
    textPaint.textSize = 11.5f * dp
    textPaint.color = if (shiftMode == 2) cAccent else cModText
    val pillText = when {
      mode == PanelMode.EMOJI -> "Emoji & Icons"
      mode == PanelMode.CLIPBOARD -> "Clipboard (${clipItems.size})"
      shiftMode == 2 -> "CAPS LOCK"
      isSensitive -> "Star · Secure"
      else -> "Star · EN"
    }
    drawCenteredText(canvas, pillText, tmpRect)

    for (k in keys) drawSingleKey(canvas, k, pressed = false)
  }

  override fun onDraw(canvas: Canvas) {
    if (mode != PanelMode.CLIPBOARD && width > 0 && height > 0) {
      ensureBaseCache()
      val cache = baseCache
      if (cache != null) {
        canvas.drawBitmap(cache, 0f, 0f, null)
        activeKey?.let { drawSingleKey(canvas, it, pressed = true) }
        drawFloatingPopup(canvas)
        return
      }
    }

    drawStaticKeyboard(canvas, width, height)

    if (mode == PanelMode.CLIPBOARD) {
      val maxW = min(width.toFloat(), 640f * dp)
      val startX = (width - maxW) / 2f + 6f * dp
      val shadowOffset = 1.6f * dp
      val bodyTop = (6f + 38f + 7f + 34f + 7f) * dp
      val listBottom = (6f + 38f + 7f + 38f + 46f * 3 + 7f * 4) * dp - 7f * dp
      canvas.save()
      canvas.clipRect(0f, bodyTop, width.toFloat(), listBottom)
      if (clipItems.isEmpty()) {
        textPaint.typeface = uiTypeface
        textPaint.textSize = 13.5f * dp
        textPaint.color = cMuted
        tmpRect.set(startX, bodyTop, startX + maxW - 12f * dp, listBottom)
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
    drawFloatingPopup(canvas)
  }

  private fun drawSingleKey(canvas: Canvas, k: KeyRect, pressed: Boolean) {
    val isToolbarBtn = k.kind == Kind.TOGGLE_EMOJI || k.kind == Kind.TOGGLE_CLIP || k.kind == Kind.SETTINGS || k.kind == Kind.HIDE
    if (isToolbarBtn) {
      val selected = (k.kind == Kind.TOGGLE_EMOJI && mode == PanelMode.EMOJI) || (k.kind == Kind.TOGGLE_CLIP && mode == PanelMode.CLIPBOARD)
      if (pressed || selected) {
        keyPaint.color = if (selected) cPressed else cPill
        canvas.drawRoundRect(k.rect, 10f * dp, 10f * dp, keyPaint)
      }
      val ic = if (selected || pressed) cAccent else cMuted
      when (k.kind) {
        Kind.TOGGLE_EMOJI -> drawEmojiIcon(canvas, k.rect.centerX(), k.rect.centerY(), 8.5f * dp, ic)
        Kind.TOGGLE_CLIP -> drawClipboardIcon(canvas, k.rect.centerX(), k.rect.centerY(), 8.5f * dp, ic)
        Kind.SETTINGS -> drawGearIcon(canvas, k.rect.centerX(), k.rect.centerY(), 8.5f * dp, ic)
        else -> drawChevronDownIcon(canvas, k.rect.centerX(), k.rect.centerY(), 7f * dp, ic)
      }
      return
    }

    if (k.kind == Kind.TEXT && mode == PanelMode.EMOJI) {
      if (pressed) {
        keyPaint.color = cPressed
        canvas.drawRoundRect(k.rect, 10f * dp, 10f * dp, keyPaint)
      }
      textPaint.textSize = 23f * dp
      textPaint.color = cText
      drawCenteredText(canvas, k.label, k.rect)
      return
    }

    val r = 10f * dp
    val shadowOffset = 1.6f * dp
    val keyRadius = if (k.kind == Kind.ENTER || k.kind == Kind.SPACE || k.kind == Kind.EMOJI_CAT || k.kind == Kind.PASTE_LATEST || k.kind == Kind.CLEAR_CLIPS) k.rect.height() / 2f else r
    val activeCat = k.kind == Kind.EMOJI_CAT && k.target == emojiCat

    if (pressed) {
      // Clear previous keycap lip when pressed for crisp tactile depression
      bgPaint.color = cBg
      tmpRect.set(k.rect.left - 1f, k.rect.top - 1f, k.rect.right + 1f, k.rect.bottom + shadowOffset + 1f)
      canvas.drawRect(tmpRect, bgPaint)
    } else {
      tmpRect.set(k.rect.left, k.rect.top + shadowOffset, k.rect.right, k.rect.bottom + shadowOffset)
      shadowPaint.color = cKeyShadow
      canvas.drawRoundRect(tmpRect, keyRadius, keyRadius, shadowPaint)
    }

    val topShift = if (pressed) 1f * dp else 0f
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
    if (k.kind != Kind.ENTER) {
      borderPaint.color = cKeyBorder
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
          k.isNumber -> monoTypeface
          k.kind == Kind.LAYER || k.kind == Kind.PASTE_LATEST || k.kind == Kind.CLEAR_CLIPS -> boldTypeface
          else -> uiTypeface
        }
        textPaint.textSize = when {
          k.kind == Kind.SPACE -> 12.5f * dp
          k.kind == Kind.LAYER || k.kind == Kind.PASTE_LATEST || k.kind == Kind.CLEAR_CLIPS -> 12.5f * dp
          k.kind == Kind.EMOJI_CAT -> 16.5f * dp
          k.isNumber -> 15.5f * dp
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
      val bodyTop = (6f + 38f + 7f + 34f + 7f) * dp
      val bottomY = (6f + 38f + 7f + 38f + 46f * 3 + 7f * 4) * dp - 7f * dp
      if (y in bodyTop..bottomY) {
        val card = clipCards.firstOrNull { it.cardRect.contains(x, y) }
        if (card != null) {
          activeClipIdx = card.index
          activeClipDelete = card.deleteRect.contains(x, y)
        }
      }
    }

    if (activeKey != null) {
      vibrateTap()
      playTapSound(activeKey?.kind)
      if (activeKey?.kind == Kind.BACKSPACE) {
        onKeyAction?.invoke(Action.Backspace)
        handler.postDelayed(repeatBackspace, 340L)
      } else if (activeKey?.kind == Kind.SPACE) {
        handler.postDelayed(spaceLongPress, 450L)
      }
    } else if (activeClipIdx >= 0) {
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
    baseCache?.recycle()
    baseCache = null
    baseCanvas = null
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
      val ctx = LocalContext.current
      val dark = isSystemInDarkTheme()
      val scheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark -> dynamicDarkColorScheme(ctx)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(ctx)
        dark -> darkColorScheme(primary = Color(0xFFA9C7FF), secondaryContainer = Color(0xFF3C4858))
        else -> lightColorScheme(primary = Color(0xFF1D5BA6), secondaryContainer = Color(0xFFD7E3F7))
      }
      MaterialTheme(colorScheme = scheme) { CompanionSetupScreen() }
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
  var status by remember { mutableStateOf(queryImeStatus(ctx)) }
  var settings by remember { mutableStateOf(KeyboardPrefs.read(ctx)) }
  var testText by remember { mutableStateOf("") }
  val soundPreviewer = remember { KeySoundPlayer(ctx.applicationContext) }

  DisposableEffect(Unit) {
    onDispose { soundPreviewer.release() }
  }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    status = queryImeStatus(ctx)
    settings = KeyboardPrefs.read(ctx)
  }

  Scaffold(contentWindowInsets = WindowInsets.safeDrawing, containerColor = colors.background) { pad ->
    Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.TopCenter) {
      Column(
        Modifier.widthIn(max = 620.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(colors.primaryContainer)) {
          Row(
            Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(colors.primaryContainer, colors.secondaryContainer))).padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Image(
              painter = painterResource(R.drawable.vibekey_icon_1795950439848),
              contentDescription = "Star Keyboard icon",
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer)
                Surface(shape = RoundedCornerShape(50), color = colors.primary) {
                  Text(stringResource(R.string.version_badge), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.onPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                }
              }
              Text(stringResource(R.string.hero_subtitle), style = MaterialTheme.typography.bodyMedium, color = colors.onPrimaryContainer.copy(alpha = 0.8f))
              val ready = status.isEnabled && status.isSelected
              Surface(shape = RoundedCornerShape(50), color = if (ready) colors.tertiaryContainer else colors.secondaryContainer) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(if (ready) Icons.Filled.CheckCircle else Icons.Outlined.AutoAwesome, null, Modifier.size(14.dp))
                  Text(
                    stringResource(if (ready) R.string.status_ready else if (status.isEnabled) R.string.status_enabled_not_selected else R.string.status_not_enabled),
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
              }
            }
          }
        }

        ElevatedCard(shape = RoundedCornerShape(22.dp)) {
          Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Default.Keyboard, null, tint = colors.primary)
              Text(stringResource(R.string.setup_section_title), style = MaterialTheme.typography.titleMedium)
            }
            StepRow(stringResource(R.string.step_1_title), stringResource(R.string.step_1_desc), status.isEnabled, stringResource(R.string.step_1_done), stringResource(R.string.step_1_button), true, "enable_keyboard_button") {
              ctx.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
            StepRow(stringResource(R.string.step_2_title), stringResource(R.string.step_2_desc), status.isSelected, stringResource(R.string.step_2_done), stringResource(R.string.step_2_button), status.isEnabled, "select_keyboard_button") {
              (ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
          }
        }

        ElevatedCard(shape = RoundedCornerShape(22.dp)) {
          Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.SpaceBar, null, tint = colors.primary)
                Text(stringResource(R.string.playground_title), style = MaterialTheme.typography.titleMedium)
              }
              AnimatedVisibility(testText.isNotEmpty()) {
                IconButton(onClick = { testText = "" }, modifier = Modifier.testTag("clear_playground_button")) {
                  Icon(Icons.Default.Close, stringResource(R.string.playground_clear))
                }
              }
            }
            OutlinedTextField(
              value = testText,
              onValueChange = { testText = it },
              placeholder = { Text(stringResource(R.string.playground_hint)) },
              minLines = 3,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("typing_playground_input"),
            )
          }
        }

        ElevatedCard(shape = RoundedCornerShape(22.dp)) {
          Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Outlined.Tune, null, tint = colors.primary)
              Text(stringResource(R.string.prefs_section_title), style = MaterialTheme.typography.titleMedium)
            }
            ToggleRow(stringResource(R.string.pref_sound_title), stringResource(R.string.pref_sound_desc), settings.soundEnabled, "sound_switch") {
              settings = settings.copy(soundEnabled = it); KeyboardPrefs.update(ctx, settings)
              if (it) soundPreviewer.play(KeySoundPlayer.ROLE_KEY, settings.soundStyle, preview = true)
            }
            AnimatedVisibility(settings.soundEnabled) {
              Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(Icons.Outlined.GraphicEq, null, tint = colors.primary, modifier = Modifier.size(16.dp))
                  Text(stringResource(R.string.sound_style_label), style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                }
                val soundOptions = listOf(
                  KeySoundPlayer.STYLE_SYSTEM to stringResource(R.string.sound_system),
                  KeySoundPlayer.STYLE_MECHANICAL to stringResource(R.string.sound_mechanical),
                  KeySoundPlayer.STYLE_POP to stringResource(R.string.sound_pop),
                  KeySoundPlayer.STYLE_TYPEWRITER to stringResource(R.string.sound_typewriter),
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  for (rowItems in soundOptions.chunked(2)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      for ((id, label) in rowItems) {
                        FilterChip(
                          selected = settings.soundStyle == id,
                          onClick = {
                            settings = settings.copy(soundStyle = id)
                            KeyboardPrefs.update(ctx, settings)
                            soundPreviewer.play(KeySoundPlayer.ROLE_KEY, id, preview = true)
                          },
                          label = { Text(label) },
                          modifier = Modifier.weight(1f).testTag("sound_style_chip_$id"),
                        )
                      }
                    }
                  }
                }
              }
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
            ToggleRow(stringResource(R.string.pref_haptic_title), stringResource(R.string.pref_haptic_desc), settings.hapticEnabled, "haptic_switch") {
              settings = settings.copy(hapticEnabled = it); KeyboardPrefs.update(ctx, settings)
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
            ToggleRow(stringResource(R.string.pref_autocap_title), stringResource(R.string.pref_autocap_desc), settings.autoCapEnabled, "autocap_switch") {
              settings = settings.copy(autoCapEnabled = it); KeyboardPrefs.update(ctx, settings)
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
            ToggleRow(stringResource(R.string.pref_doublespace_title), stringResource(R.string.pref_doublespace_desc), settings.doubleSpacePeriod, "doublespace_switch") {
              settings = settings.copy(doubleSpacePeriod = it); KeyboardPrefs.update(ctx, settings)
            }
          }
        }
        Spacer(Modifier.height(12.dp))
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
private fun ToggleRow(title: String, desc: String, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
  val colors = MaterialTheme.colorScheme
  Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
    Column(Modifier.weight(1f).padding(end = 12.dp)) {
      Text(title, style = MaterialTheme.typography.bodyLarge)
      Text(desc, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onChange, modifier = Modifier.testTag(tag))
  }
}
