package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

object AnitistConstants {
    val CREATOR_ROLES = listOf(
        "Illustrator",
        "Manga Artist",
        "Video Editor",
        "Traditional Artist",
        "Animator",
        "Story Writer",
        "Anime Fan"
    )

    val POST_CATEGORIES = listOf(
        "Anime Art",
        "Manga Discussion",
        "Fanart",
        "Traditional Ink",
        "Character Design",
        "AMV / Edit"
    )

    val COLLAB_GENRES = listOf(
        "Shonen",
        "Cyberpunk",
        "Seinen",
        "AMV Edit",
        "Slice of Life",
        "Dark Fantasy"
    )

    val COLLAB_ROLES = listOf(
        "Line Artist",
        "Colorist",
        "Storyboarder",
        "AMV Editor",
        "Background Artist",
        "Scriptwriter",
        "Sound Designer"
    )

    val REPORT_REASONS = listOf(
        "Stolen artwork / Uncredited repost",
        "Spam or self-promotion flood",
        "Harassment or hate speech",
        "Inappropriate or explicit content",
        "Impersonation"
    )
}

@Keep
@IgnoreExtraProperties
data class CreatorProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val creatorRole: String = "Illustrator",
    val bio: String = "",
    val avatarData: String = "",
    val coverData: String = "",
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val postsCount: Long = 0L,
    val totalLikesCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val privateAccount: Boolean = false,
    val allowDirectMessages: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val showActivityStatus: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val postId: String = "",
    val postTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowingEdge(
    @DocumentId val id: String = "",
    val targetUserId: String = "",
    val targetUsername: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlockedUser(
    @DocumentId val id: String = "",
    val targetUserId: String = "",
    val targetUsername: String = "",
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorUsername: String = "",
    val type: String = "like",
    val targetId: String = "",
    val message: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Post(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorRole: String = "Illustrator",
    val authorAvatar: String = "",
    val postType: String = "artwork",
    val title: String = "",
    val caption: String = "",
    val mediaData: String = "",
    val category: String = "Anime Art",
    val hashtags: List<String> = emptyList(),
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val starterContent: Boolean
        get() = id.startsWith("starter_")
}

@Keep
@IgnoreExtraProperties
data class Comment(
    @DocumentId val id: String = "",
    val parentId: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorAvatar: String = "",
    val parentCommentId: String = "",
    val text: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Reel(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorAvatar: String = "",
    val title: String = "",
    val caption: String = "",
    val videoUri: String = "",
    val coverMedia: String = "",
    val audioTrack: String = "",
    val motionStyle: String = "ken_burns",
    val hashtags: List<String> = emptyList(),
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val starterContent: Boolean
        get() = id.startsWith("starter_")
}

@Keep
@IgnoreExtraProperties
data class CollabProject(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorAvatar: String = "",
    val title: String = "",
    val description: String = "",
    val genreTag: String = "Cyberpunk",
    val rolesNeeded: List<String> = emptyList(),
    val memberUids: List<String> = emptyList(),
    val status: String = "open",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val starterContent: Boolean
        get() = id.startsWith("starter_")
}

@Keep
@IgnoreExtraProperties
data class CollabRequest(
    @DocumentId val id: String = "",
    val collabId: String = "",
    val collabTitle: String = "",
    val requestType: String = "join_request",
    val senderId: String = "",
    val senderUsername: String = "",
    val recipientId: String = "",
    val recipientUsername: String = "",
    val role: String = "",
    val message: String = "",
    val status: String = "pending",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val userAId: String = "",
    val userAUsername: String = "",
    val userBId: String = "",
    val userBUsername: String = "",
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun peerId(currentUserId: String): String =
        if (userAId == currentUserId) userBId else userAId

    fun peerUsername(currentUserId: String): String =
        if (userAId == currentUserId) userBUsername else userAUsername
}

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderUsername: String = "",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
