package com.afresto.habittrackercompose.presentation.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.afresto.habittrackercompose.domain.model.HabitWithStats
import com.afresto.habittrackercompose.ui.theme.categoryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onHabitClick : (Long) -> Unit,
    onAddClick   : () -> Unit,
    onStatsClick : () -> Unit,
    onUserClick  : () -> Unit, // Tambahkan ini
    vm: HomeViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is HomeEvent.ShowSnackbar -> snackbarHost.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                title  = { Text("Habit Tracker", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    // Tombol User (Baru)
                    IconButton(onClick = onUserClick) {
                        Icon(Icons.Default.Person, "Users")
                    }
                    IconButton(onClick = onStatsClick) {
                        Icon(Icons.Default.BarChart, "Stats")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, "Tambah")
            }
        }
    ) { padding ->
        when (val state = uiState) {
            is HomeUiState.Loading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is HomeUiState.Error -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { Text(state.message, color = MaterialTheme.colorScheme.error) }

            is HomeUiState.Success -> {
                LazyColumn(
                    modifier            = Modifier.fillMaxSize().padding(padding),
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { DailySummaryCard(state) }
                    item {
                        Text(
                            "Hari ini · ${state.completedCount}/${state.totalCount} selesai",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (state.habits.isEmpty()) {
                        item {
                            Box(
                                Modifier.fillMaxWidth().padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🌱", fontSize = 48.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("Belum ada habit. Tambahkan sekarang!",
                                         color = MaterialTheme.colorScheme.onSurface.copy(.5f))
                                }
                            }
                        }
                    }
                    items(state.habits, key = { it.habit.id }) { item ->
                        HabitCard(
                            item     = item,
                            onToggle = { vm.toggleHabit(item.habit.id) },
                            onClick  = { onHabitClick(item.habit.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailySummaryCard(state: HomeUiState.Success) {
    val progress by animateFloatAsState(targetValue = state.completionRate, label = "progress")

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("Progress Hari Ini",
                 style = MaterialTheme.typography.labelLarge,
                 color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${(state.completionRate * 100).toInt()}%",
                    fontSize   = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text("${state.completedCount} selesai",
                         color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("${state.totalCount - state.completedCount} tersisa",
                         style = MaterialTheme.typography.bodySmall,
                         color = MaterialTheme.colorScheme.onPrimaryContainer.copy(.6f))
                }
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress      = { progress },
                modifier      = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color         = MaterialTheme.colorScheme.primary,
                trackColor    = MaterialTheme.colorScheme.primary.copy(.2f)
            )
        }
    }
}

@Composable
private fun HabitCard(
    item    : HabitWithStats,
    onToggle : () -> Unit,
    onClick  : () -> Unit
) {
    val habit    = item.habit
    val catColor = categoryColor(habit.category.name)

    Card(
        modifier  = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        border    = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
                    .background(catColor.copy(.15f)),
                contentAlignment = Alignment.Center
            ) { Text(habit.iconEmoji, fontSize = 24.sp) }

            Column(Modifier.weight(1f)) {
                Text(habit.name, fontWeight = FontWeight.SemiBold,
                     style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(4.dp))
                // Weekly dots
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    item.weeklyCompletions.forEach { done ->
                        Box(
                            Modifier.size(9.dp).clip(CircleShape).background(
                                if (done) catColor else catColor.copy(.2f)
                            )
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniChip("🔥 ${item.currentStreak}d", catColor)
                    MiniChip("${(item.completionRate * 100).toInt()}% 30d", catColor)
                }
            }

            Checkbox(
                checked         = item.isCompletedToday,
                onCheckedChange = { onToggle() },
                colors          = CheckboxDefaults.colors(checkedColor = catColor)
            )
        }
    }
}

@Composable
private fun MiniChip(text: String, color: Color) {
    Surface(shape = RoundedCornerShape(99.dp), color = color.copy(.12f)) {
        Text(
            text       = text,
            modifier   = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            fontSize   = 11.sp,
            color      = color,
            fontWeight = FontWeight.Medium
        )
    }
}
