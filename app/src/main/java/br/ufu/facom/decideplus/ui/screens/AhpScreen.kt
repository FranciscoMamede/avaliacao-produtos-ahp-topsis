package br.ufu.facom.decideplus.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.domain.SaatyScale
import br.ufu.facom.decideplus.ui.DecisionUiState
import br.ufu.facom.decideplus.ui.components.BottomActionBar
import br.ufu.facom.decideplus.ui.components.ConsistencyCard
import br.ufu.facom.decideplus.ui.components.DecideCard
import br.ufu.facom.decideplus.ui.components.MissingCategory
import br.ufu.facom.decideplus.ui.components.SaatySlider
import br.ufu.facom.decideplus.ui.components.SectionLabel
import br.ufu.facom.decideplus.ui.components.StepHeader
import br.ufu.facom.decideplus.ui.components.StepScaffold
import br.ufu.facom.decideplus.ui.components.WeightsCard
import br.ufu.facom.decideplus.ui.theme.DecideColors

/** Etapa 2 — comparação par a par dos critérios (AHP) com validação de consistência em tempo real. */
@Composable
fun AhpScreen(
    state: DecisionUiState,
    onBack: () -> Unit,
    onChange: (index: Int, position: Int) -> Unit,
    onContinue: () -> Unit
) {
    val category = state.category ?: return MissingCategory(onBack)
    val ahp = state.ahp
    val total = state.comparisons.size

    StepScaffold(
        step = 2,
        onBack = onBack,
        bottomBar = {
            BottomActionBar(
                text = "Avaliar alternativas",
                enabled = ahp?.isConsistent == true,
                onClick = onContinue
            )
        }
    ) {
        item {
            StepHeader(
                overline = "Etapa 2 · Método AHP",
                title = "Compare os critérios",
                subtitle = "Indique qual critério é mais importante em cada par usando a escala de Saaty."
            )
        }
        item { SaatyLegend() }
        items(total, key = { "cmp$it" }) { index ->
            val cmp = state.comparisons[index]
            val left = category.criteria[cmp.i]
            val right = category.criteria[cmp.j]
            DecideCard {
                SectionLabel("Comparação ${index + 1} de $total")
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        left.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (cmp.position < 0) FontWeight.Bold else FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IntensityBadge(cmp.position)
                    Text(
                        right.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (cmp.position > 0) FontWeight.Bold else FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                SaatySlider(
                    position = cmp.position,
                    onPositionChange = { onChange(index, it) },
                    leftName = left.name,
                    rightName = right.name
                )
                Spacer(Modifier.height(6.dp))
                Row {
                    Caption("${left.shortName}\nmais importante", Modifier.weight(1f), TextAlign.Start)
                    Caption(SaatyScale.label(SaatyScale.intensity(cmp.position)), Modifier.weight(1f), TextAlign.Center, strong = true)
                    Caption("${right.shortName}\nmais importante", Modifier.weight(1f), TextAlign.End)
                }
            }
        }
        if (ahp != null) {
            item { WeightsCard(category.criteria, ahp.weights) }
            item { ConsistencyCard(ahp) }
        }
    }
}

@Composable
private fun IntensityBadge(position: Int) {
    AnimatedContent(targetState = position, label = "badge") { p ->
        Box(
            Modifier
                .padding(horizontal = 8.dp)
                .widthIn(min = 36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(DecideColors.PrimaryContainer)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (p == 0) "=" else "${SaatyScale.intensity(p)}×",
                style = MaterialTheme.typography.labelMedium,
                color = DecideColors.PrimaryDark
            )
        }
    }
}

@Composable
private fun Caption(text: String, modifier: Modifier, align: TextAlign, strong: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
        color = if (strong) DecideColors.TextPrimary else DecideColors.TextMuted,
        fontWeight = if (strong) FontWeight.Medium else FontWeight.Normal,
        textAlign = align,
        maxLines = 2,
        modifier = modifier
    )
}

@Composable
private fun SaatyLegend() {
    DecideCard(container = DecideColors.SurfaceMuted, border = DecideColors.SurfaceMuted) {
        SectionLabel("Escala de Saaty", Modifier.padding(bottom = 10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(1 to "Igual", 3 to "Moderada", 5 to "Forte", 7 to "Muito forte", 9 to "Extrema").forEach { (v, label) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(DecideColors.Surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$v", style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp), color = DecideColors.TextSecondary)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "2, 4, 6 e 8 são valores intermediários.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
            color = DecideColors.TextMuted
        )
    }
}
