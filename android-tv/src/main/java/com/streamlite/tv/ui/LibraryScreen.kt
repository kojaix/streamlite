package com.streamlite.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.streamlite.tv.data.MediaEntry
import com.streamlite.tv.data.TvViewModel
import com.streamlite.tv.ui.theme.TextSecondary

@Composable
fun LibraryScreen(
    viewModel: TvViewModel,
    onBack: () -> Unit,
    onPlay: (MediaEntry) -> Unit,
) {
    val items = viewModel.items
    val focus = remember { FocusRequester() }

    RequestInitialFocus(focus, key = items.size)

    Column(Modifier.fillMaxSize()) {
        TopBar(
            onBack = onBack,
            trailing = {
                Text(
                    text = "${items.size} vídeo(s)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
        )

        if (items.isEmpty()) {
            EmptyState(
                title = "Biblioteca vazia",
                message = if (viewModel.scanning) {
                    "Escaneando as pastas configuradas…"
                } else {
                    "Adicione uma pasta em Ajustes para montar sua biblioteca."
                },
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(200.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 40.dp,
                    end = 40.dp,
                    top = 8.dp,
                    bottom = 32.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(items, key = { _, entry -> entry.uri.toString() }) { index, entry ->
                    FocusableCard(
                        title = entry.title,
                        subtitle = entry.subtitle.ifBlank { sizeLabel(entry.sizeBytes) },
                        seed = entry.title,
                        onClick = { onPlay(entry) },
                        progress = progressOf(entry, viewModel.resume),
                        width = 176,
                        height = 250,
                        modifier = if (index == 0) {
                            Modifier.focusRequester(focus)
                        } else {
                            Modifier
                        },
                    )
                }
            }
        }
    }
}
