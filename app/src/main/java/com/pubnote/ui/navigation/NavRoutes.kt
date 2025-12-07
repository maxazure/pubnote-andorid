package com.pubnote.ui.navigation

sealed class NavRoutes(val route: String) {
    data object Login : NavRoutes("login")
    data object Notes : NavRoutes("notes")
    data object NoteEditor : NavRoutes("note_editor/{noteId}") {
        fun createRoute(noteId: Int?) = "note_editor/${noteId ?: -1}"
    }
    data object Search : NavRoutes("search")
    data object Notebooks : NavRoutes("notebooks")
    data object Tags : NavRoutes("tags")
    data object Settings : NavRoutes("settings")
    data object Trash : NavRoutes("trash")
    data object Archive : NavRoutes("archive")
}
