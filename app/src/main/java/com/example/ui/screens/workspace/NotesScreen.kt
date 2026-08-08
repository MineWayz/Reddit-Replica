package com.example.ui.screens.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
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
import com.example.data.model.NoteEntity
import com.example.ui.theme.SynapsePrimary
import com.example.viewmodel.SynapseViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    viewModel: SynapseViewModel,
    onGenerateTestFromNote: (String, String) -> Unit
) {
    val notes by viewModel.allNotes.collectAsState()
    var selectedNote by remember { mutableStateOf<NoteEntity?>(null) }
    var isEditing by remember { mutableStateOf(false) }

    // Editor fields
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }

    val isProcessingAi by viewModel.isProcessingAiNoteAction.collectAsState()
    var isRecordingAudio by remember { mutableStateOf(false) }
    var recordDurationSeconds by remember { mutableStateOf(0) }

    // Audio recording timer simulation
    LaunchedEffect(isRecordingAudio) {
        if (isRecordingAudio) {
            recordDurationSeconds = 0
            while (isRecordingAudio) {
                delay(1000)
                recordDurationSeconds++
            }
        }
    }

    LaunchedEffect(selectedNote) {
        selectedNote?.let {
            noteTitle = it.title
            noteContent = it.content
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (isEditing || selectedNote != null) {
            // Note Editor View
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    selectedNote = null
                    isEditing = false
                }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back to Notes")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Generate Test From Note Button
                    Button(
                        onClick = {
                            if (noteTitle.isNotBlank()) {
                                onGenerateTestFromNote(noteTitle, noteContent)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SynapsePrimary),
                        modifier = Modifier.testTag("generate_test_from_note_button")
                    ) {
                        Icon(Icons.Filled.Quiz, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Generate Quiz")
                    }

                    // Save Note Button
                    IconButton(
                        onClick = {
                            viewModel.saveNote(noteTitle, noteContent, selectedNote?.id)
                            viewModel.showToastMessage("Note saved to workspace")
                        },
                        modifier = Modifier.testTag("save_note_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = "Save Note", tint = SynapsePrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // AI Sidekick Toolbar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = SynapsePrimary, modifier = Modifier.size(16.dp))
                        Text("AI Sidekick Toolbar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SynapsePrimary)
                        if (isProcessingAi) {
                            Spacer(modifier = Modifier.width(8.dp))
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            AssistChip(
                                onClick = {
                                    viewModel.applyAiNoteAction("SIMPLIFY", noteContent) { simplified ->
                                        noteContent = "$noteContent\n\n--- 🤖 AI Simplified ---\n$simplified"
                                    }
                                },
                                label = { Text("Simplify") },
                                leadingIcon = { Icon(Icons.Filled.Compress, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    viewModel.applyAiNoteAction("EXPAND", noteContent) { expanded ->
                                        noteContent = "$noteContent\n\n--- 🤖 AI Deep Dive ---\n$expanded"
                                    }
                                },
                                label = { Text("Expand") },
                                leadingIcon = { Icon(Icons.Filled.UnfoldMore, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    viewModel.applyAiNoteAction("FLASHCARDS", noteContent) { flashcards ->
                                        noteContent = "$noteContent\n\n--- 🎴 Flashcards ---\n$flashcards"
                                    }
                                },
                                label = { Text("Flashcards") },
                                leadingIcon = { Icon(Icons.Filled.Style, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    viewModel.applyAiNoteAction("TRANSLATE", noteContent) { translated ->
                                        noteContent = "$noteContent\n\n--- 🌐 Spanish Translation ---\n$translated"
                                    }
                                },
                                label = { Text("Translate") },
                                leadingIcon = { Icon(Icons.Filled.Translate, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Audio Lecture & Voice Transcript Sync Card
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
                        Icon(
                            imageVector = if (isRecordingAudio) Icons.Outlined.Stop else Icons.Outlined.Mic,
                            contentDescription = "Audio Sync",
                            tint = if (isRecordingAudio) Color.Red else SynapsePrimary
                        )
                        Column {
                            Text(
                                text = if (isRecordingAudio) "Recording Lecture Audio (${recordDurationSeconds}s)..." else "Audio / Lecture Transcript Sync",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "AI transcribes & formats directly into bullet notes",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!isRecordingAudio) {
                                isRecordingAudio = true
                            } else {
                                isRecordingAudio = false
                                viewModel.processAudioLectureRecord("Lecture sample recording on Organic Chemistry substitution mechanics and polar aprotic solvents") { formatted ->
                                    noteContent = "$noteContent\n\n$formatted"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecordingAudio) Color.Red else SynapsePrimary
                        ),
                        modifier = Modifier.testTag("audio_record_button")
                    ) {
                        Text(if (isRecordingAudio) "Stop & Sync" else "Record")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title Input
            OutlinedTextField(
                value = noteTitle,
                onValueChange = { noteTitle = it },
                placeholder = { Text("Note Title (e.g. Organic Chemistry)") },
                modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
                textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Content Input (Block canvas)
            OutlinedTextField(
                value = noteContent,
                onValueChange = { noteContent = it },
                placeholder = { Text("Type study notes here... Use @OrganicChemistry or #ExamDate to link topics") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("note_content_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Two-Way Linking Hints Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SuggestionChip(
                    onClick = { noteContent += " @MachineLearning" },
                    label = { Text("@MachineLearning", fontSize = 11.sp) }
                )
                SuggestionChip(
                    onClick = { noteContent += " #ExamDate" },
                    label = { Text("#ExamDate", fontSize = 11.sp) }
                )
                SuggestionChip(
                    onClick = { noteContent += " @OrganicChemistry" },
                    label = { Text("@OrganicChemistry", fontSize = 11.sp) }
                )
            }
        } else {
            // Notes List View
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Workspace Notebook",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                FloatingActionButton(
                    onClick = {
                        selectedNote = null
                        noteTitle = ""
                        noteContent = ""
                        isEditing = true
                    },
                    containerColor = SynapsePrimary,
                    contentColor = Color.White,
                    modifier = Modifier.size(40.dp).testTag("new_note_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "New Note")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (notes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No notes in notebook yet. Tap + to create one!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notes) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedNote = note
                                    isEditing = true
                                }
                                .testTag("note_card_${note.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteNote(note.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete Note", tint = MaterialTheme.colorScheme.error)
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AssistChip(
                                        onClick = { },
                                        label = { Text("Saved Note", fontSize = 10.sp) },
                                        leadingIcon = { Icon(Icons.Filled.Article, null, modifier = Modifier.size(12.dp)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
