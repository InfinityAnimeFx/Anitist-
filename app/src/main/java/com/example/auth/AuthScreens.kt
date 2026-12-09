package com.example.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AnitistConstants
import com.example.data.MediaProcessor
import com.example.data.StarterShowcaseCatalog
import com.example.ui.components.AnitistMediaImage
import com.example.ui.components.HankoSealBadge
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
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingSession by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSession = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian)
    ) {
        // Dramatic Sumi-e Torii hero background scaled slightly to fill bleed seamlessly
        Image(
            painter = painterResource(id = R.drawable.img_auth_hero_1796808553532),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = 1.38f, scaleY = 1.38f)
        )

        // Obsidian ink editorial vignette gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to SumiObsidian.copy(alpha = 0.88f),
                            0.38f to SumiObsidian.copy(alpha = 0.35f),
                            0.68f to SumiObsidian.copy(alpha = 0.85f),
                            1.0f to SumiObsidian.copy(alpha = 0.99f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top editorial brand index
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HankoSealBadge(symbol = "芸", size = 30.dp)
                    Text(
                        text = "TOKYO CREATOR STUDIO",
                        style = MaterialTheme.typography.labelMedium,
                        color = WashiWhite.copy(alpha = 0.85f)
                    )
                }
                Surface(
                    color = CharcoalPlate.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Text(
                        text = "VOL. 01",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneAsh,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Bottom masthead + Google Sign-In CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(3.dp)
                        .background(ToriiVermilion)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.brand_wordmark),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                    color = WashiWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.labelLarge,
                    color = ToriiVermilion
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "A minimalist sanctuary for anime illustrators, manga artists, video editors, and creative collaborators.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = WashiWhite.copy(alpha = 0.82f)
                )

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = DeepLacquer.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ToriiVermilion.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = WashiWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading && !isCheckingSession,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ToriiVermilion,
                        contentColor = PureWhite,
                        disabledContainerColor = ToriiVermilion.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading || isCheckingSession) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.action_sign_in_google),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Secure Google Authentication • Cloud Synced Studio",
                    style = MaterialTheme.typography.labelSmall,
                    color = StoneAsh,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatorOnboardingScreen(
    suggestedName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onCreateProfile: (
        username: String,
        displayName: String,
        creatorRole: String,
        bio: String,
        avatarData: String,
        coverData: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val defaultUsername = remember(suggestedName) {
        suggestedName.lowercase()
            .replace(Regex("[^a-z0-9_]"), "")
            .take(18)
            .ifBlank { "creator_${(100..999).random()}" }
    }

    var username by remember { mutableStateOf(defaultUsername) }
    var displayName by remember { mutableStateOf(suggestedName.ifBlank { "Anime Creator" }) }
    var selectedRole by remember { mutableStateOf(AnitistConstants.CREATOR_ROLES.first()) }
    var bio by remember { mutableStateOf("") }
    var avatarData by remember { mutableStateOf(StarterShowcaseCatalog.DRAWABLE_INK_RONIN) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = MediaProcessor.encodeImageUriToDataUri(context, uri, isAvatar = true)
                if (encoded != null) avatarData = encoded
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ToriiVermilion,
        unfocusedBorderColor = HairlineBorder,
        focusedContainerColor = CharcoalPlate,
        unfocusedContainerColor = CharcoalPlate,
        focusedTextColor = WashiWhite,
        unfocusedTextColor = WashiWhite,
        cursorColor = ToriiVermilion
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SumiObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HankoSealBadge(symbol = "創", size = 32.dp)
                Column {
                    Text(
                        text = "CREATOR STUDIO SETUP",
                        style = MaterialTheme.typography.labelMedium,
                        color = ToriiVermilion
                    )
                    Text(
                        text = "Claim your ANITIST identity",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WashiWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Avatar preview & picker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .border(2.dp, ToriiVermilion, CircleShape)
                        .clickable {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("onboarding_avatar_picker")
                ) {
                    AnitistMediaImage(
                        mediaRef = avatarData,
                        contentDescription = "Profile picture",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(ToriiVermilion),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddAPhoto,
                            contentDescription = "Choose photo",
                            tint = PureWhite,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Studio Avatar",
                        style = MaterialTheme.typography.titleMedium,
                        color = WashiWhite
                    )
                    Text(
                        text = "Tap to select artwork or portrait from your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneAsh
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it.lowercase().replace(Regex("[^a-z0-9_]"), "").take(24)
                    validationError = null
                },
                label = { Text("Username (@handle)") },
                prefix = { Text("@", color = ToriiVermilion) },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_username_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = displayName,
                onValueChange = {
                    displayName = it.take(40)
                    validationError = null
                },
                label = { Text("Display Name") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_display_name_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "PRIMARY CRAFT",
                style = MaterialTheme.typography.labelMedium,
                color = StoneAsh
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnitistConstants.CREATOR_ROLES.forEach { role ->
                    val selected = selectedRole == role
                    FilterChip(
                        selected = selected,
                        onClick = { selectedRole = role },
                        label = { Text(role, style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepLacquer,
                            selectedLabelColor = WashiWhite,
                            selectedLeadingIconColor = ToriiVermilion,
                            containerColor = CharcoalPlate,
                            labelColor = StoneAsh
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = ToriiVermilion
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(220) },
                label = { Text("Creator Bio (optional)") },
                placeholder = { Text("Digital anime illustrator • Open for manga collabs") },
                minLines = 3,
                maxLines = 4,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_bio_input")
            )

            val shownError = validationError ?: errorMessage
            if (!shownError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = shownError,
                    style = MaterialTheme.typography.bodySmall,
                    color = ToriiVermilion
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val trimmedUser = username.trim()
                    if (trimmedUser.length < 3) {
                        validationError = "Username must be at least 3 characters (letters, numbers, underscores)."
                        return@Button
                    }
                    if (displayName.trim().isEmpty()) {
                        validationError = "Please enter a display name."
                        return@Button
                    }
                    onCreateProfile(
                        trimmedUser,
                        displayName.trim(),
                        selectedRole,
                        bio.trim(),
                        avatarData,
                        StarterShowcaseCatalog.DRAWABLE_CYBER_SHRINE
                    )
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ToriiVermilion,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("complete_onboarding_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = PureWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Enter ANITIST Studio",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
