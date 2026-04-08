package com.afresto.habittrackercompose.presentation.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
    viewModel: UserViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val state = viewModel.state.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User API Implementation") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            
            // API Provider Selector
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.provider == ApiProvider.RETROFIT,
                    onClick = { viewModel.setProvider(ApiProvider.RETROFIT) },
                    label = { Text("Retrofit") }
                )
                FilterChip(
                    selected = state.provider == ApiProvider.KTOR,
                    onClick = { viewModel.setProvider(ApiProvider.KTOR) },
                    label = { Text("Ktor") }
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                state.error?.let { error ->
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = error, color = MaterialTheme.colorScheme.error)
                        Button(onClick = { viewModel.getUsers() }) {
                            Text("Retry")
                        }
                    }
                }

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.users) { user ->
                        ListItem(
                            headlineContent = { Text(user.name) },
                            supportingContent = { Text("${user.email} (${state.provider})") }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
