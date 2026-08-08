package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AiAssistantSheet
import com.example.ui.components.SynapseBottomBar
import com.example.ui.components.SynapseTab
import com.example.ui.components.ToastBanner
import com.example.ui.screens.feed.CommunityFeedScreen
import com.example.ui.screens.feed.PostDetailScreen
import com.example.ui.screens.profile.ProfileInboxScreen
import com.example.ui.screens.workspace.WorkspaceHubScreen
import com.example.ui.theme.SynapseTheme
import com.example.viewmodel.SynapseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SynapseTheme(darkTheme = true) {
                val viewModel: SynapseViewModel = viewModel()
                var currentTab by remember { mutableStateOf(SynapseTab.HOME) }
                var activePostIdDetail by remember { mutableStateOf<String?>(null) }
                var showAiAssistant by remember { mutableStateOf(false) }
                val toastMessage by viewModel.toastMessage.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        SynapseBottomBar(
                            currentTab = currentTab,
                            onTabSelected = { tab ->
                                activePostIdDetail = null
                                currentTab = tab
                            },
                            onAssistantClick = { showAiAssistant = true }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (activePostIdDetail != null) {
                            PostDetailScreen(
                                viewModel = viewModel,
                                postId = activePostIdDetail!!,
                                onBack = { activePostIdDetail = null },
                                onNavigateToNotes = {
                                    activePostIdDetail = null
                                    currentTab = SynapseTab.WORKSPACE
                                }
                            )
                        } else {
                            when (currentTab) {
                                SynapseTab.HOME -> {
                                    CommunityFeedScreen(
                                        viewModel = viewModel,
                                        onNavigateToDetail = { postId ->
                                            activePostIdDetail = postId
                                        }
                                    )
                                }
                                SynapseTab.WORKSPACE -> {
                                    WorkspaceHubScreen(viewModel = viewModel)
                                }
                                SynapseTab.PROFILE -> {
                                    ProfileInboxScreen(viewModel = viewModel)
                                }
                            }
                        }

                        // Global Toast Banner Overlay
                        ToastBanner(
                            message = toastMessage,
                            onDismiss = { viewModel.clearToastMessage() }
                        )
                    }

                    // Floating Global AI Assistant Bottom Sheet
                    if (showAiAssistant) {
                        AiAssistantSheet(
                            viewModel = viewModel,
                            onDismiss = { showAiAssistant = false }
                        )
                    }
                }
            }
        }
    }
}
