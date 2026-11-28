package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun TimelineSlotRow(
    slot: TimelineSlot,
    onCallClick: (String) -> Unit,
    onCompleteCutClick: (String) -> Unit,
    onStartHaircutClick: (String) -> Unit = {},
    onNoteChanged: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val isHighlightedTime = slot is TimelineSlot.InChair
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = slot.time,
            color = if (isHighlightedTime) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (isHighlightedTime) FontWeight.Bold else FontWeight.SemiBold,
            modifier = Modifier
                .width(50.dp)
                .padding(top = 16.dp)
        )
        when (slot) {
            is TimelineSlot.Paid -> PaidTimelineCard(slot = slot, modifier = Modifier.weight(1f))
            is TimelineSlot.InChair -> InChairTimelineCard(
                slot = slot,
                onCallClick = { onCallClick(slot.clientName) },
                onCompleteCutClick = { onCompleteCutClick(slot.id) },
                onNoteChanged = { note -> onNoteChanged(slot.id, note) },
                modifier = Modifier.weight(1f)
            )
            is TimelineSlot.Break -> DashedBreakCard(slot = slot, modifier = Modifier.weight(1f))
            is TimelineSlot.Confirmed -> ConfirmedTimelineCard(
                slot = slot,
                onStartHaircutClick = { onStartHaircutClick(slot.id) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PaidTimelineCard(slot: TimelineSlot.Paid, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceLow)
            .border(1.dp, WarJenColors.BorderSubtle, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = slot.clientName,
                color = WarJenColors.TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = slot.serviceSummary, color = WarJenColors.TextMuted, fontSize = 12.sp)
            if (slot.completedAt.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = slot.completedAt, color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
        StatusBadge(
            text = "PAID",
            background = WarJenColors.SurfaceLowest,
            border = WarJenColors.BorderSubtle,
            textColor = WarJenColors.TextSecondary
        )
    }
}

@Composable
private fun DashedBreakCard(slot: TimelineSlot.Break, modifier: Modifier = Modifier) {
    val strokeColor = WarJenColors.BorderHairline
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceLowest)
            .drawBehind {
                drawRoundRect(
                    color = strokeColor,
                    cornerRadius = CornerRadius(8.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                )
            }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(text = slot.title, color = WarJenColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ConfirmedTimelineCard(
    slot: TimelineSlot.Confirmed,
    onStartHaircutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(text = slot.clientName, color = WarJenColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = slot.serviceSummary, color = WarJenColors.TextSecondary, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(WarJenColors.BorderSubtle)
                .border(1.dp, WarJenColors.AntiqueBrass, RoundedCornerShape(4.dp))
                .clickable(onClick = onStartHaircutClick)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(text = "Start Haircut", color = WarJenColors.AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    background: Color,
    border: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(background)
            .border(1.dp, border, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = text, color = textColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}
