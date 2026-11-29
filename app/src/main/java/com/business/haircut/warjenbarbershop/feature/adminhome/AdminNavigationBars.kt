package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.NavCalendarIcon
import com.business.haircut.warjenbarbershop.core.designsystem.NavClientsIcon
import com.business.haircut.warjenbarbershop.core.designsystem.NavMetricsIcon
import com.business.haircut.warjenbarbershop.core.designsystem.NavShopIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget

@Composable
internal fun AdminPlusFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(WarJenColors.AntiqueBrass)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val stroke = 3.dp.toPx()
            drawLine(WarJenColors.Obsidian, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), stroke, StrokeCap.Round)
            drawLine(WarJenColors.Obsidian, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), stroke, StrokeCap.Round)
        }
    }
}

@Composable
internal fun AdminBottomBar(
    selectedTab: AdminTab,
    onTabSelected: (AdminTab) -> Unit,
    modifier: Modifier = Modifier,
    metricsLabel: String = AdminTab.METRICS.label
) {
    Column(modifier = modifier.fillMaxWidth().background(WarJenColors.Obsidian)) {
        HorizontalDivider(thickness = 1.dp, color = WarJenColors.BorderHairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdminTab.entries.forEach { tab ->
                val label = if (tab == AdminTab.METRICS) metricsLabel else tab.label
                AdminNavItem(tab = tab, label = label, selected = tab == selectedTab, onClick = { onTabSelected(tab) })
            }
        }
    }
}

@Composable
internal fun AdminNavigationRail(
    selectedTab: AdminTab,
    onTabSelected: (AdminTab) -> Unit,
    modifier: Modifier = Modifier,
    metricsLabel: String = AdminTab.METRICS.label
) {
    Row(modifier = modifier.fillMaxHeight().background(WarJenColors.Obsidian)) {
        Column(
            modifier = Modifier
                .width(88.dp)
                .fillMaxHeight()
                .padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AdminTab.entries.forEach { tab ->
                val label = if (tab == AdminTab.METRICS) metricsLabel else tab.label
                AdminNavItem(tab = tab, label = label, selected = tab == selectedTab, onClick = { onTabSelected(tab) })
            }
        }
        VerticalDivider(thickness = 1.dp, color = WarJenColors.BorderHairline)
    }
}

@Composable
private fun AdminNavItem(tab: AdminTab, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .then(if (tab == AdminTab.SHOP) Modifier.spotlightTarget("admin_nav_shop") else Modifier)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val tint = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary
        when (tab) {
            AdminTab.AGENDA -> NavCalendarIcon(tint)
            AdminTab.CLIENTS -> NavClientsIcon(tint)
            AdminTab.METRICS -> NavMetricsIcon(tint)
            AdminTab.SHOP -> NavShopIcon(tint)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
internal fun TabPlaceholderContent(tab: AdminTab) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
        Text(text = tab.label, color = WarJenColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "${tab.label} view is coming soon.", color = WarJenColors.TextSecondary, fontSize = 13.sp)
    }
}
