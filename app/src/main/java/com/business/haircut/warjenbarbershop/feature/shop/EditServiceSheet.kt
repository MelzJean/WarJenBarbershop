package com.business.haircut.warjenbarbershop.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.UserIdIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenInputField
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet

@Composable
internal fun EditServiceSheet(
    services: List<ServiceMenuItem>,
    initialService: ServiceMenuItem,
    onSaveService: (id: String, priceText: String, durationDetail: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember(initialService.id) { mutableStateOf(initialService) }
    var priceText by remember(selected.id) { mutableStateOf(selected.priceText) }
    var durationDetail by remember(selected.id) { mutableStateOf(selected.durationDetail) }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Edit Service Price & Duration", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            services.forEach { svc ->
                val isSelected = svc.id == selected.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) WarJenColors.BorderSubtle else WarJenColors.SurfaceLowest)
                        .border(1.dp, if (isSelected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
                        .clickable { selected = svc }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = svc.name,
                        color = if (isSelected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        WarJenInputField(
            label = "PRICE",
            value = priceText,
            onValueChange = { priceText = it },
            placeholder = "₱80.00",
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(12.dp))
        WarJenInputField(
            label = "DURATION & NOTES",
            value = durationDetail,
            onValueChange = { durationDetail = it },
            placeholder = "45 mins • Most requested",
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable { onSaveService(selected.id, priceText.trim(), durationDetail.trim()) },
            contentAlignment = Alignment.Center
        ) {
            Text("Save Price", color = WarJenColors.Obsidian, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
