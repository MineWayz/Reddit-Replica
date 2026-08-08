package com.example.ui.screens.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CommunityPostEntity
import com.example.ui.theme.DownvoteBlue
import com.example.ui.theme.SynapsePrimary
import com.example.ui.theme.UpvoteOrange
import com.example.viewmodel.SynapseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityFeedScreen(
    viewModel: SynapseViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val subSynapses by viewModel.subSynapses.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val selectedSubId by viewModel.selectedSubSynapseId.collectAsState()
    var showCreatePostDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Synapse Communities",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showCreatePostDialog = true },
                        modifier = Modifier.testTag("create_post_button")
                    ) {
                        Icon(imageVector = Icons.Filled.AddComment, contentDescription = "New Post")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Hero Banner Asset
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(modifier = Modifier.height(110.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_community_banner_1786118085342),
                        contentDescription = "Community Banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            Text(
                                text = "Study Communities & Discussions",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Share notes, discuss topics & generate practice tests",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Sub-Synapses Filter Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedSubId == null,
                        onClick = { viewModel.selectSubSynapse(null) },
                        label = { Text("All Feeds") },
                        leadingIcon = { Icon(Icons.Filled.AllInclusive, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("chip_all_feeds")
                    )
                }
                items(subSynapses) { sub ->
                    FilterChip(
                        selected = selectedSubId == sub.id,
                        onClick = { viewModel.selectSubSynapse(sub.id) },
                        label = { Text(sub.displayName) },
                        leadingIcon = { Icon(Icons.Filled.Forum, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("chip_sub_${sub.id}")
                    )
                }
            }

            // Posts List
            if (posts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.DynamicFeed,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No posts in this feed yet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(posts) { post ->
                        PostCardItem(
                            post = post,
                            onPostClick = { onNavigateToDetail(post.id) },
                            onVote = { vote -> viewModel.votePost(post.id, vote) },
                            onExportToNotes = { viewModel.exportPostToNotes(post) },
                            onExportToCalendar = { viewModel.exportPostToCalendar(post) }
                        )
                    }
                }
            }
        }

        // New Post Dialog
        if (showCreatePostDialog) {
            CreatePostDialog(
                subSynapses = subSynapses,
                onDismiss = { showCreatePostDialog = false },
                onCreate = { subId, title, content, type ->
                    viewModel.createPost(subId, title, content, type)
                    showCreatePostDialog = false
                }
            )
        }
    }
}

@Composable
fun PostCardItem(
    post: CommunityPostEntity,
    onPostClick: () -> Unit,
    onVote: (Int) -> Unit,
    onExportToNotes: () -> Unit,
    onExportToCalendar: () -> Unit
) {
    var showExportMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPostClick() }
            .testTag("post_card_${post.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Post Author & Tag Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(SynapsePrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = SynapsePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = post.author,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Posted in Synapse Community",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box {
                    IconButton(onClick = { showExportMenu = true }) {
                        Icon(imageVector = Icons.Filled.MoreVert, contentDescription = "Export")
                    }
                    DropdownMenu(
                        expanded = showExportMenu,
                        onDismissRequest = { showExportMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Export to Workspace Notes") },
                            leadingIcon = { Icon(Icons.Filled.NoteAdd, null) },
                            onClick = {
                                showExportMenu = false
                                onExportToNotes()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Schedule Review in Calendar") },
                            leadingIcon = { Icon(Icons.Filled.CalendarMonth, null) },
                            onClick = {
                                showExportMenu = false
                                onExportToCalendar()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Post Type Badge
            if (post.postType != "TEXT") {
                AssistChip(
                    onClick = { },
                    label = {
                        Text(
                            text = if (post.postType == "RESOURCE_NOTE") "📄 Shared Note" else "⚡ Shared Quiz",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (post.postType == "RESOURCE_NOTE") Icons.Filled.Description else Icons.Filled.Quiz,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    modifier = Modifier.height(26.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Post Title & Body
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // AI Consensus Summary if present
            if (!post.summary.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.AutoAwesome, null, tint = SynapsePrimary, modifier = Modifier.size(14.dp))
                            Text("AI Thread Summary:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SynapsePrimary)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = post.summary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Upvote / Downvote & Comments Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Vote Control Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = { onVote(1) },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("upvote_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = "Upvote",
                                tint = if (post.userVote == 1) UpvoteOrange else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${post.upvotes}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (post.userVote == 1) UpvoteOrange else if (post.userVote == -1) DownvoteBlue else MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = { onVote(-1) },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("downvote_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowDownward,
                                contentDescription = "Downvote",
                                tint = if (post.userVote == -1) DownvoteBlue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Comment Count Button
                TextButton(
                    onClick = onPostClick,
                    modifier = Modifier.testTag("comments_${post.id}")
                ) {
                    Icon(imageVector = Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${post.commentCount} Comments")
                }
            }
        }
    }
}

@Composable
fun CreatePostDialog(
    subSynapses: List<com.example.data.model.SubSynapseEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String) -> Unit
) {
    var selectedSubId by remember { mutableStateOf(subSynapses.firstOrNull()?.id ?: "ml") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var postType by remember { mutableStateOf("TEXT") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Community Post", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_title_input")
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Content / Explanation") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("post_content_input"),
                    maxLines = 5
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = postType == "TEXT",
                        onClick = { postType = "TEXT" },
                        label = { Text("Text") }
                    )
                    FilterChip(
                        selected = postType == "RESOURCE_NOTE",
                        onClick = { postType = "RESOURCE_NOTE" },
                        label = { Text("Share Note") }
                    )
                    FilterChip(
                        selected = postType == "RESOURCE_TEST",
                        onClick = { postType = "RESOURCE_TEST" },
                        label = { Text("Share Quiz") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        onCreate(selectedSubId, title, content, postType)
                    }
                },
                modifier = Modifier.testTag("submit_post_button")
            ) {
                Text("Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
