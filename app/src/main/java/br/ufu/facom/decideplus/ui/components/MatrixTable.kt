package br.ufu.facom.decideplus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.ui.theme.DecideColors

/** Linha extra destacada (ex.: A+ e A-). */
data class TableRow(val label: String, val cells: List<String>, val tint: Color? = null)

/** Tabela compacta com rolagem horizontal, para matrizes de decisão/normalizadas. */
@Composable
fun MatrixTable(
    columns: List<String>,
    rows: List<TableRow>,
    labelWidth: Dp = 96.dp,
    cellWidth: Dp = 66.dp
) {
    val scroll = rememberScrollState()
    if (scroll.maxValue > 0) {
        Text(
            if (scroll.value < scroll.maxValue) "Deslize para ver todas as colunas →" else "← Deslize para voltar",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
            color = DecideColors.TextMuted,
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
    Row(Modifier.horizontalScroll(scroll)) {
        Column {
            Row(Modifier.padding(vertical = 8.dp)) {
                Box(Modifier.width(labelWidth))
                columns.forEach { c ->
                    Text(
                        c,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = DecideColors.TextSecondary,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(cellWidth)
                    )
                }
            }
            HorizontalDivider(color = DecideColors.Border)
            rows.forEach { r ->
                Row(
                    Modifier
                        .background(r.tint ?: Color.Transparent)
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        r.label,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        fontWeight = if (r.tint != null) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(labelWidth).padding(start = 4.dp)
                    )
                    r.cells.forEach { v ->
                        Text(
                            v,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.width(cellWidth)
                        )
                    }
                }
                HorizontalDivider(color = DecideColors.Border.copy(alpha = 0.6f))
            }
        }
    }
}
