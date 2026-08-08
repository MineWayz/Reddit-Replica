package com.example.ui.screens.workspace

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.viewmodel.SynapseViewModel

enum class WorkspaceSection {
    NOTES, TEST_MAKER, CALENDAR
}

@Composable
fun WorkspaceHubScreen(
    viewModel: SynapseViewModel,
    initialSection: WorkspaceSection = WorkspaceSection.NOTES
) {
    var activeSection by remember { mutableStateOf(initialSection) }
    var selectedNoteTitle by remember { mutableStateOf<String?>(null) }
    var selectedNoteText by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Workspace Top Tab Navigation
        TabRow(
            selectedTabIndex = activeSection.ordinal,
            modifier = Modifier.fillMaxWidth().testTag("workspace_tab_row")
        ) {
            Tab(
                selected = activeSection == WorkspaceSection.NOTES,
                onClick = { activeSection = WorkspaceSection.NOTES },
                text = { Text("Notes") },
                icon = { Icon(Icons.Filled.EditNote, contentDescription = null) },
                modifier = Modifier.testTag("workspace_tab_notes")
            )
            Tab(
                selected = activeSection == WorkspaceSection.TEST_MAKER,
                onClick = { activeSection = WorkspaceSection.TEST_MAKER },
                text = { Text("AI Test Maker") },
                icon = { Icon(Icons.Filled.Quiz, contentDescription = null) },
                modifier = Modifier.testTag("workspace_tab_test_maker")
            )
            Tab(
                selected = activeSection == WorkspaceSection.CALENDAR,
                onClick = { activeSection = WorkspaceSection.CALENDAR },
                text = { Text("Calendar") },
                icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                modifier = Modifier.testTag("workspace_tab_calendar")
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeSection) {
                WorkspaceSection.NOTES -> {
                    NotesScreen(
                        viewModel = viewModel,
                        onGenerateTestFromNote = { title, content ->
                            selectedNoteTitle = title
                            selectedNoteText = content
                            activeSection = WorkspaceSection.TEST_MAKER
                        }
                    )
                }
                WorkspaceSection.TEST_MAKER -> {
                    TestMakerScreen(
                        viewModel = viewModel,
                        prefilledSourceTitle = selectedNoteTitle,
                        prefilledSourceText = selectedNoteText
                    )
                }
                WorkspaceSection.CALENDAR -> {
                    CalendarScreen(viewModel = viewModel)
                }
            }
        }
    }
}
