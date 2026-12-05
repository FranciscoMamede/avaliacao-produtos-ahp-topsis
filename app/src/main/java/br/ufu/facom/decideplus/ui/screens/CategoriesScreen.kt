package br.ufu.facom.decideplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.data.model.Category
import br.ufu.facom.decideplus.data.model.DataSource
import br.ufu.facom.decideplus.ui.DecisionUiState
import br.ufu.facom.decideplus.ui.LoadState
import br.ufu.facom.decideplus.ui.components.BottomActionBar
import br.ufu.facom.decideplus.ui.components.DecideCard
import br.ufu.facom.decideplus.ui.components.IconBadge
import br.ufu.facom.decideplus.ui.components.InfoNote
import br.ufu.facom.decideplus.ui.components.StepHeader
import br.ufu.facom.decideplus.ui.components.StepScaffold
import br.ufu.facom.decideplus.ui.components.boldLead
import br.ufu.facom.decideplus.ui.components.categoryVisual
import br.ufu.facom.decideplus.ui.theme.DecideColors

/** Etapa 1 — escolha do domínio (categoria de produtos). */
@Composable
fun CategoriesScreen(
    state: DecisionUiState,
    onRetry: () -> Unit,
    onSelect: (String) -> Unit,
    onContinue: () -> Unit
) {
    StepScaffold(
        step = 1,
        onBack = null,
        bottomBar = {
            BottomActionBar(text = "Ver produtos", enabled = state.category != null, onClick = onContinue)
        }
    ) {
        item {
            StepHeader(
                overline = "Etapa 1 · Domínio",
                title = "O que vamos avaliar?",
                subtitle = "Escolha uma categoria para iniciar a sua análise multicritério."
            )
        }
        when (val load = state.loadState) {
            LoadState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DecideColors.Primary)
                }
            }
            is LoadState.Error -> item {
                DecideCard(container = DecideColors.ErrorContainer, border = DecideColors.ErrorBorder) {
                    Text("Não foi possível carregar os dados", style = MaterialTheme.typography.titleSmall, color = DecideColors.Error)
                    Text(load.message, style = MaterialTheme.typography.bodySmall, color = DecideColors.TextSecondary)
                    TextButton(onClick = onRetry) { Text("Tentar novamente") }
                }
            }
            LoadState.Success -> {
                state.categories.chunked(2).forEach { row ->
                    item(key = row.joinToString { it.id }) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { c ->
                                CategoryCard(
                                    category = c,
                                    selected = state.category?.id == c.id,
                                    onClick = { onSelect(c.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                item {
                    InfoNote(boldLead("Como funciona?", "A categoria define os produtos e critérios que serão usados nas próximas etapas."))
                }
                state.dataSource?.let { source -> item { DataSourceBadge(source) } }
            }
        }
    }
}

@Composable
private fun CategoryCard(category: Category, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val visual = categoryVisual(category.icon)
    DecideCard(
        modifier = modifier
            .height(168.dp)
            .semantics { this.selected = selected },
        container = if (selected) DecideColors.PrimaryContainer.copy(alpha = 0.35f) else DecideColors.Surface,
        border = if (selected) DecideColors.Primary else DecideColors.Border,
        borderWidth = if (selected) 2.dp else 1.dp,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconBadge(visual)
            Spacer(Modifier.weight(1f))
            if (selected) Icon(Icons.Outlined.CheckCircle, null, tint = DecideColors.Primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(category.name, style = MaterialTheme.typography.titleSmall, color = DecideColors.TextPrimary, maxLines = 2)
        Spacer(Modifier.height(2.dp))
        Text(category.description, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = DecideColors.TextSecondary, maxLines = 1)
        Spacer(Modifier.weight(1f))
        Text(
            "${category.products.size} produtos · ${category.criteria.size} critérios",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
            color = DecideColors.TextSecondary
        )
    }
}

@Composable
private fun DataSourceBadge(source: DataSource) {
    val remote = source == DataSource.REMOTE
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(DecideColors.Surface)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (remote) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                null,
                tint = if (remote) DecideColors.Success else DecideColors.TextMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                if (remote) "Dados sincronizados da base remota" else "Modo offline · dados locais",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = DecideColors.TextSecondary
            )
        }
    }
}
