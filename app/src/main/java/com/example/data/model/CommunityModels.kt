package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sub_synapses")
data class SubSynapseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val displayName: String,
    val description: String,
    val memberCount: Int = 1250,
    val category: String,
    val iconName: String = "Code"
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey val id: String,
    val subSynapseId: String,
    val author: String,
    val authorAvatarUrl: String = "",
    val title: String,
    val content: String,
    val postType: String = "TEXT", // "TEXT", "RESOURCE_NOTE", "RESOURCE_TEST", "LINK"
    val resourceRefId: String? = null,
    val upvotes: Int = 0,
    val downvotes: Int = 0,
    val userVote: Int = 0, // 1 = upvoted, -1 = downvoted, 0 = neutral
    val summary: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val commentCount: Int = 0
)

@Entity(tableName = "community_comments")
data class CommunityCommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val parentCommentId: String? = null,
    val author: String,
    val content: String,
    val upvotes: Int = 0,
    val userVote: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class PostWithSubSynapse(
    val post: CommunityPostEntity,
    val subSynapseName: String
)
