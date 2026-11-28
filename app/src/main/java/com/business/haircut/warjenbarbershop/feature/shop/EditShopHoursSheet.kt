package com.business.haircut.warjenbarbershop.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
internal fun EditShopHoursSheet(
    currentHours: String,
    onSaveHours: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var hours by remember(currentHours) { mutableStateOf(currentHours) }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Edit Today's Hours", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Set the shop operating hours shown for today.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        WarJenInputField(
            label = "TODAY'S HOURS",
            value = hours,
            onValueChange = { hours = it },
            placeholder = "09:00 AM – 07:00 PM",
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (hours.isNotBlank()) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle)
                .clickable(enabled = hours.isNotBlank()) { onSaveHours(hours) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Save Hours",
                color = if (hours.isNotBlank()) WarJenColors.Obsidian else WarJenColors.TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
