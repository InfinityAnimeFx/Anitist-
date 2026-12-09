package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorProfile
import com.example.data.Post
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

@Composable
fun ExploreScreen(
    initialQuery: String,
    posts: List<Post>,
    creators: List<CreatorProfile>,
    currentUserId: String,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    followingIds: Set<String>,
    onAuthorClick: (String) -> Unit,
    onFollowAuthor: (String, String) -> Unit,
    onLikePost: (Post) -> Unit,
    onOpenComments: (Post) -> Unit,
    onBookmarkPost: (Post) -> Unit,
    onEditPost: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onReportPost: (Post) -> Unit,
    onBlockAuthor: (String, String) -> Unit
) {
    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var activeSegment by remember { mutableIntStateOf(0) } // 0 = Trending Art, 1 = Manga Discussions

    val trendingTags = remember(posts) {
        val counts = posts.flatMap { it.hashtags }.groupingBy { it }.eachCount()
        counts.entries.sortedByDescending { it.value }.map { it.key }.take(10)
            .ifEmpty { listOf("animeart", "sumie", "manga", "mecha", "neotokyo", "sakuga") }
    }

    val cleanQuery = searchQuery.trim().removePrefix("#").removePrefix("@").lowercase()

    val matchingCreators = remember(creators, cleanQuery, currentUserId) {
        creators.filter { it.userId != currentUserId }.filter { c ->
            cleanQuery.isBlank() ||
                c.username.lowercase().contains(cleanQuery) ||
                c.displayName.lowercase().contains(cleanQuery) ||
                c.creatorRole.lowercase().contains(cleanQuery)
        }
    }

    val matchingPosts = remember(posts, cleanQuery, activeSegment) {
        posts.filter { p ->
            val matchesQuery = cleanQuery.isBlank() ||
                p.title.lowercase().contains(cleanQuery) ||
                p.caption.lowercase().contains(cleanQuery) ||
                p.authorUsername.lowercase().contains(cleanQuery) ||
                p.hashtags.any { it.lowercase().contains(cleanQuery) } ||
                p.category.lowercase().contains(cleanQuery)

            val matchesSegment = if (cleanQuery.isNotBlank()) true else {
                if (activeSegment == 0) p.mediaData.isNotBlank()
                else p.postType == "discussion" || p.category == "Manga Discussion"
            }
            matchesQuery && matchesSegment
        }.sortedByDescending { it.likesCount + it.commentsCount * 2L }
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
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Input
            item(key = "explore_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search creators, #hashtags, anime art...", color = StoneAsh) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = ToriiVermilion)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = StoneAsh)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ToriiVermilion,
                        unfocusedBorderColor = HairlineBorder,
                        focusedContainerColor = CharcoalPlate,
                        unfocusedContainerColor = CharcoalPlate,
                        focusedTextColor = WashiWhite,
                        unfocusedTextColor = WashiWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input")
                )
            }

            // Trending Hashtags Strip
            item(key = "trending_hashtags") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = ToriiVermilion,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "TRENDING TAGS",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneAsh
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(trendingTags) { tag ->
                            val active = cleanQuery == tag.lowercase()
                            Surface(
                                color = if (active) ToriiVermilion else CharcoalPlate,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, if (active) ToriiVermilion else HairlineBorder),
                                modifier = Modifier.clickable {
                                    searchQuery = if (active) "" else "#$tag"
                                }
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) PureWhite else WashiWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Discover Creators Carousel
            if (matchingCreators.isNotEmpty()) {
                item(key = "discover_creators") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "DISCOVER CREATORS",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneAsh
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(matchingCreators, key = { it.userId }) { creator ->
                                val isFollowing = creator.userId in followingIds
                                Surface(
                                    color = CharcoalPlate,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, HairlineBorder),
                                    modifier = Modifier
                                        .width(172.dp)
                                        .clickable { onAuthorClick(creator.userId) }
                                        .testTag("discover_creator_${creator.userId}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CreatorAvatar(
                                            avatarData = creator.avatarData,
                                            displayName = creator.displayName,
                                            size = 54.dp,
                                            highlightBorder = true
                                        )
                                        Text(
                                            text = creator.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = WashiWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "@${creator.username}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StoneAsh,
                                            maxLines = 1
                                        )
                                        Surface(
                                            color = DeepLacquer,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = creator.creatorRole.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WashiWhite,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = "${formatCount(creator.followersCount)} followers",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StoneAsh
                                        )
                                        if (isFollowing) {
                                            OutlinedButton(
                                                onClick = { onFollowAuthor(creator.userId, creator.username) },
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(vertical = 4.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(34.dp)
                                            ) {
                                                Text("Following", style = MaterialTheme.typography.labelSmall, color = WashiWhite)
                                            }
                                        } else {
                                            Button(
                                                onClick = { onFollowAuthor(creator.userId, creator.username) },
                                                shape = RoundedCornerShape(6.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = ToriiVermilion,
                                                    contentColor = PureWhite
                                                ),
                                                contentPadding = PaddingValues(vertical = 4.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(34.dp)
                                            ) {
                                                Text("Follow", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Trending Artwork vs Popular Manga Discussions Segment
            if (cleanQuery.isBlank()) {
                item(key = "explore_segments") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("TRENDING ARTWORK", "MANGA DISCUSSIONS").forEachIndexed { idx, label ->
                            val selected = activeSegment == idx
                            Surface(
                                color = if (selected) WashiWhite else CharcoalPlate,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, if (selected) WashiWhite else HairlineBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeSegment = idx }
                                    .testTag("explore_segment_$idx")
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) SumiObsidian else StoneAsh,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Artwork 2-Column Editorial Grid when viewing Trending Artwork without text search
            if (cleanQuery.isBlank() && activeSegment == 0) {
                val pairs = matchingPosts.chunked(2)
                items(pairs) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { post ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.78f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CharcoalPlate)
                                    .clickable { onOpenComments(post) }
                            ) {
                                AnitistMediaImage(
                                    mediaRef = post.mediaData,
                                    contentDescription = post.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                0.45f to SumiObsidian.copy(alpha = 0f),
                                                1.0f to SumiObsidian.copy(alpha = 0.92f)
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = post.title.ifBlank { post.category },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = WashiWhite,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "@${post.authorUsername}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StoneAsh,
                                            maxLines = 1
                                        )
                                        Icon(
                                            Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = ToriiVermilion,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = formatCount(post.likesCount),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WashiWhite
                                        )
                                    }
                                }
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                if (matchingPosts.isEmpty()) {
                    item(key = "no_results") {
                        Surface(
                            color = CharcoalPlate,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No matching posts or discussions found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StoneAsh,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }
                } else {
                    items(matchingPosts, key = { it.id }) { post ->
                        PostEditorialCard(
                            post = post,
                            currentUserId = currentUserId,
                            isLiked = post.id in likedPostIds,
                            isBookmarked = post.id in bookmarkedPostIds,
                            isFollowingAuthor = post.authorId in followingIds,
                            onAuthorClick = onAuthorClick,
                            onLikeClick = { onLikePost(post) },
                            onCommentClick = { onOpenComments(post) },
                            onBookmarkClick = { onBookmarkPost(post) },
                            onFollowClick = { onFollowAuthor(post.authorId, post.authorUsername) },
                            onEditClick = { onEditPost(post) },
                            onDeleteClick = { onDeletePost(post) },
                            onReportClick = { onReportPost(post) },
                            onBlockClick = { onBlockAuthor(post.authorId, post.authorUsername) },
                            onHashtagClick = { searchQuery = "#$it" }
                        )
                    }
                }
            }
        }
    }
}
