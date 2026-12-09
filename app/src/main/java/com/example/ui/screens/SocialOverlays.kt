package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BlockedUser
import com.example.data.Conversation
import com.example.data.CreatorProfile
import com.example.data.DirectMessage
import com.example.data.NotificationItem
import com.example.data.UserSettings
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.CharcoalPlate
import com.example.ui.theme.DeepLacquer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneAsh
import com.example.ui.theme.SumiObsidian
import com.example.ui.theme.ToriiVermilion
import com.example.ui.theme.WashiWhite

@Composable
private fun OverlayTopHeader(
    eyebrow: String,
    title: String,
    onBack: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("overlay_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = WashiWhite)
            }
            Column {
                Text(eyebrow, style = MaterialTheme.typography.labelSmall, color = ToriiVermilion)
                Text(title, style = MaterialTheme.typography.titleLarge, color = WashiWhite)
            }
        }
        HorizontalDivider(color = HairlineBorder)
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onMarkRead: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        OverlayTopHeader("ACTIVITY STREAM", "Notifications", onBack)

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.NotificationsNone, null, tint = StoneAsh, modifier = Modifier.size(40.dp))
                    Text("All caught up", style = MaterialTheme.typography.titleMedium, color = WashiWhite)
                    Text("Likes, replies, new followers, and collab invites appear here.", style = MaterialTheme.typography.bodySmall, color = StoneAsh)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    Surface(
                        color = if (notif.read) CharcoalPlate else DeepLacquer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (notif.read) HairlineBorder else ToriiVermilion.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!notif.read) onMarkRead(notif.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val icon = when (notif.type) {
                                "like" -> Icons.Filled.Favorite
                                "follow" -> Icons.Filled.PersonAdd
                                "collab_request", "collab_invite", "collab_accepted" -> Icons.Filled.Groups
                                else -> Icons.Outlined.Forum
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(SumiObsidian),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, null, tint = ToriiVermilion, modifier = Modifier.size(18.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.message, style = MaterialTheme.typography.bodyMedium, color = WashiWhite)
                                Text(formatRelativeTime(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                            }
                            if (!notif.read) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(ToriiVermilion)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectMessagesInboxScreen(
    conversations: List<Conversation>,
    creators: List<CreatorProfile>,
    currentUserId: String,
    onOpenConversation: (Conversation) -> Unit,
    onStartChatWithCreator: (CreatorProfile) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val messageableCreators = remember(creators, currentUserId) {
        creators.filter { it.userId != currentUserId && !it.userId.startsWith("starter_") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        OverlayTopHeader("CREATOR INBOX", "Direct Messages", onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messageableCreators.isNotEmpty()) {
                item(key = "start_new_chat") {
                    Text("START A CONVERSATION", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                }
                items(messageableCreators.take(5), key = { "new_${it.userId}" }) { creator ->
                    Surface(
                        color = CharcoalPlate,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStartChatWithCreator(creator) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CreatorAvatar(creator.avatarData, creator.displayName, size = 38.dp)
                                Column {
                                    Text(creator.displayName, style = MaterialTheme.typography.titleSmall, color = WashiWhite)
                                    Text("@${creator.username} • ${creator.creatorRole}", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                                }
                            }
                            Text("MESSAGE", style = MaterialTheme.typography.labelSmall, color = ToriiVermilion, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item(key = "threads_header") {
                Spacer(modifier = Modifier.height(6.dp))
                Text("RECENT THREADS", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
            }

            if (conversations.isEmpty()) {
                item(key = "empty_dm") {
                    Surface(
                        color = CharcoalPlate,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Forum, null, tint = StoneAsh, modifier = Modifier.size(34.dp))
                            Text("No direct messages yet", style = MaterialTheme.typography.titleMedium, color = WashiWhite)
                            Text(
                                "Tap any signed-in creator above or from Explore/Collab to start a real-time chat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StoneAsh
                            )
                        }
                    }
                }
            } else {
                items(conversations, key = { it.id }) { conv ->
                    val peerName = conv.peerUsername(currentUserId)
                    Surface(
                        color = CharcoalPlate,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenConversation(conv) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CreatorAvatar("", peerName, size = 44.dp, highlightBorder = true)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("@$peerName", style = MaterialTheme.typography.titleSmall, color = WashiWhite)
                                    Text(formatRelativeTime(conv.updatedAt), style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                                }
                                Text(
                                    text = conv.lastMessage.ifBlank { "New conversation" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StoneAsh,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatThreadScreen(
    conversation: Conversation,
    messages: List<DirectMessage>,
    currentUserId: String,
    onSendMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var draft by remember { mutableStateOf("") }
    val peerUsername = conversation.peerUsername(currentUserId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        OverlayTopHeader("DIRECT MESSAGE", "@$peerUsername", onBack)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item(key = "chat_empty") {
                    Text(
                        "Say hello to @$peerUsername and kick off your anime collaboration.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneAsh
                    )
                }
            }
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId == currentUserId
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isMine) ToriiVermilion else CharcoalPlate,
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isMine) 12.dp else 2.dp,
                            bottomEnd = if (isMine) 2.dp else 12.dp
                        ),
                        border = if (isMine) null else BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = formatRelativeTime(msg.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = HairlineBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(1000) },
                placeholder = { Text("Message @$peerUsername...", color = StoneAsh) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ToriiVermilion,
                    unfocusedBorderColor = HairlineBorder,
                    focusedContainerColor = CharcoalPlate,
                    unfocusedContainerColor = CharcoalPlate,
                    focusedTextColor = WashiWhite,
                    unfocusedTextColor = WashiWhite
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_message_input")
            )
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSendMessage(draft.trim())
                        draft = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ToriiVermilion)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.cd_send_message), tint = PureWhite)
            }
        }
    }
}

@Composable
fun SettingsSafetyScreen(
    settings: UserSettings,
    blockedUsers: List<BlockedUser>,
    isBusy: Boolean,
    onSaveSettings: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onUnblockUser: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var privateAccount by remember(settings) { mutableStateOf(settings.privateAccount) }
    var allowDms by remember(settings) { mutableStateOf(settings.allowDirectMessages) }
    var notificationsEnabled by remember(settings) { mutableStateOf(settings.notificationsEnabled) }
    var showActivity by remember(settings) { mutableStateOf(settings.showActivityStatus) }
    var confirmDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        OverlayTopHeader("ACCOUNT & SAFETY", "Settings & Moderation", onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Privacy Settings Card
            Surface(
                color = CharcoalPlate,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PRIVACY & NOTIFICATIONS", style = MaterialTheme.typography.labelMedium, color = ToriiVermilion)
                    SettingToggleRow("Private Studio Mode", "Limit discovery recommendations", privateAccount) {
                        privateAccount = it
                        onSaveSettings(privateAccount, allowDms, notificationsEnabled, showActivity)
                    }
                    SettingToggleRow("Allow Direct Messages", "Let creators send you 1:1 messages", allowDms) {
                        allowDms = it
                        onSaveSettings(privateAccount, allowDms, notificationsEnabled, showActivity)
                    }
                    SettingToggleRow("Activity Notifications", "Receive likes, comments, and collab alerts", notificationsEnabled) {
                        notificationsEnabled = it
                        onSaveSettings(privateAccount, allowDms, notificationsEnabled, showActivity)
                    }
                    SettingToggleRow("Show Online Presence", "Display active indicator on studio profile", showActivity) {
                        showActivity = it
                        onSaveSettings(privateAccount, allowDms, notificationsEnabled, showActivity)
                    }
                }
            }

            // Blocked Users Card
            Surface(
                color = CharcoalPlate,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Block, null, tint = ToriiVermilion, modifier = Modifier.size(18.dp))
                        Text("BLOCKED CREATORS (${blockedUsers.size})", style = MaterialTheme.typography.labelMedium, color = WashiWhite)
                    }
                    if (blockedUsers.isEmpty()) {
                        Text("You haven't blocked any users.", style = MaterialTheme.typography.bodySmall, color = StoneAsh)
                    } else {
                        blockedUsers.forEach { blocked ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("@${blocked.targetUsername}", style = MaterialTheme.typography.bodyMedium, color = WashiWhite)
                                OutlinedButton(
                                    onClick = { onUnblockUser(blocked.targetUserId, blocked.targetUsername) },
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Unblock", style = MaterialTheme.typography.labelSmall, color = WashiWhite)
                                }
                            }
                        }
                    }
                }
            }

            // Community Guidelines Card
            Surface(
                color = CharcoalPlate,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Gavel, null, tint = ToriiVermilion, modifier = Modifier.size(18.dp))
                        Text("ANITIST COMMUNITY GUIDELINES", style = MaterialTheme.typography.labelMedium, color = WashiWhite)
                    }
                    Text(
                        "1. Respect Original Art — Always credit collaborators and never upload stolen artwork.\n" +
                            "2. Constructive Critique — Keep feedback respectful and focused on craft.\n" +
                            "3. Zero Spam & Harassment — Abuse, spam floods, and explicit content are removed promptly.\n" +
                            "4. Safe Collaborations — Use in-app Collab Requests to agree on roles and credits transparently.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneAsh
                    )
                }
            }

            // Account Actions: Sign Out & Delete Account
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = CharcoalPlate, contentColor = WashiWhite),
                border = BorderStroke(1.dp, HairlineBorder),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_sign_out), style = MaterialTheme.typography.titleSmall)
            }

            OutlinedButton(
                onClick = { confirmDeleteDialog = true },
                enabled = !isBusy,
                border = BorderStroke(1.dp, ToriiVermilion),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("delete_account_button")
            ) {
                Icon(Icons.Filled.DeleteForever, null, tint = ToriiVermilion, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_delete_account), style = MaterialTheme.typography.titleSmall, color = ToriiVermilion)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (confirmDeleteDialog) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            containerColor = CharcoalPlate,
            titleContentColor = WashiWhite,
            title = { Text("Delete ANITIST Account?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "This permanently removes your creator profile, published posts, reels, and privacy settings. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StoneAsh
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDeleteDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmDeleteDialog = false }) {
                    Text("Cancel", color = WashiWhite)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = WashiWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StoneAsh)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = ToriiVermilion,
                uncheckedThumbColor = StoneAsh,
                uncheckedTrackColor = SumiObsidian
            )
        )
    }
}
