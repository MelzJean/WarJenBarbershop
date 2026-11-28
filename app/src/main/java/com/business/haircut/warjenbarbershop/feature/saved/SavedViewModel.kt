package com.business.haircut.warjenbarbershop.feature.saved

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Pure ViewModel for Customer Saved screen (favorite barbers, lookbook, products).
 */
class SavedViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    fun onFilterSelected(filter: SavedFilter) {
        _uiState.update { it.copy(selectedFilter = filter, statusMessage = null) }
    }

    fun onToggleFavorite(barberId: String) {
        _uiState.update { state ->
            val updated = state.barbers.map {
                if (it.id == barberId) it.copy(isFavorite = !it.isFavorite) else it
            }
            state.copy(barbers = updated, statusMessage = null)
        }
    }

    fun onBookChairClick(barber: SavedBarberItem) {
        _uiState.update { it.copy(statusMessage = "Booking ${barber.name} (${barber.nextSlotText})...") }
    }

    fun onShowLookAtChairClick(look: SavedLookItem) {
        _uiState.update { it.copy(statusMessage = "Showing \"${look.title}\" reference.") }
    }

    fun onToggleHoldProduct() {
        _uiState.update { state ->
            val product = state.product ?: return@update state
            val held = !product.isHeldForPickup
            state.copy(
                product = product.copy(isHeldForPickup = held),
                statusMessage = if (held) "Held at front counter for pickup." else "Pickup hold cancelled."
            )
        }
    }
}
