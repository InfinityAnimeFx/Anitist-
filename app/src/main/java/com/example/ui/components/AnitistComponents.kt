package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnitistConstants
import com.example.data.Comment
import com.example.data.MediaProcessor
import com.example.data.Post
import com.example.data.StarterShowcaseCatalog
import com.example.ui.theme.CharcoalPlate
import com.example.ui.theme.DeepLacquer
import com.example.ui.theme.ElevatedInk
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedGraphite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneAsh
import com.example.ui.theme.SumiObsidian
import com.example.ui.theme.ToriiVermilion
import com.example.ui.theme.WashiWhite
import com.google.firebase.Timestamp
import kotlinx.coroutines.delay

@Composable
fun HankoSealBadge(
    symbol: String = "芸",
    size: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(4.dp))
            .background(ToriiVermilion),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = PureWhite,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.52f).sp
        )
    }
}

@Composable
fun AnitistMediaImage(
    mediaRef: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val drawableRes = remember(mediaRef) { StarterShowcaseCatalog.resolveDrawableRes(mediaRef) }
    when {
        drawableRes != null -> {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        mediaRef.startsWith("data:image") -> {
            val bitmap = remember(mediaRef) { MediaProcessor.decodeDataUriToBitmap(mediaRef) }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = modifier
                )
            } else {
                Box(modifier = modifier.background(ElevatedInk))
            }
        }
        mediaRef.startsWith("content://") || mediaRef.startsWith("http") -> {
            AsyncImage(
                model = Uri.parse(mediaRef),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        else -> {
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(listOf(CharcoalPlate, DeepLacquer.copy(alpha = 0.6f)))
                )
            )
        }
    }
}

@Composable
fun CreatorAvatar(
    avatarData: String,
    displayName: String,
    size: Dp = 40.dp,
    highlightBorder: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(ElevatedInk)
            .border(
                width = if (highlightBorder) 1.5.dp else 1.dp,
                color = if (highlightBorder) ToriiVermilion else HairlineBorder,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (avatarData.isNotBlank()) {
            AnitistMediaImage(
                mediaRef = avatarData,
                contentDescription = "$displayName avatar",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = displayName.take(1).uppercase().ifBlank { "A" },
                style = MaterialTheme.typography.titleMedium,
                color = WashiWhite
            )
        }
    }
}

@Composable
fun AnitistTopBar(
    title: String? = null,
    unreadNotifications: Int,
    onCreateClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onMessagesClick: () -> Unit
) {
    Surface(
        color = SumiObsidian.copy(alpha = 0.96f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HankoSealBadge(symbol = "A", size = 26.dp)
                    Column {
                        Text(
                            text = title ?: stringResource(R.string.brand_wordmark),
                            style = MaterialTheme.typography.headlineMedium,
                            color = WashiWhite
                        )
                        if (title == null) {
                            Text(
                                text = stringResource(R.string.brand_tagline),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                color = ToriiVermilion
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Bold top Create button (confirmed navigation layout)
                    Button(
                        onClick = onCreateClick,
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ToriiVermilion,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("top_create_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.cd_create_post),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "CREATE",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.testTag("top_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge(containerColor = ToriiVermilion, contentColor = PureWhite) {
                                        Text(
                                            text = if (unreadNotifications > 9) "9+" else "$unreadNotifications",
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = WashiWhite
                            )
                        }
                    }

                    IconButton(
                        onClick = onMessagesClick,
                        modifier = Modifier.testTag("top_messages_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Forum,
                            contentDescription = stringResource(R.string.cd_messages),
                            tint = WashiWhite
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostEditorialCard(
    post: Post,
    currentUserId: String,
    isLiked: Boolean,
    isBookmarked: Boolean,
    isFollowingAuthor: Boolean,
    onAuthorClick: (String) -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onFollowClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit,
    onBlockClick: () -> Unit,
    onHashtagClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showHeartBurst by remember { mutableStateOf(false) }

    val likeScale by animateFloatAsState(
        targetValue = if (isLiked) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "likeScale"
    )

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(650)
            showHeartBurst = false
        }
    }

    val isOwnPost = post.authorId == currentUserId

    Surface(
        color = CharcoalPlate,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_card_${post.id}")
    ) {
        Column {
            // Author Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onAuthorClick(post.authorId) }
                ) {
                    CreatorAvatar(
                        avatarData = post.authorAvatar,
                        displayName = post.authorDisplayName,
                        size = 40.dp,
                        highlightBorder = post.postType == "artwork"
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = post.authorDisplayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = WashiWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                color = DeepLacquer,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = post.authorRole.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = WashiWhite,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "@${post.authorUsername} • ${formatRelativeTime(post.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneAsh
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isOwnPost) {
                        TextButton(
                            onClick = onFollowClick,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = if (isFollowingAuthor) "FOLLOWING" else "FOLLOW",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFollowingAuthor) StoneAsh else ToriiVermilion,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("post_more_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.cd_more_options),
                                tint = StoneAsh
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = ElevatedInk
                        ) {
                            if (isOwnPost && !post.starterContent) {
                                DropdownMenuItem(
                                    text = { Text("Edit Post", color = WashiWhite) },
                                    leadingIcon = { Icon(Icons.Filled.Edit, null, tint = WashiWhite) },
                                    onClick = {
                                        menuExpanded = false
                                        onEditClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Post", color = ToriiVermilion) },
                                    leadingIcon = { Icon(Icons.Filled.Delete, null, tint = ToriiVermilion) },
                                    onClick = {
                                        menuExpanded = false
                                        onDeleteClick()
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Report Content", color = WashiWhite) },
                                    leadingIcon = { Icon(Icons.Filled.Flag, null, tint = ToriiVermilion) },
                                    onClick = {
                                        menuExpanded = false
                                        onReportClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Block @${post.authorUsername}", color = ToriiVermilion) },
                                    leadingIcon = { Icon(Icons.Filled.Block, null, tint = ToriiVermilion) },
                                    onClick = {
                                        menuExpanded = false
                                        onBlockClick()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Artwork Media Frame (with Double-Tap Like!)
            if (post.mediaData.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(if (post.category == "Character Design") 4f / 3f else 4f / 4.6f)
                        .background(SumiObsidian)
                        .pointerInput(post.id, isLiked) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (!isLiked) onLikeClick()
                                    showHeartBurst = true
                                }
                            )
                        }
                ) {
                    AnitistMediaImage(
                        mediaRef = post.mediaData,
                        contentDescription = post.title.ifBlank { "Anime artwork by ${post.authorDisplayName}" },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Category editorial corner badge
                    Surface(
                        color = SumiObsidian.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = post.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = WashiWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showHeartBurst,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = ToriiVermilion,
                            modifier = Modifier.size(84.dp)
                        )
                    }
                }
            }

            // Title, Caption & Hashtags
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (post.mediaData.isBlank()) {
                    // Editorial Manga Discussion Header Accent
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(16.dp)
                                .background(ToriiVermilion)
                        )
                        Text(
                            text = post.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ToriiVermilion
                        )
                    }
                }

                if (post.title.isNotBlank()) {
                    Text(
                        text = post.title,
                        style = if (post.mediaData.isBlank()) {
                            MaterialTheme.typography.headlineMedium
                        } else {
                            MaterialTheme.typography.titleMedium
                        },
                        color = WashiWhite
                    )
                }

                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WashiWhite.copy(alpha = 0.86f)
                )

                if (post.hashtags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        post.hashtags.forEach { tag ->
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelMedium,
                                color = ToriiVermilion,
                                modifier = Modifier.clickable { onHashtagClick(tag) }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = HairlineBorder.copy(alpha = 0.7f))

            // Action Bar: Like, Comment, Share, Bookmark
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onLikeClick)
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("like_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_like),
                            tint = if (isLiked) ToriiVermilion else WashiWhite,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(likeScale)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatCount(post.likesCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isLiked) ToriiVermilion else WashiWhite
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onCommentClick)
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("comment_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = stringResource(R.string.cd_comment),
                            tint = WashiWhite,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatCount(post.commentsCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = WashiWhite
                        )
                    }

                    IconButton(
                        onClick = {
                            val shareText = buildString {
                                if (post.title.isNotBlank()) append("${post.title}\n")
                                append("${post.caption}\n— @${post.authorUsername} on ANITIST (ART HAS NO LIMITS.)")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share ANITIST post"))
                        },
                        modifier = Modifier.testTag("share_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.cd_share),
                            tint = WashiWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onBookmarkClick,
                    modifier = Modifier.testTag("bookmark_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) ToriiVermilion else WashiWhite,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    title: String,
    comments: List<Comment>,
    currentUserId: String,
    onDismiss: () -> Unit,
    onSendComment: (text: String, parentCommentId: String) -> Unit,
    onDeleteComment: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inputText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<Comment?>(null) }

    val topLevel = remember(comments) { comments.filter { it.parentCommentId.isBlank() } }
    val repliesByParent = remember(comments) {
        comments.filter { it.parentCommentId.isNotBlank() }.groupBy { it.parentCommentId }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalPlate,
        contentColor = WashiWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 360.dp, max = 560.dp)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "COMMENTS & REPLIES",
                        style = MaterialTheme.typography.labelMedium,
                        color = ToriiVermilion
                    )
                    Text(
                        text = title.ifBlank { "Community Discussion" },
                        style = MaterialTheme.typography.titleMedium,
                        color = WashiWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close comments", tint = StoneAsh)
                }
            }

            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 8.dp))

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = MutedGraphite,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No comments yet. Start the critique!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StoneAsh
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(topLevel, key = { it.id }) { comment ->
                        CommentRow(
                            comment = comment,
                            isOwn = comment.authorId == currentUserId,
                            isReply = false,
                            onReplyClick = { replyTarget = comment },
                            onDeleteClick = { onDeleteComment(comment.id) }
                        )
                        val replies = repliesByParent[comment.id].orEmpty()
                        replies.forEach { reply ->
                            Spacer(modifier = Modifier.height(6.dp))
                            CommentRow(
                                comment = reply,
                                isOwn = reply.authorId == currentUserId,
                                isReply = true,
                                onReplyClick = { replyTarget = comment },
                                onDeleteClick = { onDeleteComment(reply.id) }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = replyTarget != null) {
                Surface(
                    color = DeepLacquer,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Replying to @${replyTarget?.authorUsername}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WashiWhite
                        )
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Cancel reply",
                            tint = WashiWhite,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { replyTarget = null }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it.take(500) },
                    placeholder = {
                        Text(
                            if (replyTarget != null) "Write a reply..." else "Add critique or comment...",
                            color = StoneAsh
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ToriiVermilion,
                        unfocusedBorderColor = HairlineBorder,
                        focusedContainerColor = SumiObsidian,
                        unfocusedContainerColor = SumiObsidian,
                        focusedTextColor = WashiWhite,
                        unfocusedTextColor = WashiWhite
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input_field")
                )
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendComment(inputText.trim(), replyTarget?.id.orEmpty())
                            inputText = ""
                            replyTarget = null
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ToriiVermilion)
                        .testTag("send_comment_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentRow(
    comment: Comment,
    isOwn: Boolean,
    isReply: Boolean,
    onReplyClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (isReply) 34.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        CreatorAvatar(
            avatarData = comment.authorAvatar,
            displayName = comment.authorUsername,
            size = if (isReply) 26.dp else 32.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "@${comment.authorUsername}",
                    style = MaterialTheme.typography.labelMedium,
                    color = WashiWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatRelativeTime(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = StoneAsh
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium,
                color = WashiWhite.copy(alpha = 0.9f)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onReplyClick)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Reply,
                        contentDescription = "Reply",
                        tint = StoneAsh,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reply", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                }
                if (isOwn) {
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelSmall,
                        color = ToriiVermilion,
                        modifier = Modifier.clickable(onClick = onDeleteClick)
                    )
                }
            }
        }
    }
}

@Composable
fun ReportContentDialog(
    targetLabel: String,
    onDismiss: () -> Unit,
    onSubmitReport: (reason: String, details: String) -> Unit
) {
    var selectedReason by remember { mutableStateOf(AnitistConstants.REPORT_REASONS.first()) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalPlate,
        titleContentColor = WashiWhite,
        textContentColor = WashiWhite,
        title = {
            Text(
                text = "Report $targetLabel",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Help keep ANITIST respectful and original. Select a reason:",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneAsh
                )
                AnitistConstants.REPORT_REASONS.forEach { reason ->
                    val chosen = selectedReason == reason
                    Surface(
                        color = if (chosen) DeepLacquer else SumiObsidian,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (chosen) ToriiVermilion else HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReason = reason }
                    ) {
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = WashiWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it.take(500) },
                    label = { Text("Additional details (optional)") },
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
                onClick = { onSubmitReport(selectedReason, details) },
                colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite)
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = WashiWhite)
            }
        }
    )
}

fun formatCount(value: Long): String = when {
    value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
    value >= 1_000L -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}

fun formatRelativeTime(timestamp: Timestamp?): String {
    if (timestamp == null) return "Just now"
    val diffSec = ((System.currentTimeMillis() - timestamp.toDate().time) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> "Just now"
        diffSec < 3600L -> "${diffSec / 60L}m ago"
        diffSec < 86_400L -> "${diffSec / 3600L}h ago"
        else -> "${diffSec / 86_400L}d ago"
    }
}
