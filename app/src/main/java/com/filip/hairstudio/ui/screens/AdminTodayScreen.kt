package com.filip.hairstudio.ui.screens.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTodayScreen(navController: NavController) {

    val db = FirebaseFirestore.getInstance()

    // 🔥 Data de azi în formatul tău: 15/4/2026
    val today = remember {
        val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        sdf.format(Date())
    }

    data class AppointmentUi(
        val id: String,
        val email: String,
        val time: String,
        val service: String
    )

    var appointments by remember { mutableStateOf<List<AppointmentUi>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    // 🔥 1. Luăm programările de azi
    LaunchedEffect(true) {
        db.collection("appointments")
            .whereEqualTo("date", today)
            .get()
            .addOnSuccessListener { snap ->

                appointments = snap.documents.map { doc ->
                    AppointmentUi(
                        id = doc.id,
                        email = doc.getString("user") ?: "",
                        time = doc.getString("time") ?: "--:--",
                        service = doc.getString("service") ?: "Serviciu nespecificat"
                    )
                }

                loading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Programări de azi ($today)") }
            )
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

        if (appointments.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Nu există programări astăzi.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            appointments.forEach { appt ->

                // 🔥 2. Luăm numele și telefonul din USERS după email
                var name by remember { mutableStateOf("Client necunoscut") }
                var phone by remember { mutableStateOf("Fără număr") }

                LaunchedEffect(appt.email) {
                    if (appt.email.isNotEmpty()) {
                        db.collection("users")
                            .whereEqualTo("email", appt.email)
                            .get()
                            .addOnSuccessListener { snap ->
                                if (!snap.isEmpty) {
                                    val userDoc = snap.documents.first()
                                    name = userDoc.getString("name") ?: "Client"
                                    phone = userDoc.getString("phone") ?: "Fără număr"
                                }
                            }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF4f5bd5).copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth()
                    ) {

                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Telefon: $phone",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )

                        Text(
                            text = "${appt.time} — ${appt.service}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Șterge",
                                tint = Color.Red,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable {
                                        db.collection("appointments")
                                            .document(appt.id)
                                            .delete()
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}
