package com.example.noteapp.Screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.navigation.NavHostController
import com.example.noteapp.Navigation.NoteNavigationItem
import com.example.noteapp.model.Notes
import com.example.noteapp.ui.theme.colorBlack
import com.example.noteapp.ui.theme.colorGray
import com.example.noteapp.ui.theme.colorRed
import com.example.noteapp.ui.theme.colorlightGray
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun NoteScreen(navHostController: NavHostController) {

    val dp = FirebaseFirestore.getInstance()
    val notesRef = dp.collection("notes")

    val notelist = remember { mutableStateListOf<Notes>() }
    val dataValue = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        notesRef.addSnapshotListener { value, error ->
            if (error == null) {
                val data = value?.toObjects(Notes::class.java)
                notelist.clear()
                notelist.addAll(data!!)
                dataValue.value = true
            } else {
                dataValue.value = false
            }

        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                contentColor = Color.White,
                containerColor = colorRed,
                shape = RoundedCornerShape(corner = CornerSize(100.dp)),
                onClick = {
                        navHostController.navigate(NoteNavigationItem.InsertNotesScreen.route+"/defaultID")
                }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "")
            }
        }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(color = colorBlack)
        ) {
            Column(modifier = Modifier.padding(15.dp)) {
                Text(
                    text = "Create Notes \n crud", style = TextStyle(
                        fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold
                    )
                )

                if (dataValue.value) {
                    LazyColumn {
                        items(notelist) { notes ->
                            ListItems(notes,notesRef,navHostController)
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(25.dp)
                                .align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ListItems(notes: Notes, notesRef: CollectionReference, navHostController: NavHostController) {
    val contex= LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    var showDelete by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .clip(shape = RoundedCornerShape(corner = CornerSize(20.dp)))
            .background(colorGray)
    ) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(color = Color.White),
            properties = PopupProperties(clippingEnabled = true),
            offset =DpOffset(x=(-30).dp,y=(-35).dp)
        ) {
            DropdownMenuItem(text = { Text(text = "Update") }, onClick = {
                navHostController.navigate(NoteNavigationItem.InsertNotesScreen.route+"/${notes.id}")
                expanded=false})
            Divider()
            DropdownMenuItem(text = { Text(text = "Delete") }, onClick = {
                showDelete=true
                expanded=false})
        }
        if(showDelete){
            AlertDialog(onDismissRequest = {showDelete=false},
                title = {Text(text = "Delete Note")},
                text = {Text(text = "Are you sure want to delete this note")},
                confirmButton = {
                    TextButton(onClick = {
                        notesRef.document(notes.id).delete()
                            .addOnSuccessListener {
                                Log.d("DELETE", "Note deleted successfully")
                            }
                            .addOnFailureListener { e ->
                                Log.e("DELETE", "Error deleting note", e)
                            }
                        showDelete=false
                    }) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {showDelete=false}) {
                        Text("Cancel")
                    }
                })
        }
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clickable{expanded=true}
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(text = notes.title, style = TextStyle(color = Color.White, fontSize = 16.sp))
            Text(text = notes.desc, style = TextStyle(color = colorlightGray))
        }
    }
}