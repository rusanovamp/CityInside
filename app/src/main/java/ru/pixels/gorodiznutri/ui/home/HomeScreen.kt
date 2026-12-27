package ru.pixels.gorodiznutri.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.pixels.gorodiznutri.data.Walk
import ru.pixels.gorodiznutri.data.WalksRepository
import ru.pixels.gorodiznutri.ui.common.EmptyState
import ru.pixels.gorodiznutri.ui.common.ErrorState
import ru.pixels.gorodiznutri.ui.common.LoadingState
import ru.pixels.gorodiznutri.ui.common.UiState
import ru.pixels.gorodiznutri.ui.common.metaLine
import ru.pixels.gorodiznutri.ui.common.ratingLine
import ru.pixels.gorodiznutri.ui.theme.GorodColors

@Composable
fun HomeScreen(
    onWalkClick: (String) -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val interest by viewModel.interest.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    when (val s = state) {
        UiState.Loading -> LoadingState()
        is UiState.Error -> ErrorState(message = s.message, onRetry = viewModel::load, modifier = Modifier.fillMaxSize())
        is UiState.Success -> HomeContent(
            walks = s.data,
            query = query,
            interest = interest,
            favorites = favorites,
            onQueryChange = viewModel::onQueryChange,
            onInterestClick = viewModel::onInterestClick,
            onResetFilters = viewModel::resetFilters,
            onReload = viewModel::load,
            onFavoriteClick = viewModel::toggleFavorite,
            onWalkClick = onWalkClick,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeContent(
    walks: List<Walk>,
    query: String,
    interest: String?,
    favorites: Set<String>,
    onQueryChange: (String) -> Unit,
    onInterestClick: (String) -> Unit,
    onResetFilters: () -> Unit,
    onReload: () -> Unit,
    onFavoriteClick: (String) -> Unit,
    onWalkClick: (String) -> Unit,
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val filtered = remember(walks, query, interest) {
        walks.filter { walk ->
            (interest == null || walk.interest == interest) &&
                (query.isBlank() || walk.title.contains(query.trim(), ignoreCase = true))
        }
    }

    // Весь экран прокручивается. В альбомной ориентации карточки идут в два столбца.
    LazyVerticalGrid(
        columns = GridCells.Fixed(if (isLandscape) 2 else 1),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text(
                    "Открой город по-новому",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Найти прогулку", color = GorodColors.Muted) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = GorodColors.CardBg,
                            unfocusedContainerColor = GorodColors.CardBg,
                            focusedBorderColor = GorodColors.Olive,
                            unfocusedBorderColor = GorodColors.Outline,
                        ),
                    )
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        onClick = onResetFilters,
                        shape = RoundedCornerShape(14.dp),
                        color = GorodColors.Olive,
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Tune,
                                contentDescription = "Сбросить фильтры",
                                tint = Color.White,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                SectionTitle("Интересы")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WalksRepository.interests.forEach { name ->
                        InterestChip(name, selected = name == interest, onClick = { onInterestClick(name) })
                    }
                }
                Spacer(Modifier.height(16.dp))
                SectionTitle("Подходящие прогулки")
            }
        }

        when {
            // Сервер ответил пустым списком.
            walks.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = "Пока нет прогулок",
                    text = "Загляните позже или обновите список.",
                    actionLabel = "Обновить",
                    onAction = onReload,
                )
            }
            // Фильтры ничего не нашли.
            filtered.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = "Ничего не найдено",
                    text = "Попробуйте изменить запрос или выбрать другой интерес.",
                    actionLabel = "Сбросить фильтры",
                    onAction = onResetFilters,
                )
            }
            else -> items(filtered, key = { it.id }) { walk ->
                WalkCard(
                    walk = walk,
                    isFavorite = walk.id in favorites,
                    onClick = { onWalkClick(walk.id) },
                    onFavoriteClick = { onFavoriteClick(walk.id) },
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun InterestChip(name: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) GorodColors.Olive else GorodColors.OliveSoft,
    ) {
        Text(
            text = name,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            color = if (selected) Color.White else GorodColors.TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun WalkCard(
    walk: Walk,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = GorodColors.CardBg),
        border = BorderStroke(1.dp, GorodColors.Outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Box {
                Image(
                    painter = painterResource(walk.imageRes),
                    contentDescription = walk.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.6f)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Surface(
                    onClick = onFavoriteClick,
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Убрать из избранного" else "В избранное",
                            tint = if (isFavorite) Color(0xFFC8553D) else GorodColors.TextPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(walk.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    walk.metaLine(),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = GorodColors.Muted,
                )
                Icon(Icons.Filled.Star, contentDescription = null, tint = GorodColors.Muted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(walk.ratingLine(), style = MaterialTheme.typography.bodySmall, color = GorodColors.Muted)
            }
            walk.visitedDate?.let {
                Spacer(Modifier.height(6.dp))
                Text("Пройдено $it", style = MaterialTheme.typography.bodySmall, color = GorodColors.Muted)
            }
        }
    }
}
