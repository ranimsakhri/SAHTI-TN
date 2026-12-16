package tn.sahti.mobile.utils

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Calendar

@Composable
fun SahtiDateField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minToday: Boolean = false,
    maxToday: Boolean = false,
    minDate: java.time.LocalDate? = null,
    maxDate: java.time.LocalDate? = null,
) {
    val context = LocalContext.current
    val initial = runCatching { java.time.LocalDate.parse(value) }.getOrElse { java.time.LocalDate.now() }
    val openPicker = {
        DatePickerDialog(context, { _, year, month, day ->
            onValueChange("%04d-%02d-%02d".format(year, month + 1, day))
        }, initial.year, initial.monthValue - 1, initial.dayOfMonth).apply {
            val zone = java.time.ZoneId.systemDefault()
            if (minToday) datePicker.minDate = Calendar.getInstance().timeInMillis
            else minDate?.let { datePicker.minDate = it.atStartOfDay(zone).toInstant().toEpochMilli() }
            if (maxToday) datePicker.maxDate = Calendar.getInstance().timeInMillis
            else maxDate?.let { datePicker.maxDate = it.atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli() }
        }.show()
    }
    Box {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Text("▦", color = Color(0xFF214B39)) },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.matchParentSize().clickable(onClick = openPicker))
    }
}

@Composable
fun ChoiceField(label: String, value: String, options: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == value }?.second ?: value
    Column {
        Text(label, color = Color(0xFF68756D), style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(selectedLabel)
                    Text("⌄", color = Color(0xFF68756D))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (code, title) -> DropdownMenuItem(text = { Text(title) }, onClick = { onSelect(code); expanded = false }) }
            }
        }
    }
}
