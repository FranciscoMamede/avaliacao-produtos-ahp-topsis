package br.ufu.facom.decideplus.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ufu.facom.decideplus.data.model.Criterion
import br.ufu.facom.decideplus.data.model.CriterionType
import br.ufu.facom.decideplus.data.model.Product
import br.ufu.facom.decideplus.domain.AhpEngine
import br.ufu.facom.decideplus.domain.AhpResult
import br.ufu.facom.decideplus.ui.theme.DecideColors
import br.ufu.facom.decideplus.ui.theme.DecideIcons
import coil.compose.AsyncImage
import java.util.Locale

// ---------------------------------------------------------------------------
// Formatação
// ---------------------------------------------------------------------------

private val PT_BR = Locale("pt", "BR")

fun fmt(value: Double, decimals: Int = 4): String = String.format(PT_BR, "%.${decimals}f", value)

fun fmtPercent(value: Double, decimals: Int = 1): String = String.format(PT_BR, "%.${decimals}f%%", value * 100)

/** Número "humano" para valores brutos (sem casas desnecessárias). */
fun fmtRaw(value: Double): String =
    if (value == Math.floor(value) && kotlin.math.abs(value) < 1e12) String.format(PT_BR, "%,d", value.toLong())
    else String.format(PT_BR, "%,.3f", value).trimEnd('0').trimEnd(',')

// ---------------------------------------------------------------------------
// Estrutura de tela
// ---------------------------------------------------------------------------

const val TOTAL_STEPS = 4

/** Barra superior: marca CompareAI, contador de etapa e progresso segmentado. */
@Composable
fun DecideTopBar(step: Int, onBack: (() -> Unit)?) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(DecideColors.Background)
            .statusBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(DecideColors.PrimaryContainer)
                    .then(if (onBack != null) Modifier.clickable(role = Role.Button, onClick = onBack) else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (onBack != null) Icons.AutoMirrored.Filled.ArrowBack else DecideIcons.Mark,
                    contentDescription = if (onBack != null) "Voltar" else null,
                    tint = DecideColors.PrimaryDark,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    buildAnnotatedString {
                        append("Compare")
                        withStyle(SpanStyle(color = DecideColors.Primary)) { append("AI") }
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = DecideColors.TextPrimary
                )
                Text(
                    "AHP · TOPSIS",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = DecideColors.TextSecondary
                )
            }
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DecideColors.TextPrimary)) {
                        append("$step")
                    }
                    withStyle(SpanStyle(fontSize = 11.sp, color = DecideColors.TextSecondary)) { append("/$TOTAL_STEPS") }
                },
                modifier = Modifier.semantics { contentDescription = "Etapa $step de $TOTAL_STEPS" }
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(TOTAL_STEPS) { index ->
                val color by animateColorAsState(
                    if (index < step) DecideColors.Primary else DecideColors.Border,
                    label = "step$index"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(color)
                )
            }
        }
    }
}

/** Cabeçalho editorial de cada etapa: sobretítulo, título grande e subtítulo. */
@Composable
fun StepHeader(overline: String, title: String, subtitle: String) {
    Column(Modifier.padding(top = 24.dp, bottom = 20.dp)) {
        Text(overline.uppercase(), style = MaterialTheme.typography.labelSmall, color = DecideColors.TextPrimary)
        Spacer(Modifier.height(10.dp))
        Text(
            title,
            style = MaterialTheme.typography.displaySmall,
            color = DecideColors.TextPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = DecideColors.TextSecondary)
    }
}

@Composable
fun DecideCard(
    modifier: Modifier = Modifier,
    container: Color = DecideColors.Surface,
    border: Color = DecideColors.Border,
    borderWidth: Dp = 1.dp,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = container,
            border = BorderStroke(borderWidth, border)
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = container,
            border = BorderStroke(borderWidth, border)
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    }
}

enum class ActionStyle { Primary, Tonal }

/** Botão de ação fixo no rodapé, largura total. */
@Composable
fun BottomActionBar(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    style: ActionStyle = ActionStyle.Primary,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Filled.ArrowForward,
    loading: Boolean = false
) {
    val container = when {
        !enabled -> DecideColors.Disabled
        style == ActionStyle.Primary -> DecideColors.Primary
        else -> DecideColors.PrimaryContainer
    }
    val content = when {
        !enabled -> DecideColors.OnDisabled
        style == ActionStyle.Primary -> Color.White
        else -> DecideColors.PrimaryDark
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(DecideColors.Background)
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(DecideColors.Border))
        Surface(
            onClick = onClick,
            enabled = enabled && !loading,
            shape = RoundedCornerShape(16.dp),
            color = container,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(16.dp)
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (loading) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = content, strokeWidth = 2.dp)
                } else {
                    if (leadingIcon != null) {
                        Icon(leadingIcon, null, tint = content, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(text, style = MaterialTheme.typography.labelLarge, color = content)
                    if (trailingIcon != null) {
                        Spacer(Modifier.width(8.dp))
                        Icon(trailingIcon, null, tint = content, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

/** Nota informativa em caixa verde-acinzentada. */
@Composable
fun InfoNote(text: AnnotatedString, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DecideColors.SurfaceMuted)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Outlined.Info, null, tint = DecideColors.TextSecondary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = DecideColors.TextSecondary)
    }
}

fun boldLead(lead: String, rest: String): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = DecideColors.TextPrimary)) { append(lead) }
    append(" ")
    append(rest)
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
        color = DecideColors.TextMuted,
        modifier = modifier
    )
}

// ---------------------------------------------------------------------------
// Categorias e produtos
// ---------------------------------------------------------------------------

data class CategoryVisual(val icon: ImageVector, val container: Color, val tint: Color)

fun categoryVisual(iconKey: String): CategoryVisual = when (iconKey) {
    "laptop" -> CategoryVisual(Icons.Outlined.Laptop, DecideColors.BlueContainer, DecideColors.Blue)
    "smartphone" -> CategoryVisual(Icons.Outlined.PhoneAndroid, DecideColors.PurpleContainer, DecideColors.Purple)
    "car" -> CategoryVisual(Icons.Outlined.DirectionsCar, DecideColors.GreenContainer, DecideColors.Green)
    "cloud" -> CategoryVisual(Icons.Outlined.CloudQueue, DecideColors.OrangeContainer, DecideColors.Orange)
    else -> CategoryVisual(Icons.Outlined.Category, DecideColors.PrimaryContainer, DecideColors.Primary)
}

@Composable
fun IconBadge(visual: CategoryVisual, size: Dp = 40.dp, iconSize: Dp = 20.dp) {
    Box(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(visual.container),
        contentAlignment = Alignment.Center
    ) {
        Icon(visual.icon, null, tint = visual.tint, modifier = Modifier.size(iconSize))
    }
}

/** Foto do produto (via URL remota) com placeholder ilustrado da categoria. */
@Composable
fun ProductImage(product: Product, iconKey: String, modifier: Modifier = Modifier, iconSize: Dp = 36.dp) {
    val visual = categoryVisual(iconKey)
    Box(
        modifier.background(
            Brush.linearGradient(listOf(visual.container, visual.container.copy(alpha = 0.45f)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Icon(visual.icon, null, tint = visual.tint.copy(alpha = 0.75f), modifier = Modifier.size(iconSize))
        if (product.imageUrl.isNotBlank()) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = "Foto de ${product.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** Chip "Preço: Custo ↓" / "Câmera: Benefício ↑". */
@Composable
fun CriterionTypeChip(criterion: Criterion) {
    val isCost = criterion.type == CriterionType.COST
    val bg = if (isCost) DecideColors.CostContainer else DecideColors.PrimaryContainer
    val fg = if (isCost) DecideColors.Cost else DecideColors.PrimaryDark
    Row(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(5.dp).clip(CircleShape).background(fg))
        Spacer(Modifier.width(6.dp))
        Text(
            "${criterion.shortName}: ${if (isCost) "Custo" else "Benefício"}",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = fg
        )
        Spacer(Modifier.width(3.dp))
        TypeArrow(criterion.type, fg, 11.dp)
    }
}

@Composable
fun TypeArrow(type: CriterionType, tint: Color, size: Dp = 12.dp) {
    Icon(
        if (type == CriterionType.COST) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
        contentDescription = if (type == CriterionType.COST) "custo" else "benefício",
        tint = tint,
        modifier = Modifier.size(size)
    )
}

// ---------------------------------------------------------------------------
// AHP
// ---------------------------------------------------------------------------

/** Barra horizontal animada usada nos pesos e no ranking. */
@Composable
fun ProgressLine(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), label = "progress")
    Box(
        modifier
            .height(height)
            .clip(RoundedCornerShape(height))
            .background(DecideColors.SurfaceMuted)
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(RoundedCornerShape(height))
                .background(color)
        )
    }
}

@Composable
fun WeightsCard(criteria: List<Criterion>, weights: List<Double>, title: String = "Pesos calculados") {
    DecideCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(DecideIcons.Scale, null, tint = DecideColors.PrimaryDark, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text("Vetor de prioridades normalizado", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = DecideColors.TextSecondary)
            }
            Text(fmtPercent(weights.sum(), 0), style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.height(14.dp))
        criteria.forEachIndexed { i, c ->
            val w = weights.getOrElse(i) { 0.0 }
            Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    c.name,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(132.dp).padding(end = 8.dp),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                ProgressLine(w.toFloat(), DecideColors.Primary, Modifier.weight(1f))
                Text(
                    fmtPercent(w),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    modifier = Modifier.width(48.dp).padding(start = 8.dp),
                    color = DecideColors.TextPrimary
                )
            }
        }
    }
}

/** Cartão de Razão de Consistência: verde se RC ≤ 0,10, vermelho com "REVER" caso contrário. */
@Composable
fun ConsistencyCard(ahp: AhpResult, showDetails: Boolean = true) {
    val ok = ahp.isConsistent
    DecideCard(
        container = if (ok) DecideColors.SuccessContainer else DecideColors.ErrorContainer,
        border = if (ok) DecideColors.PrimaryContainer else DecideColors.ErrorBorder
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(if (ok) DecideColors.Success else DecideColors.Error),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                    null, tint = Color.White, modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "RAZÃO DE CONSISTÊNCIA",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (ok) DecideColors.Success else DecideColors.Error
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "RC = ${fmt(ahp.rc, 3)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (ok) DecideColors.PrimaryDark else DecideColors.Error
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (ok) "Julgamentos consistentes (RC ≤ 0,10). Os pesos são válidos."
                    else "Ajuste as comparações. A RC deve ser ≤ 0,10 para ser válida.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = DecideColors.TextSecondary
                )
                if (showDetails) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Metric("λmax", fmt(ahp.lambdaMax, 3))
                        Metric("IC", fmt(ahp.ci, 3))
                        Metric("IR", fmt(ahp.ri, 2))
                    }
                }
            }
            Text(
                if (ok) "VÁLIDO" else "REVER",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (ok) DecideColors.Success else DecideColors.Error,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .border(1.dp, if (ok) DecideColors.PrimaryContainer else DecideColors.ErrorBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = DecideColors.TextMuted)
        Text(value, style = MaterialTheme.typography.labelMedium, color = DecideColors.TextPrimary)
    }
}

/** Limite de RC exibido nas telas. */
val RC_LIMIT_TEXT = fmt(AhpEngine.RC_THRESHOLD, 2)
