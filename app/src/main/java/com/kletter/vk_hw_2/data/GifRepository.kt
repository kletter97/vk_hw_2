package com.kletter.vk_hw_2.data

import com.kletter.vk_hw_2.domain.GifPage
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.cancellation.CancellationException

class GifRepository(
    private val api: GiphyApi,
    private val apiKey: String,
) {
    private val pageCache = ConcurrentHashMap<Int, GifPage>()

    suspend fun loadPage(offset: Int, limit: Int): Result<GifPage> {
        pageCache[offset]?.let { return Result.success(it) }
        return try {
            val response = api.trending(apiKey = apiKey, limit = limit, offset = offset)
            val total = response.pagination?.totalCount
            val page = GifPage(
                items = response.data.mapNotNull { it.toDomain() },
                rawCount = response.data.size,
                isLast = response.data.isEmpty() ||
                        (total != null && offset + response.data.size >= total),
            )
            pageCache[offset] = page
            Result.success(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}