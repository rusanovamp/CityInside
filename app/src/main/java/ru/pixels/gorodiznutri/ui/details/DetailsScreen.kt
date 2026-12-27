package ru.pixels.gorodiznutri.ui.details

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.pixels.gorodiznutri.R
import ru.pixels.gorodiznutri.data.RoutePoint
import ru.pixels.gorodiznutri.data.Walk
import ru.pixels.gorodiznutri.ui.common.EmptyState
import ru.pixels.gorodiznutri.ui.common.ErrorState
import ru.pixels.gorodiznutri.ui.common.LoadingState
import ru.pixels.gorodiznutri.ui.common.UiState
import ru.pixels.gorodiznutri.ui.common.formatDecimal
import ru.pixels.gorodiznutri.ui.common.metaLine
import ru.pixels.gorodiznutri.ui.common.ratingLine
import ru.pixels.gorodiznutri.ui.theme.GorodColors

@Composable
fun DetailsScreen(
    onBack: () -> Unit,
    viewModel: DetailsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val s = state) {
        UiState.Loading -> LoadingState()
        is UiState.Error -> Column(Modifier.fillMaxSize()) {
            BackHeader(onBack)
            ErrorState(message = s.message, onRetry = viewModel::load, modifier = Modifier.weight(1f))
        }
        is UiState.Success -> DetailsContent(walk = s.data, onBack = onBack)
    }
}

@Composable
private fun DetailsContent(walk: Walk, onBack: () -> Unit) {
    val context = LocalContext.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val startWalk = { Toast.makeText(context, "Прогулка «${walk.title}» началась (демо)", Toast.LENGTH_SHORT).show() }
    val contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

    if (isLandscape) {
        // Альбомная ориентация: слева описание и карта, справа точки и кнопка. Обе колонки прокручиваются.
        Row(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) { walkInfoItems(walk, onBack) }
            Column(Modifier.weight(1f)) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = contentPadding,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) { pointsItems(walk.points) }
                StartWalkButton(onClick = startWalk)
            }
        }
    } else {
        // Книжная ориентация: весь экран прокручивается, кнопка закреплена над нижним меню.
        Column(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                walkInfoItems(walk, onBack)
                pointsItems(walk.points)
            }
            StartWalkButton(onClick = startWalk)
        }
    }
}

private fun LazyListScope.walkInfoItems(walk: Walk, onBack: () -> Unit) {
    item { BackHeader(onBack) }
    item {
        Image(
            painter = painterResource(walk.imageRes),
            contentDescription = walk.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2.5f)
                .clip(RoundedCornerShape(14.dp)),
        )
    }
    item {
        Text(walk.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
    item {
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
    }
    item { Text(walk.description, color = GorodColors.Muted) }
    item { SectionTitle("Маршрут на карте") }
    item {
        Image(
            painter = painterResource(R.drawable.route_map),
            contentDescription = "Маршрут на карте",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.6f)
                .clip(RoundedCornerShape(14.dp)),
        )
    }
}

private fun LazyListScope.pointsItems(points: List<RoutePoint>) {
    item { SectionTitle("Точки маршрута") }
    if (points.isEmpty()) {
        item {
            EmptyState(
                title = "Точек пока нет",
                text = "У этой прогулки ещё нет отмеченных мест.",
            )
        }
    } else {
        items(points, key = { it.order }) { PointCard(it) }
    }
}

@Composable
private fun BackHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
        }
        Text("Информация о прогулке", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun PointCard(point: RoutePoint) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GorodColors.CardBg),
        border = BorderStroke(1.dp, GorodColors.Outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${point.order}. ${point.name}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    point.access,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = GorodColors.Muted,
                )
                Icon(Icons.Filled.Star, contentDescription = null, tint = GorodColors.Muted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(formatDecimal(point.rating), style = MaterialTheme.typography.bodySmall, color = GorodColors.Muted)
            }
        }
    }
}

@Composable
private fun StartWalkButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GorodColors.Olive),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(52.dp),
    ) {
        Text("Начать прогулку", style = MaterialTheme.typography.titleMedium)
    }
}
