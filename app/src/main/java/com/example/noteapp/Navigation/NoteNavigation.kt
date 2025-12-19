package com.example.noteapp.Navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.noteapp.Screens.InsertNoteScreen
import com.example.noteapp.Screens.NoteScreen
import com.example.noteapp.Screens.SplaceScreen

@Composable
fun NoteNavigation(navHostController: NavHostController) {
    NavHost(navHostController, startDestination = NoteNavigationItem.SplaceScreen.route) {
        composable(NoteNavigationItem.SplaceScreen.route) {
            SplaceScreen(navHostController)
        }
        composable(NoteNavigationItem.HomeScreen.route) {
            NoteScreen(navHostController)
        }
        composable(NoteNavigationItem.InsertNotesScreen.route+"/{id}") {
            val id=it.arguments?.getString("id")
            InsertNoteScreen(navHostController,id)
        }
    }
}