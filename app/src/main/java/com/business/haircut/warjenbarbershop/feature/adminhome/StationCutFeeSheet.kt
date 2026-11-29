package com.business.haircut.warjenbarbershop.feature.adminhome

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.LockPinIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenInputField
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet

@Composable
internal fun EditCutFeeSheet(
    currentFeeText: String,
    onSaveFee: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var feeInput by remember(currentFeeText) {
        mutableStateOf(currentFeeText.replace("₱", "").replace("$", "").trim())
    }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Edit Base Cut Fee", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Used for all standard haircuts and walk-in bookings.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        WarJenInputField(
            label = "CUT FEE IN PESO (₱)",
            value = feeInput,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() || it == '.' }
                if (filtered.count { it == '.' } <= 1) feeInput = filtered
            },
            placeholder = "80.00",
            leadingIcon = { LockPinIcon() },
            keyboardType = KeyboardType.Decimal
        )
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable { onSaveFee(feeInput) },
            contentAlignment = Alignment.Center
        ) {
            Text("Save Cut Fee", color = WarJenColors.Obsidian, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
