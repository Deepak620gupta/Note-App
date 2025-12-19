package com.example.noteapp.Navigation

sealed class NoteNavigationItem(val route: String) {

    object SplaceScreen: NoteNavigationItem("splace")
    object HomeScreen: NoteNavigationItem("home")
    object InsertNotesScreen: NoteNavigationItem("create_note")

}