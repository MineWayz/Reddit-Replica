package com.example.ui.screens.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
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
import com.example.data.model.CommunityCommentEntity
import com.example.ui.theme.DownvoteBlue
import com.example.ui.theme.SynapsePrimary
import com.example.ui.theme.UpvoteOrange
import com.example.viewmodel.SynapseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    viewModel: SynapseViewModel,
    postId: String,
    onBack: () -> Unit,
    onNavigateToNotes: () -> Unit
) {
    val post by viewModel.selectedPost.collectAsState()
    val comments by viewModel.postComments.collectAsState()
    val isSummarizing by viewModel.isSummarizingThread.collectAsState()
    var commentInput by remember { mutableStateOf("") }

    LaunchedEffect(postId) {
        viewModel.selectPost(postId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Discussion Thread") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            post?.let { viewModel.exportPostToNotes(it) }
                            onNavigateToNotes()
                        }
                    ) {
                        Icon(Icons.Filled.NoteAdd, contentDescription = "Send to Notes")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (post == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val currentPost = post!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        // Author header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SynapsePrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Person, null, tint = SynapsePrimary)
                            }
                            Column {
                                Text(currentPost.author, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text("Community Post", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Title
                        Text(
                            text = currentPost.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Post Body
                        Text(
                            text = currentPost.content,
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // AI Thread Summarizer Top-of-Thread Button
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Filled.AutoAwesome, null, tint = SynapsePrimary)
                                        Text("AI Thread Summarizer", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Button(
                                        onClick = { viewModel.summarizeCurrentThread() },
                                        enabled = !isSummarizing,
                                        modifier = Modifier.testTag("ai_summarize_thread_button")
                                    ) {
                                        if (isSummarizing) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                        } else {
                                            Text(if (currentPost.summary.isNullOrBlank()) "Summarize Thread" else "Re-Summarize")
                                        }
                                    }
                                }

                                if (!currentPost.summary.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = currentPost.summary!!,
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Action Bar (Votes & Actions)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { viewModel.votePost(currentPost.id, 1) }) {
                                    Icon(
                                        Icons.Filled.ArrowUpward,
                                        null,
                                        tint = if (currentPost.userVote == 1) UpvoteOrange else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("${currentPost.upvotes}", fontWeight = FontWeight.Bold)
                                IconButton(onClick = { viewModel.votePost(currentPost.id, -1) }) {
                                    Icon(
                                        Icons.Filled.ArrowDownward,
                                        null,
                                        tint = if (currentPost.userVote == -1) DownvoteBlue else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.exportPostToNotes(currentPost)
                                    onNavigateToNotes()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                            ) {
                                Icon(Icons.Filled.NoteAdd, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Send to Notes")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Discussion (${comments.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (comments.isEmpty()) {
                        item {
                            Text("No comments yet. Start the discussion!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(comments) { comment ->
                            CommentCardItem(comment)
                        }
                    }
                }

                // Add Comment Row
                Surface(
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            placeholder = { Text("Add to discussion...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comment_input"),
                            shape = RoundedCornerShape(20.dp),
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                if (commentInput.isNotBlank()) {
                                    viewModel.addComment(currentPost.id, commentInput)
                                    commentInput = ""
                                }
                            },
                            modifier = Modifier
                                .background(SynapsePrimary, CircleShape)
                                .testTag("comment_submit_button")
                        ) {
                            Icon(Icons.Filled.Send, null, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommentCardItem(comment: CommunityCommentEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(SynapsePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(comment.author.takeLast(1).uppercase(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text(comment.author, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(comment.content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
