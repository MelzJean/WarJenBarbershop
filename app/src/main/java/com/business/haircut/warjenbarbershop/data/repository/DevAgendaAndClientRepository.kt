package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DevAgendaRepository(
    private val sqlApiClient: SqlApiClient? = null
) : AgendaRepository {

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    override val appointments: StateFlow<List<Appointment>> = _appointments.asStateFlow()

    private fun todayLabel(): String = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())

    override suspend fun refreshAppointments() {
        val raw = sqlApiClient?.fetchAppointments() ?: return
        val fallbackDate = todayLabel()
        val parsed = runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                val status = runCatching { AppointmentStatus.valueOf(obj.optString("status", "CONFIRMED")) }.getOrDefault(AppointmentStatus.CONFIRMED)
                val start = formatTo12Hour(obj.optString("start_time", ""))
                val end = obj.optString("end_time", "").takeIf { it.isNotBlank() && it != start } ?: fallbackDate
                Appointment(
                    id = obj.optString("id"),
                    barberId = obj.optString("barber_id", "barber-01"),
                    clientId = obj.optString("client_id", ""),
                    clientName = obj.optString("client_name", "Customer"),
                    serviceTitle = obj.optString("service_title", "Barber Cut"),
                    priceAmount = obj.optDouble("price_amount", 80.0),
                    startTime = start,
                    endTime = end,
                    status = status,
                    note = obj.optString("note", ""),
                    ratingStars = obj.optInt("rating_stars", 0).takeIf { it in 1..5 }
                )
            }
        }.getOrNull() ?: return
        _appointments.value = parsed
    }

    override suspend fun addWalkIn(
        clientName: String,
        serviceTitle: String,
        priceAmount: Double,
        startTime: String,
        scheduledDate: String,
        barberId: String,
        clientId: String
    ): Result<String> {
        val nowMillis = System.currentTimeMillis()
        val newAppt = Appointment(
            id = "appt-$nowMillis",
            barberId = barberId.ifBlank { "barber-01" },
            clientId = clientId.trim().ifBlank { "c-$nowMillis" },
            clientName = clientName,
            serviceTitle = serviceTitle,
            priceAmount = priceAmount,
            startTime = startTime,
            endTime = scheduledDate.ifBlank { todayLabel() },
            status = AppointmentStatus.CONFIRMED
        )
        val result = sqlApiClient?.insertAppointment(newAppt)?.map { newAppt.id } ?: Result.success(newAppt.id)
        if (result.isSuccess) {
            _appointments.update { it + newAppt }
        }
        return result
    }

    override suspend fun startHaircut(appointmentId: String) {
        _appointments.update { current ->
            current.map { appt -> if (appt.id == appointmentId) appt.copy(status = AppointmentStatus.IN_CHAIR) else appt }
        }
        sqlApiClient?.updateAppointmentStatus(appointmentId, AppointmentStatus.IN_CHAIR)
    }

    override suspend fun rescheduleAppointment(appointmentId: String, newStartTime: String): Result<Unit> {
        val result = sqlApiClient?.rescheduleAppointment(appointmentId, newStartTime) ?: Result.success(Unit)
        if (result.isSuccess) {
            _appointments.update { current ->
                current.map { appt -> if (appt.id == appointmentId) appt.copy(startTime = newStartTime) else appt }
            }
        }
        return result
    }

    override suspend fun cancelAppointment(appointmentId: String): Result<Unit> {
        val result = sqlApiClient?.updateAppointmentStatus(appointmentId, AppointmentStatus.CANCELLED) ?: Result.success(Unit)
        if (result.isSuccess) {
            _appointments.update { current ->
                current.map { appt -> if (appt.id == appointmentId) appt.copy(status = AppointmentStatus.CANCELLED) else appt }
            }
        }
        return result
    }

    override suspend fun markPaid(appointmentId: String) {
        val doneTime = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        var resolvedTime: String? = null
        _appointments.update { current ->
            current.map { appt ->
                if (appt.id == appointmentId) {
                    val updatedStart = if (appt.startTime.equals("Now", ignoreCase = true)) {
                        resolvedTime = doneTime
                        doneTime
                    } else appt.startTime
                    appt.copy(startTime = updatedStart, status = AppointmentStatus.PAID, historySummary = "Done at $doneTime")
                } else appt
            }
        }
        sqlApiClient?.updateAppointmentStatus(appointmentId, AppointmentStatus.PAID, resolvedTime)
    }

    override suspend fun rateAppointment(appointmentId: String, stars: Int) {
        val coerced = stars.coerceIn(1, 5)
        _appointments.update { current ->
            current.map { appt -> if (appt.id == appointmentId) appt.copy(ratingStars = coerced) else appt }
        }
        sqlApiClient?.updateAppointmentRating(appointmentId, coerced)
    }

    override suspend fun updateAppointmentNote(appointmentId: String, note: String) {
        _appointments.update { current -> current.map { if (it.id == appointmentId) it.copy(note = note) else it } }
        sqlApiClient?.updateAppointmentNote(appointmentId, note)
    }

    override fun clearCache() {
        _appointments.value = emptyList()
    }
}
