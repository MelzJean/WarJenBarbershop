package com.business.haircut.warjenbarbershop.feature.customerhome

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
import androidx.compose.foundation.layout.width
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
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenCrestBadge
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet

@Composable
internal fun CustomerNotificationsSheet(
    notifications: List<CustomerNotificationItem>,
    onDismiss: () -> Unit
) {
    WarJenModalSheet(onDismissRequest = onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WarJenCrestBadge(size = 34.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("Notifications", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Live appointment and shop queue updates.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        if (notifications.isEmpty()) {
            Text("No notifications right now.", color = WarJenColors.TextSecondary, fontSize = 13.sp)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                notifications.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(WarJenColors.SurfaceLow)
                            .border(1.dp, WarJenColors.BorderSubtle, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(item.detail, color = WarJenColors.TextSecondary, fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .padding(start = 10.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(WarJenColors.DevBadgeBg)
                                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(item.badge, color = WarJenColors.AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
