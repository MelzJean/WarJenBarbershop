package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.R

/**
 * Reusable WarJen Barbershop vector crest badge for headers, sheets, and login identity.
 */
@Composable
fun WarJenCrestBadge(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val corner = (size.value * 0.22f).dp
    Image(
        painter = painterResource(id = R.drawable.ic_warjen_logo),
        contentDescription = "WarJen Barbershop Logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .border(1.dp, WarJenColors.AntiqueBrass.copy(alpha = 0.5f), RoundedCornerShape(corner))
    )
}

/**
 * Brand crest paired with the WarJen Barbershop wordmark for authentication and identity surfaces.
 */
@Composable
fun WarJenBrandHeader(
    modifier: Modifier = Modifier,
    logoSize: Dp = 88.dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WarJenCrestBadge(size = logoSize)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "WarJen Barbershop",
            color = WarJenColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
