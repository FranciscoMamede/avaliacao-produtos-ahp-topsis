package br.ufu.facom.decideplus.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.data.model.CriterionType
import br.ufu.facom.decideplus.ui.DecisionUiState
import br.ufu.facom.decideplus.ui.components.BottomActionBar
import br.ufu.facom.decideplus.ui.components.ConsistencyCard
import br.ufu.facom.decideplus.ui.components.DecideCard
import br.ufu.facom.decideplus.ui.components.IconBadge
import br.ufu.facom.decideplus.ui.components.InfoNote
import br.ufu.facom.decideplus.ui.components.MatrixTable
import br.ufu.facom.decideplus.ui.components.MissingCategory
import br.ufu.facom.decideplus.ui.components.StepHeader
import br.ufu.facom.decideplus.ui.components.StepScaffold
import br.ufu.facom.decideplus.ui.components.TableRow
import br.ufu.facom.decideplus.ui.components.WeightsCard
import br.ufu.facom.decideplus.ui.components.boldLead
import br.ufu.facom.decideplus.ui.components.categoryVisual
import br.ufu.facom.decideplus.ui.components.fmtRaw
import br.ufu.facom.decideplus.ui.theme.DecideColors

/** Etapa 3 — resumo das configurações antes de processar o TOPSIS. */
@Composable
fun SummaryScreen(state: DecisionUiState, onBack: () -> Unit, onProcess: () -> Unit) {
    val category = state.category ?: return MissingCategory(onBack)
    val ahp = state.ahp
    val ready = ahp?.isConsistent == true && state.inputsValid

    StepScaffold(
        step = 3,
        onBack = onBack,
        bottomBar = {
            BottomActionBar(
                text = "Processar TOPSIS",
                enabled = ready,
                loading = state.isProcessing,
                onClick = onProcess
            )
        }
    ) {
        item {
            StepHeader(
                overline = "Etapa 3 · Resumo",
                title = "Revise a análise",
                subtitle = "Confira os pesos AHP e a matriz de decisão antes de processar."
            )
        }
        item {
            DecideCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(categoryVisual(category.icon))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(category.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${category.products.size} alternativas · ${category.criteria.size} critérios · ${state.comparisons.size} comparações",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = DecideColors.TextSecondary
                        )
                    }
                }
            }
        }
        if (ahp != null) {
            item { WeightsCard(category.criteria, ahp.weights, title = "Pesos AHP") }
            item { ConsistencyCard(ahp, showDetails = true) }
        }
        item {
            DecideCard(contentPadding = 14.dp) {
                Text("Matriz de decisão", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Valores brutos x_ij · ↑ benefício · ↓ custo",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = DecideColors.TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                MatrixTable(
                    columns = category.criteria.map { c ->
                        "${c.shortName} ${if (c.type == CriterionType.COST) "↓" else "↑"}"
                    },
                    rows = category.products.map { p ->
                        TableRow(p.name, category.criteria.map { k ->
                            state.parsedValue(p.id, k.id)?.let(::fmtRaw) ?: "—"
                        })
                    }
                )
            }
        }
        item {
            InfoNote(boldLead("Próximo passo:", "o TOPSIS normaliza a matriz, aplica os pesos AHP e mede a distância de cada produto às soluções ideais A+ e A−."))
        }
    }
}
