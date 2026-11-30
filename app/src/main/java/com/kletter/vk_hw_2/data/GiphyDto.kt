package com.kletter.vk_hw_2.data

import com.kletter.vk_hw_2.domain.GifItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TrendingResponse(
    val data: List<GifDto> = emptyList(),
    val pagination: PaginationDto? = null,
)

@Serializable
data class PaginationDto(
    @SerialName("total_count") val totalCount: Int = 0,
)

@Serializable
data class GifDto(
    val id: String,
    val images: ImagesDto,
)

@Serializable
data class ImagesDto(
    @SerialName("fixed_width") val fixedWidth: ImageDto? = null,
)

@Serializable
data class ImageDto(
    val url: String,
    val width: String,
    val height: String,
)

fun GifDto.toDomain(): GifItem? {
    val image = images.fixedWidth ?: return null
    val w = image.width.toIntOrNull() ?: return null
    val h = image.height.toIntOrNull() ?: return null
    if (w <= 0 || h <= 0) return null
    return GifItem(id = id, url = image.url, width = w, height = h)
}