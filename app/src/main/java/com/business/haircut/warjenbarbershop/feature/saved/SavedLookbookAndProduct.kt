package com.business.haircut.warjenbarbershop.feature.saved

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun SavedLookbookSection(
    looks: List<SavedLookItem>,
    onShowLookAtChairClick: (SavedLookItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "SAVED LOOKBOOK REFERENCES",
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        looks.forEach { look ->
            SavedLookCard(look = look, onShowClick = { onShowLookAtChairClick(look) })
        }
    }
}

@Composable
private fun SavedLookCard(look: SavedLookItem, onShowClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 70.dp, height = 86.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(WarJenColors.SurfaceLowest)
                .border(1.dp, WarJenColors.BorderSubtle, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(30.dp)) {
                drawCircle(color = WarJenColors.BorderHairline, style = Stroke(1.dp.toPx()))
                val p1 = Offset(size.width * 0.34f, size.height * 0.3f)
                val p2 = Offset(size.width * 0.66f, size.height * 0.7f)
                val p3 = Offset(size.width * 0.66f, size.height * 0.3f)
                val p4 = Offset(size.width * 0.34f, size.height * 0.7f)
                drawLine(WarJenColors.BorderHairline, p1, p2, 1.5.dp.toPx(), StrokeCap.Round)
                drawLine(WarJenColors.BorderHairline, p3, p4, 1.5.dp.toPx(), StrokeCap.Round)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = look.title, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = look.specLine, color = WarJenColors.TextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = look.noteLine, color = WarJenColors.TextMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.SurfaceLow)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                    .clickable(onClick = onShowClick)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Show to Barber at Chair",
                    color = WarJenColors.AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
internal fun SavedProductSection(
    product: SavedProductItem,
    onToggleHoldClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "SAVED GROOMING PRODUCT",
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceSlate)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(text = product.name, color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = product.detailAndPrice, color = WarJenColors.TextSecondary, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (product.isHeldForPickup) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle)
                    .border(
                        width = 1.dp,
                        color = if (product.isHeldForPickup) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clickable(onClick = onToggleHoldClick)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (product.isHeldForPickup) "Held ✓" else "Hold for Pickup",
                    color = if (product.isHeldForPickup) WarJenColors.Obsidian else WarJenColors.AntiqueBrass,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
