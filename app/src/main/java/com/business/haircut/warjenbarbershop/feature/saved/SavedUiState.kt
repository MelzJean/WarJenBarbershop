package com.business.haircut.warjenbarbershop.feature.saved

import androidx.compose.runtime.Immutable

enum class SavedFilter(val label: String) {
    ALL("All"),
    BARBERS("Barbers"),
    LOOKS("Looks"),
    PRODUCTS("Products")
}

@Immutable
data class SavedBarberItem(
    val id: String,
    val initials: String,
    val name: String,
    val roleAndChair: String,
    val nextSlotText: String,
    val isFeatured: Boolean = false,
    val isFavorite: Boolean = true
)

@Immutable
data class SavedLookItem(
    val id: String,
    val title: String,
    val specLine: String,
    val noteLine: String
)

@Immutable
data class SavedProductItem(
    val id: String,
    val name: String,
    val detailAndPrice: String,
    val isHeldForPickup: Boolean = false
)

@Immutable
data class SavedUiState(
    val selectedFilter: SavedFilter = SavedFilter.ALL,
    val barbers: List<SavedBarberItem> = emptyList(),
    val looks: List<SavedLookItem> = emptyList(),
    val product: SavedProductItem? = null,
    val statusMessage: String? = null
)
