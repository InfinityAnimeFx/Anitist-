package com.example.ui.screens

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.Reel
import com.example.ui.components.AnitistMediaImage
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.formatCount
import com.example.ui.theme.CharcoalPlate
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneAsh
import com.example.ui.theme.SumiObsidian
import com.example.ui.theme.ToriiVermilion
import com.example.ui.theme.WashiWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReelsScreen(
    reels: List<Reel>,
    currentUserId: String,
    likedReelIds: Set<String>,
    followingIds: Set<String>,
    onLikeReel: (Reel) -> Unit,
    onOpenComments: (Reel) -> Unit,
    onFollowAuthor: (String, String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onUploadReelClick: () -> Unit,
    onDeleteReel: (Reel) -> Unit
) {
    if (reels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SumiObsidian),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Text("No Anime Reels Yet", style = MaterialTheme.typography.headlineMedium, color = WashiWhite)
                Text("Upload a short-form speedpaint, AMV edit, or animation clip.", style = MaterialTheme.typography.bodyMedium, color = StoneAsh)
                Button(
                    onClick = onUploadReelClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Reel")
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { reels.size })
    var isMuted by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("reels_vertical_pager")
        ) { page ->
            val reel = reels[page]
            val isActivePage = pagerState.currentPage == page
            val isLiked = reel.id in likedReelIds
            val isFollowing = reel.authorId in followingIds
            val isOwn = reel.authorId == currentUserId

            ReelFullScreenPage(
                reel = reel,
                isActive = isActivePage,
                isLiked = isLiked,
                isFollowing = isFollowing,
                isOwn = isOwn,
                isMuted = isMuted,
                onToggleMute = { isMuted = !isMuted },
                onLikeClick = { onLikeReel(reel) },
                onCommentClick = { onOpenComments(reel) },
                onFollowClick = { onFollowAuthor(reel.authorId, reel.authorUsername) },
                onAuthorClick = { onAuthorClick(reel.authorId) },
                onDeleteClick = { onDeleteReel(reel) }
            )
        }

        // Floating Top Reels Header + Quick Upload Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = SumiObsidian.copy(alpha = 0.65f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Text(
                    text = "ANITIST REELS",
                    style = MaterialTheme.typography.labelLarge,
                    color = WashiWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Button(
                onClick = onUploadReelClick,
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ToriiVermilion,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("reels_upload_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Upload reel", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("UPLOAD", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReelFullScreenPage(
    reel: Reel,
    isActive: Boolean,
    isLiked: Boolean,
    isFollowing: Boolean,
    isOwn: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onFollowClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val context = LocalContext.current
    var isPaused by remember(reel.id) { mutableStateOf(false) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    val hasPlayableVideo = reel.videoUri.isNotBlank() &&
        (reel.videoUri.startsWith("content://") || reel.videoUri.startsWith("http"))

    val infiniteTransition = rememberInfiniteTransition(label = "reelMotion")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "reelZoom"
    )

    val motionScale = when {
        isPaused || !isActive -> 1.04f
        reel.motionStyle == "ink_pulse" -> 1.02f + animProgress * 0.14f
        reel.motionStyle == "manga_pan" -> 1.18f
        else -> 1.04f + animProgress * 0.12f
    }

    val motionOffsetX = if (!isPaused && isActive && reel.motionStyle == "manga_pan") {
        (animProgress - 0.5f) * 90f
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian)
            .clickable { isPaused = !isPaused }
    ) {
        if (hasPlayableVideo && isActive) {
            var videoViewInstance by remember { mutableStateOf<VideoView?>(null) }
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.parse(reel.videoUri))
                        setOnPreparedListener { mp ->
                            mediaPlayerRef = mp
                            mp.isLooping = true
                            val vol = if (isMuted) 0f else 1f
                            mp.setVolume(vol, vol)
                            if (!isPaused) start()
                        }
                        setOnErrorListener { _, _, _ -> true }
                    }.also { videoViewInstance = it }
                },
                update = { view ->
                    mediaPlayerRef?.let { mp ->
                        val vol = if (isMuted) 0f else 1f
                        try {
                            mp.setVolume(vol, vol)
                        } catch (_: Exception) {
                        }
                    }
                    if (isPaused && view.isPlaying) {
                        view.pause()
                    } else if (!isPaused && !view.isPlaying) {
                        view.start()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            DisposableEffect(reel.id) {
                onDispose {
                    try {
                        videoViewInstance?.stopPlayback()
                    } catch (_: Exception) {
                    }
                    mediaPlayerRef = null
                }
            }
        } else {
            AnitistMediaImage(
                mediaRef = reel.coverMedia,
                contentDescription = reel.title,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = motionScale,
                        scaleY = motionScale,
                        translationX = motionOffsetX
                    )
            )
        }

        // Editorial vignette for crisp text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to SumiObsidian.copy(alpha = 0.5f),
                        0.3f to Color.Transparent,
                        0.62f to SumiObsidian.copy(alpha = 0.45f),
                        1.0f to SumiObsidian.copy(alpha = 0.94f)
                    )
                )
        )

        // Pause indicator overlay
        if (isPaused) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SumiObsidian.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Resume playback",
                    tint = PureWhite,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // Right Floating Action Rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Like
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onLikeClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CharcoalPlate.copy(alpha = 0.72f))
                        .testTag("reel_like_${reel.id}")
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like reel",
                        tint = if (isLiked) ToriiVermilion else PureWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(formatCount(reel.likesCount), style = MaterialTheme.typography.labelSmall, color = WashiWhite)
            }

            // Comment
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onCommentClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CharcoalPlate.copy(alpha = 0.72f))
                        .testTag("reel_comment_${reel.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Reel comments",
                        tint = PureWhite,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(formatCount(reel.commentsCount), style = MaterialTheme.typography.labelSmall, color = WashiWhite)
            }

            // Share
            IconButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Watch \"${reel.title}\" by @${reel.authorUsername} on ANITIST — ART HAS NO LIMITS.")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Reel"))
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CharcoalPlate.copy(alpha = 0.72f))
            ) {
                Icon(Icons.Filled.Share, contentDescription = "Share reel", tint = PureWhite, modifier = Modifier.size(22.dp))
            }

            // Mute / Pause controls
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CharcoalPlate.copy(alpha = 0.72f))
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Toggle audio mute",
                    tint = PureWhite,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (isOwn && !reel.starterContent) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CharcoalPlate.copy(alpha = 0.72f))
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete reel", tint = ToriiVermilion, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Bottom Left Creator Info, Title, Caption, Hashtags & Audio Track
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .padding(start = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CreatorAvatar(
                    avatarData = reel.authorAvatar,
                    displayName = reel.authorDisplayName,
                    size = 40.dp,
                    highlightBorder = true,
                    modifier = Modifier.clickable(onClick = onAuthorClick)
                )
                Column(modifier = Modifier.clickable(onClick = onAuthorClick)) {
                    Text(
                        text = reel.authorDisplayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "@${reel.authorUsername}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WashiWhite.copy(alpha = 0.8f)
                    )
                }
                if (!isOwn) {
                    Surface(
                        color = if (isFollowing) CharcoalPlate.copy(alpha = 0.8f) else ToriiVermilion,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, if (isFollowing) HairlineBorder else ToriiVermilion),
                        modifier = Modifier.clickable(onClick = onFollowClick)
                    ) {
                        Text(
                            text = if (isFollowing) "FOLLOWING" else "FOLLOW",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = reel.title,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (reel.caption.isNotBlank()) {
                Text(
                    text = reel.caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = WashiWhite.copy(alpha = 0.86f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (reel.hashtags.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    reel.hashtags.take(5).forEach { tag ->
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall,
                            color = ToriiVermilion,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Filled.Pause else Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = WashiWhite,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = reel.audioTrack.ifBlank { "Original Studio Audio" },
                    style = MaterialTheme.typography.labelSmall,
                    color = WashiWhite.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
