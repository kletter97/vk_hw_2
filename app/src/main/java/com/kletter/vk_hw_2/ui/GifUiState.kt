package com.kletter.vk_hw_2.ui

import com.kletter.vk_hw_2.domain.GifItem

sealed interface GifUiState {
    data object Loading : GifUiState
    data object Error : GifUiState
    data class Content(val items: List<GifItem>, val footer: Footer) : GifUiState
}

enum class Footer { None, Loading, Error }