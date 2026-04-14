package com.filip.hairstudio.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToLogin: () -> Unit,
    navController: NavController
) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser

    var selectedService by remember { mutableStateOf("") }
    var selectedPrice by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }

    var bookedHours by remember { mutableStateOf(listOf<String>()) }
    var daysOff by remember { mutableStateOf(listOf<String>()) }

    var showCalendar by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState()
    var showSheet by remember { mutableStateOf(false) }

    val services = listOf(
        "Tuns" to "40 lei",
        "Barbă" to "30 lei",
        "Tuns + Barbă" to "60 lei",
        "Spălat + Styling" to "20 lei"
    )

    // 🔥 Load zile libere
    LaunchedEffect(true) {
        db.collection("days_off").get().addOnSuccessListener { snap ->
            daysOff = snap.documents.mapNotNull { it.getString("date") }
        }
    }

    // 🔥 Load ore ocupate
    LaunchedEffect(selectedDate) {
        if (selectedDate.isNotEmpty()) {
            db.collection("appointments")
                .whereEqualTo("date", selectedDate)
                .get()
                .addOnSuccessListener { snap ->
                    bookedHours = snap.documents.mapNotNull { it.getString("time") }
                }
        }
    }

    // 🔥 Generare ore
    fun generateAvailableHours(serviceDuration: Int): List<String> {
        val result = mutableListOf<String>()

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 9)
        calendar.set(Calendar.MINUTE, 0)

        val endCalendar = Calendar.getInstance()
        endCalendar.set(Calendar.HOUR_OF_DAY, 17)
        endCalendar.set(Calendar.MINUTE, 15)

        while (calendar.before(endCalendar)) {

            val hour = String.format(
                "%02d:%02d",
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE)
            )

            // 🔥 Pauza 12:30 - 13:15
            if (!(hour >= "12:30" && hour < "13:15")) {

                // 🔥 Eliminăm orele ocupate
                if (!bookedHours.contains(hour)) {
                    result.add(hour)
                }
            }

            calendar.add(Calendar.MINUTE, serviceDuration)
        }

        return result
    }

    val hours by remember(selectedService, bookedHours) {
        mutableStateOf(
            if (selectedService.isNotEmpty())
                generateAvailableHours(
                    when (selectedService) {
                        "Tuns" -> 45
                        "Barbă" -> 20
                        "Tuns + Barbă" -> 60
                        else -> 45
                    }
                )
            else emptyList()
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Programare") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // 🔥 1. SERVICIU
            Text(
                "Alege serviciul",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            services.forEach { (service, price) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedService = service
                            selectedPrice = price
                            selectedDate = ""
                            selectedTime = ""
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        if (selectedService == service)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(service)
                        Text(price)
                    }
                }
            }

            // 🔥 2. BUTON DESCHIDERE CALENDAR POP-UP
            if (selectedService.isNotEmpty()) {
                Button(
                    onClick = { showCalendar = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (selectedDate.isEmpty()) "Alege data" else "Data: $selectedDate")
                }
            }

            // 🔥 3. SELECTARE ORĂ
            if (selectedDate.isNotEmpty()) {
                Button(
                    onClick = { showSheet = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (selectedTime.isEmpty()) "Alege ora" else "Ora: $selectedTime")
                }
            }

            // 🔥 4. CONFIRMĂ PROGRAMAREA
            if (selectedTime.isNotEmpty()) {
                Button(
                    onClick = {
                        val data = hashMapOf(
                            "user" to user?.email,
                            "date" to selectedDate,
                            "time" to selectedTime,
                            "service" to selectedService,
                            "price" to selectedPrice,
                            "timestamp" to System.currentTimeMillis()
                        )

                        db.collection("appointments")
                            .add(data)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Programare făcută!", Toast.LENGTH_SHORT).show()
                                selectedService = ""
                                selectedDate = ""
                                selectedTime = ""
                            }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Confirmă programarea")
                }
            }
        }
    }

    // 🔥 POP-UP CALENDAR
    if (showCalendar) {
        DatePickerCustom(
            daysOff = daysOff,
            onDismiss = { showCalendar = false },
            onDateSelected = { date ->
                selectedDate = date
                selectedTime = ""
            }
        )
    }

    // 🔥 BOTTOMSHEET ORE
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState
        ) {

            Text(
                "Alege ora",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(20.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                hours.forEach { hour ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedTime = hour
                                showSheet = false
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            if (selectedTime == hour)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(hour, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}
