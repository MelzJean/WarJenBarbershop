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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
internal fun AdminCalendarSection(
    selectedDateLabel: String,
    bookingCountsByDate: Map<String, Int>,
    onCalendarDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var monthOffset by remember { mutableIntStateOf(0) }
    val cal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthTitle = remember(monthOffset) { SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time) }
    val dateFmt = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val startDayOffset = cal.get(Calendar.DAY_OF_WEEK) - 1
    val totalCells = ((startDayOffset + daysInMonth + 6) / 7) * 7

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(10.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = WarJenColors.AntiqueBrass, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { monthOffset-- }.padding(horizontal = 8.dp))
            Text(monthTitle, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("›", color = WarJenColors.AntiqueBrass, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { monthOffset++ }.padding(horizontal = 8.dp))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                Text(d, color = WarJenColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        (0 until totalCells step 7).forEach { weekStart ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (0..6).forEach { dayCol ->
                    val dayNum = weekStart + dayCol - startDayOffset + 1
                    if (dayNum in 1..daysInMonth) {
                        val dayCal = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                        val label = dateFmt.format(dayCal.time)
                        val count = bookingCountsByDate[label] ?: 0
                        val selected = label == selectedDateLabel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) WarJenColors.DevBadgeBg else WarJenColors.SurfaceLowest)
                                .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle, RoundedCornerShape(6.dp))
                                .clickable { onCalendarDateSelected(label) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayNum.toString(),
                                color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (count > 0) {
                                Text(
                                    text = count.toString(),
                                    color = WarJenColors.AntiqueBrass,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 4.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f).size(40.dp))
                    }
                }
            }
        }
        val selectedCount = bookingCountsByDate[selectedDateLabel] ?: 0
        Text(
            text = "$selectedDateLabel • $selectedCount scheduled",
            color = WarJenColors.AntiqueBrass,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
