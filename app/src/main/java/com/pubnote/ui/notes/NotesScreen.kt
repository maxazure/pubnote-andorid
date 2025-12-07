package com.pubnote.ui.notes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pubnote.data.model.Note
import com.pubnote.ui.components.NoteCard
import com.pubnote.util.DateUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    isTrash: Boolean = false,
    isArchive: Boolean = false,
    onNoteClick: (Int) -> Unit,
    onNewNote: () -> Unit,
    onSearchClick: () -> Unit,
    onNotebooksClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTrashClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    viewModel: NotesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(isTrash, isArchive) {
        viewModel.setMode(trash = isTrash, archive = isArchive)
    }

    // Load more when reaching the end
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            lastVisibleItem >= totalItems - 3 && uiState.hasMore && !uiState.isLoading
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            viewModel.loadMoreNotes()
        }
    }

    val title = when {
        isTrash -> "Trash"
        isArchive -> "Archive"
        else -> "All Notes"
    }

    if (isTrash || isArchive) {
        // Simple scaffold for trash/archive
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        IconButton(onClick = { onNavigateBack?.invoke() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { paddingValues ->
            NotesContent(
                uiState = uiState,
                isTrash = isTrash,
                isArchive = isArchive,
                listState = listState,
                onNoteClick = onNoteClick,
                onDeleteNote = viewModel::deleteNote,
                onRestoreNote = viewModel::restoreNote,
                onArchiveNote = viewModel::archiveNote,
                onUnarchiveNote = viewModel::unarchiveNote,
                onPinNote = viewModel::pinNote,
                onUnpinNote = viewModel::unpinNote,
                onRefresh = { viewModel.loadNotes(refresh = true) },
                modifier = Modifier.padding(paddingValues)
            )
        }
    } else {
        // Main notes screen with drawer
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "PubNote",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                    HorizontalDivider()

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Notes, contentDescription = null) },
                        label = { Text("All Notes") },
                        selected = uiState.selectedNotebookId == null,
                        onClick = {
                            viewModel.selectNotebook(null)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    // Notebooks section
                    if (uiState.notebooks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Notebooks",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        uiState.notebooks.forEach { notebook ->
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.Folder, contentDescription = null) },
                                label = { Text(notebook.name) },
                                badge = { Text("${notebook.notesCount}") },
                                selected = uiState.selectedNotebookId == notebook.id,
                                onClick = {
                                    viewModel.selectNotebook(notebook.id)
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Archive, contentDescription = null) },
                        label = { Text("Archive") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onArchiveClick()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Delete, contentDescription = null) },
                        label = { Text("Trash") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onTrashClick()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.FolderOpen, contentDescription = null) },
                        label = { Text("Manage Notebooks") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNotebooksClick()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Settings") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onSettingsClick()
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            val selectedNotebook = uiState.notebooks.find { it.id == uiState.selectedNotebookId }
                            Text(selectedNotebook?.name ?: "All Notes")
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            IconButton(onClick = onSearchClick) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                        }
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = onNewNote,
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Note")
                    }
                }
            ) { paddingValues ->
                NotesContent(
                    uiState = uiState,
                    isTrash = false,
                    isArchive = false,
                    listState = listState,
                    onNoteClick = onNoteClick,
                    onDeleteNote = viewModel::deleteNote,
                    onRestoreNote = viewModel::restoreNote,
                    onArchiveNote = viewModel::archiveNote,
                    onUnarchiveNote = viewModel::unarchiveNote,
                    onPinNote = viewModel::pinNote,
                    onUnpinNote = viewModel::unpinNote,
                    onRefresh = { viewModel.loadNotes(refresh = true) },
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesContent(
    uiState: NotesUiState,
    isTrash: Boolean,
    isArchive: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onNoteClick: (Int) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onRestoreNote: (Int) -> Unit,
    onArchiveNote: (Int) -> Unit,
    onUnarchiveNote: (Int) -> Unit,
    onPinNote: (Int) -> Unit,
    onUnpinNote: (Int) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pullRefreshState = rememberPullToRefreshState()

    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.isLoading && uiState.notes.isEmpty()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (uiState.notes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = when {
                        isTrash -> Icons.Default.Delete
                        isArchive -> Icons.Default.Archive
                        else -> Icons.Default.Notes
                    },
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = when {
                        isTrash -> "Trash is empty"
                        isArchive -> "No archived notes"
                        else -> "No notes yet"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!isTrash && !isArchive) {
                    Text(
                        text = "Tap + to create a new note",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                state = pullRefreshState
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Pinned notes section
                    val pinnedNotes = uiState.notes.filter { it.isPinned }
                    val regularNotes = uiState.notes.filter { !it.isPinned }

                    if (pinnedNotes.isNotEmpty() && !isTrash && !isArchive) {
                        item {
                            Text(
                                text = "Pinned",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        items(
                            items = pinnedNotes,
                            key = { "pinned_${it.id}" }
                        ) { note ->
                            NoteCard(
                                note = note,
                                onClick = { onNoteClick(note.id) },
                                onDelete = { onDeleteNote(note.id) },
                                onArchive = if (!isArchive) { { onArchiveNote(note.id) } } else null,
                                onUnarchive = if (isArchive) { { onUnarchiveNote(note.id) } } else null,
                                onPin = if (!note.isPinned) { { onPinNote(note.id) } } else null,
                                onUnpin = if (note.isPinned) { { onUnpinNote(note.id) } } else null,
                                onRestore = if (isTrash) { { onRestoreNote(note.id) } } else null
                            )
                        }

                        if (regularNotes.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Others",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                            }
                        }
                    }

                    items(
                        items = regularNotes,
                        key = { "regular_${it.id}" }
                    ) { note ->
                        NoteCard(
                            note = note,
                            onClick = { onNoteClick(note.id) },
                            onDelete = { onDeleteNote(note.id) },
                            onArchive = if (!isArchive && !isTrash) { { onArchiveNote(note.id) } } else null,
                            onUnarchive = if (isArchive) { { onUnarchiveNote(note.id) } } else null,
                            onPin = if (!note.isPinned && !isTrash && !isArchive) { { onPinNote(note.id) } } else null,
                            onUnpin = if (note.isPinned && !isTrash && !isArchive) { { onUnpinNote(note.id) } } else null,
                            onRestore = if (isTrash) { { onRestoreNote(note.id) } } else null
                        )
                    }

                    if (uiState.hasMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }
        }

        // Error snackbar
        if (uiState.errorMessage != null) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text(uiState.errorMessage)
            }
        }
    }
}
