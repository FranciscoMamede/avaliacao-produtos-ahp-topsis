package br.ufu.facom.decideplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.data.model.Criterion
import br.ufu.facom.decideplus.data.model.CriterionType
import br.ufu.facom.decideplus.ui.DecisionUiState
import br.ufu.facom.decideplus.ui.components.BottomActionBar
import br.ufu.facom.decideplus.ui.components.CriterionTypeChip
import br.ufu.facom.decideplus.ui.components.DecideCard
import br.ufu.facom.decideplus.ui.components.InfoNote
import br.ufu.facom.decideplus.ui.components.MissingCategory
import br.ufu.facom.decideplus.ui.components.SectionLabel
import br.ufu.facom.decideplus.ui.components.StepHeader
import br.ufu.facom.decideplus.ui.components.StepScaffold
import br.ufu.facom.decideplus.ui.components.TypeArrow
import br.ufu.facom.decideplus.ui.theme.DecideColors
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/** Etapa 3 — matriz de decisão: valor de cada produto em cada critério. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EvaluationScreen(
    state: DecisionUiState,
    onBack: () -> Unit,
    onInput: (productId: String, criterionId: String, text: String) -> Unit,
    onContinue: () -> Unit
) {
    val category = state.category ?: return MissingCategory(onBack)

    StepScaffold(
        step = 3,
        onBack = onBack,
        bottomBar = {
            BottomActionBar(text = "Revisar configuração", enabled = state.inputsValid, onClick = onContinue)
        }
    ) {
        item {
            StepHeader(
                overline = "Etapa 3 · Matriz de decisão",
                title = "Avalie os produtos",
                subtitle = "Insira os dados de cada produto. O sentido de otimização já está identificado."
            )
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                category.criteria.forEach { CriterionTypeChip(it) }
            }
        }
        items(category.products.size, key = { category.products[it].id }) { index ->
            val product = category.products[index]
            DecideCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DecideColors.PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("%02d".format(index + 1), style = MaterialTheme.typography.labelMedium, color = DecideColors.PrimaryDark)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        SectionLabel("Alternativa ${index + 1}")
                        Text(product.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
                    }
                }
                HorizontalDivider(Modifier.fillMaxWidth().padding(vertical = 14.dp), color = DecideColors.Border)
                category.criteria.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        pair.forEach { criterion ->
                            ValueField(
                                criterion = criterion,
                                text = state.inputs[product.id]?.get(criterion.id).orEmpty(),
                                isError = state.parsedValue(product.id, criterion.id) == null,
                                onChange = { onInput(product.id, criterion.id, it) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            InfoNote(buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = DecideColors.TextPrimary)) { append("Benefício ↑") }
                append(" maximiza o valor. ")
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = DecideColors.TextPrimary)) { append("Custo ↓") }
                append(" minimiza o valor no cálculo TOPSIS. Use valores maiores que zero.")
            })
        }
    }
}

@Composable
private fun ValueField(
    criterion: Criterion,
    text: String,
    isError: Boolean,
    onChange: (String) -> Unit,
    modifier: Modifier
) {
    val isCost = criterion.type == CriterionType.COST
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(criterion.name, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = DecideColors.TextSecondary, maxLines = 1)
            Spacer(Modifier.width(3.dp))
            TypeArrow(criterion.type, if (isCost) DecideColors.Cost else DecideColors.Primary, 10.dp)
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { new -> onChange(new.filter { it.isDigit() || it == ',' || it == '.' }) },
            singleLine = true,
            isError = isError,
            textStyle = MaterialTheme.typography.titleSmall,
            suffix = { Text(criterion.unit, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = DecideColors.TextMuted) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = DecideColors.Border,
                focusedBorderColor = DecideColors.Primary,
                unfocusedContainerColor = DecideColors.Surface,
                focusedContainerColor = DecideColors.Surface
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
