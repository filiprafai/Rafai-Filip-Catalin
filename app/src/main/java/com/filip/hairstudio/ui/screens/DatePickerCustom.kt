package com.filip.hairstudio.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.dp
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerCustom(
    daysOff: List<String>,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    // 🔥 Interval permis: azi → azi + 30 zile
    val today = remember { Calendar.getInstance() }
    val maxDate = remember {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 30) }
    }

    // 🔥 Zile gri + neapăsabile
    val selectableDates = remember(daysOff) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val cal = Calendar.getInstance().apply { timeInMillis = utcTimeMillis }

                val day = cal.get(Calendar.DAY_OF_WEEK)
                val d = cal.get(Calendar.DAY_OF_MONTH)
                val m = cal.get(Calendar.MONTH) + 1
                val y = cal.get(Calendar.YEAR)

                val formatted = "$d/$m/$y"

                // ❌ Duminica
                if (day == Calendar.SUNDAY) return false

                // ❌ Zile libere
                if (daysOff.contains(formatted)) return false

                // ❌ Înainte de azi
                if (cal.before(today)) return false

                // ❌ După 30 zile
                if (cal.after(maxDate)) return false

                return true
            }
        }
    }

    val datePickerState = rememberDatePickerState(selectableDates = selectableDates)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                DatePicker(
                    state = datePickerState,
                    showModeToggle = false
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Anulează")
                    }

                    TextButton(
                        enabled = datePickerState.selectedDateMillis != null,
                        onClick = {
                            val millis = datePickerState.selectedDateMillis ?: return@TextButton
                            val cal = Calendar.getInstance().apply { timeInMillis = millis }

                            val d = cal.get(Calendar.DAY_OF_MONTH)
                            val m = cal.get(Calendar.MONTH) + 1
                            val y = cal.get(Calendar.YEAR)

                            onDateSelected("$d/$m/$y")
                            onDismiss()
                        }
                    ) {
                        Text("Selectează")
                    }
                }
            }
        }
    }
}
