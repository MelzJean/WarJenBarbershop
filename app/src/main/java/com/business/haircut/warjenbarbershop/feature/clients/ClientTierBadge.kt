package com.business.haircut.warjenbarbershop.feature.clients

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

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
