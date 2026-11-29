package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

@Composable
internal fun TooltipArrow(pointUp: Boolean, xCenterPx: Float) {
    Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
        val halfW = 8.dp.toPx()
        val path = Path().apply {
            if (pointUp) {
                moveTo(xCenterPx, 0f); lineTo(xCenterPx - halfW, size.height); lineTo(xCenterPx + halfW, size.height)
            } else {
                moveTo(xCenterPx, size.height); lineTo(xCenterPx - halfW, 0f); lineTo(xCenterPx + halfW, 0f)
            }
            close()
        }
        drawPath(path, color = WarJenColors.AntiqueBrass)
    }
}
