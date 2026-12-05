package br.ufu.facom.decideplus.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.data.model.CriterionType
import br.ufu.facom.decideplus.ui.DecisionUiState
import br.ufu.facom.decideplus.ui.components.ActionStyle
import br.ufu.facom.decideplus.ui.components.BottomActionBar
import br.ufu.facom.decideplus.ui.components.DecideCard
import br.ufu.facom.decideplus.ui.components.MatrixTable
import br.ufu.facom.decideplus.ui.components.MissingCategory
import br.ufu.facom.decideplus.ui.components.StepHeader
import br.ufu.facom.decideplus.ui.components.StepScaffold
import br.ufu.facom.decideplus.ui.components.TableRow
import br.ufu.facom.decideplus.ui.components.fmt
import br.ufu.facom.decideplus.ui.theme.DecideColors

/** Etapa 4 — detalhes: gráficos comparativos e matrizes intermediárias do AHP-TOPSIS. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(state: DecisionUiState, onBack: () -> Unit, onNewEvaluation: () -> Unit) {
    val category = state.category ?: return MissingCategory(onBack)
    val topsis = state.topsis ?: return MissingCategory(onBack)
    val ahp = state.ahp
    val products = category.products
    val criteria = category.criteria
    val seriesColor = { i: Int -> DecideColors.Series[i % DecideColors.Series.size] }
    val arrow = { t: CriterionType -> if (t == CriterionType.COST) "↓" else "↑" }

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
                overline = "Etapa 4 · Detalhes",
                title = "Análise detalhada",
                subtitle = "Gráficos comparativos e as matrizes intermediárias do cálculo."
            )
        }

        // Gráfico 1: C* por produto (colunas)
        item {
            DecideCard {
                Text("Coeficiente de proximidade (C*)", style = MaterialTheme.typography.titleSmall)
                Text("Quanto maior, mais próximo do ideal", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextSecondary)
                Spacer(Modifier.height(16.dp))
                val best = topsis.ranking.first()
                Row(
                    Modifier.fillMaxWidth().height(170.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    products.forEachIndexed { i, p ->
                        val c = topsis.closeness[i]
                        val h by animateFloatAsState(c.toFloat().coerceIn(0.02f, 1f), tween(900), label = "bar$i")
                        Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            Text(fmt(c, 3), style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp))
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth(0.7f)
                                    .height(140.dp * h)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(if (i == best) DecideColors.Primary else Color(0xFF9DB5AB))
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    products.forEach { p ->
                        Text(
                            p.name,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = DecideColors.TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Gráfico 2: desempenho ponderado por critério (barras agrupadas)
        item {
            DecideCard {
                Text("Desempenho por critério", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Valor ponderado v_ij relativo ao melhor de cada critério",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = DecideColors.TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    products.forEachIndexed { i, p ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(seriesColor(i)))
                            Spacer(Modifier.width(5.dp))
                            Text(p.name, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = DecideColors.TextSecondary)
                        }
                    }
                }
                criteria.forEachIndexed { j, c ->
                    Spacer(Modifier.height(14.dp))
                    Text("${c.name} ${arrow(c.type)}", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(6.dp))
                    val column = topsis.weighted.map { it[j] }
                    val ideal = topsis.idealPositive[j]
                    products.indices.forEach { i ->
                        // Escore 0..1 onde 1 = A+ (para custo, o menor valor é o melhor)
                        val v = column[i]
                        val score = when {
                            v == 0.0 && ideal == 0.0 -> 1.0
                            c.type == CriterionType.BENEFIT -> if (ideal == 0.0) 0.0 else v / ideal
                            else -> if (v == 0.0) 1.0 else ideal / v
                        }
                        val w by animateFloatAsState(score.toFloat().coerceIn(0.02f, 1f), tween(700), label = "g$i$j")
                        Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(DecideColors.SurfaceMuted)
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(w)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(seriesColor(i))
                                )
                            }
                            Text(
                                fmt(v, 4),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = DecideColors.TextSecondary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(56.dp)
                            )
                        }
                    }
                }
            }
        }

        // Matriz normalizada ponderada + soluções ideais
        item {
            DecideCard(contentPadding = 14.dp) {
                Text("Matriz normalizada ponderada (V)", style = MaterialTheme.typography.titleSmall)
                Text("v_ij = w_j · r_ij, com soluções ideais A+ e A−", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextSecondary)
                Spacer(Modifier.height(8.dp))
                MatrixTable(
                    columns = criteria.map { "${it.shortName} ${arrow(it.type)}" },
                    rows = products.mapIndexed { i, p -> TableRow(p.name, topsis.weighted[i].map { fmt(it) }) } +
                        TableRow("A+ (ideal)", topsis.idealPositive.map { fmt(it) }, DecideColors.SuccessContainer) +
                        TableRow("A− (anti-ideal)", topsis.idealNegative.map { fmt(it) }, DecideColors.ErrorContainer)
                )
            }
        }

        // Matriz normalizada
        item {
            DecideCard(contentPadding = 14.dp) {
                Text("Matriz normalizada (R)", style = MaterialTheme.typography.titleSmall)
                Text("r_ij = x_ij / √Σ x_kj²", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextSecondary)
                Spacer(Modifier.height(8.dp))
                MatrixTable(
                    columns = criteria.map { it.shortName },
                    rows = products.mapIndexed { i, p -> TableRow(p.name, topsis.normalized[i].map { fmt(it) }) }
                )
            }
        }

        // Distâncias
        item {
            DecideCard(contentPadding = 14.dp) {
                Text("Distâncias euclidianas", style = MaterialTheme.typography.titleSmall)
                Text("d+ ao ideal, d− ao anti-ideal e C* = d− / (d+ + d−)", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextSecondary)
                Spacer(Modifier.height(8.dp))
                MatrixTable(
                    columns = listOf("d+", "d−", "C*", "Posição"),
                    rows = products.mapIndexed { i, p ->
                        TableRow(
                            p.name,
                            listOf(
                                fmt(topsis.distancePositive[i]),
                                fmt(topsis.distanceNegative[i]),
                                fmt(topsis.closeness[i]),
                                "${topsis.ranking.indexOf(i) + 1}º"
                            ),
                            if (i == topsis.ranking.first()) DecideColors.GoldContainer else null
                        )
                    }
                )
            }
        }

        // Matriz AHP
        if (ahp != null) {
            item {
                DecideCard(contentPadding = 14.dp) {
                    Text("Matriz de comparação pareada (AHP)", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "λmax = ${fmt(ahp.lambdaMax)} · IC = ${fmt(ahp.ci)} · IR = ${fmt(ahp.ri, 2)} · RC = ${fmt(ahp.rc)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = DecideColors.TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    val matrix = state.pairwiseMatrix
                    MatrixTable(
                        columns = criteria.map { it.shortName } + "Peso w",
                        rows = criteria.mapIndexed { i, c ->
                            TableRow(c.shortName, matrix[i].map { saatyText(it) } + fmt(ahp.weights[i]))
                        }
                    )
                }
            }
        }
    }
}

/** Exibe valores da escala de Saaty como inteiro ou fração (ex.: 3, 1/5). */
private fun saatyText(v: Double): String =
    if (v >= 1.0) "${Math.round(v)}" else "1/${Math.round(1.0 / v)}"
