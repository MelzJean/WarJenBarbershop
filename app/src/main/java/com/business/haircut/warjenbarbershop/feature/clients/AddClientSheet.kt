package com.business.haircut.warjenbarbershop.feature.clients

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
import com.business.haircut.warjenbarbershop.core.designsystem.UserIdIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenInputField
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet

@Composable
internal fun AddClientSheet(
    onCreateClient: (name: String, phone: String, cutFormula: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var formula by remember { mutableStateOf("") }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Add Customer", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Save customer details and preferred cut notes.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        WarJenInputField(
            label = "FULL NAME",
            value = name,
            onValueChange = { name = it },
            placeholder = "e.g. Marco Santos",
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(12.dp))
        WarJenInputField(
            label = "PHONE NUMBER",
            value = phone,
            onValueChange = { phone = it },
            placeholder = "09XX XXX XXXX",
            keyboardType = KeyboardType.Phone,
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(12.dp))
        WarJenInputField(
            label = "CUT FORMULA & NOTES",
            value = formula,
            onValueChange = { formula = it },
            placeholder = "e.g. #1.5 Mid skin fade, scissor trim crown",
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (name.isNotBlank()) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle)
                .clickable(enabled = name.isNotBlank()) { onCreateClient(name, phone, formula) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Save Customer",
                color = if (name.isNotBlank()) WarJenColors.Obsidian else WarJenColors.TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
