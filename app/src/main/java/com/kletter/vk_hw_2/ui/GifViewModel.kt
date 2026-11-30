package com.kletter.vk_hw_2.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kletter.vk_hw_2.data.GifRepository
import com.kletter.vk_hw_2.domain.GifItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GifViewModel(
    private val repository: GifRepository,
    private val pageSize: Int,
) : ViewModel() {

    private val _state = MutableStateFlow<GifUiState>(GifUiState.Loading)
    val state: StateFlow<GifUiState> = _state.asStateFlow()

    private var items: List<GifItem> = emptyList()
    private var offset = 0
    private var endReached = false
    private var loadFailed = false
    private var loadJob: Job? = null

    init {
        load()
    }

    fun loadMore() {
        if (!loadFailed) load()
    }

    fun retry() {
        loadFailed = false
        load()
    }

    private fun load() {
        if (endReached || loadJob?.isActive == true) return
        val isInitial = items.isEmpty()
        _state.value = if (isInitial) {
            GifUiState.Loading
        } else {
            GifUiState.Content(items, Footer.Loading)
        }
        loadJob = viewModelScope.launch {
            repository.loadPage(offset, pageSize)
                .onSuccess { page ->
                    offset += page.rawCount
                    endReached = page.isLast
                    items = (items + page.items).distinctBy { it.id }
                    _state.value = GifUiState.Content(items, Footer.None)
                }
                .onFailure {
                    loadFailed = true
                    _state.value = if (isInitial) {
                        GifUiState.Error
                    } else {
                        GifUiState.Content(items, Footer.Error)
                    }
                }
        }
    }
}