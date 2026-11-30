package com.kletter.vk_hw_2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import coil3.compose.AsyncImage
import com.kletter.vk_hw_2.R
import com.kletter.vk_hw_2.domain.GifItem
import kotlinx.coroutines.flow.filter

private const val FOOTER_KEY = "footer"

@Composable
fun GifScreen(
    state: GifUiState,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onGifClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (state) {
            GifUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            GifUiState.Error -> ErrorStub(onRetry, Modifier.align(Alignment.Center))
            is GifUiState.Content -> GifGrid(state, onLoadMore, onRetry, onGifClick)
        }
    }
}

@Composable
private fun GifGrid(
    state: GifUiState.Content,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onGifClick: (Int) -> Unit,
) {
    val gridState = rememberLazyStaggeredGridState()
    val prefetchDistance = integerResource(R.integer.prefetch_distance)
    val spacing = Dimens.GridSpacing
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    LaunchedEffect(gridState, state.items.size, prefetchDistance) {
        snapshotFlow {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible >= info.totalItemsCount - prefetchDistance
        }
            .filter { it }
            .collect { currentOnLoadMore() }
    }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(Dimens.GridMinColumnWidth),
        state = gridState,
        contentPadding = PaddingValues(spacing),
        verticalItemSpacing = spacing,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(state.items, key = { _, item -> item.id }) { index, item ->
            GifCard(item = item, number = index + 1, onClick = { onGifClick(index + 1) })
        }
        if (state.footer != Footer.None) {
            item(key = FOOTER_KEY, span = StaggeredGridItemSpan.FullLine) {
                when (state.footer) {
                    Footer.Loading -> FooterLoading()
                    Footer.Error -> FooterError(onRetry)
                    Footer.None -> Unit
                }
            }
        }
    }
}

@Composable
private fun GifCard(item: GifItem, number: Int, onClick: () -> Unit) {
    AsyncImage(
        model = item.url,
        contentDescription = stringResource(R.string.gif_content_description, number),
        contentScale = ContentScale.Fit,
        error = ColorPainter(MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(item.aspectRatio)
            .clip(RoundedCornerShape(Dimens.CardCornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
    )
}

@Composable
private fun FooterLoading() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimens.FooterPadding),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun FooterError(onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimens.FooterPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.footer_error))
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.error_retry))
        }
    }
}

@Composable
private fun ErrorStub(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(Dimens.StubPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.StubPadding),
    ) {
        Text(
            text = stringResource(R.string.error_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.error_retry))
        }
    }
}