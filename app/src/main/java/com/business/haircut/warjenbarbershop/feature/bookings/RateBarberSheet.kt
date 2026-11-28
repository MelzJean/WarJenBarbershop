package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet

@Composable
internal fun RateBarberSheet(
    item: PastBookingItem,
    onSubmitRating: (appointmentId: String, stars: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStars by remember(item.id) { mutableIntStateOf(item.ratingStars ?: 0) }
    val canSubmit = selectedStars in 1..5

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Rate Your Cut", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("${item.serviceTitle} • ${item.completedLabel}", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text("TAP TO SELECT STARS", color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            (1..5).forEach { star ->
                val active = star <= selectedStars
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) WarJenColors.DevBadgeBg else WarJenColors.SurfaceLow)
                        .border(
                            1.dp,
                            if (active) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedStars = star },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (active) "★" else "☆",
                        color = if (active) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (canSubmit) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle)
                .clickable(enabled = canSubmit) { onSubmitRating(item.id, selectedStars) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (canSubmit) "Submit $selectedStars-Star Rating" else "Tap a star to rate",
                color = if (canSubmit) WarJenColors.Obsidian else WarJenColors.TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
