package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DevAgendaRepositoryTest {

    @Test
    fun `walk-in lifecycle transitions and clearCache work offline`() = runBlocking {
        val repo = DevAgendaRepository(sqlApiClient = null)

        repo.addWalkIn("Alex", "Skin Fade", 150.0, "2:30 PM", "Nov 27, 2026")
        assertEquals(1, repo.appointments.value.size)
        val id = repo.appointments.value.first().id
        assertEquals(AppointmentStatus.CONFIRMED, repo.appointments.value.first().status)

        repo.startHaircut(id)
        assertEquals(AppointmentStatus.IN_CHAIR, repo.appointments.value.first().status)

        repo.rescheduleAppointment(id, "3:00 PM")
        assertEquals("3:00 PM", repo.appointments.value.first().startTime)

        repo.markPaid(id)
        assertEquals(AppointmentStatus.PAID, repo.appointments.value.first().status)

        repo.clearCache()
        assertTrue(repo.appointments.value.isEmpty())
    }
}
