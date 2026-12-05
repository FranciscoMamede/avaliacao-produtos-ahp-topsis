package br.ufu.facom.decideplus.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.InsertChart
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.data.model.DecisionResult
import br.ufu.facom.decideplus.ui.DecisionUiState
import br.ufu.facom.decideplus.ui.components.ActionStyle
import br.ufu.facom.decideplus.ui.components.BottomActionBar
import br.ufu.facom.decideplus.ui.components.DecideCard
import br.ufu.facom.decideplus.ui.components.InfoNote
import br.ufu.facom.decideplus.ui.components.MissingCategory
import br.ufu.facom.decideplus.ui.components.ProgressLine
import br.ufu.facom.decideplus.ui.components.StepHeader
import br.ufu.facom.decideplus.ui.components.StepScaffold
import br.ufu.facom.decideplus.ui.components.WeightsCard
import br.ufu.facom.decideplus.ui.components.boldLead
import br.ufu.facom.decideplus.ui.components.fmt
import br.ufu.facom.decideplus.ui.theme.DecideColors

/** Etapa 4 — ranking final TOPSIS com destaque para a alternativa vencedora. */
@Composable
fun RankingScreen(
    state: DecisionUiState,
    onBack: () -> Unit,
    onDetails: () -> Unit,
    onNewEvaluation: () -> Unit
) {
    val category = state.category ?: return MissingCategory(onBack)
    val results = state.results
    val winner = results.firstOrNull() ?: return MissingCategory(onBack)

    StepScaffold(
        step = 4,
        onBack = onBack,
        bottomBar = {
            BottomActionBar(
                text = "Nova avaliação",
                enabled = true,
                onClick = onNewEvaluation,
                style = ActionStyle.Tonal,
                leadingIcon = Icons.Outlined.Refresh,
                trailingIcon = null
            )
        }
    ) {
        item {
            StepHeader(
                overline = "Etapa 4 · Resultado TOPSIS",
                title = "Ranking final",
                subtitle = "Classificação para ${category.name}, considerando os pesos AHP definidos."
            )
        }
        item { WinnerHero(winner) }
        items(results.size, key = { results[it].product.id }) { i ->
            RankCard(results[i], isWinner = i == 0)
        }
        item {
            DecideCard(onClick = onDetails, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.InsertChart, null, tint = DecideColors.Primary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Ver detalhes e gráficos", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Matriz normalizada ponderada, A+ / A− e comparativos",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = DecideColors.TextSecondary
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = DecideColors.TextMuted)
                }
            }
        }
        state.ahp?.let { ahp ->
            item { WeightsCard(category.criteria, ahp.weights, title = "Pesos AHP aplicados") }
        }
        item {
            InfoNote(boldLead("Coeficiente de Proximidade Relativa", "\nC* = d− / (d+ + d−). Quanto mais próximo de 1, melhor a alternativa."))
        }
    }
}

@Composable
private fun WinnerHero(winner: DecisionResult) {
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = DecideColors.Primary, spotColor = DecideColors.Primary)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF3A7363), DecideColors.Primary, DecideColors.PrimaryDark)))
            .semantics { contentDescription = "Alternativa recomendada: ${winner.product.name}, C* ${fmt(winner.closenessCoefficient, 3)}" }
    ) {
        // círculos decorativos
        Canvas(Modifier.matchParentSize()) {
            val c = Offset(size.width * 0.92f, size.height * 0.05f)
            drawCircle(Color.White.copy(alpha = 0.06f), radius = size.height * 0.62f, center = c)
            drawCircle(DecideColors.PrimaryDark.copy(alpha = 0.35f), radius = size.height * 0.36f, center = c)
        }
        Column(Modifier.padding(20.dp)) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Star, null, tint = DecideColors.GoldBright, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(28.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "ALTERNATIVA RECOMENDADA",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(winner.product.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text(
                        "Mais próxima da solução ideal positiva",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                ScoreGauge(winner.closenessCoefficient)
            }
        }
    }
}

@Composable
private fun ScoreGauge(value: Double) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(value) { progress.animateTo(value.toFloat(), tween(1100, easing = FastOutSlowInEasing)) }
    Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            drawCircle(Color.White.copy(alpha = 0.18f), style = Stroke(stroke), radius = size.minDimension / 2 - stroke)
            drawArc(
                color = Color.White,
                startAngle = -90f,
                sweepAngle = 360f * progress.value,
                useCenter = false,
                topLeft = Offset(stroke, stroke),
                size = androidx.compose.ui.geometry.Size(size.width - 2 * stroke, size.height - 2 * stroke),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(fmt(value, 3), style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text("C*", style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp), color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun RankCard(result: DecisionResult, isWinner: Boolean) {
    // Vencedor: Gold Container + elevação superior + ícone de estrela (diretriz de design do enunciado)
    DecideCard(
        modifier = if (isWinner) Modifier.shadow(10.dp, RoundedCornerShape(20.dp), ambientColor = DecideColors.Gold, spotColor = DecideColors.Gold) else Modifier,
        container = if (isWinner) DecideColors.GoldContainer else DecideColors.Surface,
        border = if (isWinner) DecideColors.GoldBright else DecideColors.Border,
        borderWidth = if (isWinner) 1.5.dp else 1.dp
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isWinner) DecideColors.Gold else DecideColors.SurfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                if (isWinner) {
                    Icon(Icons.Filled.Star, "1º lugar", tint = DecideColors.GoldBright, modifier = Modifier.size(22.dp))
                } else {
                    Text(
                        "${result.rankPosition}",
                        style = MaterialTheme.typography.titleSmall,
                        color = DecideColors.TextPrimary
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(result.product.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    if (isWinner) WinnerChip()
                }
                Spacer(Modifier.height(10.dp))
                ProgressLine(
                    result.closenessCoefficient.toFloat(),
                    if (isWinner) DecideColors.Gold else Color(0xFF9DB5AB),
                    Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row {
                    Stat("d+", fmt(result.distanceToIdeal), Modifier.weight(1f))
                    Stat("d−", fmt(result.distanceToAntiIdeal), Modifier.weight(1f))
                    Stat("C*", fmt(result.closenessCoefficient), Modifier.weight(1f), end = true)
                }
            }
        }
    }
}

@Composable
private fun WinnerChip() {
    Row(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DecideColors.Gold)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Star, null, tint = DecideColors.GoldBright, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text("MELHOR OPÇÃO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = Color.White)
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier, end: Boolean = false) {
    Row(modifier, horizontalArrangement = if (end) androidx.compose.foundation.layout.Arrangement.End else androidx.compose.foundation.layout.Arrangement.Start) {
        Text("$label ", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = DecideColors.TextMuted)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = DecideColors.TextPrimary)
    }
}
