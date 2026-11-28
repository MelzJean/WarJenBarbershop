package com.business.haircut.warjenbarbershop.feature.profile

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
internal fun EditProfileFormulaSheet(
    initialTitle: String,
    initialNote: String,
    onSaveFormula: (title: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var note by remember(initialNote) { mutableStateOf(initialNote) }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Edit Cut Formula", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Synced directly to your barber's chair.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        WarJenInputField(
            label = "GUARD & STYLE SPEC",
            value = title,
            onValueChange = { title = it },
            placeholder = "#1.5 Low skin taper • Natural neckline",
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(12.dp))
        WarJenInputField(
            label = "CONSULTATION NOTE",
            value = note,
            onValueChange = { note = it },
            placeholder = "Style top with matte clay",
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable { onSaveFormula(title.trim(), note.trim()) },
            contentAlignment = Alignment.Center
        ) {
            Text("Save to Profile", color = WarJenColors.Obsidian, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
