package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.model.ClientProfile
import com.business.haircut.warjenbarbershop.domain.repository.ClientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray

class DevClientRepository(
    private val sqlApiClient: SqlApiClient? = null
) : ClientRepository {

    private val _clients = MutableStateFlow<List<ClientProfile>>(emptyList())
    override val clients: StateFlow<List<ClientProfile>> = _clients.asStateFlow()

    override suspend fun ensureClientProfile(clientId: String, fullName: String) {
        val cleanId = clientId.trim()
        if (cleanId.isBlank()) return

        val existingRaw = sqlApiClient?.fetchClientProfileById(cleanId)
        val parsedExisting = existingRaw?.let { raw ->
            runCatching { JSONArray(raw).optJSONObject(0) }.getOrNull()?.let { obj ->
                ClientProfile(
                    clientId = obj.optString("client_id", cleanId),
                    initials = obj.optString("initials", initialsFor(obj.optString("name", fullName))),
                    name = obj.optString("name", fullName.ifBlank { "WarJen Member" }),
                    phone = obj.optString("phone", "No phone"),
                    cutFormula = obj.optString("cut_formula", "Standard consultation"),
                    reliabilityScore = obj.optInt("reliability_score", 100),
                    totalVisits = obj.optInt("total_visits", 0),
                    noShows = obj.optInt("no_shows", 0),
                    lastSeenLabel = "Today",
                    isVip = obj.optBoolean("is_vip", false)
                )
            }
        }
        if (parsedExisting != null) {
            _clients.update { listOf(parsedExisting) + it.filterNot { c -> c.clientId == cleanId } }
            return
        }

        if (sqlApiClient != null && existingRaw == null) return
        val displayName = fullName.trim().ifBlank { "WarJen Member" }
        val created = ClientProfile(
            clientId = cleanId,
            initials = initialsFor(displayName),
            name = displayName,
            phone = "No phone",
            cutFormula = "Standard consultation",
            reliabilityScore = 100,
            totalVisits = 0,
            noShows = 0,
            lastSeenLabel = "Today",
            isVip = false
        )
        val result = sqlApiClient?.insertClientProfile(created) ?: Result.success(Unit)
        if (result.isSuccess) {
            _clients.update { listOf(created) + it.filterNot { c -> c.clientId == cleanId } }
        }
    }

    override suspend fun addClient(name: String, phone: String, cutFormula: String): Result<Unit> {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("Name is required."))
        val profile = ClientProfile(
            clientId = "c-${System.currentTimeMillis()}",
            initials = initialsFor(cleanName),
            name = cleanName,
            phone = phone.trim().ifBlank { "No phone" },
            cutFormula = cutFormula.trim().ifBlank { "Standard consultation" },
            reliabilityScore = 100,
            totalVisits = 0,
            noShows = 0,
            lastSeenLabel = "Just added",
            isVip = false
        )
        val result = sqlApiClient?.insertClientProfile(profile) ?: Result.success(Unit)
        if (result.isSuccess) {
            _clients.update { listOf(profile) + it }
        }
        return result
    }

    override suspend fun updateCutFormula(clientId: String, formula: String): Result<Unit> {
        val result = sqlApiClient?.updateClientFormula(clientId, formula) ?: Result.success(Unit)
        if (result.isSuccess) {
            _clients.update { list ->
                list.map { c -> if (c.clientId == clientId) c.copy(cutFormula = formula) else c }
            }
        }
        return result
    }

    override fun clearCache() {
        _clients.value = emptyList()
    }

    private fun initialsFor(name: String): String =
        name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "CL" }
}
