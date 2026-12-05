package br.ufu.facom.decideplus.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import br.ufu.facom.decideplus.domain.SaatyScale
import br.ufu.facom.decideplus.ui.theme.DecideColors
import kotlin.math.roundToInt

/**
 * Controle deslizante bipolar da escala de Saaty (17 posições: 9..2 ← 1 → 2..9).
 * Esquerda = critério da esquerda mais importante; centro = igual.
 */
@Composable
fun SaatySlider(
    position: Int,
    onPositionChange: (Int) -> Unit,
    leftName: String,
    rightName: String,
    modifier: Modifier = Modifier
) {
    val max = SaatyScale.MAX_STEP
    val haptics = LocalHapticFeedback.current
    val currentPosition by rememberUpdatedState(position)
    val emit by rememberUpdatedState { p: Int ->
        val clamped = p.coerceIn(-max, max)
        if (clamped != currentPosition) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onPositionChange(clamped)
        }
    }
    val thumb = 14.dp
    val description = when {
        position == 0 -> "Igual importância"
        position < 0 -> "$leftName ${SaatyScale.intensity(position)} vezes mais importante"
        else -> "$rightName ${SaatyScale.intensity(position)} vezes mais importante"
    }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(32.dp)
            .semantics {
                stateDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(position.toFloat(), -max.toFloat()..max.toFloat(), 2 * max - 1)
                setProgress { target -> emit(target.roundToInt()); true }
            }
            .pointerInput(Unit) {
                val thumbPx = thumb.toPx()
                fun toPosition(x: Float): Int {
                    val usable = (size.width - thumbPx).coerceAtLeast(1f)
                    val fraction = ((x - thumbPx / 2) / usable).coerceIn(0f, 1f)
                    return (fraction * 2 * max).roundToInt() - max
                }
                detectTapGestures { offset -> emit(toPosition(offset.x)) }
            }
            .pointerInput(Unit) {
                val thumbPx = thumb.toPx()
                fun toPosition(x: Float): Int {
                    val usable = (size.width - thumbPx).coerceAtLeast(1f)
                    val fraction = ((x - thumbPx / 2) / usable).coerceIn(0f, 1f)
                    return (fraction * 2 * max).roundToInt() - max
                }
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    emit(toPosition(change.position.x))
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val usable = maxWidth - thumb
        val target = usable * ((position + max).toFloat() / (2 * max))
        val offsetX by animateDpAsState(target, label = "thumb")

        // trilho
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(DecideColors.Track)
        )
        // marca central ("Igual")
        Box(
            Modifier
                .offset(x = maxWidth / 2 - 1.dp)
                .width(2.dp)
                .height(10.dp)
                .background(DecideColors.Border)
        )
        // cursor
        Box(
            Modifier
                .offset(x = offsetX)
                .size(thumb)
                .clip(RoundedCornerShape(2.dp))
                .background(DecideColors.TextPrimary)
        )
    }
}
