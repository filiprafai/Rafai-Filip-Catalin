package com.filip.hairstudio.ui.screens.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDaysScreen(navController: NavController) {

    val db = FirebaseFirestore.getInstance()
    var days by remember { mutableStateOf<List<Pair<String, Int>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(true) {
        db.collection("appointments")
            .get()
            .addOnSuccessListener { snap ->
                val map = mutableMapOf<String, Int>()

                for (doc in snap.documents) {
                    val date = doc.getString("date") ?: continue
                    map[date] = (map[date] ?: 0) + 1
                }

                days = map.entries
                    .sortedBy { it.key }
                    .map { it.key to it.value }

                loading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Zile cu programări") })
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

        if (days.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Nu există programări.")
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

            days.forEach { (date, count) ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val encodedDate = URLEncoder.encode(date, StandardCharsets.UTF_8.toString())
                            navController.navigate("admin_day_details/$encodedDate")
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF4f5bd5).copy(alpha = 0.15f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = Color(0xFF4f5bd5),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = date,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Text(
                            text = "$count programări",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4f5bd5)
                        )
                    }
                }
            }
        }
    }
}
