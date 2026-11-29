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
import java.util.TimeZone

class DevAgendaRepository(
    private val sqlApiClient: SqlApiClient? = null,
    private val defaultCutFee: () -> Double = { 80.0 }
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
                    barberId = obj.optString("barber_id", ""),
                    clientId = obj.optString("client_id", ""),
                    clientName = obj.optString("client_name", "Customer"),
                    serviceTitle = obj.optString("service_title", "Barber Cut"),
                    priceAmount = obj.optDouble("price_amount", defaultCutFee()).takeIf { !it.isNaN() && it > 0.0 } ?: defaultCutFee(),
                    startTime = start,
                    endTime = end,
                    status = status,
                    note = obj.optString("note", ""),
                    ratingStars = obj.optInt("rating_stars", 0).takeIf { it in 1..5 },
                    paidAtMillis = parseIsoMillis(obj.optString("updated_at", ""))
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
            barberId = barberId.trim(),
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

    override suspend fun startHaircut(appointmentId: String): Result<Unit> {
        val result = sqlApiClient?.updateAppointmentStatus(appointmentId, AppointmentStatus.IN_CHAIR) ?: Result.success(Unit)
        if (result.isSuccess) {
            _appointments.update { current ->
                current.map { appt -> if (appt.id == appointmentId) appt.copy(status = AppointmentStatus.IN_CHAIR) else appt }
            }
        }
        return result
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

    override suspend fun markPaid(appointmentId: String): Result<Unit> {
        val doneTime = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        val currentTarget = _appointments.value.firstOrNull { it.id == appointmentId }
        val resolvedTime = if (currentTarget?.startTime.equals("Now", ignoreCase = true)) doneTime else null
        val result = sqlApiClient?.updateAppointmentStatus(appointmentId, AppointmentStatus.PAID, resolvedTime) ?: Result.success(Unit)
        if (result.isSuccess) {
            _appointments.update { current ->
                current.map { appt ->
                    if (appt.id == appointmentId) {
                        appt.copy(
                            startTime = resolvedTime ?: appt.startTime,
                            status = AppointmentStatus.PAID,
                            historySummary = "Done at $doneTime",
                            paidAtMillis = System.currentTimeMillis()
                        )
                    } else appt
                }
            }
        }
        return result
    }

    override suspend fun rateAppointment(appointmentId: String, stars: Int): Result<Unit> {
        val coerced = stars.coerceIn(1, 5)
        val result = sqlApiClient?.updateAppointmentRating(appointmentId, coerced) ?: Result.success(Unit)
        if (result.isSuccess) {
            _appointments.update { current ->
                current.map { appt -> if (appt.id == appointmentId) appt.copy(ratingStars = coerced) else appt }
            }
        }
        return result
    }

    override suspend fun updateAppointmentNote(appointmentId: String, note: String): Result<Unit> {
        val result = sqlApiClient?.updateAppointmentNote(appointmentId, note) ?: Result.success(Unit)
        if (result.isSuccess) {
            _appointments.update { current -> current.map { if (it.id == appointmentId) it.copy(note = note) else it } }
        }
        return result
    }

    override fun clearCache() {
        _appointments.value = emptyList()
    }

    private fun parseIsoMillis(raw: String): Long {
        val clean = raw.trim().substringBefore('.').substringBefore('+').substringBefore('Z')
        if (clean.length < 19) return 0L
        return runCatching {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(clean.take(19))?.time ?: 0L
        }.getOrDefault(0L)
    }
}
