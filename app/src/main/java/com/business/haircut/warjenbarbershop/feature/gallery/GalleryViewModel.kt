package com.business.haircut.warjenbarbershop.feature.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.domain.repository.GalleryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GalleryViewModel(
    private val galleryRepository: GalleryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            galleryRepository.cuts.collect { list -> _uiState.update { it.copy(cuts = list) } }
        }
    }

    fun loadGallery() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            galleryRepository.refreshGallery()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onCategorySelected(category: String) = _uiState.update { it.copy(selectedCategory = category) }
    fun onOpenAddSheet() = _uiState.update { it.copy(showAddSheet = true, statusMessage = null) }
    fun onDismissAddSheet() = _uiState.update { it.copy(showAddSheet = false) }

    fun addCutFromBytes(title: String, category: String, bytes: ByteArray, barberName: String) {
        if (title.isBlank()) { _uiState.update { it.copy(statusMessage = "Enter a haircut title.") }; return }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            val res = galleryRepository.addCutWithBytes(title, category, bytes, barberName)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    showAddSheet = res.isFailure,
                    statusMessage = res.fold(onSuccess = { "Added \"$title\" to gallery." }, onFailure = { e -> e.message ?: "Upload failed." })
                )
            }
        }
    }

    fun addCutFromUrl(title: String, category: String, url: String, barberName: String) {
        if (title.isBlank() || !url.startsWith("http")) {
            _uiState.update { it.copy(statusMessage = "Enter a title and valid image URL.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            val res = galleryRepository.addCutWithUrl(title, category, url, barberName)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    showAddSheet = res.isFailure,
                    statusMessage = res.fold(onSuccess = { "Added \"$title\" to gallery." }, onFailure = { e -> e.message ?: "Save failed." })
                )
            }
        }
    }

    fun deleteCut(id: String) {
        viewModelScope.launch {
            galleryRepository.deleteCut(id)
                .onFailure { e -> _uiState.update { it.copy(statusMessage = e.message ?: "Delete failed.") } }
        }
    }
}
