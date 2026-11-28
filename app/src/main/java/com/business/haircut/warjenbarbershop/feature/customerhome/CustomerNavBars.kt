package com.business.haircut.warjenbarbershop.feature.customerhome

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.NavCalendarIcon
import com.business.haircut.warjenbarbershop.core.designsystem.NavDiscoverIcon
import com.business.haircut.warjenbarbershop.core.designsystem.NavPersonIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget

@Composable
internal fun CustomerBottomBar(
    selectedTab: CustomerTab,
    onTabSelected: (CustomerTab) -> Unit,
    modifier: Modifier = Modifier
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
            CustomerTab.entries.forEach { tab ->
                CustomerNavItem(tab = tab, selected = tab == selectedTab, onClick = { onTabSelected(tab) })
            }
        }
    }
}

@Composable
internal fun CustomerNavigationRail(
    selectedTab: CustomerTab,
    onTabSelected: (CustomerTab) -> Unit,
    modifier: Modifier = Modifier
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
            CustomerTab.entries.forEach { tab ->
                CustomerNavItem(tab = tab, selected = tab == selectedTab, onClick = { onTabSelected(tab) })
            }
        }
        VerticalDivider(thickness = 1.dp, color = WarJenColors.BorderHairline)
    }
}

@Composable
private fun CustomerNavItem(tab: CustomerTab, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .then(if (tab == CustomerTab.BOOKINGS) Modifier.spotlightTarget("customer_bookings_tab") else Modifier)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val tint = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary
        when (tab) {
            CustomerTab.DISCOVER -> NavDiscoverIcon(tint)
            CustomerTab.BOOKINGS -> NavCalendarIcon(tint)
            CustomerTab.PROFILE -> NavPersonIcon(tint)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = tab.label,
            color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
internal fun CustomerTabPlaceholder(
    tab: CustomerTab,
    onSwitchToStaffPortal: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(24.dp)
    ) {
        Text(text = tab.label, color = WarJenColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "${tab.label} view is coming soon.", color = WarJenColors.TextSecondary, fontSize = 13.sp)
        if (tab == CustomerTab.PROFILE) {
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.SurfaceSlate)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                    .clickable(onClick = onSwitchToStaffPortal)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Switch to Staff Portal",
                    color = WarJenColors.AntiqueBrass,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
internal fun RecentCutRebookCard(
    title: String,
    subtitle: String,
    price: String,
    onBookAgainClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.AntiqueBrass, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "YOUR RECENT CUT",
                color = WarJenColors.AntiqueBrass,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, color = WarJenColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, color = WarJenColors.TextSecondary, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .width(104.dp)
                .height(42.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable(onClick = onBookAgainClick),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Book Again", color = WarJenColors.Obsidian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = price, color = WarJenColors.Obsidian, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
