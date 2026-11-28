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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import kotlinx.coroutines.delay

@Composable
internal fun InChairTimelineCard(
    slot: TimelineSlot.InChair,
    onCallClick: () -> Unit,
    onCompleteCutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onNoteChanged: (String) -> Unit = {}
) {
    var noteText by remember(slot.id) { mutableStateOf(slot.note) }
    var isFocused by remember(slot.id) { mutableStateOf(false) }

    LaunchedEffect(slot.note, isFocused) {
        if (!isFocused && slot.note != noteText) {
            noteText = slot.note
        }
    }

    LaunchedEffect(noteText, slot.id) {
        if (noteText != slot.note) {
            delay(450L)
            onNoteChanged(noteText)
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.AntiqueBrass, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(WarJenColors.BorderSubtle)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(WarJenColors.AntiqueBrass))
            Text(
                text = "IN CHAIR",
                color = WarJenColors.AntiqueBrass,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = slot.clientName, color = WarJenColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = slot.serviceSummary, color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(WarJenColors.SurfaceLowest)
                .border(1.dp, WarJenColors.BorderSubtle, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Note: ", color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Box(modifier = Modifier.weight(1f)) {
                    if (noteText.isEmpty()) {
                        Text("Tap to add cut note...", color = WarJenColors.TextMuted, fontSize = 11.sp)
                    }
                    BasicTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        textStyle = TextStyle(color = WarJenColors.TextPrimary, fontSize = 11.sp),
                        cursorBrush = SolidColor(WarJenColors.AntiqueBrass),
                        keyboardOptions = KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focusState ->
                                val nowFocused = focusState.isFocused
                                if (isFocused && !nowFocused && noteText != slot.note) {
                                    onNoteChanged(noteText)
                                }
                                isFocused = nowFocused
                            }
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = slot.history, color = WarJenColors.TextSecondary, fontSize = 10.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(0.35f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.BorderSubtle)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                    .clickable(onClick = onCallClick),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Call", color = WarJenColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                modifier = Modifier
                    .weight(0.65f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.AntiqueBrass)
                    .clickable {
                        if (noteText != slot.note) onNoteChanged(noteText)
                        onCompleteCutClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Complete Cut", color = WarJenColors.Obsidian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
