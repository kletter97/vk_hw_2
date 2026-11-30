package com.kletter.vk_hw_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kletter.vk_hw_2.ui.GifScreen
import com.kletter.vk_hw_2.ui.GifViewModel
import com.kletter.vk_hw_2.ui.RequestNotificationPermission

class MainActivity : ComponentActivity() {

    private val container get() = (application as VkHw2App).container

    private val viewModel: GifViewModel by viewModels {
        viewModelFactory {
            initializer { GifViewModel(container.repository, container.pageSize) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val notificationHelper = container.notificationHelper
        setContent {
            MaterialTheme {
                RequestNotificationPermission()
                val state by viewModel.state.collectAsStateWithLifecycle()
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    GifScreen(
                        state = state,
                        onLoadMore = viewModel::loadMore,
                        onRetry = viewModel::retry,
                        onGifClick = notificationHelper::show,
                        modifier = Modifier.padding(padding),
                    )
                }
            }
        }
    }
}