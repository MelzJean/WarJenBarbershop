package com.business.haircut.warjenbarbershop.feature.bookings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun PastBookingsSection(
    items: List<PastBookingItem>,
    onRebookClick: (PastBookingItem) -> Unit,
    onRateClick: (PastBookingItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "PREVIOUS CUTS",
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        items.forEach { item ->
            PastBookingCard(
                item = item,
                onRebookClick = { onRebookClick(item) },
                onRateClick = { onRateClick(item) }
            )
        }
    }
}

@Composable
private fun PastBookingCard(
    item: PastBookingItem,
    onRebookClick: () -> Unit,
    onRateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(text = item.completedLabel, color = WarJenColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = item.serviceTitle, color = WarJenColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = item.barberAndPaid, color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(WarJenColors.SurfaceLowest)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(text = item.formulaLogged, color = WarJenColors.TextMuted, fontSize = 10.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isRated = item.ratingStars != null
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isRated) WarJenColors.DevBadgeBg else WarJenColors.SurfaceLow)
                    .border(
                        1.dp,
                        if (isRated) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline,
                        RoundedCornerShape(4.dp)
                    )
                    .clickable(enabled = !isRated, onClick = onRateClick)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.ratingStars?.let { stars ->
                        val shaded = "★".repeat(stars)
                        val empty = "☆".repeat(5 - stars)
                        "$shaded$empty ($stars/5)"
                    } ?: "☆☆☆☆☆ Rate Barber",
                    color = WarJenColors.AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.SurfaceLow)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                    .clickable(onClick = onRebookClick)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.rebookLabel, color = WarJenColors.AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
