package com.business.haircut.warjenbarbershop.feature.clients

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.SearchGlassIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun ClientsHeader(
    totalRecords: Int,
    chairLabel: String,
    onAddClientClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Customers",
                color = WarJenColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$totalRecords customer records • $chairLabel",
                color = WarJenColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceSlate)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                .clickable(onClick = onAddClientClick),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(14.dp)) {
                val stroke = 2.dp.toPx()
                drawLine(WarJenColors.AntiqueBrass, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), stroke, StrokeCap.Round)
                drawLine(WarJenColors.AntiqueBrass, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), stroke, StrokeCap.Round)
            }
        }
    }
}

@Composable
internal fun ClientsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = if (isFocused) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceLowest)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchGlassIcon()
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search name, phone, or cut notes...",
                    color = WarJenColors.TextMuted,
                    fontSize = 13.sp
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = WarJenColors.TextPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(WarJenColors.AntiqueBrass),
                keyboardOptions = KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
            )
        }
    }
}

@Composable
internal fun ClientsFilterRow(
    selectedFilter: ClientFilter,
    onFilterSelected: (ClientFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ClientFilter.entries.forEach { filter ->
            val selected = filter == selectedFilter
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) WarJenColors.BorderSubtle else WarJenColors.SurfaceLow)
                    .border(
                        width = 1.dp,
                        color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onFilterSelected(filter) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = filter.label,
                    color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
internal fun ClientTierBadge(tier: ClientTier, text: String) {
    val bg = when (tier) {
        ClientTier.VIP -> WarJenColors.BorderSubtle
        ClientTier.REGULAR -> WarJenColors.SurfaceLow
        ClientTier.FLAGGED -> WarJenColors.ErrorContainer
    }
    val border = when (tier) {
        ClientTier.VIP -> WarJenColors.AntiqueBrass
        ClientTier.REGULAR -> WarJenColors.BorderHairline
        ClientTier.FLAGGED -> WarJenColors.ErrorBorder
    }
    val textColor = when (tier) {
        ClientTier.VIP -> WarJenColors.AntiqueBrass
        ClientTier.REGULAR -> WarJenColors.TextSecondary
        ClientTier.FLAGGED -> WarJenColors.ErrorText
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .border(if (tier == ClientTier.FLAGGED) 0.5.dp else 1.dp, border, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = if (tier == ClientTier.REGULAR) FontWeight.SemiBold else FontWeight.Bold
        )
    }
}
