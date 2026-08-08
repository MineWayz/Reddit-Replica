package com.example.ui.screens.profile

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
import com.example.ui.theme.SynapsePrimary
import com.example.viewmodel.SynapseViewModel

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val type: String // "COMMUNITY", "TEST", "CALENDAR"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileInboxScreen(viewModel: SynapseViewModel) {
    val notes by viewModel.allNotes.collectAsState()
    val testResults by viewModel.allTestResults.collectAsState()
    val calendarEvents by viewModel.allCalendarEvents.collectAsState()

    val mockNotifications = remember {
        listOf(
            NotificationItem("n1", "Community Reply in r/MachineLearning", "u/PyTorchDev replied to your comment on Self-Attention.", "10m ago", "COMMUNITY"),
            NotificationItem("n2", "AI Test Result Recorded", "You scored 100% on Practice Quiz: Graph Algorithms!", "2h ago", "TEST"),
            NotificationItem("n3", "Upcoming Focus Study Session", "Machine Learning Exam review in 3 days. Google Calendar synced.", "1d ago", "CALENDAR")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Inbox", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card Header
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth().testTag("profile_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(SynapsePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(40.dp))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text("u/StudentPro", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Synapse Scholar • Member since 2026", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Karma & Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("546", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SynapsePrimary)
                                Text("Karma", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${notes.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SynapsePrimary)
                                Text("Notes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${testResults.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SynapsePrimary)
                                Text("Quizzes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${calendarEvents.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SynapsePrimary)
                                Text("Scheduled", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Inbox & Notifications Header
            item {
                Text("Notifications & Community Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(mockNotifications) { notif ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SynapsePrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (notif.type) {
                                    "COMMUNITY" -> Icons.Filled.Forum
                                    "TEST" -> Icons.Filled.Quiz
                                    else -> Icons.Filled.CalendarMonth
                                },
                                contentDescription = null,
                                tint = SynapsePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(notif.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Text(notif.time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
