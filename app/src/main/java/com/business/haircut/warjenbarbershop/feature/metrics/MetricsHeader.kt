package com.business.haircut.warjenbarbershop.feature.metrics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.DownloadTrayIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun MetricsHeader(
    chairLabel: String,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier,
    headerTitle: String = "My Sales"
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = headerTitle,
                color = WarJenColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Earnings & Customers • $chairLabel",
                color = WarJenColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceSlate)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                .clickable(onClick = onDownloadClick),
            contentAlignment = Alignment.Center
        ) {
            DownloadTrayIcon()
        }
    }
}

@Composable
internal fun MetricsPeriodRow(
    selectedPeriod: MetricsPeriod,
    onPeriodSelected: (MetricsPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MetricsPeriod.entries.forEach { period ->
            val selected = period == selectedPeriod
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) WarJenColors.BorderSubtle else WarJenColors.SurfaceLow)
                    .border(
                        width = 1.dp,
                        color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onPeriodSelected(period) }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period.label,
                    color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
internal fun PayoutWellCard(
    availableBalance: String,
    onWithdrawClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceLowest)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = "AVAILABLE BALANCE", color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = availableBalance, color = WarJenColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .width(136.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable(onClick = onWithdrawClick),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Withdraw", color = WarJenColors.Obsidian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
