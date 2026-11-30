package com.kletter.vk_hw_2.domain

data class GifItem(
    val id: String,
    val url: String,
    val width: Int,
    val height: Int,
) {
    val aspectRatio: Float get() = width.toFloat() / height
}

data class GifPage(
    val items: List<GifItem>,
    val rawCount: Int,
    val isLast: Boolean,
)