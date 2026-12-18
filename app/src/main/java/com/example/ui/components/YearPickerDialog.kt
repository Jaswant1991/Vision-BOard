package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils

@Composable
fun YearPickerDialog(
    currentYear: Int,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val systemCurrentYear = FormatUtils.currentYear()
    var yearInput by remember(currentYear) { mutableStateOf(currentYear.toString()) }
    val parsedYear = yearInput.toIntOrNull()
    val isValid = parsedYear != null && parsedYear in 2020..2050
    val presetYears = remember(systemCurrentYear) {
        ((systemCurrentYear - 1)..(systemCurrentYear + 4)).toList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("year_editor_dialog"),
        title = {
            Text(if (isHindi) "विज़न बोर्ड वर्ष चुनें / बदलें" else "Edit Vision Board Year")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isHindi) {
                        "अपना लक्ष्य वर्ष चुनें (डिफ़ॉल्ट वर्तमान वर्ष $systemCurrentYear है)।"
                    } else {
                        "Choose the planning year for your Vision Board, Manifesto, Goals, and Finance targets (2020–2050)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val next = ((parsedYear ?: currentYear) - 1).coerceIn(2020, 2050)
                            yearInput = next.toString()
                        },
                        enabled = (parsedYear ?: currentYear) > 2020,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("year_editor_dec")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Previous year")
                    }

                    OutlinedTextField(
                        value = yearInput,
                        onValueChange = { input ->
                            val digits = input.filter(Char::isDigit).take(4)
                            yearInput = digits
                        },
                        label = { Text(if (isHindi) "वर्ष (Year)" else "Year") },
                        singleLine = true,
                        isError = yearInput.isNotEmpty() && !isValid,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("year_editor_input")
                    )

                    FilledTonalIconButton(
                        onClick = {
                            val next = ((parsedYear ?: currentYear) + 1).coerceIn(2020, 2050)
                            yearInput = next.toString()
                        },
                        enabled = (parsedYear ?: currentYear) < 2050,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("year_editor_inc")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Next year")
                    }
                }

                if (yearInput.isNotEmpty() && !isValid) {
                    Text(
                        text = if (isHindi) "कृपया 2020 से 2050 के बीच का वर्ष दर्ज करें।" else "Enter a year between 2020 and 2050.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetYears.forEach { yr ->
                        FilterChip(
                            selected = parsedYear == yr,
                            onClick = { yearInput = yr.toString() },
                            label = { Text(if (yr == systemCurrentYear) "$yr (Now)" else "$yr") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    parsedYear?.takeIf { it in 2020..2050 }?.let(onSave)
                },
                enabled = isValid,
                modifier = Modifier.testTag("year_editor_save")
            ) {
                Text(if (isHindi) "वर्ष सहेजें" else "Apply Year")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "रद्द करें" else "Cancel")
            }
        }
    )
}
