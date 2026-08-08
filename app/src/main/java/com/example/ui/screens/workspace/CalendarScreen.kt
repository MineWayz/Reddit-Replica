package com.example.ui.screens.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CalendarEventEntity
import com.example.ui.theme.SynapsePrimary
import com.example.viewmodel.SynapseViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarScreen(viewModel: SynapseViewModel) {
    val events by viewModel.allCalendarEvents.collectAsState()
    val isSynced by viewModel.isGoogleCalendarSynced.collectAsState()
    var selectedViewMode by remember { mutableStateOf("AGENDA") } // "AGENDA", "WEEK"
    var showAddEventDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Integrated Google Calendar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Synced study time blocking & deadlines", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            IconButton(
                onClick = { showAddEventDialog = true },
                modifier = Modifier.testTag("add_calendar_event_button")
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = "Add Event", tint = SynapsePrimary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Two-Way Google Sync Toggle Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(if (isSynced) SynapsePrimary else Color.Gray),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Sync, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text("Two-Way Google Sync", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(if (isSynced) "Google Calendar Connected" else "Local Only", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Switch(
                    checked = isSynced,
                    onCheckedChange = { viewModel.toggleGoogleCalendarSync() },
                    modifier = Modifier.testTag("google_sync_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // View Mode Selector Chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedViewMode == "AGENDA",
                onClick = { selectedViewMode = "AGENDA" },
                label = { Text("Agenda List") }
            )
            FilterChip(
                selected = selectedViewMode == "WEEK",
                onClick = { selectedViewMode = "WEEK" },
                label = { Text("Week Focus Blocks") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (events.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No upcoming review sessions or deadlines scheduled.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(events) { event ->
                    CalendarEventCard(event = event, onDelete = { viewModel.deleteCalendarEvent(event) })
                }
            }
        }
    }

    if (showAddEventDialog) {
        AddEventDialog(
            onDismiss = { showAddEventDialog = false },
            onAdd = { title, desc ->
                val now = System.currentTimeMillis()
                val event = CalendarEventEntity(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    description = desc,
                    startTimeMillis = now + 86400000,
                    endTimeMillis = now + 86400000 + 3600000,
                    category = "Study Block",
                    isSyncedToGoogle = isSynced
                )
                viewModel.insertCalendarEvent(event)
                viewModel.showToastMessage("Study block added to calendar")
                showAddEventDialog = false
            }
        )
    }
}

@Composable
fun CalendarEventCard(event: CalendarEventEntity, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(event.startTimeMillis))

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.width(4.dp).height(40.dp).background(SynapsePrimary, RoundedCornerShape(2.dp))
                )
                Column {
                    Text(event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(dateStr, style = MaterialTheme.typography.labelSmall, color = SynapsePrimary)
                    if (event.description.isNotBlank()) {
                        Text(event.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun AddEventDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Focus Study Session") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description / Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onAdd(title, desc) }) {
                Text("Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
