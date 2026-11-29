package com.business.haircut.warjenbarbershop.feature.roles

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.SearchGlassIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole

@Composable
internal fun LeadershipQuotaCard(adminCount: Int, coAdminCount: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("LEADERSHIP QUOTA (ACTIVE)", color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = WarJenColors.SurfaceSlate,
            border = BorderStroke(1.dp, WarJenColors.BorderHairline)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuotaSlot("ADMIN (${adminCount.coerceAtLeast(1)}/1)", WarJenColors.AntiqueBrass, Modifier.weight(1f))
                QuotaSlot("CO-ADMIN ($coAdminCount/1)", WarJenColors.AntiqueBrass, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuotaSlot(label: String, badgeColor: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(WarJenColors.SurfaceLowest, RoundedCornerShape(6.dp))
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.size(8.dp).background(badgeColor, RoundedCornerShape(4.dp)))
        Text(label, color = WarJenColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun RoleSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(WarJenColors.SurfaceLowest, RoundedCornerShape(8.dp))
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SearchGlassIcon(tint = WarJenColors.TextMuted, modifier = Modifier.size(16.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Search barbers or customers by name...", color = WarJenColors.TextMuted, fontSize = 13.sp)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChanged,
                singleLine = true,
                textStyle = TextStyle(color = WarJenColors.TextPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(WarJenColors.AntiqueBrass),
                keyboardOptions = KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun UserRoleCard(
    entry: UserDirectoryEntry,
    isCoAdminQuotaFull: Boolean,
    onPromoteToBarber: () -> Unit,
    onPromoteToCoAdmin: () -> Unit,
    onDemoteToCustomer: () -> Unit,
    onDeleteUser: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = WarJenColors.SurfaceSlate,
        border = BorderStroke(1.dp, WarJenColors.BorderHairline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    val cleanEmail = entry.email.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) && !it.endsWith("@warjen.local", ignoreCase = true) }
                    val cleanName = entry.fullName.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) } ?: cleanEmail ?: "Customer"
                    Text(cleanName, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(2.dp))
                    val roleLabel = when (entry.role) {
                        UserRole.ADMIN -> "Admin"
                        UserRole.CO_ADMIN -> "Co-Admin"
                        UserRole.BARBER -> "Barber"
                        UserRole.CUSTOMER -> "Customer"
                    }
                    val chairLabel = entry.assignedChair?.let { "Chair ${it.toString().padStart(2, '0')}" }
                    val subtitle = listOfNotNull(cleanEmail, chairLabel).ifEmpty { listOf(roleLabel) }.joinToString(" • ")
                    Text(subtitle, color = WarJenColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                RoleBadge(entry.role)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (entry.role) {
                    UserRole.BARBER -> {
                        ActionPill("Move to Customer", WarJenColors.TextSecondary, onClick = onDemoteToCustomer, modifier = Modifier.weight(1f))
                        ActionPill("Delete", WarJenColors.ErrorBorder, onClick = onDeleteUser, modifier = Modifier.weight(0.55f))
                    }
                    UserRole.CO_ADMIN -> {
                        ActionPill("Revoke Co-Admin", WarJenColors.ErrorBorder, onClick = onDemoteToCustomer, modifier = Modifier.weight(1f))
                        ActionPill("Delete", WarJenColors.ErrorBorder, onClick = onDeleteUser, modifier = Modifier.weight(0.55f))
                    }
                    UserRole.CUSTOMER -> {
                        ActionPill("Make Barber", WarJenColors.AntiqueBrass, onClick = onPromoteToBarber, modifier = Modifier.weight(1f))
                        val coLabel = if (isCoAdminQuotaFull) "Co-Admin Full" else "Co-Admin"
                        val coColor = if (isCoAdminQuotaFull) WarJenColors.TextMuted else WarJenColors.AntiqueBrass
                        ActionPill(coLabel, coColor, enabled = !isCoAdminQuotaFull, onClick = onPromoteToCoAdmin, modifier = Modifier.weight(1f))
                        ActionPill("Delete", WarJenColors.ErrorBorder, onClick = onDeleteUser, modifier = Modifier.weight(0.7f))
                    }
                    UserRole.ADMIN -> Unit
                }
            }
        }
    }
}

@Composable
private fun RoleBadge(role: UserRole) {
    val (label, textColor, bgColor) = when (role) {
        UserRole.ADMIN -> Triple("ADMIN", WarJenColors.AntiqueBrass, WarJenColors.DevBadgeBg)
        UserRole.CO_ADMIN -> Triple("CO-ADMIN", WarJenColors.AntiqueBrass, WarJenColors.DevBadgeBg)
        UserRole.BARBER -> Triple("BARBER", WarJenColors.AntiqueBrass, WarJenColors.DevBadgeBg)
        UserRole.CUSTOMER -> Triple("CUSTOMER", WarJenColors.ProgressSilver, WarJenColors.SurfaceLowest)
    }
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(label, color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
    }
}

@Composable
private fun ActionPill(
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .background(WarJenColors.SurfaceLowest, RoundedCornerShape(6.dp))
            .border(1.dp, if (enabled) accentColor.copy(alpha = 0.45f) else WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
