package com.business.haircut.warjenbarbershop.feature.roles

import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoleManagementUiStateTest {

    private val sampleUsers = listOf(
        UserDirectoryEntry("1", "boss@warjen.com", "Warren Admin", role = UserRole.ADMIN, assignedChair = 1),
        UserDirectoryEntry("2", "coadmin@warjen.com", "Jen CoAdmin", role = UserRole.CO_ADMIN),
        UserDirectoryEntry("3", "marco@warjen.com", "Marco Cuts", role = UserRole.BARBER, assignedChair = 2),
        UserDirectoryEntry("4", "alex@gmail.com", "Alex Client", role = UserRole.CUSTOMER)
    )

    @Test
    fun `quota counts and full flag reflect directory`() {
        val state = RoleManagementUiState(users = sampleUsers)
        assertEquals(1, state.adminCount)
        assertEquals(1, state.coAdminCount)
        assertTrue(state.isCoAdminQuotaFull)

        val openSlotState = RoleManagementUiState(users = sampleUsers.filter { it.role != UserRole.CO_ADMIN })
        assertEquals(0, openSlotState.coAdminCount)
        assertFalse(openSlotState.isCoAdminQuotaFull)
    }

    @Test
    fun `filteredUsers includes all registered users and matches name email or role`() {
        val allUsers = RoleManagementUiState(users = sampleUsers).filteredUsers
        assertEquals(4, allUsers.size)

        val byName = RoleManagementUiState(searchQuery = "marco", users = sampleUsers).filteredUsers
        assertEquals(listOf("3"), byName.map { it.id })

        val byRole = RoleManagementUiState(searchQuery = "customer", users = sampleUsers).filteredUsers
        assertEquals(listOf("4"), byRole.map { it.id })
    }
}
