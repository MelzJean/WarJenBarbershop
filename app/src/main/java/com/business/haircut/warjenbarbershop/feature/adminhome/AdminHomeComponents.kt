package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.ClockActionIcon
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsGearIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget

@Composable
internal fun AdminTopBar(
    shopName: String,
    chairSubtitle: String,
    onQuickAddClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    waitingInLounge: Int = 0,
    isClockedIn: Boolean = false,
    onClockToggleClick: () -> Unit = {},
    onDecrementWaitingClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = shopName,
                color = WarJenColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = chairSubtitle,
                color = WarJenColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (waitingInLounge > 0) WarJenColors.DevBadgeBg else WarJenColors.SurfaceSlate)
                    .border(
                        1.dp,
                        if (waitingInLounge > 0) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline,
                        CircleShape
                    )
                    .clickable(onClick = onDecrementWaitingClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = waitingInLounge.toString(),
                    color = if (waitingInLounge > 0) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .spotlightTarget("admin_clock_in")
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isClockedIn) WarJenColors.DevBadgeBg else WarJenColors.SurfaceSlate)
                    .border(
                        1.dp,
                        if (isClockedIn) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline,
                        CircleShape
                    )
                    .clickable(onClick = onClockToggleClick),
                contentAlignment = Alignment.Center
            ) {
                ClockActionIcon(
                    tint = if (isClockedIn) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            CircleHeaderButton(onClick = onQuickAddClick) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    val stroke = 1.6.dp.toPx()
                    drawLine(WarJenColors.TextSecondary, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), stroke, StrokeCap.Round)
                    drawLine(WarJenColors.TextSecondary, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), stroke, StrokeCap.Round)
                }
            }
            CircleHeaderButton(onClick = onSignOutClick) {
                SettingsGearIcon(tint = WarJenColors.TextSecondary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun CircleHeaderButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
internal fun MetricSnapshotRow(
    uiState: AdminHomeUiState,
    modifier: Modifier = Modifier
) {
    MetricCard(
        title = "TODAY'S EARNING",
        subtitle = uiState.tipsText,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = uiState.revenueText,
            color = WarJenColors.AntiqueBrass,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    valueContent: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        valueContent()
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = subtitle, color = WarJenColors.TextSecondary, fontSize = 11.sp)
    }
}

@Composable
internal fun DateFilterChipsRow(
    selectedDate: DateFilter,
    onDateSelected: (DateFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DateFilter.entries.forEach { filter ->
            val selected = filter == selectedDate
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) WarJenColors.BorderSubtle else WarJenColors.SurfaceLow)
                    .border(
                        width = 1.dp,
                        color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onDateSelected(filter) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = filter.label,
                    color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}
