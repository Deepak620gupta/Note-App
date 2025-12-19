package com.example.noteapp.Screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.noteapp.model.Notes
import com.example.noteapp.ui.theme.colorBlack
import com.example.noteapp.ui.theme.colorGray
import com.example.noteapp.ui.theme.colorRed
import com.example.noteapp.ui.theme.colorlightGray
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun InsertNoteScreen(navHostController: NavHostController, id1: String?) {

    val title = remember { mutableStateOf("") }
    val desc = remember { mutableStateOf("") }

    val context = LocalContext.current
    val dp = FirebaseFirestore.getInstance()
    val notesRef = dp.collection("notes")

    LaunchedEffect(Unit) {
        if(id1!="defaultID"){
            notesRef.document(id1.toString()).get().addOnSuccessListener {
                val singleData=it.toObject(Notes::class.java)
                title.value=singleData!!.title
                desc.value=singleData!!.desc
            }
        }
    }

    Scaffold(floatingActionButton = {
        FloatingActionButton(
            onClick = {
                if (title.value.isEmpty() && desc.value.isEmpty()) {
                    Toast.makeText(context, "Enter a valid note", Toast.LENGTH_SHORT).show()
                } else {

                    var nodeId=""
                    if(id1!="defaultID"){
                        nodeId=id1.toString()

                    }else{
                        nodeId=notesRef.document().id
                    }
                    val notes = Notes(id = nodeId, title = title.value, desc = desc.value)
                    notesRef.document(nodeId).set(notes).addOnCompleteListener {
                        if (it.isSuccessful) {
                            Toast.makeText(context, "Note Insert successfully", Toast.LENGTH_SHORT)
                                .show()

                            navHostController.popBackStack()
                        } else {
                            Toast.makeText(context, "Something is wrong", Toast.LENGTH_SHORT).show()
                        }
                    }



                }
            },
            contentColor = Color.White,
            containerColor = colorRed,
            shape = RoundedCornerShape(corner = CornerSize(100.dp))
        ) {
            Icon(imageVector = Icons.Default.Done, contentDescription = "")
        }
    }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorBlack)
        ) {
            Column(modifier = Modifier.padding(15.dp)) {
                Text(
                    text = "Insert Data", style = TextStyle(
                        fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(15.dp))
                TextField(textStyle = TextStyle(color=Color.White, fontSize = 16.sp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = colorGray,
                        unfocusedContainerColor = colorGray,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(corner = CornerSize(15.dp)),
                    label = {
                        Text(
                            text = "Enter title",
                            color = colorlightGray,
                            fontSize = 18.sp
                        )
                    },
                    value = title.value,
                    onValueChange = { title.value = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(15.dp))
                TextField(textStyle = TextStyle(color=Color.White),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = colorGray,
                        unfocusedContainerColor = colorGray,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(corner = CornerSize(15.dp)),
                    label = {
                        Text(
                            text = "Enter Description",
                            color = colorlightGray,
                            fontSize = 18.sp
                        )
                    },
                    value = desc.value,
                    onValueChange = { desc.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                )

            }

        }
    }
}