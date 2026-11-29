package com.business.haircut.warjenbarbershop.feature.shop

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun ServiceMenuCard(
    activeCount: Int,
    services: List<ServiceMenuItem>,
    onEditMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "SERVICE MENU ($activeCount ACTIVE)",
            color = WarJenColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceSlate)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            services.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = item.name, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = item.durationDetail, color = WarJenColors.TextSecondary, fontSize = 12.sp)
                    }
                    Text(text = item.priceText, color = WarJenColors.AntiqueBrass, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                if (index < services.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), thickness = 1.dp, color = WarJenColors.BorderSubtle)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.BorderSubtle)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                    .clickable(onClick = onEditMenuClick),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Edit Full Menu & Pricing →", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
internal fun OperatingHoursBar(
    todayHours: String,
    isShopPaused: Boolean,
    onTogglePauseShop: () -> Unit,
    modifier: Modifier = Modifier,
    canPauseShop: Boolean = true,
    onEditHoursClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceLow)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onEditHoursClick)
                .padding(end = 8.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = WarJenColors.TextSecondary, fontWeight = FontWeight.Medium)) { append("Today's Hours: ") }
                    withStyle(SpanStyle(color = WarJenColors.TextPrimary, fontWeight = FontWeight.Bold)) { append(todayHours) }
                },
                fontSize = 12.sp
            )
            Text(text = "Tap to edit hours", color = WarJenColors.AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
        if (canPauseShop) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.SurfaceLowest)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                    .clickable(onClick = onTogglePauseShop)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isShopPaused) "Resume Shop" else "Pause Shop",
                    color = if (isShopPaused) WarJenColors.AntiqueBrass else WarJenColors.ErrorBorder,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
