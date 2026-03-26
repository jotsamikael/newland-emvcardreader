package com.example.reademv.ui.coreservices.emvcard.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reademv.emvl3.Emvl3FlowState

/**
 * Format PAN for display (mask all digits except last 4)
 * Example: "1234567890123456" -> "**** **** **** 3456"
 */
fun formatPanForDisplay(pan: String): String {
    if (pan.length < 4) return pan
    val last4 = pan.takeLast(4)
    val masked = "*".repeat(maxOf(0, pan.length - 4))
    // Format with spaces every 4 digits for readability
    return buildString {
        var count = 0
        masked.forEach { char ->
            if (count > 0 && count % 4 == 0) append(" ")
            append(char)
            count++
        }
        if (masked.isNotEmpty()) append(" ")
        append(last4)
    }
}

/**
 * Selection Dialog Composable
 */
@Composable
fun SelectionDialog(
    state: Emvl3FlowState.SelectionDialogState?,
    onDismiss: () -> Unit
) {
    state?.let { dialogState ->
        var selectedIndex by remember { mutableIntStateOf(0) }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(dialogState.title) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    dialogState.items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selectedIndex == index,
                                    onClick = { selectedIndex = index }
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedIndex == index,
                                onClick = { selectedIndex = index }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    dialogState.onSelected(selectedIndex)
                }) {
                    Text("Sure")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    dialogState.onCancelled()
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Confirm Dialog Composable
 */
@Composable
fun ConfirmDialog(
    state: Emvl3FlowState.ConfirmDialogState?,
    onDismiss: () -> Unit
) {
    state?.let { dialogState ->
        val isPanConfirmation = dialogState.title == "CardNumberConFirm"
        val displayMessage = if (isPanConfirmation) {
            formatPanForDisplay(dialogState.message)
        } else {
            dialogState.message
        }
        
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { 
                Text(
                    text = if (isPanConfirmation) "Confirm Card Number" else dialogState.title,
                    fontWeight = FontWeight.Bold
                ) 
            },
            text = { 
                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    if (isPanConfirmation) {
                        Text(
                            text = "Please confirm the card number:",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Text(
                            text = displayMessage,
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Text(
                            text = displayMessage,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    dialogState.onConfirmed()
                }) {
                    Text(if (isPanConfirmation) "Confirm" else "Sure")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    dialogState.onCancelled()
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}