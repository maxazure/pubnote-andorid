package com.pubnote.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pubnote.ui.auth.LoginScreen
import com.pubnote.ui.auth.LoginViewModel
import com.pubnote.ui.editor.NoteEditorScreen
import com.pubnote.ui.navigation.NavRoutes
import com.pubnote.ui.notes.NotesScreen
import com.pubnote.ui.notebooks.NotebooksScreen
import com.pubnote.ui.search.SearchScreen
import com.pubnote.ui.settings.SettingsScreen

@Composable
fun PubNoteApp() {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = hiltViewModel()
    val isLoggedIn by loginViewModel.isLoggedIn.collectAsState(initial = null)

    // Determine start destination based on login state
    val startDestination = when (isLoggedIn) {
        true -> NavRoutes.Notes.route
        false -> NavRoutes.Login.route
        null -> NavRoutes.Login.route // Loading state, default to login
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavRoutes.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(NavRoutes.Notes.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.Notes.route) {
            NotesScreen(
                onNoteClick = { noteId ->
                    navController.navigate(NavRoutes.NoteEditor.createRoute(noteId))
                },
                onNewNote = {
                    navController.navigate(NavRoutes.NoteEditor.createRoute(null))
                },
                onSearchClick = {
                    navController.navigate(NavRoutes.Search.route)
                },
                onNotebooksClick = {
                    navController.navigate(NavRoutes.Notebooks.route)
                },
                onSettingsClick = {
                    navController.navigate(NavRoutes.Settings.route)
                },
                onTrashClick = {
                    navController.navigate(NavRoutes.Trash.route)
                },
                onArchiveClick = {
                    navController.navigate(NavRoutes.Archive.route)
                }
            )
        }

        composable(
            route = NavRoutes.NoteEditor.route,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getInt("noteId")?.takeIf { it != -1 }
            NoteEditorScreen(
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Search.route) {
            SearchScreen(
                onNoteClick = { noteId ->
                    navController.navigate(NavRoutes.NoteEditor.createRoute(noteId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Notebooks.route) {
            NotebooksScreen(
                onNavigateBack = { navController.popBackStack() },
                onNotebookClick = { notebookId ->
                    navController.popBackStack()
                }
            )
        }

        composable(NavRoutes.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.Trash.route) {
            NotesScreen(
                isTrash = true,
                onNoteClick = { noteId ->
                    navController.navigate(NavRoutes.NoteEditor.createRoute(noteId))
                },
                onNewNote = { },
                onSearchClick = { },
                onNotebooksClick = { },
                onSettingsClick = { },
                onTrashClick = { },
                onArchiveClick = { },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Archive.route) {
            NotesScreen(
                isArchive = true,
                onNoteClick = { noteId ->
                    navController.navigate(NavRoutes.NoteEditor.createRoute(noteId))
                },
                onNewNote = { },
                onSearchClick = { },
                onNotebooksClick = { },
                onSettingsClick = { },
                onTrashClick = { },
                onArchiveClick = { },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
