package com.business.haircut.warjenbarbershop.feature.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse
import com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.ClientProfile
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.ClientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class ClientsViewModel(
    private val clientRepository: ClientRepository,
    private val agendaRepository: AgendaRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClientsUiState())
    val uiState: StateFlow<ClientsUiState> = _uiState.asStateFlow()
    private var combinedProfiles: List<ClientProfile> = emptyList()

    init {
        val apptsFlow = agendaRepository?.appointments ?: MutableStateFlow(emptyList())
        combine(clientRepository.clients, apptsFlow) { profiles, appts ->
            val knownNames = profiles.map { it.name.trim().lowercase() }.toSet()
            val bookingClients = appts
                .filter { it.status != AppointmentStatus.CANCELLED && it.clientName.isNotBlank() }
                .groupBy { it.clientName.trim().lowercase() }
                .filterKeys { it !in knownNames }
                .values
                .map { group ->
                    val latest = group.last()
                    val initials = latest.clientName.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                        .ifBlank { "CL" }
                    ClientProfile(
                        clientId = latest.clientId,
                        initials = initials,
                        name = latest.clientName,
                        phone = "Walk-in / Booked",
                        cutFormula = latest.note.ifBlank { latest.serviceTitle },
                        reliabilityScore = 100,
                        totalVisits = group.size,
                        noShows = 0,
                        lastSeenLabel = latest.endTime.ifBlank { "Today" },
                        isVip = false
                    )
                }
            profiles + bookingClients
        }.onEach { profiles ->
            combinedProfiles = profiles
            _uiState.update { state ->
                state.copy(
                    totalRecords = profiles.size,
                    clients = filterClients(profiles, state.searchQuery, state.selectedFilter)
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                clients = filterClients(combinedProfiles, query, state.selectedFilter),
                statusMessage = null
            )
        }
    }

    fun onFilterSelected(filter: ClientFilter) {
        _uiState.update { state ->
            state.copy(
                selectedFilter = filter,
                clients = filterClients(combinedProfiles, state.searchQuery, filter),
                statusMessage = null
            )
        }
    }

    fun onAddClientClick() = _uiState.update { it.copy(showAddClientSheet = true, statusMessage = null) }

    fun onDismissAddClient() = _uiState.update { it.copy(showAddClientSheet = false) }

    fun onCreateClient(name: String, phone: String, cutFormula: String) {
        if (name.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Enter the customer's name.") }
            return
        }
        viewModelScope.launch {
            clientRepository.addClient(name, phone, cutFormula)
                .onSuccess { _uiState.update { it.copy(showAddClientSheet = false, statusMessage = "${name.trim()} added to clients.") } }
                .onFailure { _uiState.update { it.copy(showAddClientSheet = false, statusMessage = "Could not add client. Please try again.") } }
        }
    }

    fun onCallClientResult(clientName: String, hasPhone: Boolean, opened: Boolean) = _uiState.update {
        val message = when {
            !hasPhone -> "No phone number saved for $clientName."
            !opened -> "No dialer app found."
            else -> null
        }
        it.copy(
            statusMessage = message,
            hapticPulse = HapticPulse(if (message == null) HapticSignal.LIGHT else HapticSignal.WARNING)
        )
    }

    fun onEditFormulaClick(client: ClientRecord) =
        _uiState.update { it.copy(editingClient = client, statusMessage = null) }

    fun onSelectClientHistory(client: ClientRecord) {
        val appts = agendaRepository?.appointments?.value.orEmpty()
        val history = appts
            .filter { it.clientName.equals(client.name, ignoreCase = true) || it.clientId == client.id }
            .reversed()
            .map { a ->
                CustomerHistoryEntry(
                    id = a.id,
                    serviceTitle = a.serviceTitle,
                    dateText = a.endTime.ifBlank { "Today" },
                    timeText = formatTo12Hour(a.startTime),
                    statusLabel = a.status.name.replace('_', ' '),
                    priceText = String.format(Locale.US, "₱%.2f", a.priceAmount)
                )
            }
        _uiState.update {
            it.copy(selectedHistoryClient = client, selectedHistoryItems = history, statusMessage = null)
        }
    }

    fun onDismissClientHistory() =
        _uiState.update { it.copy(selectedHistoryClient = null, selectedHistoryItems = emptyList()) }

    fun onDismissEditFormula() = _uiState.update { it.copy(editingClient = null) }

    fun onSaveFormula(clientId: String, updatedFormula: String) {
        if (updatedFormula.isBlank()) {
            _uiState.update { it.copy(editingClient = null) }
            return
        }
        viewModelScope.launch {
            clientRepository.updateCutFormula(clientId, updatedFormula)
                .onSuccess { _uiState.update { it.copy(editingClient = null, statusMessage = "Cut formula updated.") } }
                .onFailure { _uiState.update { it.copy(editingClient = null, statusMessage = "Could not update cut formula. Please try again.") } }
        }
    }

    private fun filterClients(profiles: List<ClientProfile>, query: String, filter: ClientFilter): List<ClientRecord> {
        val q = query.trim().lowercase()
        return profiles.map { p ->
            val tier = when {
                p.noShows > 0 -> ClientTier.FLAGGED
                p.isVip -> ClientTier.VIP
                else -> ClientTier.REGULAR
            }
            val badge = when (tier) {
                ClientTier.VIP -> "★ VIP"
                ClientTier.REGULAR -> "REGULAR"
                ClientTier.FLAGGED -> "${p.noShows} NO-SHOW"
            }
            ClientRecord(p.clientId, p.initials, p.name, p.phone, p.totalVisits, p.lastSeenLabel, tier, badge, p.cutFormula, p.noShows == 0)
        }.filter { client ->
            val matchesFilter = when (filter) {
                ClientFilter.ALL -> true
                ClientFilter.VIPS -> client.tier == ClientTier.VIP
                ClientFilter.RECENT -> client.isRecent
                ClientFilter.FLAGGED -> client.tier == ClientTier.FLAGGED
            }
            val matchesQuery = q.isEmpty() ||
                client.name.lowercase().contains(q) ||
                client.phone.lowercase().contains(q) ||
                client.cutFormula.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }
}
