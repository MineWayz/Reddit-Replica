package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SynapsePrimary

enum class SynapseTab {
    HOME, WORKSPACE, PROFILE
}

@Composable
fun SynapseBottomBar(
    currentTab: SynapseTab,
    onTabSelected: (SynapseTab) -> Unit,
    onAssistantClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Feed Tab
                NavigationBarItem(
                    selected = currentTab == SynapseTab.HOME,
                    onClick = { onTabSelected(SynapseTab.HOME) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == SynapseTab.HOME) Icons.Filled.DynamicFeed else Icons.Outlined.DynamicFeed,
                            contentDescription = "Home Feed"
                        )
                    },
                    label = { Text("Feed") },
                    modifier = Modifier.testTag("tab_home")
                )

                // Workspace Hub Tab
                NavigationBarItem(
                    selected = currentTab == SynapseTab.WORKSPACE,
                    onClick = { onTabSelected(SynapseTab.WORKSPACE) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == SynapseTab.WORKSPACE) Icons.Filled.AutoAwesomeMosaic else Icons.Outlined.AutoAwesomeMosaic,
                            contentDescription = "Workspace"
                        )
                    },
                    label = { Text("Workspace") },
                    modifier = Modifier.testTag("tab_workspace")
                )

                // Spacer for Floating AI Assistant Button
                Spacer(modifier = Modifier.width(56.dp))

                // Profile / Inbox Tab
                NavigationBarItem(
                    selected = currentTab == SynapseTab.PROFILE,
                    onClick = { onTabSelected(SynapseTab.PROFILE) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == SynapseTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text("Profile") },
                    modifier = Modifier.testTag("tab_profile")
                )
            }

            // Global Synapse AI Assistant Floating Button
            FloatingActionButton(
                onClick = onAssistantClick,
                shape = CircleShape,
                containerColor = SynapsePrimary,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-16).dp)
                    .testTag("global_ai_assistant_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Synapse AI Assistant",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
