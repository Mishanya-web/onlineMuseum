package com.example.onlinemusem.presentation.screen.feed

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.onlinemusem.presentation.component.ArtworkItem
import com.example.onlinemusem.presentation.component.FilterDialog
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    onArtworkClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val artworks by viewModel.artworks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val lazyListState = rememberLazyListState()

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }

    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.layoutInfo.visibleItemsInfo }
            .collect { visibleItems ->
                if (visibleItems.isNotEmpty()) {
                    val lastItem = visibleItems.last()
                    if (lastItem.index >= artworks.size - 3 && !isLoading) {
                        viewModel.loadNextPage()
                    }
                }
            }
    }

    if (showFilters) {
        FilterDialog(
            onDismiss = { showFilters = false },
            onApplyFilters = { hasImages, isOnView ->
                println("🎯 [UI] FilterDialog применяет фильтры: hasImages=$hasImages, isOnView=$isOnView")
                showFilters = false
                viewModel.applyFilters(
                    hasImages = hasImages,
                    isOnView = isOnView
                )
            }
        )
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text("Очистка кэша") },
            text = { Text("Вы уверены, что хотите очистить кэш? Все сохраненные данные будут удалены.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearCacheDialog = false
                        viewModel.clearCache()
                    }
                ) {
                    Text("Очистить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            if (isSearchActive) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = {
                        viewModel.searchArtworks(searchQuery)
                        isSearchActive = false
                    },
                    active = isSearchActive,
                    onActiveChange = {
                        isSearchActive = it
                        if (!it && searchQuery.isEmpty()) {
                            viewModel.clearSearchAndFilters()
                        }
                    },
                    placeholder = { Text("Поиск произведений...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Поиск")
                    },
                    trailingIcon = {
                        Row {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    viewModel.clearSearchAndFilters()
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Очистить поиск")
                                }
                            }
                        }
                    }
                ) {}
            } else {
                CenterAlignedTopAppBar(
                    title = { Text("") },
                    actions = {
                        IconButton(onClick = { showFilters = true }) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Фильтры"
                            )
                        }

                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Поиск"
                            )
                        }

                        var expanded by remember { mutableStateOf(false) }

                        Box {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Меню")
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Очистить поиск/фильтры") },
                                    onClick = {
                                        expanded = false
                                        viewModel.clearSearchAndFilters()
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text("Очистить кэш") },
                                    onClick = {
                                        expanded = false
                                        showClearCacheDialog = true
                                    }
                                )
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!isSearchActive) {
                ExtendedFloatingActionButton(
                    onClick = onFavoritesClick,
                    icon = {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Избранное"
                        )
                    },
                    text = { Text("Избранное") }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading && artworks.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (error != null && artworks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.refresh() }) {
                        Text("Попробовать снова")
                    }
                }
            } else if (artworks.isEmpty()) {
                Text(
                    text = "Произведения искусства не найдены",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(artworks) { artwork ->
                        ArtworkItem(
                            artwork = artwork,
                            onClick = { onArtworkClick(artwork.id) }
                        )
                    }

                    if (isLoading && artworks.isNotEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}