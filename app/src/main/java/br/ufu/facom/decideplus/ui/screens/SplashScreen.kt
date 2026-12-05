package br.ufu.facom.decideplus.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Paleta própria da abertura (noite + turquesa). */
private object SplashColors {
    val NavyDeep = Color(0xFF050A14)
    val Navy = Color(0xFF0B1730)
    val NavyLight = Color(0xFF14284A)
    val Teal = Color(0xFF2DD4BF)
    val Mint = Color(0xFF99F6E4)
    val Gold = Color(0xFFF4D27A)
    val Muted = Color(0xFF8A9BB8)
    val Track = Color(0xFF1A2A47)
}

/**
 * Primeira tela do app. Mostra a marca CompareAI com animação e acompanha o
 * carregamento real dos dados: só avança quando [isReady] for verdadeiro
 * (e após um tempo mínimo, para a animação completar).
 */
@Composable
fun SplashScreen(isReady: Boolean, onFinished: () -> Unit) {
    val finish by rememberUpdatedState(onFinished)
    val ready by rememberUpdatedState(isReady)
    LightSystemBarIcons()

    val logoScale = remember { Animatable(0.4f) }
    val logoAlpha = remember { Animatable(0f) }
    val chart = remember { Animatable(0f) }      // desenho do gráfico interno
    val titleIn = remember { Animatable(0f) }
    val subtitleIn = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Espera os primeiros quadros serem desenhados, para a animação não "correr" escondida
        repeat(3) { withFrameNanos { } }
        launch { logoAlpha.animateTo(1f, tween(500)) }
        launch { logoScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)) }
        launch { delay(250); chart.animateTo(1f, tween(1300, easing = FastOutSlowInEasing)) }
        launch { delay(450); titleIn.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
        launch { delay(700); subtitleIn.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
        // Fica no ar ≈ 3 s, tempo para ver a animação; só avança depois que os dados carregam.
        delay(400)
        progress.animateTo(0.72f, tween(1700, easing = FastOutSlowInEasing))
        snapshotFlow { ready }.first { it }          // aguarda o repositório
        progress.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        delay(500)
        finish()
    }

    val infinite = rememberInfiniteTransition(label = "splash")
    val spin by infinite.animateFloat(0f, 360f, infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "spin")
    val orbit by infinite.animateFloat(0f, 360f, infiniteRepeatable(tween(7000, easing = LinearEasing)), label = "orbit")
    val pulse by infinite.animateFloat(0.85f, 1.1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val shimmer by infinite.animateFloat(-0.4f, 1.4f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "shimmer")

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SplashColors.Navy, SplashColors.NavyDeep)))
            .semantics { contentDescription = "CompareAI, carregando" }
    ) {
        // Fundo: brilhos difusos + grade de pontos
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Brush.radialGradient(
                    listOf(SplashColors.Teal.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.width * 0.9f
                ),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.15f, size.height * 0.12f)
            )
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF3B82F6).copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.95f, size.height * 0.85f),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 0.95f, size.height * 0.85f)
            )
            val step = 28.dp.toPx()
            val center = Offset(size.width / 2, size.height * 0.42f)
            val maxDist = size.width * 0.75f
            var y = step / 2
            while (y < size.height) {
                var x = step / 2
                while (x < size.width) {
                    val d = (Offset(x, y) - center).getDistance()
                    val a = (1f - d / maxDist).coerceIn(0f, 1f) * 0.22f * logoAlpha.value
                    if (a > 0.01f) drawCircle(SplashColors.Muted.copy(alpha = a), radius = 1.1.dp.toPx(), center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            // Emblema: anel giratório + gráfico de dispersão animado
            Box(
                Modifier
                    .size(176.dp)
                    .graphicsLayer {
                        scaleX = logoScale.value; scaleY = logoScale.value; alpha = logoAlpha.value
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val c = center
                    val r = size.minDimension / 2
                    // halo pulsante
                    drawCircle(
                        Brush.radialGradient(
                            listOf(SplashColors.Teal.copy(alpha = 0.28f), Color.Transparent),
                            center = c, radius = r * pulse
                        ),
                        radius = r * pulse, center = c
                    )
                    val ringR = r * 0.72f
                    // trilho do anel
                    drawCircle(SplashColors.Teal.copy(alpha = 0.18f), radius = ringR, center = c, style = Stroke(1.5.dp.toPx()))
                    // arco giratório com degradê
                    rotate(spin, c) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                0f to Color.Transparent,
                                0.55f to SplashColors.Teal.copy(alpha = 0.2f),
                                1f to SplashColors.Mint,
                                center = c
                            ),
                            startAngle = 0f, sweepAngle = 300f, useCenter = false,
                            topLeft = Offset(c.x - ringR, c.y - ringR), size = Size(ringR * 2, ringR * 2),
                            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    // satélites orbitando
                    val orbitR = r * 0.88f
                    listOf(0f, 140f).forEachIndexed { i, offset ->
                        val ang = ((orbit + offset) * PI / 180).toFloat()
                        drawCircle(
                            if (i == 0) SplashColors.Teal else SplashColors.Gold,
                            radius = (if (i == 0) 3.2f else 2.4f).dp.toPx(),
                            center = Offset(c.x + orbitR * cos(ang), c.y + orbitR * sin(ang))
                        )
                    }
                    // disco interno
                    val discR = r * 0.58f
                    drawCircle(
                        Brush.radialGradient(
                            listOf(SplashColors.NavyLight, SplashColors.Navy),
                            center = Offset(c.x - discR * 0.3f, c.y - discR * 0.4f), radius = discR * 1.6f
                        ),
                        radius = discR, center = c
                    )
                    drawCircle(Color.White.copy(alpha = 0.06f), radius = discR, center = c, style = Stroke(1.dp.toPx()))
                    drawScatterMark(c, discR * 0.95f, chart.value)
                }
            }

            Spacer(Modifier.height(36.dp))

            // Nome
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) { append("Compare") }
                    withStyle(SpanStyle(brush = Brush.linearGradient(listOf(SplashColors.Teal, SplashColors.Mint)))) { append("AI") }
                },
                style = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp),
                modifier = Modifier.graphicsLayer { alpha = titleIn.value; translationY = (1 - titleIn.value) * 40f }
            )
            Spacer(Modifier.height(10.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = subtitleIn.value; translationY = (1 - subtitleIn.value) * 30f }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(18.dp).height(1.dp).background(SplashColors.Teal.copy(alpha = 0.6f)))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "AHP + TOPSIS ENGINE",
                        color = SplashColors.Teal,
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 3.sp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.width(18.dp).height(1.dp).background(SplashColors.Teal.copy(alpha = 0.6f)))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Avaliação Multicritério AHP-TOPSIS",
                    color = SplashColors.Muted,
                    style = TextStyle(fontSize = 15.sp)
                )
            }

            Spacer(Modifier.weight(1f))

            // Progresso real de inicialização
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = subtitleIn.value }
            ) {
                Canvas(
                    Modifier
                        .width(220.dp)
                        .height(4.dp)
                ) {
                    val radius = CornerRadius(size.height / 2)
                    drawRoundRect(SplashColors.Track, cornerRadius = radius)
                    val w = size.width * progress.value
                    if (w > 0f) {
                        drawRoundRect(
                            Brush.horizontalGradient(listOf(SplashColors.Teal, SplashColors.Mint), endX = w.coerceAtLeast(1f)),
                            size = Size(w, size.height), cornerRadius = radius
                        )
                        // brilho que percorre a barra
                        val sx = size.width * shimmer
                        val band = size.width * 0.18f
                        val left = (sx - band).coerceIn(0f, w)
                        val right = (sx + band).coerceIn(0f, w)
                        if (right > left) {
                            drawRoundRect(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent),
                                    startX = sx - band, endX = sx + band
                                ),
                                topLeft = Offset(left, 0f), size = Size(right - left, size.height), cornerRadius = radius
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                val message = when {
                    progress.value < 0.30f -> "INICIANDO DECISION ENGINE"
                    progress.value < 0.60f -> "CARREGANDO CATEGORIAS"
                    progress.value < 0.99f -> "CALIBRANDO MATRIZ DE SAATY"
                    else -> "PRONTO"
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedContent(
                        targetState = message,
                        transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
                        label = "status"
                    ) { text ->
                        Text(
                            "$text…",
                            color = SplashColors.Muted,
                            style = TextStyle(fontSize = 11.sp, letterSpacing = 2.sp, fontFamily = FontFamily.Monospace)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "${(progress.value * 100).toInt()}%",
                        color = SplashColors.Teal,
                        style = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
            Text(
                "FACOM · UFU  ·  v1.0",
                color = SplashColors.Muted.copy(alpha = 0.5f),
                style = TextStyle(fontSize = 10.sp, letterSpacing = 2.sp),
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp)
                    .graphicsLayer { alpha = subtitleIn.value }
            )
        }
    }
}

/**
 * Marca do CompareAI: eixos + pontos de dispersão + linha de tendência,
 * com o melhor ponto (a "alternativa vencedora") em dourado.
 * [t] de 0 a 1 controla a animação de desenho.
 */
private fun DrawScope.drawScatterMark(c: Offset, r: Float, t: Float) {
    val left = c.x - r * 0.5f
    val bottom = c.y + r * 0.45f
    val top = c.y - r * 0.5f
    val right = c.x + r * 0.55f
    val stroke = 2.4.dp.toPx()
    val axis = (t / 0.35f).coerceIn(0f, 1f)
    // eixos
    drawLine(SplashColors.Teal, Offset(left, bottom), Offset(left, bottom - (bottom - top) * axis), stroke, StrokeCap.Round)
    drawLine(SplashColors.Teal, Offset(left, bottom), Offset(left + (right - left) * axis, bottom), stroke, StrokeCap.Round)
    // pontos (x, y relativos à área do gráfico)
    val points = listOf(0.18f to 0.30f, 0.40f to 0.52f, 0.30f to 0.70f, 0.62f to 0.62f, 0.82f to 0.88f)
    val pts = points.map { (px, py) -> Offset(left + (right - left) * px, bottom - (bottom - top) * py) }
    pts.forEachIndexed { i, p ->
        val appear = ((t - 0.35f - i * 0.08f) / 0.15f).coerceIn(0f, 1f)
        if (appear > 0f) {
            val best = i == pts.lastIndex
            val radius = (if (best) 4.6f else 3.2f).dp.toPx() * appear
            if (best) drawCircle(SplashColors.Gold.copy(alpha = 0.25f * appear), radius = radius * 2.4f, center = p)
            drawCircle(if (best) SplashColors.Gold else SplashColors.Teal, radius = radius, center = p)
        }
    }
    // linha de tendência tracejada
    val line = ((t - 0.75f) / 0.25f).coerceIn(0f, 1f)
    if (line > 0f) {
        val a = Offset(left + (right - left) * 0.08f, bottom - (bottom - top) * 0.22f)
        val b = Offset(left + (right - left) * 0.95f, bottom - (bottom - top) * 0.95f)
        drawLine(
            SplashColors.Mint.copy(alpha = 0.55f), a, a + (b - a) * line, 1.4.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )
    }
}

/** Ícones claros nas barras do sistema enquanto a splash (fundo escuro) estiver visível. */
@Composable
private fun LightSystemBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevStatus = controller?.isAppearanceLightStatusBars
        val prevNav = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            if (controller != null && prevStatus != null && prevNav != null) {
                controller.isAppearanceLightStatusBars = prevStatus
                controller.isAppearanceLightNavigationBars = prevNav
            }
        }
    }
}
