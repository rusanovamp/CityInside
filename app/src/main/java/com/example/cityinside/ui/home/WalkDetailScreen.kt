package com.example.cityinside.ui.home

import android.content.res.Configuration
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cityinside.R
import com.example.cityinside.components.EmptyState
import com.example.cityinside.components.ErrorState
import com.example.cityinside.components.LoadingState
import com.example.cityinside.components.UiState
import com.example.cityinside.components.formatDecimal
import com.example.cityinside.components.metaLine
import com.example.cityinside.components.ratingLine
import com.example.cityinside.data.RoutePoint
import com.example.cityinside.data.Walk
import com.example.cityinside.ui.theme.GorodColors

@Composable
fun WalkDetailScreen(
    walkId: Int,
    onStartWalk: () -> Unit,
    onBack: () -> Unit,
    viewModel: DetailsViewModel = viewModel(),
) {
    LaunchedEffect(walkId) {
        viewModel.load(walkId)
    }

    val state by viewModel.state.collectAsState()

    when (val s = state) {
        UiState.Loading -> LoadingState()
        is UiState.Error -> Column(Modifier.fillMaxSize()) {
            BackHeader(onBack)
            ErrorState(
                message = s.message,
                onRetry = { viewModel.load(walkId) },
                modifier = Modifier.weight(1f),
            )
        }
        is UiState.Success -> DetailsContent(
            walk = s.data,
            onStartWalk = onStartWalk,
            onBack = onBack,
        )
    }
}

@Composable
private fun DetailsContent(
    walk: Walk,
    onStartWalk: () -> Unit,
    onBack: () -> Unit,
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

    if (isLandscape) {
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
                StartWalkButton(onClick = onStartWalk)
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                walkInfoItems(walk, onBack)
                pointsItems(walk.points)
            }
            StartWalkButton(onClick = onStartWalk)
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
            Text("★ ", style = MaterialTheme.typography.bodySmall, color = GorodColors.Muted)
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
            Text("←", fontSize = 22.sp, fontWeight = FontWeight.Bold)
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
                Text("›", fontSize = 20.sp, color = GorodColors.Muted)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    point.access,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = GorodColors.Muted,
                )
                Text("★ ", style = MaterialTheme.typography.bodySmall, color = GorodColors.Muted)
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
