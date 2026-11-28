package com.business.haircut.warjenbarbershop.feature.gallery

import androidx.compose.runtime.Immutable
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem

@Immutable
data class GalleryUiState(
    val cuts: List<GalleryCutItem> = emptyList(),
    val selectedCategory: String = "All",
    val showAddSheet: Boolean = false,
    val isLoading: Boolean = false,
    val statusMessage: String? = null
) {
    val filteredCuts: List<GalleryCutItem>
        get() = when {
            selectedCategory == "All" -> cuts
            selectedCategory.equals("Men", ignoreCase = true) -> cuts.filterNot(::isWomensCut)
            selectedCategory.equals("Women", ignoreCase = true) -> cuts.filter(::isWomensCut)
            else -> cuts.filter { it.category.contains(selectedCategory, ignoreCase = true) }
        }
}

internal fun isWomensCut(item: GalleryCutItem): Boolean {
    if (item.category.startsWith("Women", ignoreCase = true) ||
        item.category.equals("Short", ignoreCase = true) ||
        item.category.equals("Fringe", ignoreCase = true)
    ) return true
    if (item.imageUrl.contains("cut_women_", ignoreCase = true) ||
        item.imageUrl.contains("addon_", ignoreCase = true)
    ) return true
    val t = item.title.lowercase()
    return listOf(
        "pixie", "bixie", "mixie", "tomboy", "bob", "lob", "wolf cut",
        "hush cut", "butterfly", "octopus", "hime", "bangs", "blowout",
        "women", "female", "tassel", "c-curl"
    ).any { it in t }
}
