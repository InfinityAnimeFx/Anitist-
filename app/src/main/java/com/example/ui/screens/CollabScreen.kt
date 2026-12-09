package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnitistConstants
import com.example.data.CollabProject
import com.example.data.CollabRequest
import com.example.data.CreatorProfile
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.CharcoalPlate
import com.example.ui.theme.DeepLacquer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneAsh
import com.example.ui.theme.SumiObsidian
import com.example.ui.theme.ToriiVermilion
import com.example.ui.theme.WashiWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollabScreen(
    collabs: List<CollabProject>,
    requests: List<CollabRequest>,
    creators: List<CreatorProfile>,
    currentUserId: String,
    isBusy: Boolean,
    onCreateCollab: (title: String, description: String, genreTag: String, rolesNeeded: List<String>, onSuccess: () -> Unit) -> Unit,
    onSendJoinOrInvite: (
        collab: CollabProject,
        recipientId: String,
        recipientUsername: String,
        requestType: String,
        role: String,
        message: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onRespondRequest: (CollabRequest, Boolean) -> Unit,
    onUpdateCollabStatus: (String, String) -> Unit,
    onAuthorClick: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Opportunities, 1 = Requests & Invites
    var selectedRoleFilter by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var joinTargetCollab by remember { mutableStateOf<CollabProject?>(null) }
    var inviteTargetCollab by remember { mutableStateOf<CollabProject?>(null) }

    val filteredCollabs = remember(collabs, selectedRoleFilter) {
        if (selectedRoleFilter == "All") collabs
        else collabs.filter { it.rolesNeeded.any { r -> r.equals(selectedRoleFilter, ignoreCase = true) } }
    }

    val pendingIncomingCount = remember(requests, currentUserId) {
        requests.count { it.recipientId == currentUserId && it.status == "pending" }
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Editorial Header + Post Collab Button
            item(key = "collab_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CREATOR COLLECTIVE", style = MaterialTheme.typography.labelSmall, color = ToriiVermilion)
                        Text("Collaborate on Anime Projects", style = MaterialTheme.typography.headlineMedium, color = WashiWhite)
                    }
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("new_collab_button")
                    ) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("NEW BRIEF", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tab Switcher
            item(key = "collab_tabs") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val tabs = listOf(
                        "OPPORTUNITIES (${collabs.size})",
                        if (pendingIncomingCount > 0) "INVITES & REQUESTS ($pendingIncomingCount)" else "INVITES & REQUESTS"
                    )
                    tabs.forEachIndexed { idx, label ->
                        val active = activeTab == idx
                        Surface(
                            color = if (active) WashiWhite else CharcoalPlate,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (active) WashiWhite else HairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = idx }
                                .testTag("collab_tab_$idx")
                        ) {
                            Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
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

            if (activeTab == 0) {
                // Role Filter Strip
                item(key = "collab_roles") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("All") + AnitistConstants.COLLAB_ROLES) { role ->
                            val selected = selectedRoleFilter == role
                            Surface(
                                color = if (selected) DeepLacquer else CharcoalPlate,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, if (selected) ToriiVermilion else HairlineBorder),
                                modifier = Modifier.clickable { selectedRoleFilter = role }
                            ) {
                                Text(
                                    text = role,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) WashiWhite else StoneAsh,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                items(filteredCollabs, key = { it.id }) { collab ->
                    val isOwner = collab.authorId == currentUserId
                    val isMember = currentUserId in collab.memberUids

                    Surface(
                        color = CharcoalPlate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collab_card_${collab.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.clickable { onAuthorClick(collab.authorId) }
                                ) {
                                    CreatorAvatar(collab.authorAvatar, collab.authorDisplayName, size = 36.dp)
                                    Column {
                                        Text(collab.authorDisplayName, style = MaterialTheme.typography.titleSmall, color = WashiWhite)
                                        Text("@${collab.authorUsername} • ${formatRelativeTime(collab.createdAt)}", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                                    }
                                }

                                Surface(
                                    color = when (collab.status) {
                                        "open" -> DeepLacquer
                                        "in_progress" -> SumiObsidian
                                        else -> HairlineBorder
                                    },
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (collab.status == "open") ToriiVermilion else HairlineBorder
                                    )
                                ) {
                                    Text(
                                        text = collab.status.replace("_", " ").uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (collab.status == "open") ToriiVermilion else WashiWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(color = SumiObsidian, shape = RoundedCornerShape(4.dp), border = BorderStroke(1.dp, HairlineBorder)) {
                                    Text(
                                        text = collab.genreTag.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StoneAsh,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "${collab.memberUids.size} creator(s) joined",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StoneAsh
                                )
                            }

                            Text(collab.title, style = MaterialTheme.typography.titleLarge, color = WashiWhite)
                            Text(collab.description, style = MaterialTheme.typography.bodyMedium, color = WashiWhite.copy(alpha = 0.85f))

                            Text("ROLES NEEDED", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                collab.rolesNeeded.forEach { role ->
                                    Surface(
                                        color = SumiObsidian,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, ToriiVermilion.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = role,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WashiWhite,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = HairlineBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isOwner && !collab.starterContent) {
                                    if (collab.status != "closed") {
                                        Button(
                                            onClick = { inviteTargetCollab = collab },
                                            colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.GroupAdd, null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Invite Creator", style = MaterialTheme.typography.labelMedium)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val next = if (collab.status == "open") "in_progress" else "closed"
                                                onUpdateCollabStatus(collab.id, next)
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                if (collab.status == "open") "Start" else "Close",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = WashiWhite
                                            )
                                        }
                                    } else {
                                        Text("Project closed", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                                    }
                                } else if (isMember) {
                                    Surface(
                                        color = SumiObsidian,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, EmeraldAccent)
                                    ) {
                                        Text(
                                            text = "JOINED MEMBER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldAccent,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                } else if (collab.status != "closed") {
                                    Button(
                                        onClick = { joinTargetCollab = collab },
                                        colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("join_collab_${collab.id}")
                                    ) {
                                        Icon(Icons.Filled.Send, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Request to Join Project", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Requests & Invitations Inbox
                if (requests.isEmpty()) {
                    item(key = "empty_requests") {
                        Surface(
                            color = CharcoalPlate,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Groups, null, tint = StoneAsh, modifier = Modifier.size(36.dp))
                                Text("No Active Requests or Invites", style = MaterialTheme.typography.titleMedium, color = WashiWhite)
                                Text(
                                    "Request to join an anime project or invite artists from your collaboration briefs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StoneAsh
                                )
                            }
                        }
                    }
                } else {
                    items(requests, key = { it.id }) { req ->
                        val isIncoming = req.recipientId == currentUserId
                        Surface(
                            color = CharcoalPlate,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (req.status == "pending" && isIncoming) ToriiVermilion else HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (req.requestType == "invitation") "INVITATION" else "JOIN REQUEST",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ToriiVermilion
                                    )
                                    Text(
                                        text = req.status.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when (req.status) {
                                            "accepted" -> EmeraldAccent
                                            "declined" -> StoneAsh
                                            else -> WashiWhite
                                        }
                                    )
                                }
                                Text(req.collabTitle, style = MaterialTheme.typography.titleMedium, color = WashiWhite)
                                Text(
                                    text = if (isIncoming) {
                                        "From @${req.senderUsername} • Role: ${req.role}"
                                    } else {
                                        "To @${req.recipientUsername} • Role: ${req.role}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StoneAsh
                                )
                                Text(req.message, style = MaterialTheme.typography.bodyMedium, color = WashiWhite.copy(alpha = 0.9f))

                                if (isIncoming && req.status == "pending") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { onRespondRequest(req, true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Accept")
                                        }
                                        OutlinedButton(
                                            onClick = { onRespondRequest(req, false) },
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Close, null, tint = WashiWhite, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Decline", color = WashiWhite)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Create Collab Brief Dialog
    if (showCreateDialog) {
        CreateCollabDialog(
            isBusy = isBusy,
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, desc, genre, roles ->
                onCreateCollab(title, desc, genre, roles) {
                    showCreateDialog = false
                }
            }
        )
    }

    // Request to Join Project Dialog
    joinTargetCollab?.let { collab ->
        JoinCollabDialog(
            collab = collab,
            isBusy = isBusy,
            onDismiss = { joinTargetCollab = null },
            onSubmit = { role, note ->
                onSendJoinOrInvite(
                    collab,
                    collab.authorId,
                    collab.authorUsername,
                    "join_request",
                    role,
                    note
                ) {
                    joinTargetCollab = null
                }
            }
        )
    }

    // Invite Creator to Project Dialog
    inviteTargetCollab?.let { collab ->
        val eligibleCreators = creators.filter { it.userId != currentUserId && it.userId !in collab.memberUids && !it.userId.startsWith("starter_") }
        InviteCreatorDialog(
            collab = collab,
            eligibleCreators = eligibleCreators,
            isBusy = isBusy,
            onDismiss = { inviteTargetCollab = null },
            onInvite = { creator, role, note ->
                onSendJoinOrInvite(
                    collab,
                    creator.userId,
                    creator.username,
                    "invitation",
                    role,
                    note
                ) {
                    inviteTargetCollab = null
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateCollabDialog(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (title: String, description: String, genreTag: String, roles: List<String>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf(AnitistConstants.COLLAB_GENRES.first()) }
    var selectedRoles by remember { mutableStateOf(setOf("Line Artist")) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalPlate,
        titleContentColor = WashiWhite,
        title = { Text("New Collaboration Brief", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100); error = null },
                    label = { Text("Project Title") },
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
                    value = description,
                    onValueChange = { description = it.take(800); error = null },
                    label = { Text("Creative Brief & Scope") },
                    minLines = 3,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ToriiVermilion,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = WashiWhite,
                        unfocusedTextColor = WashiWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("GENRE", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnitistConstants.COLLAB_GENRES.forEach { g ->
                        val active = genre == g
                        FilterChip(
                            selected = active,
                            onClick = { genre = g },
                            label = { Text(g, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepLacquer,
                                selectedLabelColor = WashiWhite,
                                containerColor = SumiObsidian,
                                labelColor = StoneAsh
                            )
                        )
                    }
                }
                Text("ROLES NEEDED (1–6)", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnitistConstants.COLLAB_ROLES.forEach { role ->
                        val active = role in selectedRoles
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedRoles = if (active) selectedRoles - role else (selectedRoles + role).take(6).toSet()
                            },
                            label = { Text(role, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepLacquer,
                                selectedLabelColor = WashiWhite,
                                containerColor = SumiObsidian,
                                labelColor = StoneAsh
                            )
                        )
                    }
                }
                if (!error.isNullOrBlank()) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = ToriiVermilion)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length < 3) {
                        error = "Title must be at least 3 characters."
                    } else if (description.trim().length < 10) {
                        error = "Description must be at least 10 characters."
                    } else if (selectedRoles.isEmpty()) {
                        error = "Select at least one role."
                    } else {
                        onSubmit(title.trim(), description.trim(), genre, selectedRoles.toList())
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite)
            ) {
                Text("Post Brief")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel", color = WashiWhite) }
        }
    )
}

@Composable
private fun JoinCollabDialog(
    collab: CollabProject,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (role: String, note: String) -> Unit
) {
    var selectedRole by remember { mutableStateOf(collab.rolesNeeded.firstOrNull() ?: "Illustrator") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalPlate,
        titleContentColor = WashiWhite,
        title = { Text("Join ${collab.title}", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select your role:", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                collab.rolesNeeded.forEach { role ->
                    val chosen = selectedRole == role
                    Surface(
                        color = if (chosen) DeepLacquer else SumiObsidian,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (chosen) ToriiVermilion else HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedRole = role }
                    ) {
                        Text(role, style = MaterialTheme.typography.bodySmall, color = WashiWhite, modifier = Modifier.padding(10.dp))
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(300) },
                    label = { Text("Pitch & portfolio note") },
                    placeholder = { Text("Share your style and availability...") },
                    minLines = 3,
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
                    val clean = note.trim().ifBlank { "Interested in collaborating as $selectedRole!" }
                    onSubmit(selectedRole, clean)
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite)
            ) {
                Text("Send Request")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel", color = WashiWhite) }
        }
    )
}

@Composable
private fun InviteCreatorDialog(
    collab: CollabProject,
    eligibleCreators: List<CreatorProfile>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onInvite: (creator: CreatorProfile, role: String, note: String) -> Unit
) {
    var selectedCreator by remember { mutableStateOf(eligibleCreators.firstOrNull()) }
    var selectedRole by remember { mutableStateOf(collab.rolesNeeded.firstOrNull() ?: "Illustrator") }
    var note by remember { mutableStateOf("Would love to collaborate with you on ${collab.title}!") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalPlate,
        titleContentColor = WashiWhite,
        title = { Text("Invite Creator", style = MaterialTheme.typography.titleLarge) },
        text = {
            if (eligibleCreators.isEmpty()) {
                Text(
                    "Other community creators will appear here as soon as they join ANITIST.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StoneAsh
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose creator:", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                    eligibleCreators.take(5).forEach { c ->
                        val chosen = selectedCreator?.userId == c.userId
                        Surface(
                            color = if (chosen) DeepLacquer else SumiObsidian,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (chosen) ToriiVermilion else HairlineBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedCreator = c }
                        ) {
                            Text(
                                "${c.displayName} (@${c.username}) • ${c.creatorRole}",
                                style = MaterialTheme.typography.bodySmall,
                                color = WashiWhite,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(300) },
                        label = { Text("Invitation message") },
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ToriiVermilion,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = WashiWhite,
                            unfocusedTextColor = WashiWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (selectedCreator != null) {
                Button(
                    onClick = { onInvite(selectedCreator!!, selectedRole, note.trim()) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = PureWhite)
                ) {
                    Text("Send Invite")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Close", color = WashiWhite) }
        }
    )
}
