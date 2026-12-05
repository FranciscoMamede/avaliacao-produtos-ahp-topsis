package br.ufu.facom.decideplus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.data.model.CriterionType
import br.ufu.facom.decideplus.ui.DecisionUiState
import br.ufu.facom.decideplus.ui.components.BottomActionBar
import br.ufu.facom.decideplus.ui.components.CriterionTypeChip
import br.ufu.facom.decideplus.ui.components.DecideCard
import br.ufu.facom.decideplus.ui.components.IconBadge
import br.ufu.facom.decideplus.ui.components.MissingCategory
import br.ufu.facom.decideplus.ui.components.ProductImage
import br.ufu.facom.decideplus.ui.components.SectionLabel
import br.ufu.facom.decideplus.ui.components.StepHeader
import br.ufu.facom.decideplus.ui.components.StepScaffold
import br.ufu.facom.decideplus.ui.components.TypeArrow
import br.ufu.facom.decideplus.ui.components.categoryVisual
import br.ufu.facom.decideplus.ui.components.fmtRaw
import br.ufu.facom.decideplus.ui.theme.DecideColors

/** Etapa 1 — coleção de produtos (alternativas) da categoria escolhida. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductsScreen(
    state: DecisionUiState,
    onBack: () -> Unit,
    onProduct: (String) -> Unit,
    onStart: () -> Unit
) {
    val category = state.category ?: return MissingCategory(onBack)
    StepScaffold(
        step = 1,
        onBack = onBack,
        bottomBar = { BottomActionBar(text = "Iniciar avaliação", enabled = true, onClick = onStart) }
    ) {
        item {
            StepHeader(
                overline = "Etapa 1 · Alternativas",
                title = category.name,
                subtitle = "${category.products.size} produtos serão comparados em ${category.criteria.size} critérios."
            )
        }
        item {
            DecideCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(categoryVisual(category.icon), size = 36.dp, iconSize = 18.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Critérios de avaliação", style = MaterialTheme.typography.titleSmall)
                        Text("Benefício ↑ maximiza · Custo ↓ minimiza", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextSecondary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    category.criteria.forEach { CriterionTypeChip(it) }
                }
            }
        }
        items(category.products.size, key = { category.products[it].id }) { index ->
            val p = category.products[index]
            DecideCard(onClick = { onProduct(p.id) }, contentPadding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProductImage(
                        p, category.icon,
                        Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)),
                        iconSize = 28.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        SectionLabel("Alternativa ${index + 1}")
                        Spacer(Modifier.height(2.dp))
                        Text(p.name, style = MaterialTheme.typography.titleMedium)
                        Text("${p.manufacturer} · ${p.model}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextSecondary, maxLines = 1)
                        Spacer(Modifier.height(2.dp))
                        Text(p.tagline, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextMuted, maxLines = 1)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Ver detalhes", tint = DecideColors.TextMuted)
                }
            }
        }
    }
}

/** Detalhes do produto: foto, nome, modelo, fabricante e ficha técnica por critério. */
@Composable
fun ProductDetailScreen(state: DecisionUiState, productId: String, onBack: () -> Unit) {
    val category = state.category ?: return MissingCategory(onBack)
    val product = category.products.firstOrNull { it.id == productId } ?: return MissingCategory(onBack)
    val index = category.products.indexOf(product)

    StepScaffold(step = 1, onBack = onBack) {
        item {
            Spacer(Modifier.height(16.dp))
            ProductImage(
                product, category.icon,
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp)),
                iconSize = 72.dp
            )
            if (product.imageUrl.isNotBlank()) {
                Text(
                    "Foto ilustrativa · Unsplash",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = DecideColors.TextMuted,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }
        }
        item {
            StepHeader(
                overline = "Alternativa ${index + 1} · ${category.name}",
                title = product.name,
                subtitle = product.tagline
            )
        }
        item {
            DecideCard {
                InfoRow("Fabricante", product.manufacturer)
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = DecideColors.Border)
                InfoRow("Modelo", product.model)
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = DecideColors.Border)
                InfoRow("Categoria", category.name)
            }
        }
        item {
            DecideCard {
                Text("Ficha técnica", style = MaterialTheme.typography.titleSmall)
                Text("Valores usados na matriz de decisão", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextSecondary)
                Spacer(Modifier.height(8.dp))
                category.criteria.forEachIndexed { i, c ->
                    if (i > 0) HorizontalDivider(color = DecideColors.Border)
                    Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(c.name, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.width(4.dp))
                                TypeArrow(c.type, if (c.type == CriterionType.COST) DecideColors.Cost else DecideColors.Primary)
                            }
                            Text(c.description, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextMuted)
                        }
                        Text(
                            product.values[c.id]?.let { "${fmtRaw(it)} ${c.unit}" } ?: "—",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = DecideColors.TextSecondary, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
