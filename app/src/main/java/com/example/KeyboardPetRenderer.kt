package com.example

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

object MediaCropMath {
  fun computeScale(mediaW: Float, mediaH: Float, viewW: Float, viewH: Float, zoom: Float): Float {
    if (mediaW <= 0f || mediaH <= 0f || viewW <= 0f || viewH <= 0f) return 1f
    val baseScale = max(viewW / mediaW, viewH / mediaH)
    return baseScale * zoom.coerceIn(1f, 2.5f)
  }

  fun computeSlack(mediaW: Float, mediaH: Float, viewW: Float, viewH: Float, zoom: Float): Pair<Float, Float> {
    val s = computeScale(mediaW, mediaH, viewW, viewH, zoom)
    val sx = max(0f, (mediaW * s - viewW) * 0.5f)
    val sy = max(0f, (mediaH * s - viewH) * 0.5f)
    return sx to sy
  }

  fun applyBitmapMatrix(
    out: Matrix,
    mediaW: Float,
    mediaH: Float,
    viewW: Float,
    viewH: Float,
    offsetX: Float,
    offsetY: Float,
    zoom: Float,
  ) {
    if (mediaW <= 0f || mediaH <= 0f || viewW <= 0f || viewH <= 0f) return
    val s = computeScale(mediaW, mediaH, viewW, viewH, zoom)
    val scaledW = mediaW * s
    val scaledH = mediaH * s
    val slackX = max(0f, (scaledW - viewW) * 0.5f)
    val slackY = max(0f, (scaledH - viewH) * 0.5f)
    val dx = (viewW - scaledW) * 0.5f + offsetX.coerceIn(-1f, 1f) * slackX
    val dy = (viewH - scaledH) * 0.5f + offsetY.coerceIn(-1f, 1f) * slackY
    out.reset()
    out.setScale(s, s)
    out.postTranslate(dx, dy)
  }

  fun applyTextureTransform(
    out: Matrix,
    videoW: Float,
    videoH: Float,
    viewW: Float,
    viewH: Float,
    offsetX: Float,
    offsetY: Float,
    zoom: Float,
  ) {
    if (videoW <= 0f || videoH <= 0f || viewW <= 0f || viewH <= 0f) return
    val s = computeScale(videoW, videoH, viewW, viewH, zoom)
    val scaledW = videoW * s
    val scaledH = videoH * s
    val slackX = max(0f, (scaledW - viewW) * 0.5f)
    val slackY = max(0f, (scaledH - viewH) * 0.5f)
    out.reset()
    out.setScale(scaledW / viewW, scaledH / viewH, viewW * 0.5f, viewH * 0.5f)
    out.postTranslate(offsetX.coerceIn(-1f, 1f) * slackX, offsetY.coerceIn(-1f, 1f) * slackY)
  }
}

data class KeyboardPetPreset(
  val id: Int,
  val nameRes: Int,
  val descRes: Int,
  val accentColor: Int,
)

object KeyboardPets {
  const val PET_NONE = 0
  const val PET_STAR_CAT = 1
  const val PET_CORGI = 2
  const val PET_BUNNY = 3
  const val PET_PANDA = 4
  const val PET_FOX = 5

  val presets = listOf(
    KeyboardPetPreset(PET_NONE, R.string.pet_none, R.string.pet_none_desc, 0xFF8E97AB.toInt()),
    KeyboardPetPreset(PET_STAR_CAT, R.string.pet_star_cat, R.string.pet_star_cat_desc, 0xFFFFD54F.toInt()),
    KeyboardPetPreset(PET_CORGI, R.string.pet_corgi, R.string.pet_corgi_desc, 0xFFE6963B.toInt()),
    KeyboardPetPreset(PET_BUNNY, R.string.pet_bunny, R.string.pet_bunny_desc, 0xFFB8A9FF.toInt()),
    KeyboardPetPreset(PET_PANDA, R.string.pet_panda, R.string.pet_panda_desc, 0xFF43B581.toInt()),
    KeyboardPetPreset(PET_FOX, R.string.pet_fox, R.string.pet_fox_desc, 0xFFEB6B34.toInt()),
  )
}

object KeyboardPetRenderer {
  private data class PetPalette(
    val body: Int,
    val belly: Int,
    val head: Int,
    val earOuter: Int,
    val earInner: Int,
    val farLeg: Int,
    val nearLeg: Int,
    val paw: Int,
    val tailBase: Int,
    val tailTip: Int,
    val collar: Int,
    val blush: Int,
    val nose: Int,
    val eye: Int,
    val outline: Int,
  )

  private val palettes = mapOf(
    KeyboardPets.PET_STAR_CAT to PetPalette(
      body = 0xFFFFFAF0.toInt(),
      belly = 0xFFFFFFFF.toInt(),
      head = 0xFFFFFAF0.toInt(),
      earOuter = 0xFFF3BA6B.toInt(),
      earInner = 0xFFFF9BB5.toInt(),
      farLeg = 0xFFE6DEC8.toInt(),
      nearLeg = 0xFFFFFAF0.toInt(),
      paw = 0xFFFFFFFF.toInt(),
      tailBase = 0xFFF3BA6B.toInt(),
      tailTip = 0xFFFFE082.toInt(),
      collar = 0xFFFFD54F.toInt(),
      blush = 0xFFFF9BB5.toInt(),
      nose = 0xFFFF7A9E.toInt(),
      eye = 0xFF1D2233.toInt(),
      outline = 0x454A3520,
    ),
    KeyboardPets.PET_CORGI to PetPalette(
      body = 0xFFE6963B.toInt(),
      belly = 0xFFFFF5E2.toInt(),
      head = 0xFFE89A40.toInt(),
      earOuter = 0xFFD97F28.toInt(),
      earInner = 0xFFFFA8B8.toInt(),
      farLeg = 0xFFE6D5BD.toInt(),
      nearLeg = 0xFFFFF5E2.toInt(),
      paw = 0xFFFFFFFF.toInt(),
      tailBase = 0xFFE6963B.toInt(),
      tailTip = 0xFFFFF5E2.toInt(),
      collar = 0xFF4FC3F7.toInt(),
      blush = 0xFFFF8EA8.toInt(),
      nose = 0xFF231F20.toInt(),
      eye = 0xFF1E1A18.toInt(),
      outline = 0x454D2B10,
    ),
    KeyboardPets.PET_BUNNY to PetPalette(
      body = 0xFFF7F4FF.toInt(),
      belly = 0xFFFFFFFF.toInt(),
      head = 0xFFF9F7FF.toInt(),
      earOuter = 0xFFECE6FF.toInt(),
      earInner = 0xFFFFA6C1.toInt(),
      farLeg = 0xFFE2DAF7.toInt(),
      nearLeg = 0xFFF7F4FF.toInt(),
      paw = 0xFFFFFFFF.toInt(),
      tailBase = 0xFFFFFFFF.toInt(),
      tailTip = 0xFFE8DDFF.toInt(),
      collar = 0xFFC5B4FF.toInt(),
      blush = 0xFFFF94B2.toInt(),
      nose = 0xFFFF789E.toInt(),
      eye = 0xFF282038.toInt(),
      outline = 0x403E3058,
    ),
    KeyboardPets.PET_PANDA to PetPalette(
      body = 0xFFFAFAFC.toInt(),
      belly = 0xFFFFFFFF.toInt(),
      head = 0xFFFAFAFC.toInt(),
      earOuter = 0xFF262A36.toInt(),
      earInner = 0xFF42485C.toInt(),
      farLeg = 0xFF1D202B.toInt(),
      nearLeg = 0xFF2B303F.toInt(),
      paw = 0xFF222633.toInt(),
      tailBase = 0xFF262A36.toInt(),
      tailTip = 0xFF262A36.toInt(),
      collar = 0xFF5AD293.toInt(),
      blush = 0xFFFF8DA6.toInt(),
      nose = 0xFF222530.toInt(),
      eye = 0xFF151821.toInt(),
      outline = 0x451E222E,
    ),
    KeyboardPets.PET_FOX to PetPalette(
      body = 0xFFEB6B34.toInt(),
      belly = 0xFFFFF3DF.toInt(),
      head = 0xFFF0723B.toInt(),
      earOuter = 0xFF4A2C23.toInt(),
      earInner = 0xFFFFE4C4.toInt(),
      farLeg = 0xFF3A241E.toInt(),
      nearLeg = 0xFFEB6B34.toInt(),
      paw = 0xFF2C1B17.toInt(),
      tailBase = 0xFFEB6B34.toInt(),
      tailTip = 0xFFFFF6E8.toInt(),
      collar = 0xFFFFD54F.toInt(),
      blush = 0xFFFF8F9B.toInt(),
      nose = 0xFF261A18.toInt(),
      eye = 0xFF1F1716.toInt(),
      outline = 0x454A2012,
    ),
  )

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }
  private val tmpRect = RectF()
  private val tmpPath = Path()

  private fun smoothstep(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
  }

  fun drawAnimatedPet(
    canvas: Canvas,
    petId: Int,
    timeSec: Float,
    minX: Float,
    maxX: Float,
    groundY: Float,
    petHeightPx: Float,
    reactElapsedMs: Long,
    dp: Float,
  ) {
    if (petId == KeyboardPets.PET_NONE || maxX <= minX) return
    val cycle = 16.0f
    val u = ((timeSec % cycle) + cycle) % cycle / cycle

    var posNorm = 0f
    var facingRight = true
    var speed = 0f
    var walkPhase = 0f
    val strides = 7f

    when {
      u < 0.06f -> {
        posNorm = 0f
        facingRight = true
        speed = 0f
      }
      u < 0.44f -> {
        val p = (u - 0.06f) / 0.38f
        posNorm = smoothstep(p)
        facingRight = true
        speed = sin(p * PI.toFloat()).coerceIn(0f, 1f).let { minOf(1f, it * 1.45f) }
        walkPhase = p * strides * 2f * PI.toFloat()
      }
      u < 0.56f -> {
        posNorm = 1f
        facingRight = u < 0.50f
        speed = 0f
      }
      u < 0.94f -> {
        val p = (u - 0.56f) / 0.38f
        posNorm = 1f - smoothstep(p)
        facingRight = false
        speed = sin(p * PI.toFloat()).coerceIn(0f, 1f).let { minOf(1f, it * 1.45f) }
        walkPhase = p * strides * 2f * PI.toFloat()
      }
      else -> {
        posNorm = 0f
        facingRight = u > 0.97f
        speed = 0f
      }
    }

    val cx = minX + (maxX - minX) * posNorm
    val bunnyHop = if (petId == KeyboardPets.PET_BUNNY && speed > 0.08f) {
      max(0f, sin(walkPhase)) * 3.6f * dp * speed
    } else 0f
    val reactHop = if (reactElapsedMs in 0L..240L) {
      sin((reactElapsedMs / 240f) * PI.toFloat()) * 5.2f * dp
    } else 0f
    val sparkleProgress = if (reactElapsedMs in 0L..540L) reactElapsedMs / 540f else -1f

    val blinkCycle = timeSec % 3.8f
    val eyeOpen = if (blinkCycle in 3.55f..3.72f) 0.15f else 1f

    drawPet(
      canvas = canvas,
      petId = petId,
      cx = cx,
      groundY = groundY,
      petHeightPx = petHeightPx,
      walkPhase = walkPhase,
      walkSpeed = speed,
      idleTime = timeSec,
      facingRight = facingRight,
      jumpPx = bunnyHop + reactHop,
      eyeOpen = eyeOpen,
      sparkleProgress = sparkleProgress,
    )
  }

  fun drawPet(
    canvas: Canvas,
    petId: Int,
    cx: Float,
    groundY: Float,
    petHeightPx: Float,
    walkPhase: Float,
    walkSpeed: Float,
    idleTime: Float,
    facingRight: Boolean,
    jumpPx: Float = 0f,
    eyeOpen: Float = 1f,
    sparkleProgress: Float = -1f,
  ) {
    val p = palettes[petId] ?: return
    val u = petHeightPx / 26f
    val isBunny = petId == KeyboardPets.PET_BUNNY

    // Ground cast shadow
    val shadowScale = (1f - (jumpPx / (18f * u)).coerceIn(0f, 0.45f))
    fillPaint.color = ((0x3A * shadowScale).toInt().coerceIn(10, 60) shl 24)
    tmpRect.set(
      cx - 10.5f * u * shadowScale,
      groundY - 1.9f * u * shadowScale,
      cx + 10.5f * u * shadowScale,
      groundY + 1.6f * u * shadowScale,
    )
    canvas.drawOval(tmpRect, fillPaint)

    canvas.save()
    if (!facingRight) {
      canvas.scale(-1f, 1f, cx, groundY)
    }

    val baseFootY = groundY - jumpPx
    val strideAmp = if (isBunny) 2.8f * u else 3.8f * u
    val liftAmp = if (isBunny) 2.2f * u else 2.7f * u
    val bodyBob = if (walkSpeed > 0.05f) {
      abs(sin(walkPhase * (if (isBunny) 0.5f else 1f))) * 1.15f * u * walkSpeed
    } else {
      (sin(idleTime * 2.6f) * 0.45f + 0.45f) * u
    }
    val bodyY = baseFootY - bodyBob

    val backFarPhase = if (isBunny) walkPhase else walkPhase + PI.toFloat()
    val frontFarPhase = if (isBunny) walkPhase + 0.45f else walkPhase
    val backNearPhase = if (isBunny) walkPhase + 0.12f else walkPhase
    val frontNearPhase = if (isBunny) walkPhase + 0.55f else walkPhase + PI.toFloat()

    // 1. Far legs (behind torso)
    drawArticulatedLeg(
      canvas = canvas,
      hipX = cx - 5.2f * u,
      hipY = bodyY - 6.8f * u,
      restFootX = cx - 5.8f * u,
      baseFootY = baseFootY,
      phase = backFarPhase,
      speed = walkSpeed,
      strideAmp = strideAmp,
      liftAmp = liftAmp,
      legWidth = if (petId == KeyboardPets.PET_PANDA) 3.3f * u else 2.8f * u,
      legColor = p.farLeg,
      pawColor = p.paw,
      outlineColor = p.outline,
      u = u,
      isHind = true,
      isBunny = isBunny,
    )
    drawArticulatedLeg(
      canvas = canvas,
      hipX = cx + 3.8f * u,
      hipY = bodyY - 6.6f * u,
      restFootX = cx + 4.2f * u,
      baseFootY = baseFootY,
      phase = frontFarPhase,
      speed = walkSpeed,
      strideAmp = strideAmp,
      liftAmp = liftAmp,
      legWidth = if (petId == KeyboardPets.PET_PANDA) 3.1f * u else 2.6f * u,
      legColor = p.farLeg,
      pawColor = p.paw,
      outlineColor = p.outline,
      u = u,
      isHind = false,
      isBunny = isBunny,
    )

    // 2. Tail
    drawTail(canvas, petId, p, cx, bodyY, idleTime, walkSpeed, u)

    // 3. Torso
    tmpRect.set(cx - 8.2f * u, bodyY - 12.6f * u, cx + 6.4f * u, bodyY - 4.0f * u)
    fillPaint.color = p.body
    canvas.drawRoundRect(tmpRect, 4.5f * u, 4.5f * u, fillPaint)
    strokePaint.color = p.outline
    strokePaint.strokeWidth = 0.75f * u
    canvas.drawRoundRect(tmpRect, 4.5f * u, 4.5f * u, strokePaint)

    // Belly / chest highlight
    tmpRect.set(cx - 4.2f * u, bodyY - 9.0f * u, cx + 6.0f * u, bodyY - 4.3f * u)
    fillPaint.color = p.belly
    canvas.drawOval(tmpRect, fillPaint)

    if (petId == KeyboardPets.PET_PANDA) {
      // Panda dark shoulder saddle
      tmpRect.set(cx + 0.6f * u, bodyY - 12.5f * u, cx + 5.6f * u, bodyY - 5.2f * u)
      fillPaint.color = p.nearLeg
      canvas.drawRoundRect(tmpRect, 2.5f * u, 2.5f * u, fillPaint)
    } else if (petId == KeyboardPets.PET_STAR_CAT) {
      // Cute tabby stripes on back
      fillPaint.color = p.earOuter
      for (i in 0..1) {
        tmpRect.set(cx - (4.5f - i * 2.8f) * u, bodyY - 12.5f * u, cx - (3.1f - i * 2.8f) * u, bodyY - 9.6f * u)
        canvas.drawRoundRect(tmpRect, 0.7f * u, 0.7f * u, fillPaint)
      }
    }

    // Collar + tiny golden bell/tag
    strokePaint.color = p.collar
    strokePaint.strokeWidth = 1.65f * u
    canvas.drawLine(cx + 2.8f * u, bodyY - 10.6f * u, cx + 6.0f * u, bodyY - 7.8f * u, strokePaint)
    fillPaint.color = 0xFFFFD54F.toInt()
    canvas.drawCircle(cx + 6.0f * u, bodyY - 7.3f * u, 1.35f * u, fillPaint)

    // 4. Near legs (in front of torso)
    drawArticulatedLeg(
      canvas = canvas,
      hipX = cx - 4.0f * u,
      hipY = bodyY - 6.6f * u,
      restFootX = cx - 4.4f * u,
      baseFootY = baseFootY,
      phase = backNearPhase,
      speed = walkSpeed,
      strideAmp = strideAmp,
      liftAmp = liftAmp,
      legWidth = if (petId == KeyboardPets.PET_PANDA) 3.4f * u else 2.9f * u,
      legColor = p.nearLeg,
      pawColor = p.paw,
      outlineColor = p.outline,
      u = u,
      isHind = true,
      isBunny = isBunny,
    )
    drawArticulatedLeg(
      canvas = canvas,
      hipX = cx + 4.8f * u,
      hipY = bodyY - 6.4f * u,
      restFootX = cx + 5.2f * u,
      baseFootY = baseFootY,
      phase = frontNearPhase,
      speed = walkSpeed,
      strideAmp = strideAmp,
      liftAmp = liftAmp,
      legWidth = if (petId == KeyboardPets.PET_PANDA) 3.2f * u else 2.7f * u,
      legColor = p.nearLeg,
      pawColor = p.paw,
      outlineColor = p.outline,
      u = u,
      isHind = false,
      isBunny = isBunny,
    )

    // 5. Head, Ears, and Face
    val headBobY = sin(walkPhase * 2f) * 0.45f * u * walkSpeed
    val headCx = cx + 6.4f * u
    val headCy = bodyY - 14.0f * u + headBobY
    drawEarsAndHead(canvas, petId, p, headCx, headCy, idleTime, jumpPx, eyeOpen, u)

    canvas.restore()

    // 6. Tap reaction floating star/heart
    if (sparkleProgress in 0f..1f) {
      val rise = sparkleProgress * 10f * u
      val alpha = ((1f - sparkleProgress) * 240f).toInt().coerceIn(0, 240)
      val sx = cx + (if (facingRight) 7f else -7f) * u
      val sy = bodyY - 22.5f * u - rise
      fillPaint.color = ((alpha shl 24) or (if (petId == KeyboardPets.PET_STAR_CAT) 0xFFD54F else 0xFF7EB3))
      drawTinyStar(canvas, sx, sy, 2.8f * u)
    }
  }

  private fun drawArticulatedLeg(
    canvas: Canvas,
    hipX: Float,
    hipY: Float,
    restFootX: Float,
    baseFootY: Float,
    phase: Float,
    speed: Float,
    strideAmp: Float,
    liftAmp: Float,
    legWidth: Float,
    legColor: Int,
    pawColor: Int,
    outlineColor: Int,
    u: Float,
    isHind: Boolean,
    isBunny: Boolean,
  ) {
    val swing = sin(phase) * strideAmp * speed
    val lift = max(0f, -cos(phase)) * liftAmp * speed
    val footX = restFootX + swing
    val footY = baseFootY - lift - 0.8f * u

    // Subtle knee bend midpoint for realistic articulated stride
    val kneeX = (hipX + footX) * 0.5f + (if (isHind) -0.9f * u else 0.7f * u)
    val kneeY = (hipY + footY) * 0.5f - lift * 0.25f

    // Leg outline then fill
    tmpPath.reset()
    tmpPath.moveTo(hipX, hipY)
    tmpPath.quadTo(kneeX, kneeY, footX, footY)

    strokePaint.color = outlineColor
    strokePaint.strokeWidth = legWidth + 0.9f * u
    canvas.drawPath(tmpPath, strokePaint)

    strokePaint.color = legColor
    strokePaint.strokeWidth = legWidth
    canvas.drawPath(tmpPath, strokePaint)

    // Rounded cute paw / foot
    val pawW = if (isBunny && isHind) legWidth * 1.05f else legWidth * 0.76f
    val pawH = legWidth * 0.46f
    tmpRect.set(
      footX - pawW * 0.45f,
      footY - pawH * 0.55f,
      footX + pawW * 0.95f,
      footY + pawH * 0.75f,
    )
    fillPaint.color = pawColor
    canvas.drawOval(tmpRect, fillPaint)
    strokePaint.color = outlineColor
    strokePaint.strokeWidth = 0.65f * u
    canvas.drawOval(tmpRect, strokePaint)
  }

  private fun drawTail(
    canvas: Canvas,
    petId: Int,
    p: PetPalette,
    cx: Float,
    bodyY: Float,
    idleTime: Float,
    walkSpeed: Float,
    u: Float,
  ) {
    val wag = sin(idleTime * (4.6f + walkSpeed * 4.0f)) * (1.8f + walkSpeed * 1.2f) * u
    val rootX = cx - 7.6f * u
    val rootY = bodyY - 9.2f * u

    when (petId) {
      KeyboardPets.PET_BUNNY, KeyboardPets.PET_PANDA -> {
        fillPaint.color = p.tailBase
        canvas.drawCircle(rootX - 1.3f * u, rootY + 0.6f * u + wag * 0.25f, 2.4f * u, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = 0.65f * u
        canvas.drawCircle(rootX - 1.3f * u, rootY + 0.6f * u + wag * 0.25f, 2.4f * u, strokePaint)
      }
      KeyboardPets.PET_CORGI -> {
        fillPaint.color = p.tailTip
        tmpRect.set(rootX - 4.2f * u, rootY - 2.6f * u + wag * 0.35f, rootX + 0.4f * u, rootY + 1.8f * u + wag * 0.35f)
        canvas.drawOval(tmpRect, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = 0.65f * u
        canvas.drawOval(tmpRect, strokePaint)
      }
      KeyboardPets.PET_FOX -> {
        // Bushy curved fox tail with creamy tip
        val tipX = rootX - 6.8f * u
        val tipY = rootY - 5.2f * u + wag
        tmpPath.reset()
        tmpPath.moveTo(rootX, rootY)
        tmpPath.quadTo(rootX - 5.4f * u, rootY + 0.5f * u, tipX, tipY)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = 4.6f * u
        canvas.drawPath(tmpPath, strokePaint)
        strokePaint.color = p.tailBase
        strokePaint.strokeWidth = 3.8f * u
        canvas.drawPath(tmpPath, strokePaint)
        fillPaint.color = p.tailTip
        canvas.drawCircle(tipX, tipY, 2.2f * u, fillPaint)
      }
      else -> {
        // Long graceful curved Starry Cat tail
        val tipX = rootX - 5.2f * u
        val tipY = rootY - 7.2f * u + wag
        tmpPath.reset()
        tmpPath.moveTo(rootX, rootY)
        tmpPath.cubicTo(rootX - 4.8f * u, rootY - 1.2f * u, rootX - 6.5f * u, rootY - 5.2f * u, tipX, tipY)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = 2.9f * u
        canvas.drawPath(tmpPath, strokePaint)
        strokePaint.color = p.tailBase
        strokePaint.strokeWidth = 2.1f * u
        canvas.drawPath(tmpPath, strokePaint)
        fillPaint.color = p.tailTip
        canvas.drawCircle(tipX, tipY, 1.35f * u, fillPaint)
      }
    }
  }

  private fun drawEarsAndHead(
    canvas: Canvas,
    petId: Int,
    p: PetPalette,
    headCx: Float,
    headCy: Float,
    idleTime: Float,
    jumpPx: Float,
    eyeOpen: Float,
    u: Float,
  ) {
    val headRx = 6.2f * u
    val headRy = 5.4f * u
    val earBounce = (jumpPx * 0.18f).coerceIn(0f, 1.8f * u) + sin(idleTime * 3.1f) * 0.25f * u

    // Ears
    when (petId) {
      KeyboardPets.PET_BUNNY -> {
        for (idx in 0..1) {
          val ex = headCx + (if (idx == 0) -2.2f else 1.2f) * u
          val tilt = (if (idx == 0) -14f else 6f) - earBounce * 2.2f
          canvas.save()
          canvas.rotate(tilt, ex, headCy - 4.2f * u)
          tmpRect.set(ex - 1.9f * u, headCy - 12.6f * u, ex + 1.9f * u, headCy - 3.2f * u)
          fillPaint.color = p.earOuter
          canvas.drawOval(tmpRect, fillPaint)
          strokePaint.color = p.outline
          strokePaint.strokeWidth = 0.65f * u
          canvas.drawOval(tmpRect, strokePaint)
          tmpRect.set(ex - 1.0f * u, headCy - 11.2f * u, ex + 1.0f * u, headCy - 4.4f * u)
          fillPaint.color = p.earInner
          canvas.drawOval(tmpRect, fillPaint)
          canvas.restore()
        }
      }
      KeyboardPets.PET_PANDA -> {
        for (ex in floatArrayOf(headCx - 4.3f * u, headCx + 3.7f * u)) {
          fillPaint.color = p.earOuter
          canvas.drawCircle(ex, headCy - 4.7f * u, 2.4f * u, fillPaint)
        }
      }
      else -> {
        val earH = if (petId == KeyboardPets.PET_CORGI) 5.8f * u else if (petId == KeyboardPets.PET_FOX) 5.5f * u else 4.6f * u
        val earW = if (petId == KeyboardPets.PET_CORGI) 3.4f * u else 3.0f * u
        for (idx in 0..1) {
          val baseX = headCx + (if (idx == 0) -3.4f else 2.2f) * u
          val tipX = baseX + (if (idx == 0) -1.2f else 1.1f) * u
          val tipY = headCy - 4.2f * u - earH + earBounce * 0.35f
          tmpPath.reset()
          tmpPath.moveTo(baseX - earW * 0.55f, headCy - 2.6f * u)
          tmpPath.lineTo(tipX, tipY)
          tmpPath.lineTo(baseX + earW * 0.55f, headCy - 3.2f * u)
          tmpPath.close()
          fillPaint.color = p.earOuter
          canvas.drawPath(tmpPath, fillPaint)
          strokePaint.color = p.outline
          strokePaint.strokeWidth = 0.65f * u
          canvas.drawPath(tmpPath, strokePaint)

          tmpPath.reset()
          tmpPath.moveTo(baseX - earW * 0.28f, headCy - 3.2f * u)
          tmpPath.lineTo(tipX, tipY + 1.4f * u)
          tmpPath.lineTo(baseX + earW * 0.28f, headCy - 3.5f * u)
          tmpPath.close()
          fillPaint.color = p.earInner
          canvas.drawPath(tmpPath, fillPaint)
        }
      }
    }

    // Main head shape
    tmpRect.set(headCx - headRx, headCy - headRy, headCx + headRx, headCy + headRy)
    fillPaint.color = p.head
    canvas.drawOval(tmpRect, fillPaint)
    strokePaint.color = p.outline
    strokePaint.strokeWidth = 0.75f * u
    canvas.drawOval(tmpRect, strokePaint)

    // Muzzle / cheek markings
    if (petId == KeyboardPets.PET_CORGI || petId == KeyboardPets.PET_FOX) {
      tmpRect.set(headCx - 0.5f * u, headCy - 0.5f * u, headCx + 6.0f * u, headCy + 4.9f * u)
      fillPaint.color = p.belly
      canvas.drawOval(tmpRect, fillPaint)
    }

    // Panda eye patches
    if (petId == KeyboardPets.PET_PANDA) {
      fillPaint.color = p.earOuter
      tmpRect.set(headCx - 1.0f * u, headCy - 2.6f * u, headCx + 2.2f * u, headCy + 1.0f * u)
      canvas.drawOval(tmpRect, fillPaint)
      tmpRect.set(headCx + 2.8f * u, headCy - 2.4f * u, headCx + 5.7f * u, headCy + 1.0f * u)
      canvas.drawOval(tmpRect, fillPaint)
    }

    // Rosy cheeks
    fillPaint.color = p.blush
    tmpRect.set(headCx - 2.2f * u, headCy + 0.6f * u, headCx + 0.2f * u, headCy + 2.3f * u)
    canvas.drawOval(tmpRect, fillPaint)
    tmpRect.set(headCx + 4.1f * u, headCy + 0.6f * u, headCx + 6.0f * u, headCy + 2.2f * u)
    canvas.drawOval(tmpRect, fillPaint)

    // Glossy eyes (both facing forward-right in chibi 3/4 view)
    val eyeBackX = headCx + 0.7f * u
    val eyeFrontX = headCx + 4.3f * u
    val eyeY = headCy - 0.8f * u
    if (eyeOpen > 0.4f) {
      fillPaint.color = p.eye
      canvas.drawCircle(eyeBackX, eyeY, 1.15f * u, fillPaint)
      canvas.drawCircle(eyeFrontX, eyeY, 1.15f * u, fillPaint)
      fillPaint.color = 0xFFFFFFFF.toInt()
      canvas.drawCircle(eyeBackX + 0.35f * u, eyeY - 0.38f * u, 0.42f * u, fillPaint)
      canvas.drawCircle(eyeFrontX + 0.35f * u, eyeY - 0.38f * u, 0.42f * u, fillPaint)
    } else {
      strokePaint.color = if (petId == KeyboardPets.PET_PANDA) 0xFFFFFFFF.toInt() else p.eye
      strokePaint.strokeWidth = 0.8f * u
      canvas.drawLine(eyeBackX - 1.0f * u, eyeY, eyeBackX + 1.0f * u, eyeY, strokePaint)
      canvas.drawLine(eyeFrontX - 1.0f * u, eyeY, eyeFrontX + 1.0f * u, eyeY, strokePaint)
    }

    // Cute nose & happy mouth
    val noseX = headCx + 2.7f * u
    val noseY = headCy + 1.0f * u
    fillPaint.color = p.nose
    canvas.drawCircle(noseX, noseY, 0.85f * u, fillPaint)
    strokePaint.color = p.outline
    strokePaint.strokeWidth = 0.65f * u
    canvas.drawLine(noseX, noseY + 0.6f * u, noseX - 0.7f * u, noseY + 1.5f * u, strokePaint)
    canvas.drawLine(noseX, noseY + 0.6f * u, noseX + 0.7f * u, noseY + 1.5f * u, strokePaint)

    // Whiskers for Starry Cat
    if (petId == KeyboardPets.PET_STAR_CAT) {
      strokePaint.color = 0x705A4A3A
      strokePaint.strokeWidth = 0.5f * u
      canvas.drawLine(headCx - 3.2f * u, headCy + 0.6f * u, headCx - 5.8f * u, headCy + 0.1f * u, strokePaint)
      canvas.drawLine(headCx - 3.2f * u, headCy + 1.6f * u, headCx - 5.6f * u, headCy + 1.8f * u, strokePaint)
    }
  }

  private fun drawTinyStar(canvas: Canvas, cx: Float, cy: Float, r: Float) {
    val ir = r * 0.35f
    tmpPath.reset()
    tmpPath.moveTo(cx, cy - r)
    tmpPath.lineTo(cx + ir, cy - ir)
    tmpPath.lineTo(cx + r, cy)
    tmpPath.lineTo(cx + ir, cy + ir)
    tmpPath.lineTo(cx, cy + r)
    tmpPath.lineTo(cx - ir, cy + ir)
    tmpPath.lineTo(cx - r, cy)
    tmpPath.lineTo(cx - ir, cy - ir)
    tmpPath.close()
    canvas.drawPath(tmpPath, fillPaint)
  }
}
