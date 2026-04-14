package com.filip.hairstudio.ui.screens.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDaysOffScreen(navController: NavController) {

    val db = FirebaseFirestore.getInstance()

    var daysOff by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var newDay by remember { mutableStateOf("") }

    LaunchedEffect(true) {
        db.collection("days_off")
            .get()
            .addOnSuccessListener { snap ->
                daysOff = snap.documents.mapNotNull { it.getString("date") }
                loading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Zile libere") })
        }
    ) { padding ->

        if (loading) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            OutlinedTextField(
                value = newDay,
                onValueChange = { newDay = it },
                label = { Text("Adaugă zi liberă (ex: 2026-04-15)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (newDay.isNotBlank()) {
                        val data = mapOf("date" to newDay)

                        db.collection("days_off")
                            .document(newDay)
                            .set(data)
                            .addOnSuccessListener {
                                daysOff = daysOff + newDay
                                newDay = ""
                            }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Adaugă zi liberă")
            }

            Divider()

            if (daysOff.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nu există zile libere.")
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    daysOff.forEach { day ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF962fbf).copy(alpha = 0.15f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(20.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Șterge",
                                    tint = Color.Red,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable {
                                            db.collection("days_off")
                                                .document(day)
                                                .delete()
                                                .addOnSuccessListener {
                                                    daysOff = daysOff - day
                                                }
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
