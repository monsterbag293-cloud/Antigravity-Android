package dev.agentic.workspace.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** Temporary preview toggle for auditing the New Year 2027 UI. Keep `false` in production builds. */
private const val FORCE_NEW_YEAR_PREVIEW = false

enum class SeasonalTheme {
    NONE,
    CHRISTMAS,
    NEW_YEAR
}

private data class SnowflakeSeed(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayAmpDp: Float,
    val phase: Float,
    val alpha: Float
)

private data class GiftSeed(
    val xFrac: Float,
    val widthDp: Float,
    val heightDp: Float,
    val boxColor: Color,
    val ribbonColor: Color
)

private data class StarSeed(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val baseAlpha: Float,
    val phase: Float,
    val color: Color
)

private data class FireworkSeed(
    val centerXFrac: Float,
    val centerYFrac: Float,
    val startOffset: Float,
    val burstWindow: Float,
    val radiusDp: Float,
    val rayCount: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val angleOffset: Float
)

/**
 * Resolves the active seasonal theme from the current device date:
 * - Dec 1 – Dec 28: [SeasonalTheme.CHRISTMAS] (snow, presents, Santa-hat logo)
 * - Dec 29 – Jan 7: [SeasonalTheme.NEW_YEAR] (twinkling stars, occasional sleek fireworks, gold party-hat logo)
 * - Jan 8 – Nov 30: [SeasonalTheme.NONE] (standard logo, no seasonal effects)
 */
fun currentSeasonalTheme(calendar: Calendar = Calendar.getInstance()): SeasonalTheme {
    if (FORCE_NEW_YEAR_PREVIEW) return SeasonalTheme.NEW_YEAR
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    return when {
        month == Calendar.DECEMBER && day <= 28 -> SeasonalTheme.CHRISTMAS
        (month == Calendar.DECEMBER && day >= 29) || (month == Calendar.JANUARY && day <= 7) -> SeasonalTheme.NEW_YEAR
        else -> SeasonalTheme.NONE
    }
}

fun isDecemberHolidaySeason(): Boolean = currentSeasonalTheme() == SeasonalTheme.CHRISTMAS

fun isNewYearSeason(): Boolean = currentSeasonalTheme() == SeasonalTheme.NEW_YEAR

/**
 * Seasonal background overlay for Setup Wizard and Loading screens.
 * - Dec 1 – Dec 28: gentle snowfall + bottom presents
 * - Dec 29 – Jan 7: subtle starfield + occasional sleek gold/silver fireworks (no presents)
 * - Jan 8 – Nov 30: nothing rendered
 */
@Composable
fun DecemberHolidayOverlay(modifier: Modifier = Modifier.fillMaxSize()) {
    val theme = remember { currentSeasonalTheme() }
    when (theme) {
        SeasonalTheme.CHRISTMAS -> ChristmasSnowOverlay(modifier)
        SeasonalTheme.NEW_YEAR -> NewYearFireworksOverlay(modifier)
        SeasonalTheme.NONE -> Unit
    }
}

@Composable
private fun ChristmasSnowOverlay(modifier: Modifier) {
    val flakes = remember {
        val rng = Random(20261225)
        List(36) {
            SnowflakeSeed(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.85f,
                radiusDp = 1.4f + rng.nextFloat() * 2.4f,
                swayAmpDp = 6f + rng.nextFloat() * 14f,
                phase = rng.nextFloat() * 6.283f,
                alpha = 0.25f + rng.nextFloat() * 0.55f
            )
        }
    }

    val gifts = remember {
        listOf(
            GiftSeed(0.10f, 26f, 22f, Color(0xFFD93025), Color(0xFFFDE293)),
            GiftSeed(0.17f, 20f, 17f, Color(0xFF1E8E3E), Color(0xFFFFFFFF)),
            GiftSeed(0.81f, 22f, 18f, Color(0xFF4285F4), Color(0xFFFDE293)),
            GiftSeed(0.88f, 28f, 24f, Color(0xFFB3261E), Color(0xFFA8DAB5))
        )
    }

    val transition = rememberInfiniteTransition(label = "decHoliday")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowFall"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        for (f in flakes) {
            val yFrac = (f.yOffset + progress * f.speed) % 1f
            val y = yFrac * (h + 24.dp.toPx()) - 12.dp.toPx()
            val sway = sin((progress * 6.283f * 2f + f.phase).toDouble()).toFloat() * f.swayAmpDp.dp.toPx()
            val x = (f.xFrac * w + sway).coerceIn(0f, w)
            drawCircle(
                color = Color.White.copy(alpha = f.alpha),
                radius = f.radiusDp.dp.toPx(),
                center = Offset(x, y)
            )
        }

        val groundH = 10.dp.toPx()
        drawRect(
            color = Color.White.copy(alpha = 0.08f),
            topLeft = Offset(0f, h - groundH),
            size = Size(w, groundH)
        )
        for (gift in gifts) {
            val gw = gift.widthDp.dp.toPx()
            val gh = gift.heightDp.dp.toPx()
            val gx = (gift.xFrac * w - gw / 2f).coerceIn(8.dp.toPx(), w - gw - 8.dp.toPx())
            val gy = h - groundH * 0.65f - gh
            drawRoundRect(
                color = gift.boxColor.copy(alpha = 0.85f),
                topLeft = Offset(gx, gy),
                size = Size(gw, gh),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            val rw = gw * 0.18f
            drawRect(
                color = gift.ribbonColor.copy(alpha = 0.9f),
                topLeft = Offset(gx + (gw - rw) / 2f, gy),
                size = Size(rw, gh)
            )
            drawRect(
                color = gift.ribbonColor.copy(alpha = 0.9f),
                topLeft = Offset(gx, gy + (gh - rw) / 2f),
                size = Size(gw, rw)
            )
            val bowR = rw * 0.7f
            drawCircle(
                color = gift.ribbonColor.copy(alpha = 0.9f),
                radius = bowR,
                center = Offset(gx + gw / 2f - bowR * 0.9f, gy - bowR * 0.4f)
            )
            drawCircle(
                color = gift.ribbonColor.copy(alpha = 0.9f),
                radius = bowR,
                center = Offset(gx + gw / 2f + bowR * 0.9f, gy - bowR * 0.4f)
            )
        }
    }
}

@Composable
private fun NewYearFireworksOverlay(modifier: Modifier) {
    val stars = remember {
        val rng = Random(20270101)
        val palette = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFFFF4D2),
            Color(0xFFFDE293),
            Color(0xFFDCE8FF)
        )
        List(44) {
            StarSeed(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = 0.7f + rng.nextFloat() * 1.15f,
                baseAlpha = 0.18f + rng.nextFloat() * 0.42f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                color = palette[rng.nextInt(palette.size)]
            )
        }
    }

    // Staggered bursts framed in the upper sky around the logo so title text and cards stay untouched.
    val fireworks = remember {
        listOf(
            FireworkSeed(0.16f, 0.12f, 0.04f, 0.24f, 48f, 18, Color(0xFFF6C85F), Color(0xFFFFFFFF), 0.12f),
            FireworkSeed(0.84f, 0.11f, 0.23f, 0.24f, 52f, 20, Color(0xFFE8EAED), Color(0xFFFDE293), 0.35f),
            FireworkSeed(0.82f, 0.19f, 0.48f, 0.22f, 40f, 16, Color(0xFFFDE293), Color(0xFFB8D4FF), 0.20f),
            FireworkSeed(0.18f, 0.18f, 0.70f, 0.24f, 44f, 18, Color(0xFFF6C85F), Color(0xFFE8EAED), 0.45f),
            FireworkSeed(0.50f, 0.08f, 0.84f, 0.16f, 36f, 14, Color(0xFFFFFFFF), Color(0xFFFDE293), 0.08f)
        )
    }

    val transition = rememberInfiniteTransition(label = "newYear2027")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fireworksCycle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val twoPi = (2.0 * PI).toFloat()

        // Delicate twinkling starfield specks across the dark backdrop
        for (star in stars) {
            val twinkle = 0.55f + 0.45f * sin((progress * twoPi * 2f + star.phase).toDouble()).toFloat()
            drawCircle(
                color = star.color.copy(alpha = (star.baseAlpha * twinkle).coerceIn(0f, 1f)),
                radius = star.radiusDp.dp.toPx(),
                center = Offset(star.xFrac * w, star.yFrac * h)
            )
        }

        // Occasional sleek radial firework bursts
        for (fw in fireworks) {
            val raw = (progress - fw.startOffset + 1f) % 1f
            if (raw > fw.burstWindow) continue
            val t = raw / fw.burstWindow // 0..1 within this burst
            val cx = fw.centerXFrac * w
            val cy = fw.centerYFrac * h
            val maxR = fw.radiusDp.dp.toPx()

            if (t < 0.22f) {
                // Quick slender launch trail rising into the burst center
                val rise = t / 0.22f
                val easedRise = 1f - (1f - rise).pow(2)
                val startY = cy + 68.dp.toPx()
                val headY = startY + (cy - startY) * easedRise
                val tailY = (headY + 26.dp.toPx() * (1f - rise * 0.4f)).coerceAtMost(startY)
                val trailAlpha = (0.65f * (1f - rise * 0.25f)).coerceIn(0f, 1f)
                drawLine(
                    color = fw.primaryColor.copy(alpha = trailAlpha * 0.55f),
                    start = Offset(cx, tailY),
                    end = Offset(cx, headY),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color.White.copy(alpha = trailAlpha),
                    radius = 1.8.dp.toPx(),
                    center = Offset(cx, headY)
                )
            } else {
                // Radial burst with crisp streak trails, fine tip sparks, and gentle fade
                val bt = (t - 0.22f) / 0.78f // 0..1
                val easeOut = 1f - (1f - bt).pow(3)
                val fade = (1f - bt).pow(1.65f).coerceIn(0f, 1f)
                val gravity = bt * bt * 18.dp.toPx()

                // Soft brief core flash right as it pops
                if (bt < 0.25f) {
                    val flashAlpha = (1f - bt / 0.25f) * 0.45f
                    drawCircle(
                        color = Color(0xFFFFF7D6).copy(alpha = flashAlpha),
                        radius = (5f + bt * 24f).dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }

                for (i in 0 until fw.rayCount) {
                    val angle = fw.angleOffset + i * (twoPi / fw.rayCount)
                    val lenScale = if (i % 2 == 0) 1.0f else 0.72f
                    val dist = maxR * lenScale * easeOut
                    val tailDist = maxR * lenScale * (easeOut - 0.28f * (1f - bt * 0.4f)).coerceAtLeast(0f)

                    val cosA = cos(angle.toDouble()).toFloat()
                    val sinA = sin(angle.toDouble()).toFloat()

                    val tailX = cx + cosA * tailDist
                    val tailY = cy + sinA * tailDist + gravity * 0.55f
                    val headX = cx + cosA * dist
                    val headY = cy + sinA * dist + gravity

                    val rayColor = if (i % 3 == 0) fw.secondaryColor else fw.primaryColor
                    drawLine(
                        color = rayColor.copy(alpha = fade * 0.62f),
                        start = Offset(tailX, tailY),
                        end = Offset(headX, headY),
                        strokeWidth = (if (i % 2 == 0) 1.35f else 1.0f).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = rayColor.copy(alpha = fade * 0.88f),
                        radius = (if (i % 2 == 0) 1.6f else 1.15f).dp.toPx(),
                        center = Offset(headX, headY)
                    )
                }
            }
        }
    }
}
