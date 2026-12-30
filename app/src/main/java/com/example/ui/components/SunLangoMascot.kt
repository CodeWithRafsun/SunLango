package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.SunBlack
import com.example.ui.theme.SunLangoThemeDefaults
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunWhite
import com.example.ui.theme.SunYellow
import kotlinx.coroutines.delay

private const val LARGE_MASCOT_PATH =
  "M0 484 L2 484 L5 485 L8 486 L11 486 L14 485 L17 484 L20 482 L23 479 L26 456 L29 452 L32 449 L35 448 L38 447 L41 447 L44 447 L47 448 L50 450 L53 452 L56 452 L59 452 L62 451 L65 450 L68 448 L71 444 L74 429 L77 424 L80 422 L83 421 L86 420 L89 420 L92 420 L95 421 L98 423 L101 426 L104 428 L107 429 L110 429 L113 429 L116 428 L119 426 L122 424 L125 420 L128 411 L131 406 L134 405 L137 404 L140 403 L143 404 L146 404 L149 405 L152 406 L155 411 L158 414 L161 416 L164 416 L167 417 L170 417 L173 416 L176 414 L179 412 L182 408 L185 402 L188 400 L191 398 L194 398 L197 398 L200 398 L203 398 L206 400 L209 403 L212 408 L215 412 L218 414 L221 416 L224 417 L227 417 L230 416 L233 415 L236 413 L239 410 L242 406 L245 405 L248 403 L251 403 L254 403 L257 404 L260 405 L263 407 L266 411 L269 420 L272 424 L275 426 L278 428 L281 429 L284 429 L287 428 L290 427 L293 425 L296 423 L299 421 L302 420 L305 420 L308 420 L311 421 L314 422 L317 425 L320 430 L323 444 L326 448 L329 450 L332 452 L335 452 L338 452 L341 452 L344 450 L347 448 L350 447 L353 447 L356 447 L359 448 L362 450 L365 452 L368 457 L371 480 L374 483 L377 484 L380 485 L383 486 L386 486 L389 484 L391 484 L393 484 V852 H0 Z"

private const val SMALL_MASCOT_PATH =
  "M150.0 140.0 C148.8 137.7 147 137.4 147.3 134.8 C147.5 132.2 150.5 132.9 151 130.3 C151.6 127.8 148.6 127.2 149.4 124.7 C150.2 122.2 152.9 123.5 154 121.1 C155.1 118.7 152.3 117.5 153.6 115.2 C154.9 113 157.3 114.8 158.9 112.7 C160.4 110.5 158 108.8 159.7 106.9 C161.5 104.9 163.4 107.2 165.4 105.4 C167.3 103.7 165.3 101.5 167.4 100 C169.5 98.4 171 101 173.2 99.7 C175.5 98.4 174 95.9 176.4 94.8 C178.8 93.7 179.6 96.6 182.1 95.8 C184.6 95 183.6 92.1 186.2 91.6 C188.8 91 189 94 191.6 93.8 C194.3 93.5 193.9 90.5 196.5 90.5 C199.1 90.5 198.7 93.5 201.4 93.8 C204 94 204.2 91 206.8 91.6 C209.4 92.1 208.4 95 210.9 95.8 C213.4 96.6 214.2 93.7 216.6 94.8 C219 95.9 217.5 98.4 219.8 99.7 C222 101 223.5 98.4 225.6 100 C227.7 101.5 225.7 103.7 227.6 105.4 C229.6 107.2 231.5 104.9 233.3 106.9 C235 108.8 232.6 110.5 234.1 112.7 C235.7 114.8 238.1 113 239.4 115.2 C240.7 117.5 237.9 118.7 239 121.1 C240.1 123.5 242.8 122.2 243.6 124.7 C244.4 127.2 241.4 127.8 242 130.3 C242.5 132.9 245.5 132.2 245.7 134.8 C246 137.4 243 137.4 243 140 C243 142.6 246 142.6 245.7 145.2 C245.5 147.8 242.5 147.1 242 149.7 C241.4 152.2 244.4 152.8 243.6 155.3 C242.8 157.8 240.1 156.5 239 158.9 C237.9 161.3 240.7 162.5 239.4 164.8 C238.1 167 235.7 165.2 234.1 167.3 C232.6 169.5 235 171.2 233.3 173.1 C231.5 175.1 229.6 172.8 227.6 174.6 C225.7 176.3 227.7 178.5 225.6 180 C223.5 181.6 222 179 219.8 180.3 C217.5 181.6 219 184.1 216.6 185.2 C214.2 186.3 213.4 183.4 210.9 184.2 C208.4 185 209.4 187.9 206.8 188.4 C204.2 189 204 186 201.4 186.2 C198.7 186.5 199.1 189.5 196.5 189.5 C193.9 189.5 194.3 186.5 191.6 186.2 C189 186 188.8 189 186.2 188.4 C183.6 187.9 184.6 185 182.1 184.2 C179.6 183.4 178.8 186.3 176.4 185.2 C174 184.1 175.5 181.6 173.3 180.3 C171 179 169.5 181.6 167.4 180 C165.3 178.5 167.3 176.3 165.4 174.6 C163.4 172.8 161.5 175.1 159.7 173.1 C158 171.2 160.4 169.5 158.9 167.3 C157.3 165.2 154.9 167 153.6 164.8 C152.3 162.5 155.1 161.3 154 158.9 C152.9 156.5 150.2 157.8 149.4 155.3 C148.6 152.8 151.6 152.2 151 149.7 C150.5 147.1 147.5 147.8 147.3 145.2 C147 142.6 148.8 142.3 150 140 L243 160 L150 160 Z"

/**
 * Large scalloped orange mascot from design.md §5a with breathe, look-around, and blink animations.
 */
@Composable
fun LargeWelcomeMascot(
  modifier: Modifier = Modifier,
  bodyColor: Color = SunOrange
) {
  val animate = SunLangoThemeDefaults.animationsEnabled
  val parsedBody = remember { PathParser().parsePathString(LARGE_MASCOT_PATH).toPath() }

  val poses = remember {
    listOf(
      Offset(-15f, -27f), // up-left
      Offset(10f, 0f),    // straight-right
      Offset(-19f, 23f),  // down-left
      Offset(-11f, 25f)   // down
    )
  }
  var poseIndex by remember { mutableIntStateOf(0) }
  var isBlinking by remember { mutableStateOf(false) }

  LaunchedEffect(animate) {
    if (!animate) {
      poseIndex = 1
      isBlinking = false
      return@LaunchedEffect
    }
    while (true) {
      delay(2200L)
      poseIndex = (poseIndex + 1) % poses.size
    }
  }

  LaunchedEffect(animate) {
    if (!animate) return@LaunchedEffect
    while (true) {
      delay(3600L)
      isBlinking = true
      delay(160L)
      isBlinking = false
    }
  }

  val targetPose = poses[poseIndex]
  val pupilDx by animateFloatAsState(
    targetValue = targetPose.x,
    animationSpec = tween(350, easing = FastOutSlowInEasing),
    label = "pupilDx"
  )
  val pupilDy by animateFloatAsState(
    targetValue = targetPose.y,
    animationSpec = tween(350, easing = FastOutSlowInEasing),
    label = "pupilDy"
  )
  val blinkFraction by animateFloatAsState(
    targetValue = if (isBlinking) 1f else 0f,
    animationSpec = tween(90),
    label = "blink"
  )

  val infinite = rememberInfiniteTransition(label = "mascotBreathe")
  val breatheOffset by infinite.animateFloat(
    initialValue = -5.5f,
    targetValue = 5.5f,
    animationSpec = infiniteRepeatable(
      animation = tween(1700, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "breathe"
  )
  val yBob = if (animate) breatheOffset else 0f

  Canvas(
    modifier = modifier
      .semantics { contentDescription = "SunLango mascot" }
  ) {
    val sx = size.width / 393f
    val sy = size.height / 460f
    scale(sx, sy, pivot = Offset.Zero) {
      translate(left = 0f, top = -392f + yBob) {
        drawPath(path = parsedBody, color = bodyColor)

        // Left eye white
        drawOval(
          color = SunWhite,
          topLeft = Offset(135f - 46.5f, 554f - 77f),
          size = Size(93f, 154f)
        )
        // Right eye white
        drawOval(
          color = SunWhite,
          topLeft = Offset(258f - 46.5f, 554f - 77f),
          size = Size(93f, 154f)
        )

        // Left pupil
        drawOval(
          color = SunBlack,
          topLeft = Offset(133f + pupilDx - 24.5f, 563f + pupilDy - 39f),
          size = Size(49f, 78f)
        )
        // Right pupil
        drawOval(
          color = SunBlack,
          topLeft = Offset(255f + pupilDx - 24.5f, 563f + pupilDy - 39f),
          size = Size(49f, 78f)
        )

        // Straight-edged orange eyelid blink
        if (blinkFraction > 0.01f) {
          val lidHeight = 160f * blinkFraction
          drawRect(
            color = bodyColor,
            topLeft = Offset(82f, 475f),
            size = Size(230f, lidHeight)
          )
        }

        // One-sided smirk
        val smile = Path().apply {
          moveTo(221f, 678f)
          cubicTo(250f, 692f, 292f, 685f, 313f, 642f)
        }
        drawPath(
          path = smile,
          color = SunBlack,
          style = Stroke(width = 12f, cap = StrokeCap.Round)
        )
      }
    }
  }
}

/**
 * Small scalloped orange mascot from design.md §5b — peeks from behind the input/search bar.
 */
@Composable
fun SmallPeekingMascot(
  modifier: Modifier = Modifier,
  lookingRight: Boolean = false,
  blinkTrigger: Int = 0,
  bodyColor: Color = SunOrange
) {
  val animate = SunLangoThemeDefaults.animationsEnabled
  val parsedBody = remember { PathParser().parsePathString(SMALL_MASCOT_PATH).toPath() }
  var isBlinking by remember { mutableStateOf(false) }

  LaunchedEffect(animate, blinkTrigger) {
    if (!animate) {
      isBlinking = false
      return@LaunchedEffect
    }
    if (blinkTrigger > 0) {
      delay(250L)
      isBlinking = true
      delay(150L)
      isBlinking = false
    }
  }

  LaunchedEffect(animate) {
    if (!animate) return@LaunchedEffect
    while (true) {
      delay(4400L)
      isBlinking = true
      delay(150L)
      isBlinking = false
    }
  }

  val pupilDx by animateFloatAsState(
    targetValue = if (lookingRight) 3.0f else 0.5f,
    animationSpec = tween(250, easing = FastOutSlowInEasing),
    label = "smallDx"
  )
  val pupilDy by animateFloatAsState(
    targetValue = if (lookingRight) -0.5f else 3.0f,
    animationSpec = tween(250, easing = FastOutSlowInEasing),
    label = "smallDy"
  )
  val blinkFraction by animateFloatAsState(
    targetValue = if (isBlinking) 1f else 0f,
    animationSpec = tween(80),
    label = "smallBlink"
  )

  Canvas(
    modifier = modifier
      .size(width = 99.dp, height = 63.dp)
      .semantics { contentDescription = "SunLango mascot peeking" }
  ) {
    val sx = size.width / 99f
    val sy = size.height / 63f
    scale(sx, sy, pivot = Offset.Zero) {
      translate(left = -147f, top = -90f) {
        drawPath(path = parsedBody, color = bodyColor)

        // Whites
        drawOval(
          color = SunWhite,
          topLeft = Offset(185.5f - 8f, 119f - 13.6f),
          size = Size(16f, 27.2f)
        )
        drawOval(
          color = SunWhite,
          topLeft = Offset(207.3f - 8f, 119f - 13.6f),
          size = Size(16f, 27.2f)
        )
        // Pupils
        drawOval(
          color = SunBlack,
          topLeft = Offset(186f + pupilDx - 4.3f, 122.5f + pupilDy - 6.4f),
          size = Size(8.6f, 12.8f)
        )
        drawOval(
          color = SunBlack,
          topLeft = Offset(207.8f + pupilDx - 4.3f, 123.5f + pupilDy - 6.4f),
          size = Size(8.6f, 12.8f)
        )

        if (blinkFraction > 0.01f) {
          drawRect(
            color = bodyColor,
            topLeft = Offset(176f, 105f),
            size = Size(42f, 29f * blinkFraction)
          )
        }

        // Smirk + white highlight tip per design.md §5c
        val smile = Path().apply {
          moveTo(201f, 141.5f)
          quadraticTo(208f, 145f, 217f, 136f)
        }
        drawPath(
          path = smile,
          color = SunBlack,
          style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
        drawLine(
          color = SunWhite,
          start = Offset(215f, 138.5f),
          end = Offset(217.3f, 136f),
          strokeWidth = 1.8f,
          cap = StrokeCap.Round
        )
      }
    }
  }
}

/**
 * Paper-sticker stacked headline from design.md §6.
 */
@Composable
fun PaperStickerHeadline(
  topText: String,
  bottomText: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(172.dp)
  ) {
    // Pen doodle top-right
    PenDoodle(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .offset(x = (-10).dp, y = (-2).dp)
        .size(width = 62.dp, height = 56.dp)
    )

    // Bottom orange sticker (rendered first so yellow overlaps cleanly with subtle paper shadow edge)
    Box(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .offset(x = (-4).dp, y = (-12).dp)
        .rotate(4f)
        .background(SunOrange)
        .padding(horizontal = 24.dp, vertical = 6.dp)
    ) {
      Text(
        text = bottomText,
        color = SunWhite,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 38.sp,
        lineHeight = 46.sp
      )
      PaperClipIcon(
        color = SunWhite,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .offset(x = 12.dp, y = (-18).dp)
          .size(width = 10.dp, height = 30.dp)
      )
    }

    // Top yellow sticker with paper overlap depth gradient
    Box(
      modifier = Modifier
        .align(Alignment.TopStart)
        .offset(x = 4.dp, y = 18.dp)
        .rotate(-4.5f)
        .background(
          Brush.verticalGradient(
            colors = listOf(SunYellow, SunYellow, Color(0xFFE59700))
          )
        )
        .padding(horizontal = 26.dp, vertical = 6.dp)
    ) {
      Text(
        text = topText,
        color = SunWhite,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 40.sp,
        lineHeight = 48.sp
      )
      PaperClipIcon(
        color = SunWhite,
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset(x = (-12).dp, y = (-18).dp)
          .size(width = 10.dp, height = 30.dp)
      )
    }

    // Subtle dashed bracket under yellow sticker
    Canvas(
      modifier = Modifier
        .align(Alignment.CenterStart)
        .offset(x = 26.dp, y = 8.dp)
        .size(width = 54.dp, height = 13.dp)
    ) {
      drawRoundRect(
        color = SunWhite.copy(alpha = 0.55f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(
          width = 1.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
        )
      )
    }
  }
}

@Composable
fun PaperClipIcon(
  color: Color,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    val sx = size.width / 8f
    val sy = size.height / 30f
    scale(sx, sy, pivot = Offset.Zero) {
      val path = Path().apply {
        moveTo(2.5f, 8f)
        lineTo(2.5f, 25f)
        arcTo(
          rect = androidx.compose.ui.geometry.Rect(2.5f, 23.25f, 6f, 26.75f),
          startAngleDegrees = 180f,
          sweepAngleDegrees = -180f,
          forceMoveTo = false
        )
        lineTo(6f, 4f)
        arcTo(
          rect = androidx.compose.ui.geometry.Rect(0.8f, 1.25f, 6f, 6.75f),
          startAngleDegrees = 0f,
          sweepAngleDegrees = -180f,
          forceMoveTo = false
        )
        lineTo(0.8f, 22f)
      }
      drawPath(
        path = path,
        color = color,
        style = Stroke(width = 1.2f, cap = StrokeCap.Round)
      )
    }
  }
}

@Composable
fun PenDoodle(
  modifier: Modifier = Modifier,
  color: Color = Color(0xFF5A5A5A)
) {
  Canvas(modifier = modifier) {
    val sx = size.width / 62f
    val sy = size.height / 56f
    scale(sx, sy, pivot = Offset.Zero) {
      val pen = Path().apply {
        moveTo(9f, 34f)
        cubicTo(11f, 29f, 14f, 27f, 18f, 24f)
        lineTo(50f, 3f)
        lineTo(57f, 10f)
        lineTo(24f, 32f)
        cubicTo(19f, 35f, 14f, 37f, 9f, 34f)
        close()
      }
      val line = Path().apply {
        moveTo(29f, 17f)
        lineTo(35f, 26f)
        moveTo(55f, 9f)
        lineTo(59f, 13f)
        lineTo(55f, 17f)
        lineTo(52f, 26f)
        lineTo(39f, 33f)
      }
      val squiggle = Path().apply {
        moveTo(7f, 37f)
        cubicTo(0f, 40f, 2f, 47f, 13f, 47f)
        cubicTo(22f, 47f, 24f, 37f, 36f, 39f)
        cubicTo(47f, 41f, 46f, 49f, 36f, 49f)
        cubicTo(31f, 49f, 27f, 48f, 27f, 46f)
        cubicTo(30f, 53f, 42f, 55f, 53f, 54f)
      }
      val stroke = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
      drawPath(pen, color, style = stroke)
      drawPath(line, color, style = stroke)
      drawPath(squiggle, color, style = stroke)
    }
  }
}

@Composable
fun SunSparkleIcon(
  color: Color = SunOrange,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier.size(22.dp)) {
    val sx = size.width / 24f
    val sy = size.height / 24f
    scale(sx, sy, pivot = Offset.Zero) {
      val path = Path().apply {
        moveTo(11f, 3f)
        cubicTo(12f, 9f, 14f, 11f, 21f, 13f)
        cubicTo(14f, 14.5f, 12.5f, 17f, 11f, 23f)
        cubicTo(9.5f, 17f, 8f, 14.5f, 1f, 13f)
        cubicTo(8f, 11f, 10f, 9f, 11f, 3f)
        close()
        moveTo(19f, 3f)
        cubicTo(19.4f, 5f, 20f, 5.6f, 22f, 6f)
        cubicTo(20f, 6.4f, 19.4f, 7f, 19f, 9f)
        cubicTo(18.6f, 7f, 18f, 6.4f, 16f, 6f)
        cubicTo(18f, 5.6f, 18.6f, 5f, 19f, 3f)
        close()
      }
      drawPath(path, color = color)
    }
  }
}
