package com.business.haircut.warjenbarbershop.feature.saved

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun SavedHeaderAndChips(
    selectedFilter: SavedFilter,
    onFilterSelected: (SavedFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = "Saved", color = WarJenColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Barbers, style references & products",
            color = WarJenColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SavedFilter.entries.forEach { filter ->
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
}

@Composable
internal fun FavoriteBarbersSection(
    barbers: List<SavedBarberItem>,
    onToggleFavorite: (String) -> Unit,
    onBookChairClick: (SavedBarberItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "FAVORITE BARBERS",
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        barbers.forEach { barber ->
            SavedBarberCard(
                barber = barber,
                onToggleFavorite = { onToggleFavorite(barber.id) },
                onBookChairClick = { onBookChairClick(barber) }
            )
        }
    }
}

@Composable
private fun SavedBarberCard(
    barber: SavedBarberItem,
    onToggleFavorite: () -> Unit,
    onBookChairClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(WarJenColors.BorderSubtle)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = barber.initials,
                color = if (barber.isFeatured) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = barber.name, color = WarJenColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = barber.roleAndChair, color = WarJenColors.TextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = barber.nextSlotText,
                color = if (barber.isFeatured) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = if (barber.isFeatured) FontWeight.SemiBold else FontWeight.Medium
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HeartFavoriteIcon(
                filled = barber.isFavorite,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onToggleFavorite)
                    .padding(4.dp)
            )
            Box(
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.AntiqueBrass)
                    .clickable(onClick = onBookChairClick)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Book Chair", color = WarJenColors.Obsidian, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HeartFavoriteIcon(filled: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.85f)
            cubicTo(size.width * 0.1f, size.height * 0.58f, size.width * 0.08f, size.height * 0.25f, size.width * 0.3f, size.height * 0.2f)
            cubicTo(size.width * 0.42f, size.height * 0.17f, size.width * 0.48f, size.height * 0.27f, size.width * 0.5f, size.height * 0.33f)
            cubicTo(size.width * 0.52f, size.height * 0.27f, size.width * 0.58f, size.height * 0.17f, size.width * 0.7f, size.height * 0.2f)
            cubicTo(size.width * 0.92f, size.height * 0.25f, size.width * 0.9f, size.height * 0.58f, size.width * 0.5f, size.height * 0.85f)
            close()
        }
        drawPath(
            path = path,
            color = if (filled) WarJenColors.AntiqueBrass else Color(0xFF9B8F81),
            style = if (filled) Fill else Stroke(width = 1.5.dp.toPx())
        )
    }
}
