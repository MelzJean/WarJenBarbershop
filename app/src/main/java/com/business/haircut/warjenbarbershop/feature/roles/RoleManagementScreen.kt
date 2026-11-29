package com.business.haircut.warjenbarbershop.feature.roles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsTopBar
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole

@Composable
fun RoleManagementScreen(
    uiState: RoleManagementUiState,
    onLoadDirectory: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onPromoteToBarber: (UserDirectoryEntry) -> Unit,
    onPromoteToCoAdmin: (UserDirectoryEntry) -> Unit,
    onDemoteToCustomer: (UserDirectoryEntry) -> Unit,
    onDeleteUser: (UserDirectoryEntry) -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<UserDirectoryEntry?>(null) }
    var pendingDemote by remember { mutableStateOf<UserDirectoryEntry?>(null) }

    LaunchedEffect(Unit) {
        onLoadDirectory()
    }

    pendingDemote?.let { target ->
        val isCoAdmin = target.role == UserRole.CO_ADMIN
        AlertDialog(
            onDismissRequest = { pendingDemote = null },
            containerColor = WarJenColors.SurfaceSlate,
            title = { Text(if (isCoAdmin) "Revoke Co-Admin?" else "Move to Customer?", color = WarJenColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Change ${target.fullName.ifBlank { target.email }} back to Customer access? Their staff access will be removed.",
                    color = WarJenColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { onDemoteToCustomer(target); pendingDemote = null }) {
                    Text(if (isCoAdmin) "Revoke" else "Confirm", color = WarJenColors.ErrorBorder, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDemote = null }) { Text("Cancel", color = WarJenColors.TextSecondary) }
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = WarJenColors.SurfaceSlate,
            title = { Text("Delete User?", color = WarJenColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove ${target.fullName.ifBlank { target.email }} from the directory? This will revoke any barber or admin access for this account.",
                    color = WarJenColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { onDeleteUser(target); pendingDelete = null }) {
                    Text("Delete", color = WarJenColors.ErrorBorder, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel", color = WarJenColors.TextSecondary) }
            }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(WarJenColors.Obsidian)
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isExpandedTablet = maxWidth >= 840.dp
        val isMediumTablet = maxWidth >= 600.dp
        val maxContentWidth = if (isExpandedTablet) 960.dp else if (isMediumTablet) 680.dp else 460.dp

        Column(
            modifier = Modifier
                .widthIn(max = maxContentWidth)
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SettingsTopBar(title = "Role & Staff Access", onBackClick = onBackClick)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                LeadershipQuotaCard(adminCount = uiState.adminCount, coAdminCount = uiState.coAdminCount)
            RoleSearchBar(query = uiState.searchQuery, onQueryChanged = onSearchQueryChanged)

            uiState.statusMessage?.let { msg ->
                Text(msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }

            Text(
                text = "TEAM & CUSTOMERS (${uiState.filteredUsers.size})",
                color = WarJenColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )

            if (uiState.filteredUsers.isEmpty()) {
                Text(
                    text = if (uiState.isLoading) "Loading accounts..." else "No matching accounts found.",
                    color = WarJenColors.TextSecondary,
                    fontSize = 13.sp
                )
            } else if (isExpandedTablet) {
                uiState.filteredUsers.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        pair.forEach { entry ->
                            Box(modifier = Modifier.weight(1f)) {
                                UserRoleCard(
                                    entry = entry,
                                    isCoAdminQuotaFull = uiState.isCoAdminQuotaFull,
                                    onPromoteToBarber = { onPromoteToBarber(entry) },
                                    onPromoteToCoAdmin = { onPromoteToCoAdmin(entry) },
                                    onDemoteToCustomer = { pendingDemote = entry },
                                    onDeleteUser = { pendingDelete = entry }
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                uiState.filteredUsers.forEach { entry ->
                    UserRoleCard(
                        entry = entry,
                        isCoAdminQuotaFull = uiState.isCoAdminQuotaFull,
                        onPromoteToBarber = { onPromoteToBarber(entry) },
                        onPromoteToCoAdmin = { onPromoteToCoAdmin(entry) },
                        onDemoteToCustomer = { pendingDemote = entry },
                        onDeleteUser = { pendingDelete = entry }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
