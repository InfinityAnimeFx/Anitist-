package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnitistConstants
import com.example.data.MediaProcessor
import com.example.data.Post
import com.example.data.StarterShowcaseCatalog
import com.example.ui.components.AnitistMediaImage
import com.example.ui.theme.CharcoalPlate
import com.example.ui.theme.DeepLacquer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoneAsh
import com.example.ui.theme.SumiObsidian
import com.example.ui.theme.ToriiVermilion
import com.example.ui.theme.WashiWhite
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateStudioScreen(
    editingPost: Post? = null,
    initialMode: Int = 0, // 0 = Artwork, 1 = Discussion, 2 = Reel Video
    isBusy: Boolean,
    onClose: () -> Unit,
    onPublishPost: (
        postType: String,
        title: String,
        caption: String,
        mediaData: String,
        category: String,
        hashtags: List<String>
    ) -> Unit,
    onUpdatePost: (
        postId: String,
        title: String,
        caption: String,
        category: String,
        hashtags: List<String>,
        mediaData: String
    ) -> Unit,
    onPublishReel: (
        title: String,
        caption: String,
        videoUri: String,
        coverMedia: String,
        audioTrack: String,
        motionStyle: String,
        hashtags: List<String>
    ) -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember(editingPost, initialMode) {
        mutableIntStateOf(
            when {
                editingPost != null && editingPost.postType == "discussion" -> 1
                editingPost != null -> 0
                else -> initialMode
            }
        )
    }

    var title by remember(editingPost) { mutableStateOf(editingPost?.title.orEmpty()) }
    var caption by remember(editingPost) { mutableStateOf(editingPost?.caption.orEmpty()) }
    var hashtagInput by remember(editingPost) {
        mutableStateOf(editingPost?.hashtags?.joinToString(" ") { "#$it" }.orEmpty())
    }
    var selectedCategory by remember(editingPost) {
        mutableStateOf(editingPost?.category ?: AnitistConstants.POST_CATEGORIES.first())
    }
    var mediaData by remember(editingPost) { mutableStateOf(editingPost?.mediaData.orEmpty()) }
    var pickedVideoUri by remember { mutableStateOf("") }
    var audioTrack by remember { mutableStateOf("Original Creator Audio") }
    var motionStyle by remember { mutableStateOf("ken_burns") }
    var isEncodingMedia by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isEncodingMedia = true
                val encoded = MediaProcessor.encodeImageUriToDataUri(context, uri, isAvatar = false)
                isEncodingMedia = false
                if (encoded != null) {
                    mediaData = encoded
                    validationError = null
                } else {
                    validationError = "Could not process that image. Please try another photo."
                }
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            pickedVideoUri = uri.toString()
            motionStyle = "video"
            scope.launch {
                isEncodingMedia = true
                val thumb = MediaProcessor.extractVideoThumbnailDataUri(context, uri)
                isEncodingMedia = false
                if (thumb != null) mediaData = thumb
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
    ) {
        // Studio Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("create_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = WashiWhite
                    )
                }
                Column {
                    Text(
                        text = if (editingPost != null) "EDIT PUBLICATION" else "CREATE STUDIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = ToriiVermilion
                    )
                    Text(
                        text = when (mode) {
                            0 -> "Publish Artwork"
                            1 -> "Manga Discussion"
                            else -> "Upload Vertical Reel"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = WashiWhite
                    )
                }
            }

            Button(
                onClick = {
                    val parsedTags = (hashtagInput + " " + caption)
                        .split(Regex("[\\s,]+"))
                        .filter { it.startsWith("#") && it.length > 1 }
                        .map { it.removePrefix("#").replace(Regex("[^a-zA-Z0-9_]"), "").lowercase() }
                        .filter { it.isNotBlank() }
                        .distinct()
                        .take(10)

                    when {
                        editingPost != null -> {
                            if (caption.trim().isEmpty()) {
                                validationError = "Caption cannot be empty."
                                return@Button
                            }
                            onUpdatePost(editingPost.id, title, caption, selectedCategory, parsedTags, mediaData)
                        }
                        mode == 2 -> {
                            if (title.trim().isEmpty()) {
                                validationError = "Give your Reel a title."
                                return@Button
                            }
                            val cover = mediaData.ifBlank { StarterShowcaseCatalog.DRAWABLE_CYBER_SHRINE }
                            val style = if (pickedVideoUri.isNotBlank()) "video" else motionStyle
                            onPublishReel(title, caption, pickedVideoUri, cover, audioTrack, style, parsedTags)
                        }
                        else -> {
                            if (caption.trim().isEmpty()) {
                                validationError = "Write a caption or discussion body."
                                return@Button
                            }
                            val postType = if (mode == 1) "discussion" else "artwork"
                            val finalMedia = if (mode == 1) "" else mediaData
                            val finalCat = if (mode == 1) "Manga Discussion" else selectedCategory
                            onPublishPost(postType, title, caption, finalMedia, finalCat, parsedTags)
                        }
                    }
                },
                enabled = !isBusy && !isEncodingMedia,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ToriiVermilion,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("publish_content_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = PureWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (editingPost != null) "SAVE" else "PUBLISH",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        HorizontalDivider(color = HairlineBorder)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 580.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Format Switcher (hidden when editing existing post)
                if (editingPost == null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            Triple(0, "Artwork", Icons.Filled.Palette),
                            Triple(1, "Discussion", Icons.Filled.Article),
                            Triple(2, "Reel Video", Icons.Filled.MovieCreation)
                        )
                        tabs.forEach { (idx, label, icon) ->
                            val selected = mode == idx
                            Surface(
                                color = if (selected) DeepLacquer else CharcoalPlate,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (selected) ToriiVermilion else HairlineBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        mode = idx
                                        validationError = null
                                    }
                                    .testTag("create_mode_$idx")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) ToriiVermilion else StoneAsh,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) WashiWhite else StoneAsh
                                    )
                                }
                            }
                        }
                    }
                }

                // Media Picker Area (Artwork or Reel)
                if (mode == 0 || mode == 2) {
                    Surface(
                        color = CharcoalPlate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (mediaData.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    AnitistMediaImage(
                                        mediaRef = mediaData,
                                        contentDescription = "Selected media preview",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            if (pickedVideoUri.isNotBlank()) {
                                Surface(
                                    color = DeepLacquer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Video attached from device gallery • Ready for full-screen playback",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WashiWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (mode == 2) {
                                    Button(
                                        onClick = {
                                            videoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = WashiWhite,
                                            contentColor = SumiObsidian
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("pick_video_button")
                                    ) {
                                        Icon(Icons.Filled.VideoLibrary, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Pick Video", fontWeight = FontWeight.Bold)
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        imagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pick_image_button")
                                ) {
                                    Icon(Icons.Filled.AddPhotoAlternate, null, tint = ToriiVermilion, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (mode == 2) "Pick Cover Art" else "Upload Artwork",
                                        color = WashiWhite
                                    )
                                }
                            }

                            if (isEncodingMedia) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ToriiVermilion)
                                    Text("Optimizing media for cloud gallery...", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                                }
                            }
                        }
                    }
                }

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(if (mode == 2) 100 else 120)
                        validationError = null
                    },
                    label = {
                        Text(
                            when (mode) {
                                0 -> "Artwork Title"
                                1 -> "Discussion Topic"
                                else -> "Reel Title *"
                            }
                        )
                    },
                    placeholder = { Text("e.g. Midnight Torii Ink Study") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_title_input")
                )

                // Caption / Body
                OutlinedTextField(
                    value = caption,
                    onValueChange = {
                        caption = it.take(if (mode == 2) 400 else 1000)
                        validationError = null
                    },
                    label = { Text(if (mode == 1) "Discussion Details *" else "Caption & Creative Notes *") },
                    placeholder = { Text("Share your process, manga thoughts, or tools used...") },
                    minLines = 4,
                    maxLines = 7,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_caption_input")
                )

                // Hashtags
                OutlinedTextField(
                    value = hashtagInput,
                    onValueChange = { hashtagInput = it },
                    label = { Text("Hashtags (up to 10)") },
                    placeholder = { Text("#animeart #manga #sumie #sakuga") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_hashtags_input")
                )

                // Category Chips or Reel Motion Preset
                if (mode == 0) {
                    Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnitistConstants.POST_CATEGORIES.forEach { cat ->
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, style = MaterialTheme.typography.bodySmall) },
                                leadingIcon = if (selected) {
                                    { Icon(Icons.Filled.Check, null, modifier = Modifier.size(14.dp)) }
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
                } else if (mode == 2) {
                    OutlinedTextField(
                        value = audioTrack,
                        onValueChange = { audioTrack = it.take(80) },
                        label = { Text("Audio Track Label") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pickedVideoUri.isBlank()) {
                        Text("CINEMATIC MOTION STYLE (FOR ARTWORK REELS)", style = MaterialTheme.typography.labelSmall, color = StoneAsh)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ken_burns" to "Zoom Pan", "manga_pan" to "Manga Pan", "ink_pulse" to "Ink Pulse").forEach { (key, label) ->
                                val active = motionStyle == key
                                Surface(
                                    color = if (active) DeepLacquer else CharcoalPlate,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, if (active) ToriiVermilion else HairlineBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { motionStyle = key }
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                                        Text(label, style = MaterialTheme.typography.labelSmall, color = WashiWhite)
                                    }
                                }
                            }
                        }
                    }
                }

                if (!validationError.isNullOrBlank()) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = ToriiVermilion
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
