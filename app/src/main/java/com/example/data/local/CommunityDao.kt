package com.example.data.local

import androidx.room.*
import com.example.data.model.CommunityCommentEntity
import com.example.data.model.CommunityPostEntity
import com.example.data.model.SubSynapseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityDao {
    @Query("SELECT * FROM sub_synapses")
    fun getAllSubSynapses(): Flow<List<SubSynapseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubSynapse(subSynapse: SubSynapseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubSynapses(subSynapses: List<SubSynapseEntity>)

    @Query("SELECT * FROM community_posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<CommunityPostEntity>>

    @Query("SELECT * FROM community_posts WHERE subSynapseId = :subSynapseId ORDER BY timestamp DESC")
    fun getPostsBySubSynapse(subSynapseId: String): Flow<List<CommunityPostEntity>>

    @Query("SELECT * FROM community_posts WHERE id = :postId")
    fun getPostById(postId: String): Flow<CommunityPostEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPostEntity)

    @Update
    suspend fun updatePost(post: CommunityPostEntity)

    @Query("SELECT * FROM community_comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: String): Flow<List<CommunityCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommunityCommentEntity)

    @Query("UPDATE community_posts SET summary = :summary WHERE id = :postId")
    suspend fun updatePostSummary(postId: String, summary: String)

    @Query("UPDATE community_posts SET upvotes = :upvotes, userVote = :userVote WHERE id = :postId")
    suspend fun updatePostVote(postId: String, upvotes: Int, userVote: Int)
}
