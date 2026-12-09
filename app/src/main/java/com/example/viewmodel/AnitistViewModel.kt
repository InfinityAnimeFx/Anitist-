package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnitistRepository
import com.example.data.BlockedUser
import com.example.data.Bookmark
import com.example.data.CollabProject
import com.example.data.CollabRequest
import com.example.data.Comment
import com.example.data.Conversation
import com.example.data.CreatorProfile
import com.example.data.DirectMessage
import com.example.data.FollowingEdge
import com.example.data.NotificationItem
import com.example.data.Post
import com.example.data.Reel
import com.example.data.StarterShowcaseCatalog
import com.example.data.UiState
import com.example.data.UserSettings
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AnitistViewModel(
    private val repository: AnitistRepository,
    val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "AnitistVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    // Track local likes (works seamlessly for both Firestore posts and starter showcase items)
    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _likedReelIds = MutableStateFlow<Set<String>>(emptySet())
    val likedReelIds: StateFlow<Set<String>> = _likedReelIds.asStateFlow()

    // Local starter comments so commenting on curated starter content works cleanly too
    private val _starterComments = MutableStateFlow<Map<String, List<Comment>>>(emptyMap())

    // Active comments target: Pair(collectionName, parentId)
    private val _activeCommentTarget = MutableStateFlow<Pair<String, String>?>(null)

    // Active DM conversation ID
    private val _activeConversationId = MutableStateFlow<String?>(null)

    private fun <T> Flow<T>.toSafeUiState(defaultError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, defaultError, rootError)
                emit(UiState.Error(rootError.message ?: defaultError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private fun <T> Flow<T>.toSafeList(initial: T, logLabel: String): StateFlow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream error ($logLabel)", firestoreError ?: error)
            emit(initial)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = initial
        )

    // --- AUTH PROFILE STATE ---
    val myProfileState: StateFlow<UiState<CreatorProfile?>> =
        repository.observeMyProfile(currentUserId).toSafeUiState("Failed to load creator profile")

    val userSettings: StateFlow<UserSettings> =
        repository.observeUserSettings(currentUserId)
            .toSafeList(UserSettings(userId = currentUserId), "userSettings")

    val bookmarks: StateFlow<List<Bookmark>> =
        repository.observeBookmarks(currentUserId).toSafeList(emptyList(), "bookmarks")

    val following: StateFlow<List<FollowingEdge>> =
        repository.observeFollowing(currentUserId).toSafeList(emptyList(), "following")

    val blockedUsers: StateFlow<List<BlockedUser>> =
        repository.observeBlockedUsers(currentUserId).toSafeList(emptyList(), "blocked")

    val notifications: StateFlow<List<NotificationItem>> =
        repository.observeNotifications(currentUserId).toSafeList(emptyList(), "notifications")

    val unreadNotificationsCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    // --- MERGED LIVE FIRESTORE + CURATED SHOWCASE STREAMS (FILTERED BY BLOCKED USERS) ---

    private val rawCreators = repository.observePublicCreators(currentUserId)
        .toSafeList(emptyList(), "creators")

    val allCreators: StateFlow<List<CreatorProfile>> = combine(
        rawCreators,
        blockedUsers
    ) { remote, blocked ->
        val blockedIds = blocked.map { it.targetUserId }.toSet()
        (remote + StarterShowcaseCatalog.starterCreators)
            .distinctBy { it.userId }
            .filter { it.userId !in blockedIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StarterShowcaseCatalog.starterCreators)

    private val rawPosts = repository.observePublicPosts(currentUserId)
        .toSafeList(emptyList(), "posts")

    val allPosts: StateFlow<List<Post>> = combine(
        rawPosts,
        blockedUsers,
        _likedPostIds
    ) { remote, blocked, localLiked ->
        val blockedIds = blocked.map { it.targetUserId }.toSet()
        val starters = StarterShowcaseCatalog.starterPosts.map { p ->
            if (p.id in localLiked) p.copy(likesCount = p.likesCount + 1L) else p
        }
        (remote + starters)
            .filter { it.authorId !in blockedIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StarterShowcaseCatalog.starterPosts)

    private val rawReels = repository.observePublicReels(currentUserId)
        .toSafeList(emptyList(), "reels")

    val allReels: StateFlow<List<Reel>> = combine(
        rawReels,
        blockedUsers,
        _likedReelIds
    ) { remote, blocked, localLiked ->
        val blockedIds = blocked.map { it.targetUserId }.toSet()
        val starters = StarterShowcaseCatalog.starterReels.map { r ->
            if (r.id in localLiked) r.copy(likesCount = r.likesCount + 1L) else r
        }
        (remote + starters)
            .filter { it.authorId !in blockedIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StarterShowcaseCatalog.starterReels)

    private val rawCollabs = repository.observePublicCollabs(currentUserId)
        .toSafeList(emptyList(), "collabs")

    val allCollabs: StateFlow<List<CollabProject>> = combine(
        rawCollabs,
        blockedUsers
    ) { remote, blocked ->
        val blockedIds = blocked.map { it.targetUserId }.toSet()
        (remote + StarterShowcaseCatalog.starterCollabs)
            .filter { it.authorId !in blockedIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StarterShowcaseCatalog.starterCollabs)

    val myCollabRequests: StateFlow<List<CollabRequest>> =
        repository.observeMyCollabRequests(currentUserId).toSafeList(emptyList(), "collabRequests")

    val conversations: StateFlow<List<Conversation>> = combine(
        repository.observeConversations(currentUserId).toSafeList(emptyList(), "conversations"),
        blockedUsers
    ) { convs, blocked ->
        val blockedIds = blocked.map { it.targetUserId }.toSet()
        convs.filter { it.peerId(currentUserId) !in blockedIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val activeComments: StateFlow<List<Comment>> = combine(
        _activeCommentTarget.flatMapLatest { target ->
            if (target == null || target.second.startsWith("starter_")) {
                flowOf(emptyList())
            } else {
                repository.observeComments(target.first, target.second, currentUserId)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(emptyList())
                    }
            }
        },
        _activeCommentTarget,
        _starterComments,
        blockedUsers
    ) { remote, target, starterMap, blocked ->
        val blockedIds = blocked.map { it.targetUserId }.toSet()
        val list = if (target != null && target.second.startsWith("starter_")) {
            starterMap[target.second].orEmpty()
        } else {
            remote
        }
        list.filter { it.authorId !in blockedIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val activeMessages: StateFlow<List<DirectMessage>> = _activeConversationId
        .flatMapLatest { convId ->
            if (convId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeMessages(convId, currentUserId)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private fun currentProfileOrNull(): CreatorProfile? =
        (myProfileState.value as? UiState.Success)?.data

    fun emitMessage(msg: String) {
        _snackbarMessages.tryEmit(msg)
    }

    // --- PROFILE & ONBOARDING ACTIONS ---

    fun createProfile(
        username: String,
        displayName: String,
        creatorRole: String,
        bio: String,
        avatarData: String,
        coverData: String
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            _actionError.value = null
            val res = repository.createCreatorProfile(
                username, displayName, creatorRole, bio, avatarData, coverData
            )
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessages.tryEmit("Welcome to ANITIST, @$username.")
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to create creator profile."
            }
        }
    }

    fun updateProfile(
        username: String,
        displayName: String,
        creatorRole: String,
        bio: String,
        avatarData: String,
        coverData: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.updateCreatorProfile(
                username, displayName, creatorRole, bio, avatarData, coverData
            )
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessages.tryEmit("Profile updated.")
                onDone()
            }.onFailure {
                _snackbarMessages.tryEmit(it.localizedMessage ?: "Could not update profile.")
            }
        }
    }

    // --- POSTS & REELS ACTIONS ---

    fun publishPost(
        postType: String,
        title: String,
        caption: String,
        mediaData: String,
        category: String,
        hashtags: List<String>,
        onSuccess: () -> Unit
    ) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.createPost(me, postType, title, caption, mediaData, category, hashtags)
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessages.tryEmit("Published to ANITIST.")
                onSuccess()
            }.onFailure {
                _snackbarMessages.tryEmit(it.localizedMessage ?: "Failed to publish post.")
            }
        }
    }

    fun editPost(
        postId: String,
        title: String,
        caption: String,
        category: String,
        hashtags: List<String>,
        mediaData: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.updatePost(postId, title, caption, category, hashtags, mediaData)
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessages.tryEmit("Post updated.")
                onSuccess()
            }.onFailure {
                _snackbarMessages.tryEmit(it.localizedMessage ?: "Failed to update post.")
            }
        }
    }

    fun deletePost(postId: String) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            val res = repository.deletePost(postId, me)
            res.onSuccess { _snackbarMessages.tryEmit("Post deleted.") }
                .onFailure { _snackbarMessages.tryEmit("Could not delete post.") }
        }
    }

    fun togglePostLike(post: Post) {
        val me = currentProfileOrNull() ?: return
        val currentlyLiked = post.id in _likedPostIds.value
        _likedPostIds.value = if (currentlyLiked) _likedPostIds.value - post.id else _likedPostIds.value + post.id
        if (!post.starterContent) {
            viewModelScope.launch {
                val res = repository.togglePostLike(post, me, currentlyLiked)
                res.onFailure {
                    // Rollback optimistic toggle on failure
                    _likedPostIds.value = if (currentlyLiked) _likedPostIds.value + post.id else _likedPostIds.value - post.id
                    _snackbarMessages.tryEmit("Could not update like.")
                }
            }
        }
    }

    fun toggleBookmark(post: Post) {
        val isSaved = bookmarks.value.any { it.postId == post.id }
        viewModelScope.launch {
            val res = repository.toggleBookmark(post.id, post.title.ifBlank { post.caption.take(40) }, isSaved)
            res.onSuccess {
                _snackbarMessages.tryEmit(if (isSaved) "Removed from saved." else "Saved to bookmarks.")
            }.onFailure {
                _snackbarMessages.tryEmit("Could not update bookmark.")
            }
        }
    }

    fun publishReel(
        title: String,
        caption: String,
        videoUri: String,
        coverMedia: String,
        audioTrack: String,
        motionStyle: String,
        hashtags: List<String>,
        onSuccess: () -> Unit
    ) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.createReel(me, title, caption, videoUri, coverMedia, audioTrack, motionStyle, hashtags)
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessages.tryEmit("Reel published.")
                onSuccess()
            }.onFailure {
                _snackbarMessages.tryEmit(it.localizedMessage ?: "Failed to publish reel.")
            }
        }
    }

    fun deleteReel(reelId: String) {
        viewModelScope.launch {
            repository.deleteReel(reelId)
                .onSuccess { _snackbarMessages.tryEmit("Reel deleted.") }
                .onFailure { _snackbarMessages.tryEmit("Could not delete reel.") }
        }
    }

    fun toggleReelLike(reel: Reel) {
        val me = currentProfileOrNull() ?: return
        val currentlyLiked = reel.id in _likedReelIds.value
        _likedReelIds.value = if (currentlyLiked) _likedReelIds.value - reel.id else _likedReelIds.value + reel.id
        if (!reel.starterContent) {
            viewModelScope.launch {
                val res = repository.toggleReelLike(reel, me, currentlyLiked)
                res.onFailure {
                    _likedReelIds.value = if (currentlyLiked) _likedReelIds.value + reel.id else _likedReelIds.value - reel.id
                }
            }
        }
    }

    // --- COMMENTS & REPLIES ---

    fun openComments(collectionName: String, parentId: String) {
        _activeCommentTarget.value = collectionName to parentId
    }

    fun closeComments() {
        _activeCommentTarget.value = null
    }

    fun submitComment(
        collectionName: String,
        parentId: String,
        parentAuthorId: String,
        text: String,
        parentCommentId: String = ""
    ) {
        val me = currentProfileOrNull() ?: return
        if (text.isBlank()) return
        if (parentId.startsWith("starter_")) {
            val newComment = Comment(
                id = "local_${System.currentTimeMillis()}",
                parentId = parentId,
                authorId = me.userId,
                authorUsername = me.username,
                authorAvatar = me.avatarData,
                parentCommentId = parentCommentId,
                text = text.trim().take(500),
                visibility = "public",
                createdAt = Timestamp.now()
            )
            val current = _starterComments.value[parentId].orEmpty()
            _starterComments.value = _starterComments.value + (parentId to (current + newComment))
            return
        }
        viewModelScope.launch {
            repository.addComment(collectionName, parentId, parentAuthorId, me, text, parentCommentId)
                .onFailure { _snackbarMessages.tryEmit("Failed to send comment.") }
        }
    }

    fun deleteComment(collectionName: String, parentId: String, commentId: String) {
        if (parentId.startsWith("starter_")) {
            val current = _starterComments.value[parentId].orEmpty()
            _starterComments.value = _starterComments.value + (parentId to current.filterNot { it.id == commentId })
            return
        }
        viewModelScope.launch {
            repository.deleteComment(collectionName, parentId, commentId)
                .onFailure { _snackbarMessages.tryEmit("Could not delete comment.") }
        }
    }

    // --- FOLLOW, COLLAB, MESSAGING, NOTIFICATIONS, SAFETY ---

    fun toggleFollow(targetUserId: String, targetUsername: String) {
        val me = currentProfileOrNull() ?: return
        if (targetUserId == me.userId) return
        val currentlyFollowing = following.value.any { it.targetUserId == targetUserId }
        val isStarter = targetUserId.startsWith("starter_")
        viewModelScope.launch {
            repository.toggleFollow(me, targetUserId, targetUsername, currentlyFollowing, isStarter)
                .onSuccess {
                    _snackbarMessages.tryEmit(
                        if (currentlyFollowing) "Unfollowed @$targetUsername" else "Following @$targetUsername"
                    )
                }
                .onFailure { _snackbarMessages.tryEmit("Could not update follow status.") }
        }
    }

    fun createCollab(
        title: String,
        description: String,
        genreTag: String,
        rolesNeeded: List<String>,
        onSuccess: () -> Unit
    ) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.createCollabProject(me, title, description, genreTag, rolesNeeded)
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessages.tryEmit("Collaboration opportunity posted.")
                onSuccess()
            }.onFailure {
                _snackbarMessages.tryEmit(it.localizedMessage ?: "Failed to create collaboration.")
            }
        }
    }

    fun sendCollabJoinOrInvite(
        collab: CollabProject,
        recipientId: String,
        recipientUsername: String,
        requestType: String,
        role: String,
        message: String,
        onSuccess: () -> Unit
    ) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.sendCollabRequestOrInvite(
                collab, me, recipientId, recipientUsername, requestType, role, message
            )
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessages.tryEmit(
                    if (requestType == "invitation") "Invitation sent to @$recipientUsername."
                    else "Join request sent for ${collab.title}."
                )
                onSuccess()
            }.onFailure {
                _snackbarMessages.tryEmit(it.localizedMessage ?: "Could not send request.")
            }
        }
    }

    fun respondToCollabRequest(request: CollabRequest, accept: Boolean) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.respondToCollabRequest(request, me, accept)
                .onSuccess {
                    _snackbarMessages.tryEmit(if (accept) "Collaboration accepted!" else "Request declined.")
                }
                .onFailure { _snackbarMessages.tryEmit("Could not update request.") }
        }
    }

    fun updateCollabStatus(collabId: String, status: String) {
        viewModelScope.launch {
            repository.updateCollabStatus(collabId, status)
                .onSuccess { _snackbarMessages.tryEmit("Project marked $status.") }
                .onFailure { _snackbarMessages.tryEmit("Could not update project status.") }
        }
    }

    fun openConversationWith(peer: CreatorProfile, onOpened: (String) -> Unit) {
        val me = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.openOrCreateConversation(me, peer)
                .onSuccess { convId ->
                    _activeConversationId.value = convId
                    onOpened(convId)
                }
                .onFailure { _snackbarMessages.tryEmit(it.localizedMessage ?: "Could not open chat.") }
        }
    }

    fun setActiveConversation(conversationId: String?) {
        _activeConversationId.value = conversationId
    }

    fun sendDirectMessage(conversation: Conversation, text: String) {
        val me = currentProfileOrNull() ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendDirectMessage(conversation, me, text)
                .onFailure { _snackbarMessages.tryEmit("Failed to send message.") }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun updateSettings(
        privateAccount: Boolean,
        allowDirectMessages: Boolean,
        notificationsEnabled: Boolean,
        showActivityStatus: Boolean
    ) {
        viewModelScope.launch {
            repository.updateUserSettings(
                privateAccount, allowDirectMessages, notificationsEnabled, showActivityStatus
            ).onSuccess {
                _snackbarMessages.tryEmit("Privacy settings saved.")
            }.onFailure {
                _snackbarMessages.tryEmit("Failed to save settings.")
            }
        }
    }

    fun blockCreator(targetUserId: String, targetUsername: String) {
        viewModelScope.launch {
            repository.blockUser(targetUserId, targetUsername)
                .onSuccess { _snackbarMessages.tryEmit("Blocked @$targetUsername.") }
                .onFailure { _snackbarMessages.tryEmit("Could not block user.") }
        }
    }

    fun unblockCreator(targetUserId: String, targetUsername: String) {
        viewModelScope.launch {
            repository.unblockUser(targetUserId)
                .onSuccess { _snackbarMessages.tryEmit("Unblocked @$targetUsername.") }
                .onFailure { _snackbarMessages.tryEmit("Could not unblock user.") }
        }
    }

    fun reportContent(targetType: String, targetId: String, reason: String, details: String) {
        viewModelScope.launch {
            repository.submitReport(targetType, targetId, reason, details)
                .onSuccess { _snackbarMessages.tryEmit("Report submitted to moderation.") }
                .onFailure { _snackbarMessages.tryEmit("Could not submit report.") }
        }
    }

    fun deleteAccount(onComplete: () -> Unit) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.deleteAccountData()
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessages.tryEmit("Account deleted.")
                onComplete()
            }.onFailure {
                _snackbarMessages.tryEmit(it.localizedMessage ?: "Account deletion failed.")
            }
        }
    }
}
