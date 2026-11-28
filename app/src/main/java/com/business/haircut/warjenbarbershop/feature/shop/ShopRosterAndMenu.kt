package com.business.haircut.warjenbarbershop.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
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
internal fun ChairRosterSection(
    header: String,
    chairs: List<ChairRosterItem>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = header,
            color = WarJenColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        chairs.forEach { chair ->
            ChairRosterCard(chair = chair)
        }
    }
}

@Composable
private fun ChairRosterCard(chair: ChairRosterItem) {
    val isInChair = chair.status == ChairStatus.IN_CHAIR
    val isOffline = chair.status == ChairStatus.OFFLINE
    val cardBg = if (isOffline) WarJenColors.SurfaceLowest else WarJenColors.SurfaceSlate
    val borderColor = if (isInChair) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(cardBg)
            .then(
                if (isOffline) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = WarJenColors.BorderSubtle,
                            cornerRadius = CornerRadius(8.dp.toPx()),
                            style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                        )
                    }
                } else {
                    Modifier.border(1.dp, borderColor, RoundedCornerShape(8.dp))
                }
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isInChair) WarJenColors.BorderSubtle else if (isOffline) WarJenColors.Obsidian else WarJenColors.SurfaceLow)
                .border(1.dp, if (isOffline) WarJenColors.BorderSubtle else WarJenColors.BorderHairline, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = chair.number,
                color = if (isInChair) WarJenColors.AntiqueBrass else if (isOffline) WarJenColors.TextMuted else WarJenColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = chair.barberName,
                    color = if (isOffline) WarJenColors.TextMuted else WarJenColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = if (isOffline) FontWeight.SemiBold else FontWeight.Bold
                )
                if (chair.ratingText.isNotBlank()) {
                    val hasRatings = chair.ratingText.contains("(")
                    Text(
                        text = chair.ratingText,
                        color = if (hasRatings) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = chair.statusDetail,
                color = if (isOffline) WarJenColors.TextMuted else WarJenColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(if (isInChair) WarJenColors.BorderSubtle else if (isOffline) WarJenColors.Obsidian else WarJenColors.SurfaceLow)
                .border(1.dp, if (isInChair) WarJenColors.AntiqueBrass else if (isOffline) WarJenColors.BorderSubtle else WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (!isOffline) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isInChair) WarJenColors.AntiqueBrass else Color(0xFF4ADE80))
                )
            }
            Text(
                text = chair.status.label,
                color = if (isInChair) WarJenColors.AntiqueBrass else if (isOffline) WarJenColors.TextMuted else Color(0xFF4ADE80),
                fontSize = 10.sp,
                fontWeight = if (isOffline) FontWeight.SemiBold else FontWeight.Bold
            )
        }
    }
}
