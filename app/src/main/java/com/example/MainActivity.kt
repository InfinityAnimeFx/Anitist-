package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.CreatorOnboardingScreen
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.AnitistRepository
import com.example.data.CreatorProfile
import com.example.data.Post
import com.example.data.Reel
import com.example.data.UiState
import com.example.ui.components.AnitistTopBar
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.ReportContentDialog
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.CollabScreen
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.DirectMessagesInboxScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SettingsSafetyScreen
import com.example.ui.theme.AnitistTheme
import com.example.ui.theme.CharcoalPlate
import com.example.ui.theme.DeepLacquer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneAsh
import com.example.ui.theme.SumiObsidian
import com.example.ui.theme.ToriiVermilion
import com.example.ui.theme.WashiWhite
import com.example.viewmodel.AnitistViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AnitistTheme {
                AnitistRootNavigation()
            }
        }
    }
}

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    EXPLORE("Explore", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
    REELS("Reels", Icons.Filled.Movie, Icons.Outlined.Movie, "nav_reels"),
    COLLAB("Collab", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_collab"),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data class Create(val editingPost: Post? = null, val initialMode: Int = 0) : OverlayRoute
    data object Notifications : OverlayRoute
    data object MessagesInbox : OverlayRoute
    data class ChatThread(val conversationId: String) : OverlayRoute
    data class PeerProfile(val userId: String) : OverlayRoute
    data object Settings : OverlayRoute
}

private data class CommentSheetTarget(
    val collectionName: String,
    val parentId: String,
    val parentAuthorId: String,
    val title: String
)

private data class ReportTarget(
    val targetType: String,
    val targetId: String,
    val label: String
)

@Composable
fun AnitistRootNavigation() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener updates automatically */ })
    } else {
        key(user.uid) {
            AuthenticatedAnitistHost(
                currentUserId = user.uid,
                suggestedDisplayName = user.displayName.orEmpty()
            )
        }
    }
}

@Composable
private fun AuthenticatedAnitistHost(
    currentUserId: String,
    suggestedDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AnitistViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AnitistViewModel(AnitistRepository(db), currentUserId)
            }
        }
    )

    val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()

    when (val state = myProfileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SumiObsidian),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ToriiVermilion, strokeWidth = 2.5.dp)
                }
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SumiObsidian)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Studio connection error", style = MaterialTheme.typography.titleLarge, color = WashiWhite)
                    Text(state.message, style = MaterialTheme.typography.bodySmall, color = StoneAsh)
                }
            }
        }
        is UiState.Success -> {
            val myProfile = state.data
            if (myProfile == null) {
                CreatorOnboardingScreen(
                    suggestedName = suggestedDisplayName,
                    isSubmitting = isBusy,
                    errorMessage = actionError,
                    onCreateProfile = { u, d, r, b, a, c ->
                        viewModel.createProfile(u, d, r, b, a, c)
                    }
                )
            } else {
                AnitistMainAppShell(
                    myProfile = myProfile,
                    viewModel = viewModel,
                    onSignOut = {
                        signOutUser(credentialManager, scope)
                    }
                )
            }
        }
    }
}

@Composable
private fun AnitistMainAppShell(
    myProfile: CreatorProfile,
    viewModel: AnitistViewModel,
    onSignOut: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val posts by viewModel.allPosts.collectAsStateWithLifecycle()
    val reels by viewModel.allReels.collectAsStateWithLifecycle()
    val creators by viewModel.allCreators.collectAsStateWithLifecycle()
    val collabs by viewModel.allCollabs.collectAsStateWithLifecycle()
    val collabRequests by viewModel.myCollabRequests.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val blockedUsers by viewModel.blockedUsers.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotifs by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val likedReelIds by viewModel.likedReelIds.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeComments.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val isBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()

    val bookmarkedPostIds = remember(bookmarks) { bookmarks.map { it.postId }.toSet() }
    val followingIds = remember(following) { following.map { it.targetUserId }.toSet() }
    val savedPosts = remember(posts, bookmarkedPostIds) { posts.filter { it.id in bookmarkedPostIds } }
    val activeCollabsCount = remember(collabs, myProfile.userId) {
        collabs.count { myProfile.userId in it.memberUids && it.status != "closed" }
    }

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var exploreQuery by remember { mutableStateOf("") }
    var overlay by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    var commentTarget by remember { mutableStateOf<CommentSheetTarget?>(null) }
    var reportTarget by remember { mutableStateOf<ReportTarget?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val openPeerProfile: (String) -> Unit = { targetId ->
        if (targetId == myProfile.userId) {
            overlay = OverlayRoute.None
            currentTab = MainTab.PROFILE
        } else {
            overlay = OverlayRoute.PeerProfile(targetId)
        }
    }

    // Full-screen overlay routes (Create Studio, Notifications, DMs, Chat, Peer Profile, Settings)
    when (val activeOverlay = overlay) {
        is OverlayRoute.Create -> {
            CreateStudioScreen(
                editingPost = activeOverlay.editingPost,
                initialMode = activeOverlay.initialMode,
                isBusy = isBusy,
                onClose = { overlay = OverlayRoute.None },
                onPublishPost = { type, title, caption, media, cat, tags ->
                    viewModel.publishPost(type, title, caption, media, cat, tags) {
                        overlay = OverlayRoute.None
                        currentTab = MainTab.HOME
                    }
                },
                onUpdatePost = { postId, title, caption, cat, tags, media ->
                    viewModel.editPost(postId, title, caption, cat, tags, media) {
                        overlay = OverlayRoute.None
                    }
                },
                onPublishReel = { title, caption, videoUri, cover, audio, style, tags ->
                    viewModel.publishReel(title, caption, videoUri, cover, audio, style, tags) {
                        overlay = OverlayRoute.None
                        currentTab = MainTab.REELS
                    }
                }
            )
            return
        }
        is OverlayRoute.Notifications -> {
            NotificationsScreen(
                notifications = notifications,
                onMarkRead = { viewModel.markNotificationRead(it) },
                onBack = { overlay = OverlayRoute.None }
            )
            return
        }
        is OverlayRoute.MessagesInbox -> {
            DirectMessagesInboxScreen(
                conversations = conversations,
                creators = creators,
                currentUserId = myProfile.userId,
                onOpenConversation = { conv ->
                    viewModel.setActiveConversation(conv.id)
                    overlay = OverlayRoute.ChatThread(conv.id)
                },
                onStartChatWithCreator = { peer ->
                    viewModel.openConversationWith(peer) { convId ->
                        overlay = OverlayRoute.ChatThread(convId)
                    }
                },
                onBack = { overlay = OverlayRoute.None }
            )
            return
        }
        is OverlayRoute.ChatThread -> {
            val conv = conversations.firstOrNull { it.id == activeOverlay.conversationId }
            if (conv != null) {
                ChatThreadScreen(
                    conversation = conv,
                    messages = activeMessages,
                    currentUserId = myProfile.userId,
                    onSendMessage = { text -> viewModel.sendDirectMessage(conv, text) },
                    onBack = {
                        viewModel.setActiveConversation(null)
                        overlay = OverlayRoute.MessagesInbox
                    }
                )
                return
            } else {
                overlay = OverlayRoute.MessagesInbox
            }
        }
        is OverlayRoute.PeerProfile -> {
            val peer = creators.firstOrNull { it.userId == activeOverlay.userId }
            if (peer != null) {
                ProfileScreen(
                    profile = peer,
                    isOwnProfile = false,
                    isFollowing = peer.userId in followingIds,
                    posts = posts,
                    reels = reels,
                    savedPosts = emptyList(),
                    activeCollabsCount = 0,
                    currentUserId = myProfile.userId,
                    likedPostIds = likedPostIds,
                    bookmarkedPostIds = bookmarkedPostIds,
                    followingIds = followingIds,
                    isBusy = isBusy,
                    onBack = { overlay = OverlayRoute.None },
                    onFollowToggle = { viewModel.toggleFollow(peer.userId, peer.username) },
                    onMessageCreator = {
                        viewModel.openConversationWith(peer) { convId ->
                            overlay = OverlayRoute.ChatThread(convId)
                        }
                    },
                    onBlockCreator = {
                        viewModel.blockCreator(peer.userId, peer.username)
                        overlay = OverlayRoute.None
                    },
                    onReportCreator = {
                        reportTarget = ReportTarget("user", peer.userId, "@${peer.username}")
                    },
                    onLikePost = { viewModel.togglePostLike(it) },
                    onOpenComments = { post ->
                        viewModel.openComments("posts", post.id)
                        commentTarget = CommentSheetTarget("posts", post.id, post.authorId, post.title)
                    },
                    onBookmarkPost = { viewModel.toggleBookmark(it) },
                    onEditPost = {},
                    onDeletePost = {},
                    onReportPost = { post ->
                        reportTarget = ReportTarget("post", post.id, post.title.ifBlank { "Post" })
                    },
                    onOpenReelsTab = {
                        overlay = OverlayRoute.None
                        currentTab = MainTab.REELS
                    }
                )
            } else {
                overlay = OverlayRoute.None
            }
            // Allow report/comments sheets over peer profile
            ModalSheetsHost(
                commentTarget = commentTarget,
                activeComments = activeComments,
                currentUserId = myProfile.userId,
                reportTarget = reportTarget,
                onDismissComments = {
                    viewModel.closeComments()
                    commentTarget = null
                },
                onSendComment = { col, id, authorId, text, parentId ->
                    viewModel.submitComment(col, id, authorId, text, parentId)
                },
                onDeleteComment = { col, id, commentId ->
                    viewModel.deleteComment(col, id, commentId)
                },
                onDismissReport = { reportTarget = null },
                onSubmitReport = { type, id, reason, details ->
                    viewModel.reportContent(type, id, reason, details)
                    reportTarget = null
                }
            )
            return
        }
        is OverlayRoute.Settings -> {
            SettingsSafetyScreen(
                settings = settings,
                blockedUsers = blockedUsers,
                isBusy = isBusy,
                onSaveSettings = { priv, dms, notifs, act ->
                    viewModel.updateSettings(priv, dms, notifs, act)
                },
                onUnblockUser = { uid, name -> viewModel.unblockCreator(uid, name) },
                onSignOut = onSignOut,
                onDeleteAccount = {
                    viewModel.deleteAccount {
                        onSignOut()
                    }
                },
                onBack = { overlay = OverlayRoute.None }
            )
            return
        }
        OverlayRoute.None -> Unit
    }

    // Adaptive Main 5-Tab Shell (NavigationBar on Compact, NavigationRail on Wide Screens)
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = SumiObsidian,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (currentTab != MainTab.REELS) {
                    AnitistTopBar(
                        title = when (currentTab) {
                            MainTab.HOME -> null
                            MainTab.EXPLORE -> "EXPLORE"
                            MainTab.COLLAB -> "COLLAB"
                            MainTab.PROFILE -> "@${myProfile.username}"
                            MainTab.REELS -> null
                        },
                        unreadNotifications = unreadNotifs,
                        onCreateClick = { overlay = OverlayRoute.Create(initialMode = 0) },
                        onNotificationsClick = { overlay = OverlayRoute.Notifications },
                        onMessagesClick = { overlay = OverlayRoute.MessagesInbox }
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column(modifier = Modifier.background(SumiObsidian)) {
                        HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
                        NavigationBar(
                            containerColor = SumiObsidian,
                            tonalElevation = 0.dp,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(tab.label, style = MaterialTheme.typography.labelSmall)
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ToriiVermilion,
                                        selectedTextColor = WashiWhite,
                                        unselectedIconColor = StoneAsh,
                                        unselectedTextColor = StoneAsh,
                                        indicatorColor = DeepLacquer
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = CharcoalPlate) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ToriiVermilion,
                                    selectedTextColor = WashiWhite,
                                    unselectedIconColor = StoneAsh,
                                    unselectedTextColor = StoneAsh,
                                    indicatorColor = DeepLacquer
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        MainTab.HOME -> HomeScreen(
                            posts = posts,
                            creators = creators,
                            currentUserId = myProfile.userId,
                            likedPostIds = likedPostIds,
                            bookmarkedPostIds = bookmarkedPostIds,
                            followingIds = followingIds,
                            onAuthorClick = openPeerProfile,
                            onLikePost = { viewModel.togglePostLike(it) },
                            onOpenComments = { post ->
                                viewModel.openComments("posts", post.id)
                                commentTarget = CommentSheetTarget("posts", post.id, post.authorId, post.title)
                            },
                            onBookmarkPost = { viewModel.toggleBookmark(it) },
                            onFollowAuthor = { uid, name -> viewModel.toggleFollow(uid, name) },
                            onEditPost = { post -> overlay = OverlayRoute.Create(editingPost = post) },
                            onDeletePost = { post -> viewModel.deletePost(post.id) },
                            onReportPost = { post ->
                                reportTarget = ReportTarget("post", post.id, post.title.ifBlank { "Post" })
                            },
                            onBlockAuthor = { uid, name -> viewModel.blockCreator(uid, name) },
                            onHashtagClick = { tag ->
                                exploreQuery = "#$tag"
                                currentTab = MainTab.EXPLORE
                            },
                            onCreateClick = { overlay = OverlayRoute.Create(initialMode = 0) }
                        )

                        MainTab.EXPLORE -> ExploreScreen(
                            initialQuery = exploreQuery,
                            posts = posts,
                            creators = creators,
                            currentUserId = myProfile.userId,
                            likedPostIds = likedPostIds,
                            bookmarkedPostIds = bookmarkedPostIds,
                            followingIds = followingIds,
                            onAuthorClick = openPeerProfile,
                            onFollowAuthor = { uid, name -> viewModel.toggleFollow(uid, name) },
                            onLikePost = { viewModel.togglePostLike(it) },
                            onOpenComments = { post ->
                                viewModel.openComments("posts", post.id)
                                commentTarget = CommentSheetTarget("posts", post.id, post.authorId, post.title)
                            },
                            onBookmarkPost = { viewModel.toggleBookmark(it) },
                            onEditPost = { post -> overlay = OverlayRoute.Create(editingPost = post) },
                            onDeletePost = { post -> viewModel.deletePost(post.id) },
                            onReportPost = { post ->
                                reportTarget = ReportTarget("post", post.id, post.title.ifBlank { "Post" })
                            },
                            onBlockAuthor = { uid, name -> viewModel.blockCreator(uid, name) }
                        )

                        MainTab.REELS -> ReelsScreen(
                            reels = reels,
                            currentUserId = myProfile.userId,
                            likedReelIds = likedReelIds,
                            followingIds = followingIds,
                            onLikeReel = { viewModel.toggleReelLike(it) },
                            onOpenComments = { reel ->
                                viewModel.openComments("reels", reel.id)
                                commentTarget = CommentSheetTarget("reels", reel.id, reel.authorId, reel.title)
                            },
                            onFollowAuthor = { uid, name -> viewModel.toggleFollow(uid, name) },
                            onAuthorClick = openPeerProfile,
                            onUploadReelClick = { overlay = OverlayRoute.Create(initialMode = 2) },
                            onDeleteReel = { reel -> viewModel.deleteReel(reel.id) }
                        )

                        MainTab.COLLAB -> CollabScreen(
                            collabs = collabs,
                            requests = collabRequests,
                            creators = creators,
                            currentUserId = myProfile.userId,
                            isBusy = isBusy,
                            onCreateCollab = { title, desc, genre, roles, onDone ->
                                viewModel.createCollab(title, desc, genre, roles, onDone)
                            },
                            onSendJoinOrInvite = { collab, rId, rName, type, role, msg, onDone ->
                                viewModel.sendCollabJoinOrInvite(collab, rId, rName, type, role, msg, onDone)
                            },
                            onRespondRequest = { req, accept -> viewModel.respondToCollabRequest(req, accept) },
                            onUpdateCollabStatus = { id, status -> viewModel.updateCollabStatus(id, status) },
                            onAuthorClick = openPeerProfile
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            profile = myProfile,
                            isOwnProfile = true,
                            isFollowing = false,
                            posts = posts,
                            reels = reels,
                            savedPosts = savedPosts,
                            activeCollabsCount = activeCollabsCount,
                            currentUserId = myProfile.userId,
                            likedPostIds = likedPostIds,
                            bookmarkedPostIds = bookmarkedPostIds,
                            followingIds = followingIds,
                            isBusy = isBusy,
                            onOpenSettings = { overlay = OverlayRoute.Settings },
                            onUpdateProfile = { u, d, r, b, a, c, onDone ->
                                viewModel.updateProfile(u, d, r, b, a, c, onDone)
                            },
                            onLikePost = { viewModel.togglePostLike(it) },
                            onOpenComments = { post ->
                                viewModel.openComments("posts", post.id)
                                commentTarget = CommentSheetTarget("posts", post.id, post.authorId, post.title)
                            },
                            onBookmarkPost = { viewModel.toggleBookmark(it) },
                            onEditPost = { post -> overlay = OverlayRoute.Create(editingPost = post) },
                            onDeletePost = { post -> viewModel.deletePost(post.id) },
                            onReportPost = {},
                            onOpenReelsTab = { currentTab = MainTab.REELS }
                        )
                    }
                }
            }
        }
    }

    ModalSheetsHost(
        commentTarget = commentTarget,
        activeComments = activeComments,
        currentUserId = myProfile.userId,
        reportTarget = reportTarget,
        onDismissComments = {
            viewModel.closeComments()
            commentTarget = null
        },
        onSendComment = { col, id, authorId, text, parentId ->
            viewModel.submitComment(col, id, authorId, text, parentId)
        },
        onDeleteComment = { col, id, commentId ->
            viewModel.deleteComment(col, id, commentId)
        },
        onDismissReport = { reportTarget = null },
        onSubmitReport = { type, id, reason, details ->
            viewModel.reportContent(type, id, reason, details)
            reportTarget = null
        }
    )
}

@Composable
private fun ModalSheetsHost(
    commentTarget: CommentSheetTarget?,
    activeComments: List<com.example.data.Comment>,
    currentUserId: String,
    reportTarget: ReportTarget?,
    onDismissComments: () -> Unit,
    onSendComment: (String, String, String, String, String) -> Unit,
    onDeleteComment: (String, String, String) -> Unit,
    onDismissReport: () -> Unit,
    onSubmitReport: (String, String, String, String) -> Unit
) {
    commentTarget?.let { target ->
        CommentsBottomSheet(
            title = target.title,
            comments = activeComments,
            currentUserId = currentUserId,
            onDismiss = onDismissComments,
            onSendComment = { text, parentCommentId ->
                onSendComment(target.collectionName, target.parentId, target.parentAuthorId, text, parentCommentId)
            },
            onDeleteComment = { commentId ->
                onDeleteComment(target.collectionName, target.parentId, commentId)
            }
        )
    }

    reportTarget?.let { target ->
        ReportContentDialog(
            targetLabel = target.label,
            onDismiss = onDismissReport,
            onSubmitReport = { reason, details ->
                onSubmitReport(target.targetType, target.targetId, reason, details)
            }
        )
    }
}
