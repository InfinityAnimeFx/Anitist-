package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnitistConstants
import com.example.data.CreatorProfile
import com.example.data.MediaProcessor
import com.example.data.Post
import com.example.data.Reel
import com.example.ui.components.AnitistMediaImage
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.PostEditorialCard
import com.example.ui.components.formatCount
import com.example.ui.theme.CharcoalPlate
import com.example.ui.theme.DeepLacquer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneAsh
import com.example.ui.theme.SumiObsidian
import com.example.ui.theme.ToriiVermilion
import com.example.ui.theme.WashiWhite
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    profile: CreatorProfile,
    isOwnProfile: Boolean,
    isFollowing: Boolean,
    posts: List<Post>,
    reels: List<Reel>,
    savedPosts: List<Post>,
    activeCollabsCount: Int,
    currentUserId: String,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    followingIds: Set<String>,
    isBusy: Boolean,
    onBack: (() -> Unit)? = null,
    onOpenSettings: () -> Unit = {},
    onUpdateProfile: (
        username: String,
        displayName: String,
        creatorRole: String,
        bio: String,
        avatarData: String,
        coverData: String,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onFollowToggle: () -> Unit = {},
    onMessageCreator: () -> Unit = {},
    onBlockCreator: () -> Unit = {},
    onReportCreator: () -> Unit = {},
    onLikePost: (Post) -> Unit,
    onOpenComments: (Post) -> Unit,
    onBookmarkPost: (Post) -> Unit,
    onEditPost: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onReportPost: (Post) -> Unit,
    onOpenReelsTab: () -> Unit
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Artwork/Posts, 1 = Reels, 2 = Saved
    var showEditDialog by remember { mutableStateOf(false) }

    val userPosts = remember(posts, profile.userId) {
        posts.filter { it.authorId == profile.userId }
    }
    val userReels = remember(reels, profile.userId) {
        reels.filter { it.authorId == profile.userId }
    }

    val totalLikes = remember(userPosts, userReels, profile.totalLikesCount) {
        val computed = userPosts.sumOf { it.likesCount } + userReels.sumOf { it.likesCount }
        maxOf(profile.totalLikesCount, computed)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Cover Banner + Overlaid Avatar & Top Actions
            item(key = "profile_banner") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        AnitistMediaImage(
                            mediaRef = profile.coverData,
                            contentDescription = "Profile cover image",
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to SumiObsidian.copy(alpha = 0.55f),
                                        1.0f to SumiObsidian
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (onBack != null) Modifier.statusBarsPadding() else Modifier)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onBack != null) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SumiObsidian.copy(alpha = 0.7f))
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = PureWhite)
                                }
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }

                            if (isOwnProfile) {
                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SumiObsidian.copy(alpha = 0.7f))
                                        .testTag("profile_settings_button")
                                ) {
                                    Icon(Icons.Filled.Settings, stringResource(R.string.cd_settings), tint = PureWhite)
                                }
                            }
                        }
                    }

                    // Avatar overlapping bottom of cover
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 128.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .background(SumiObsidian)
                                .border(3.dp, ToriiVermilion, CircleShape)
                                .padding(3.dp)
                        ) {
                            CreatorAvatar(
                                avatarData = profile.avatarData,
                                displayName = profile.displayName,
                                size = 80.dp
                            )
                        }

                        if (isOwnProfile) {
                            OutlinedButton(
                                onClick = { showEditDialog = true },
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.testTag("edit_profile_button")
                            ) {
                                Icon(Icons.Filled.Edit, null, tint = WashiWhite, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Profile", style = MaterialTheme.typography.labelMedium, color = WashiWhite)
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onFollowToggle,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowing) CharcoalPlate else ToriiVermilion,
                                        contentColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("profile_follow_button")
                                ) {
                                    Text(if (isFollowing) "Following" else "Follow", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                if (!profile.userId.startsWith("starter_")) {
                                    OutlinedButton(
                                        onClick = onMessageCreator,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.testTag("profile_message_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, null, tint = WashiWhite, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bio, Handle, Role, Followers/Following
            item(key = "profile_info") {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, color = WashiWhite)
                        Surface(color = DeepLacquer, shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = profile.creatorRole.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = WashiWhite,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text("@${profile.username}", style = MaterialTheme.typography.labelLarge, color = ToriiVermilion)

                    if (profile.bio.isNotBlank()) {
                        Text(profile.bio, style = MaterialTheme.typography.bodyMedium, color = WashiWhite.copy(alpha = 0.88f))
                    }

                    // Creator Statistics Studio Card
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = CharcoalPlate,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatColumn("FOLLOWERS", formatCount(profile.followersCount))
                            StatColumn("FOLLOWING", formatCount(profile.followingCount))
                            StatColumn("WORKS", formatCount(maxOf(profile.postsCount, userPosts.size.toLong())))
                            StatColumn("LIKES", formatCount(totalLikes))
                            if (isOwnProfile) {
                                StatColumn("COLLABS", activeCollabsCount.toString())
                            }
                        }
                    }

                    if (!isOwnProfile) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                            OutlinedButton(
                                onClick = onReportCreator,
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.Flag, null, tint = StoneAsh, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Report", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                            }
                            OutlinedButton(
                                onClick = onBlockCreator,
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.Block, null, tint = ToriiVermilion, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Block User", style = MaterialTheme.typography.labelSmall, color = ToriiVermilion)
                            }
                        }
                    }
                }
            }

            // Profile Tabs (Artwork / Reels / Saved)
            item(key = "profile_tabs") {
                val tabTitles = if (isOwnProfile) {
                    listOf("ARTWORK (${userPosts.size})", "REELS (${userReels.size})", "SAVED (${savedPosts.size})")
                } else {
                    listOf("ARTWORK (${userPosts.size})", "REELS (${userReels.size})")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabTitles.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            color = if (active) WashiWhite else CharcoalPlate,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (active) WashiWhite else HairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = idx }
                                .testTag("profile_tab_$idx")
                        ) {
                            Box(modifier = Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) SumiObsidian else StoneAsh,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    if (userPosts.isEmpty()) {
                        item(key = "empty_user_posts") {
                            EmptyProfileSection("No published artwork or discussions yet.")
                        }
                    } else {
                        items(userPosts, key = { it.id }) { post ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                PostEditorialCard(
                                    post = post,
                                    currentUserId = currentUserId,
                                    isLiked = post.id in likedPostIds,
                                    isBookmarked = post.id in bookmarkedPostIds,
                                    isFollowingAuthor = post.authorId in followingIds,
                                    onAuthorClick = {},
                                    onLikeClick = { onLikePost(post) },
                                    onCommentClick = { onOpenComments(post) },
                                    onBookmarkClick = { onBookmarkPost(post) },
                                    onFollowClick = onFollowToggle,
                                    onEditClick = { onEditPost(post) },
                                    onDeleteClick = { onDeletePost(post) },
                                    onReportClick = { onReportPost(post) },
                                    onBlockClick = onBlockCreator
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (userReels.isEmpty()) {
                        item(key = "empty_user_reels") {
                            EmptyProfileSection("No short-form Reels uploaded yet.")
                        }
                    } else {
                        val rows = userReels.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { reel ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(9f / 14f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CharcoalPlate)
                                            .clickable(onClick = onOpenReelsTab)
                                    ) {
                                        AnitistMediaImage(
                                            mediaRef = reel.coverMedia,
                                            contentDescription = reel.title,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        0.5f to SumiObsidian.copy(alpha = 0f),
                                                        1.0f to SumiObsidian.copy(alpha = 0.9f)
                                                    )
                                                )
                                        )
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(10.dp)
                                        ) {
                                            Text(reel.title, style = MaterialTheme.typography.titleSmall, color = PureWhite, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Icon(Icons.Filled.Favorite, null, tint = ToriiVermilion, modifier = Modifier.size(12.dp))
                                                Text(formatCount(reel.likesCount), style = MaterialTheme.typography.labelSmall, color = WashiWhite)
                                            }
                                        }
                                        Icon(
                                            Icons.Filled.MovieCreation,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                                .size(18.dp)
                                        )
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                else -> {
                    if (savedPosts.isEmpty()) {
                        item(key = "empty_saved") {
                            EmptyProfileSection("Bookmarked artwork and discussions appear here.")
                        }
                    } else {
                        items(savedPosts, key = { it.id }) { post ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                PostEditorialCard(
                                    post = post,
                                    currentUserId = currentUserId,
                                    isLiked = post.id in likedPostIds,
                                    isBookmarked = post.id in bookmarkedPostIds,
                                    isFollowingAuthor = post.authorId in followingIds,
                                    onAuthorClick = {},
                                    onLikeClick = { onLikePost(post) },
                                    onCommentClick = { onOpenComments(post) },
                                    onBookmarkClick = { onBookmarkPost(post) },
                                    onFollowClick = {},
                                    onEditClick = { onEditPost(post) },
                                    onDeleteClick = { onDeletePost(post) },
                                    onReportClick = { onReportPost(post) },
                                    onBlockClick = {}
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            profile = profile,
            isBusy = isBusy,
            onDismiss = { showEditDialog = false },
            onSave = { username, displayName, role, bio, avatar, cover ->
                onUpdateProfile(username, displayName, role, bio, avatar, cover) {
                    showEditDialog = false
                }
            }
        )
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = WashiWhite, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = StoneAsh)
    }
}

@Composable
private fun EmptyProfileSection(message: String) {
    Surface(
        color = CharcoalPlate,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = StoneAsh,
            modifier = Modifier.padding(24.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    profile: CreatorProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var username by remember { mutableStateOf(profile.username) }
    var displayName by remember { mutableStateOf(profile.displayName) }
    var role by remember { mutableStateOf(profile.creatorRole) }
    var bio by remember { mutableStateOf(profile.bio) }
    var avatarData by remember { mutableStateOf(profile.avatarData) }
    var coverData by remember { mutableStateOf(profile.coverData) }
    var pickingCover by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = MediaProcessor.encodeImageUriToDataUri(context, uri, isAvatar = !pickingCover)
                if (encoded != null) {
                    if (pickingCover) coverData = encoded else avatarData = encoded
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalPlate,
        titleContentColor = WashiWhite,
        title = { Text("Edit Studio Profile", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            pickingCover = false
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.AddAPhoto, null, tint = ToriiVermilion, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Avatar", style = MaterialTheme.typography.labelSmall, color = WashiWhite)
                    }
                    OutlinedButton(
                        onClick = {
                            pickingCover = true
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.AddAPhoto, null, tint = ToriiVermilion, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cover", style = MaterialTheme.typography.labelSmall, color = WashiWhite)
                    }
                }
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.lowercase().replace(Regex("[^a-z0-9_]"), "").take(24) },
                    label = { Text("Username") },
                    prefix = { Text("@", color = ToriiVermilion) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ToriiVermilion,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = WashiWhite,
                        unfocusedTextColor = WashiWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(40) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ToriiVermilion,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = WashiWhite,
                        unfocusedTextColor = WashiWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AnitistConstants.CREATOR_ROLES.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepLacquer,
                                selectedLabelColor = WashiWhite,
                                containerColor = SumiObsidian,
                                labelColor = StoneAsh
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(220) },
                    label = { Text("Biography") },
                    minLines = 2,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ToriiVermilion,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = WashiWhite,
                        unfocusedTextColor = WashiWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (username.length >= 3 && displayName.isNotBlank()) {
                        onSave(username, displayName, role, bio, avatarData, coverData)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel", color = WashiWhite) }
        }
    )
}
