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
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry

@Composable
internal fun WalkInQueueSheet(
    entries: List<QueueWaitingEntry>,
    waitingCount: Int,
    onSeatEntry: (QueueWaitingEntry) -> Unit,
    onRemoveEntry: (String) -> Unit,
    onDismiss: () -> Unit
) {
    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Walk-In Queue ($waitingCount)", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Customers currently waiting in the lounge.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        if (entries.isEmpty()) {
            Text("No customers waiting in the queue.", color = WarJenColors.TextSecondary, fontSize = 13.sp)
            if (waitingCount > 0) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(WarJenColors.AntiqueBrass)
                        .clickable { onRemoveEntry("") },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Reset Queue to 0", color = WarJenColors.Obsidian, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                entries.forEach { entry ->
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
                            Text(entry.customerName, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            if (entry.cutStyle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Cut Style: ${entry.cutStyle}", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                            if (entry.joinedAt.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Joined at ${entry.joinedAt}", color = WarJenColors.TextSecondary, fontSize = 11.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(WarJenColors.AntiqueBrass)
                                    .clickable { onSeatEntry(entry) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Seat", color = WarJenColors.Obsidian, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(WarJenColors.BorderSubtle)
                                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
                                    .clickable { onRemoveEntry(entry.id) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Remove", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
