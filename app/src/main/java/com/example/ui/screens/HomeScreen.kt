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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CreatorProfile
import com.example.data.Post
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.PostEditorialCard
import com.example.ui.theme.CharcoalPlate
import com.example.ui.theme.DeepLacquer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneAsh
import com.example.ui.theme.SumiObsidian
import com.example.ui.theme.ToriiVermilion
import com.example.ui.theme.WashiWhite

@Composable
fun HomeScreen(
    posts: List<Post>,
    creators: List<CreatorProfile>,
    currentUserId: String,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    followingIds: Set<String>,
    onAuthorClick: (String) -> Unit,
    onLikePost: (Post) -> Unit,
    onOpenComments: (Post) -> Unit,
    onBookmarkPost: (Post) -> Unit,
    onFollowAuthor: (String, String) -> Unit,
    onEditPost: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onReportPost: (Post) -> Unit,
    onBlockAuthor: (String, String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onCreateClick: () -> Unit
) {
    var selectedFeedTab by remember { mutableIntStateOf(0) } // 0 = For You, 1 = Following
    var selectedCategory by remember { mutableStateOf("All") }
    var visibleCount by remember { mutableIntStateOf(10) }
    val listState = rememberLazyListState()

    val filteredPosts = remember(posts, selectedFeedTab, selectedCategory, followingIds, currentUserId) {
        posts.filter { post ->
            val matchesFeed = if (selectedFeedTab == 1) {
                post.authorId in followingIds || post.authorId == currentUserId
            } else true
            val matchesCat = selectedCategory == "All" || post.category == selectedCategory
            matchesFeed && matchesCat
        }
    }

    val displayedPosts = remember(filteredPosts, visibleCount) {
        filteredPosts.take(visibleCount)
    }

    // Infinite scrolling auto-expansion when reaching end of feed
    val reachedBottom by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= (displayedPosts.size - 2).coerceAtLeast(0)
        }
    }

    LaunchedEffect(reachedBottom, filteredPosts.size) {
        if (reachedBottom && visibleCount < filteredPosts.size) {
            visibleCount += 8
        }
    }

    val categories = listOf("All", "Anime Art", "Manga Discussion", "Traditional Ink", "Character Design", "AMV / Edit")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Feed Mode Selector (For You / Following)
            item(key = "feed_tabs") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("FOR YOU", "FOLLOWING").forEachIndexed { idx, label ->
                        val active = selectedFeedTab == idx
                        Surface(
                            color = if (active) WashiWhite else CharcoalPlate,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (active) WashiWhite else HairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedFeedTab = idx }
                                .testTag("home_tab_$idx")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) SumiObsidian else StoneAsh,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Active Creators Spotlight Ribbon
            item(key = "creators_ribbon") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "STUDIO SPOTLIGHT",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneAsh
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(creators.take(10), key = { it.userId }) { creator ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { onAuthorClick(creator.userId) }
                                    .testTag("spotlight_creator_${creator.userId}")
                            ) {
                                CreatorAvatar(
                                    avatarData = creator.avatarData,
                                    displayName = creator.displayName,
                                    size = 54.dp,
                                    highlightBorder = true
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = "@${creator.username.take(10)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WashiWhite
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter Strip
            item(key = "category_filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            color = if (selected) DeepLacquer else CharcoalPlate,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (selected) ToriiVermilion else HairlineBorder),
                            modifier = Modifier.clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) WashiWhite else StoneAsh,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            if (displayedPosts.isEmpty()) {
                item(key = "empty_feed") {
                    Surface(
                        color = CharcoalPlate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = ToriiVermilion,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (selectedFeedTab == 1) "Your Following feed is quiet" else "No posts in this category yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = WashiWhite
                            )
                            Text(
                                text = if (selectedFeedTab == 1) {
                                    "Follow anime artists in Explore or publish your first artwork to bring your studio feed to life."
                                } else {
                                    "Be the first creator to publish in $selectedCategory."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = StoneAsh
                            )
                            Button(
                                onClick = onCreateClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ToriiVermilion,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("Publish Artwork")
                            }
                        }
                    }
                }
            } else {
                items(displayedPosts, key = { it.id }) { post ->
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
                        onHashtagClick = onHashtagClick
                    )
                }
            }
        }
    }
}
