package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AnitistRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logFirestoreErrors(
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- CREATOR PROFILES ---

    fun observeMyProfile(userId: String): Flow<CreatorProfile?> = flow {
        val path = "creatorProfiles/$userId"
        emitAll(
            db.collection("creatorProfiles").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CreatorProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, path, userId)
        )
    }

    fun observePublicCreators(userId: String): Flow<List<CreatorProfile>> = flow {
        val path = "creatorProfiles"
        emitAll(
            db.collection("creatorProfiles")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CreatorProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun createCreatorProfile(
        username: String,
        displayName: String,
        creatorRole: String,
        bio: String,
        avatarData: String,
        coverData: String
    ): Result<Unit> {
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
        val cleanName = displayName.trim().take(40)
        val cleanBio = bio.trim().take(220)
        val path = "creatorProfiles/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            require(cleanUsername.length in 3..24) { "Username must be 3–24 lowercase letters, numbers, or underscores." }
            require(cleanName.isNotBlank()) { "Display name is required." }

            val payload = mapOf(
                "userId" to uid,
                "username" to cleanUsername,
                "displayName" to cleanName,
                "creatorRole" to (creatorRole.takeIf { it in AnitistConstants.CREATOR_ROLES } ?: "Illustrator"),
                "bio" to cleanBio,
                "avatarData" to avatarData.take(350_000),
                "coverData" to coverData.take(350_000),
                "followersCount" to 0L,
                "followingCount" to 0L,
                "postsCount" to 0L,
                "totalLikesCount" to 0L,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("creatorProfiles").document(uid).set(payload).await()

            // Initialize private user settings document
            val settingsPayload = mapOf(
                "userId" to uid,
                "privateAccount" to false,
                "allowDirectMessages" to true,
                "notificationsEnabled" to true,
                "showActivityStatus" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("private").document("settings")
                .set(settingsPayload).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCreatorProfile(
        username: String,
        displayName: String,
        creatorRole: String,
        bio: String,
        avatarData: String,
        coverData: String
    ): Result<Unit> {
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
        val cleanName = displayName.trim().take(40)
        val cleanBio = bio.trim().take(220)
        val path = "creatorProfiles/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            require(cleanUsername.length in 3..24) { "Username must be 3–24 lowercase characters." }
            require(cleanName.isNotBlank()) { "Display name is required." }
            db.collection("creatorProfiles").document(uid).update(
                mapOf(
                    "username" to cleanUsername,
                    "displayName" to cleanName,
                    "creatorRole" to (creatorRole.takeIf { it in AnitistConstants.CREATOR_ROLES } ?: "Illustrator"),
                    "bio" to cleanBio,
                    "avatarData" to avatarData.take(350_000),
                    "coverData" to coverData.take(350_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PRIVATE SETTINGS, BOOKMARKS, FOLLOWING, BLOCKED, NOTIFICATIONS ---

    fun observeUserSettings(userId: String): Flow<UserSettings> = flow {
        val path = "users/$userId/private/settings"
        emitAll(
            db.collection("users").document(userId).collection("private").document("settings")
                .snapshots()
                .map { snap ->
                    snap.toObject(UserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserSettings(userId = userId)
                }
                .logFirestoreErrors(OperationType.GET, path, userId)
        )
    }

    suspend fun updateUserSettings(
        privateAccount: Boolean,
        allowDirectMessages: Boolean,
        notificationsEnabled: Boolean,
        showActivityStatus: Boolean
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/private/settings"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("private").document("settings")
            val exists = ref.get().await().exists()
            if (exists) {
                ref.update(
                    mapOf(
                        "privateAccount" to privateAccount,
                        "allowDirectMessages" to allowDirectMessages,
                        "notificationsEnabled" to notificationsEnabled,
                        "showActivityStatus" to showActivityStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "privateAccount" to privateAccount,
                        "allowDirectMessages" to allowDirectMessages,
                        "notificationsEnabled" to notificationsEnabled,
                        "showActivityStatus" to showActivityStatus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeBookmarks(userId: String): Flow<List<Bookmark>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { it.toObjects(Bookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun toggleBookmark(postId: String, postTitle: String, currentlyBookmarked: Boolean): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/bookmarks/$postId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookmarks").document(postId)
            if (currentlyBookmarked) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "postId" to postId,
                        "postTitle" to postTitle.take(120),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeFollowing(userId: String): Flow<List<FollowingEdge>> = flow {
        val path = "users/$userId/following"
        emitAll(
            db.collection("users").document(userId).collection("following")
                .snapshots()
                .map { it.toObjects(FollowingEdge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun toggleFollow(
        myProfile: CreatorProfile,
        targetUserId: String,
        targetUsername: String,
        isCurrentlyFollowing: Boolean,
        isStarterCreator: Boolean
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/following/$targetUserId"
        return try {
            val uid = requireUserId()
            require(targetUserId != uid) { "You cannot follow yourself." }
            val followRef = db.collection("users").document(uid).collection("following").document(targetUserId)
            val myProfileRef = db.collection("creatorProfiles").document(uid)
            val delta = if (isCurrentlyFollowing) -1L else 1L

            if (isCurrentlyFollowing) {
                followRef.delete().await()
            } else {
                followRef.set(
                    mapOf(
                        "targetUserId" to targetUserId,
                        "targetUsername" to targetUsername.take(30),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val nextFollowing = (myProfile.followingCount + delta).coerceAtLeast(0L)
            myProfileRef.update(
                mapOf(
                    "followingCount" to nextFollowing,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (!isStarterCreator) {
                try {
                    db.collection("creatorProfiles").document(targetUserId).update(
                        mapOf(
                            "followersCount" to FieldValue.increment(delta),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    if (!isCurrentlyFollowing) {
                        sendNotification(
                            recipientId = targetUserId,
                            actorId = uid,
                            actorUsername = myProfile.username,
                            type = "follow",
                            targetId = uid,
                            message = "@${myProfile.username} started following your studio."
                        )
                    }
                } catch (_: Exception) {
                    // Best-effort peer counter update
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeBlockedUsers(userId: String): Flow<List<BlockedUser>> = flow {
        val path = "users/$userId/blocked"
        emitAll(
            db.collection("users").document(userId).collection("blocked")
                .snapshots()
                .map { it.toObjects(BlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun blockUser(targetUserId: String, targetUsername: String, reason: String = "Blocked by user"): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/blocked/$targetUserId"
        return try {
            val uid = requireUserId()
            require(targetUserId != uid) { "Cannot block yourself." }
            db.collection("users").document(uid).collection("blocked").document(targetUserId)
                .set(
                    mapOf(
                        "targetUserId" to targetUserId,
                        "targetUsername" to targetUsername.take(30),
                        "reason" to reason.take(160),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(targetUserId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/blocked/$targetUserId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("blocked").document(targetUserId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("notifications").document(notificationId)
                .update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun sendNotification(
        recipientId: String,
        actorId: String,
        actorUsername: String,
        type: String,
        targetId: String,
        message: String
    ) {
        if (recipientId == actorId || recipientId.startsWith("starter_")) return
        try {
            val docRef = db.collection("users").document(recipientId).collection("notifications").document()
            docRef.set(
                mapOf(
                    "actorId" to actorId,
                    "actorUsername" to actorUsername.take(30),
                    "type" to type,
                    "targetId" to targetId.take(128),
                    "message" to message.take(200),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$recipientId/notifications")
        }
    }

    // --- POSTS, LIKES & NESTED COMMENTS ---

    fun observePublicPosts(userId: String): Flow<List<Post>> = flow {
        val path = "posts"
        emitAll(
            db.collection("posts")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun createPost(
        author: CreatorProfile,
        postType: String,
        title: String,
        caption: String,
        mediaData: String,
        category: String,
        hashtags: List<String>
    ): Result<Unit> {
        val path = "posts"
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim().take(1000)
            require(cleanCaption.isNotBlank()) { "Caption or post text cannot be empty." }
            val cleanTags = hashtags.map { it.trim().removePrefix("#").lowercase() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(10)

            val docRef = db.collection("posts").document()
            val payload = mapOf(
                "authorId" to uid,
                "authorUsername" to author.username.take(30),
                "authorDisplayName" to author.displayName.take(40),
                "authorRole" to author.creatorRole.take(30),
                "authorAvatar" to author.avatarData.take(350_000),
                "postType" to (postType.takeIf { it in listOf("artwork", "discussion", "wip") } ?: "artwork"),
                "title" to title.trim().take(120),
                "caption" to cleanCaption,
                "mediaData" to mediaData.take(450_000),
                "category" to category.take(40),
                "hashtags" to cleanTags,
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            db.collection("creatorProfiles").document(uid).update(
                mapOf(
                    "postsCount" to (author.postsCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePost(
        postId: String,
        title: String,
        caption: String,
        category: String,
        hashtags: List<String>,
        mediaData: String
    ): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            val cleanCaption = caption.trim().take(1000)
            require(cleanCaption.isNotBlank()) { "Caption cannot be empty." }
            val cleanTags = hashtags.map { it.trim().removePrefix("#").lowercase() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(10)
            db.collection("posts").document(postId).update(
                mapOf(
                    "title" to title.trim().take(120),
                    "caption" to cleanCaption,
                    "category" to category.take(40),
                    "hashtags" to cleanTags,
                    "mediaData" to mediaData.take(450_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String, author: CreatorProfile): Result<Unit> {
        val path = "posts/$postId"
        return try {
            val uid = requireUserId()
            db.collection("posts").document(postId).delete().await()
            db.collection("creatorProfiles").document(uid).update(
                mapOf(
                    "postsCount" to (author.postsCount - 1L).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePostLike(
        post: Post,
        myProfile: CreatorProfile,
        currentlyLiked: Boolean
    ): Result<Unit> {
        if (post.starterContent) return Result.success(Unit)
        val path = "posts/${post.id}/likes/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("posts").document(post.id)
            val likeRef = postRef.collection("likes").document(uid)
            val delta = if (currentlyLiked) -1L else 1L

            if (currentlyLiked) {
                likeRef.delete().await()
            } else {
                likeRef.set(mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            postRef.update(
                mapOf(
                    "likesCount" to FieldValue.increment(delta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (!currentlyLiked && post.authorId != uid) {
                try {
                    db.collection("creatorProfiles").document(post.authorId).update(
                        mapOf(
                            "totalLikesCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } catch (_: Exception) {
                }
                sendNotification(
                    recipientId = post.authorId,
                    actorId = uid,
                    actorUsername = myProfile.username,
                    type = "like",
                    targetId = post.id,
                    message = "@${myProfile.username} liked your post \"${post.title.ifBlank { post.caption.take(30) }}\"."
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeComments(collectionName: String, parentId: String, userId: String): Flow<List<Comment>> = flow {
        val path = "$collectionName/$parentId/comments"
        emitAll(
            db.collection(collectionName).document(parentId).collection("comments")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Comment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun addComment(
        collectionName: String,
        parentId: String,
        parentAuthorId: String,
        myProfile: CreatorProfile,
        text: String,
        parentCommentId: String = ""
    ): Result<Unit> {
        val path = "$collectionName/$parentId/comments"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(500)
            require(cleanText.isNotBlank()) { "Comment cannot be empty." }
            val parentRef = db.collection(collectionName).document(parentId)
            val commentRef = parentRef.collection("comments").document()
            commentRef.set(
                mapOf(
                    "parentId" to parentId,
                    "authorId" to uid,
                    "authorUsername" to myProfile.username.take(30),
                    "authorAvatar" to myProfile.avatarData.take(350_000),
                    "parentCommentId" to parentCommentId.take(128),
                    "text" to cleanText,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            parentRef.update(
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            sendNotification(
                recipientId = parentAuthorId,
                actorId = uid,
                actorUsername = myProfile.username,
                type = if (parentCommentId.isBlank()) "comment" else "reply",
                targetId = parentId,
                message = "@${myProfile.username} ${if (parentCommentId.isBlank()) "commented" else "replied"}: \"${cleanText.take(60)}\""
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(collectionName: String, parentId: String, commentId: String): Result<Unit> {
        val path = "$collectionName/$parentId/comments/$commentId"
        return try {
            requireUserId()
            val parentRef = db.collection(collectionName).document(parentId)
            parentRef.collection("comments").document(commentId).delete().await()
            parentRef.update(
                mapOf(
                    "commentsCount" to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- REELS ---

    fun observePublicReels(userId: String): Flow<List<Reel>> = flow {
        val path = "reels"
        emitAll(
            db.collection("reels")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Reel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun createReel(
        author: CreatorProfile,
        title: String,
        caption: String,
        videoUri: String,
        coverMedia: String,
        audioTrack: String,
        motionStyle: String,
        hashtags: List<String>
    ): Result<Unit> {
        val path = "reels"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotBlank()) { "Reel title is required." }
            val cleanTags = hashtags.map { it.trim().removePrefix("#").lowercase() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(10)
            db.collection("reels").document().set(
                mapOf(
                    "authorId" to uid,
                    "authorUsername" to author.username.take(30),
                    "authorDisplayName" to author.displayName.take(40),
                    "authorAvatar" to author.avatarData.take(350_000),
                    "title" to cleanTitle,
                    "caption" to caption.trim().take(400),
                    "videoUri" to videoUri.take(500),
                    "coverMedia" to coverMedia.take(350_000),
                    "audioTrack" to audioTrack.trim().ifBlank { "Original Creator Audio" }.take(80),
                    "motionStyle" to (motionStyle.takeIf { it in listOf("video", "ken_burns", "manga_pan", "ink_pulse") } ?: "ken_burns"),
                    "hashtags" to cleanTags,
                    "likesCount" to 0L,
                    "commentsCount" to 0L,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReel(reelId: String): Result<Unit> {
        val path = "reels/$reelId"
        return try {
            requireUserId()
            db.collection("reels").document(reelId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleReelLike(reel: Reel, myProfile: CreatorProfile, currentlyLiked: Boolean): Result<Unit> {
        if (reel.starterContent) return Result.success(Unit)
        val path = "reels/${reel.id}/likes/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val reelRef = db.collection("reels").document(reel.id)
            val likeRef = reelRef.collection("likes").document(uid)
            val delta = if (currentlyLiked) -1L else 1L
            if (currentlyLiked) {
                likeRef.delete().await()
            } else {
                likeRef.set(mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            reelRef.update(
                mapOf(
                    "likesCount" to FieldValue.increment(delta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!currentlyLiked) {
                sendNotification(
                    recipientId = reel.authorId,
                    actorId = uid,
                    actorUsername = myProfile.username,
                    type = "like",
                    targetId = reel.id,
                    message = "@${myProfile.username} liked your reel \"${reel.title}\"."
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- COLLAB PROJECTS & REQUESTS / INVITATIONS ---

    fun observePublicCollabs(userId: String): Flow<List<CollabProject>> = flow {
        val path = "collabs"
        emitAll(
            db.collection("collabs")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CollabProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeMyCollabRequests(userId: String): Flow<List<CollabRequest>> = flow {
        val path = "collabRequests"
        emitAll(
            db.collection("collabRequests")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CollabRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun createCollabProject(
        author: CreatorProfile,
        title: String,
        description: String,
        genreTag: String,
        rolesNeeded: List<String>
    ): Result<Unit> {
        val path = "collabs"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            val cleanDesc = description.trim().take(800)
            val cleanRoles = rolesNeeded.filter { it.isNotBlank() }.distinct().take(6)
            require(cleanTitle.length >= 3) { "Project title must be at least 3 characters." }
            require(cleanDesc.length >= 10) { "Description must be at least 10 characters." }
            require(cleanRoles.isNotEmpty()) { "Select at least one creator role needed." }

            db.collection("collabs").document().set(
                mapOf(
                    "authorId" to uid,
                    "authorUsername" to author.username.take(30),
                    "authorDisplayName" to author.displayName.take(40),
                    "authorAvatar" to author.avatarData.take(350_000),
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "genreTag" to genreTag.take(40),
                    "rolesNeeded" to cleanRoles,
                    "memberUids" to listOf(uid),
                    "status" to "open",
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCollabStatus(collabId: String, newStatus: String): Result<Unit> {
        val path = "collabs/$collabId"
        return try {
            requireUserId()
            db.collection("collabs").document(collabId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendCollabRequestOrInvite(
        collab: CollabProject,
        sender: CreatorProfile,
        recipientId: String,
        recipientUsername: String,
        requestType: String,
        role: String,
        message: String
    ): Result<Unit> {
        val path = "collabRequests"
        return try {
            val uid = requireUserId()
            require(recipientId != uid) { "Cannot send a request to yourself." }
            val cleanMsg = message.trim().take(300)
            require(cleanMsg.isNotBlank()) { "Please include a short note." }
            if (collab.starterContent) {
                return Result.success(Unit)
            }
            val reqRef = db.collection("collabRequests").document()
            reqRef.set(
                mapOf(
                    "collabId" to collab.id,
                    "collabTitle" to collab.title.take(100),
                    "requestType" to requestType,
                    "senderId" to uid,
                    "senderUsername" to sender.username.take(30),
                    "recipientId" to recipientId,
                    "recipientUsername" to recipientUsername.take(30),
                    "role" to role.take(40),
                    "message" to cleanMsg,
                    "status" to "pending",
                    "participantUids" to listOf(uid, recipientId),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            sendNotification(
                recipientId = recipientId,
                actorId = uid,
                actorUsername = sender.username,
                type = if (requestType == "invitation") "collab_invite" else "collab_request",
                targetId = collab.id,
                message = if (requestType == "invitation") {
                    "@${sender.username} invited you to join \"${collab.title}\" as $role."
                } else {
                    "@${sender.username} requested to join \"${collab.title}\" as $role."
                }
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToCollabRequest(
        request: CollabRequest,
        responder: CreatorProfile,
        accept: Boolean
    ): Result<Unit> {
        val path = "collabRequests/${request.id}"
        return try {
            val uid = requireUserId()
            val newStatus = if (accept) "accepted" else "declined"
            db.collection("collabRequests").document(request.id).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (accept) {
                val collabRef = db.collection("collabs").document(request.collabId)
                val snap = collabRef.get().await()
                val collab = snap.toObject(CollabProject::class.java)
                if (collab != null && collab.status != "closed") {
                    val memberToAdd = if (request.requestType == "invitation") uid else request.senderId
                    if (memberToAdd !in collab.memberUids && collab.memberUids.size < 10) {
                        collabRef.update(
                            mapOf(
                                "memberUids" to (collab.memberUids + memberToAdd),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
                sendNotification(
                    recipientId = request.senderId,
                    actorId = uid,
                    actorUsername = responder.username,
                    type = "collab_accepted",
                    targetId = request.collabId,
                    message = "@${responder.username} accepted your collaboration for \"${request.collabTitle}\"."
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- DIRECT MESSAGING ---

    fun observeConversations(userId: String): Flow<List<Conversation>> = flow {
        val path = "conversations"
        emitAll(
            db.collection("conversations")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeMessages(conversationId: String, userId: String): Flow<List<DirectMessage>> = flow {
        val path = "conversations/$conversationId/messages"
        emitAll(
            db.collection("conversations").document(conversationId).collection("messages")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun openOrCreateConversation(
        me: CreatorProfile,
        peer: CreatorProfile
    ): Result<String> {
        val sorted = listOf(me.userId, peer.userId).sorted()
        val convId = "${sorted[0]}_${sorted[1]}"
        val path = "conversations/$convId"
        return try {
            val uid = requireUserId()
            require(peer.userId != uid) { "Cannot message yourself." }
            val ref = db.collection("conversations").document(convId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val (aId, aName, bId, bName) = if (me.userId == sorted[0]) {
                    listOf(me.userId, me.username, peer.userId, peer.username)
                } else {
                    listOf(peer.userId, peer.username, me.userId, me.username)
                }
                ref.set(
                    mapOf(
                        "participantUids" to sorted,
                        "userAId" to aId,
                        "userAUsername" to aName.take(30),
                        "userBId" to bId,
                        "userBUsername" to bName.take(30),
                        "lastMessage" to "",
                        "lastSenderId" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendDirectMessage(
        conversation: Conversation,
        sender: CreatorProfile,
        text: String
    ): Result<Unit> {
        val path = "conversations/${conversation.id}/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotBlank()) { "Message cannot be empty." }
            val convRef = db.collection("conversations").document(conversation.id)
            convRef.collection("messages").document().set(
                mapOf(
                    "conversationId" to conversation.id,
                    "senderId" to uid,
                    "senderUsername" to sender.username.take(30),
                    "participantUids" to conversation.participantUids,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            convRef.update(
                mapOf(
                    "lastMessage" to cleanText.take(400),
                    "lastSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val peerId = conversation.peerId(uid)
            sendNotification(
                recipientId = peerId,
                actorId = uid,
                actorUsername = sender.username,
                type = "message",
                targetId = conversation.id,
                message = "@${sender.username} sent you a message."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- MODERATION REPORTS & ACCOUNT DELETION ---

    suspend fun submitReport(
        targetType: String,
        targetId: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val path = "reports"
        return try {
            val uid = requireUserId()
            db.collection("reports").document().set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to targetType,
                    "targetId" to targetId.take(128),
                    "reason" to reason.take(80),
                    "details" to details.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(): Result<Unit> {
        val path = "creatorProfiles/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            // Delete user's own posts
            val myPosts = db.collection("posts").whereEqualTo("authorId", uid).get().await()
            myPosts.documents.forEach { it.reference.delete().await() }
            // Delete user's own reels
            val myReels = db.collection("reels").whereEqualTo("authorId", uid).get().await()
            myReels.documents.forEach { it.reference.delete().await() }
            // Delete profile & private settings
            db.collection("users").document(uid).collection("private").document("settings").delete().await()
            db.collection("creatorProfiles").document(uid).delete().await()
            // Delete Firebase Auth user record if session is recent
            try {
                auth.currentUser?.delete()?.await()
            } catch (_: Exception) {
                auth.signOut()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
