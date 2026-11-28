package com.business.haircut.warjenbarbershop.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BarbershopModelsTest {

    @Test
    fun `UserRole fromDb maps known values case-insensitively`() {
        assertEquals(UserRole.ADMIN, UserRole.fromDb("admin"))
        assertEquals(UserRole.CO_ADMIN, UserRole.fromDb("CO_ADMIN"))
        assertEquals(UserRole.BARBER, UserRole.fromDb("Barber"))
        assertEquals(UserRole.CUSTOMER, UserRole.fromDb("customer"))
    }

    @Test
    fun `UserRole fromDb defaults unknown values to CUSTOMER`() {
        assertEquals(UserRole.CUSTOMER, UserRole.fromDb("unknown_role"))
        assertEquals(UserRole.CUSTOMER, UserRole.fromDb(""))
    }

    @Test
    fun `AppRole Barber defaults chairNumber to 1`() {
        assertEquals(1, AppRole.Barber().chairNumber)
        assertEquals(3, AppRole.Barber(chairNumber = 3).chairNumber)
    }
}
