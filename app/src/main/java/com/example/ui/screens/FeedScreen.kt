package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.ChampagneGold
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.FeedCategory
import com.example.data.FeedMediaType
import com.example.data.FeedPost
import com.example.data.MediaUtils
import com.example.data.MemberRole
import com.example.data.PostReportReason
import com.example.data.UiState
import com.example.ui.MasjidViewModel
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ReportFeedPostDialog
import kotlinx.coroutines.launch

@Composable
fun FeedScreen(
    viewModel: MasjidViewModel,
    onOpenGemini: () -> Unit
) {
    val context = LocalContext.current
    val postsState by viewModel.feedPostsState.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf<FeedCategory?>(null) }
    var showComposer by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<FeedPost?>(null) }
    var lightboxPost by remember { mutableStateOf<FeedPost?>(null) }
    var commentTargetPost by remember { mutableStateOf<FeedPost?>(null) }
    var reportTargetPost by remember { mutableStateOf<FeedPost?>(null) }
    var deleteTargetPost by remember { mutableStateOf<FeedPost?>(null) }
    var activeYouTubeId by remember { mutableStateOf<String?>(null) }
    var activeVideoPost by remember { mutableStateOf<FeedPost?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Islamic Feed",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Share reflections, photos, videos & YouTube lectures live",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenGemini,
                        modifier = Modifier.testTag("feed_open_gemini_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Ask Gemini Assistant",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Facebook-style Post Composer Bar
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showComposer = true }
                        .testTag("open_feed_composer_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val initials = viewModel.currentUserName
                                .split(' ')
                                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                                .take(2)
                                .joinToString("")
                                .ifEmpty { "MU" }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Share an ayah, photo, or video lecture...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ComposerShortcut(Icons.Rounded.AddPhotoAlternate, "Photo", MaterialTheme.colorScheme.primary) {
                                showComposer = true
                            }
                            ComposerShortcut(Icons.Rounded.PlayCircle, "YouTube / Video", MaterialTheme.colorScheme.secondary) {
                                showComposer = true
                            }
                            ComposerShortcut(Icons.Rounded.Edit, "Reminder", MaterialTheme.colorScheme.onSurfaceVariant) {
                                showComposer = true
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Posts") }
                    )
                    FeedCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            when (val state = postsState) {
                is UiState.Loading -> item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Forum,
                        title = "Feed unavailable",
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    val filtered = if (selectedCategory == null) {
                        state.data
                    } else {
                        state.data.filter { it.category == selectedCategory?.name }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Forum,
                                title = "Start the Islamic Feed",
                                message = "Share beneficial Qur'an reminders, photos, direct videos, or YouTube Islamic lectures synced in real time.",
                                action = {
                                    Button(
                                        onClick = { showComposer = true },
                                        modifier = Modifier.testTag("empty_create_post_button")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Create Post")
                                    }
                                }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { post ->
                            FeedPostCard(
                                post = post,
                                viewModel = viewModel,
                                onCommentClick = { commentTargetPost = post },
                                onEditClick = { editingPost = post },
                                onReportClick = { reportTargetPost = post },
                                onDeleteClick = { deleteTargetPost = post },
                                onOpenImage = { lightboxPost = post },
                                onPlayYouTube = { videoId -> activeYouTubeId = videoId },
                                onPlayVideo = { target -> activeVideoPost = target },
                                onShareClick = {
                                    viewModel.incrementShareCount(post.id)
                                    val shareText = buildString {
                                        if (post.title.isNotBlank()) append("${post.title}\n\n")
                                        append(post.content)
                                        if (post.mediaUrl.isNotBlank()) append("\n\n${post.mediaUrl}")
                                        append("\n\n— Shared from Masjidul Umar (${post.authorName})")
                                    }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Islamic Post"))
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showComposer || editingPost != null) {
        val currentEdit = editingPost
        FeedPostEditorDialog(
            initialPost = currentEdit,
            onDismiss = {
                showComposer = false
                editingPost = null
            },
            onDraftWithGemini = { topic -> viewModel.draftFeedPostWithGemini(topic) },
            onSubmit = { title, content, category, mediaType, mediaUrl, imageBase64, videoBase64 ->
                if (currentEdit == null) {
                    viewModel.createFeedPost(title, content, category, mediaType, mediaUrl, imageBase64, videoBase64)
                } else {
                    viewModel.updateFeedPost(currentEdit.id, title, content, category, mediaType, mediaUrl, imageBase64, videoBase64)
                }
                showComposer = false
                editingPost = null
            }
        )
    }

    lightboxPost?.let { post ->
        MediaImageViewerDialog(
            post = post,
            onDismiss = { lightboxPost = null }
        )
    }

    commentTargetPost?.let { post ->
        CommentsDialog(
            post = post,
            viewModel = viewModel,
            onDismiss = { commentTargetPost = null }
        )
    }

    activeYouTubeId?.let { videoId ->
        YouTubePlayerDialog(
            videoId = videoId,
            onDismiss = { activeYouTubeId = null }
        )
    }

    activeVideoPost?.let { post ->
        DirectVideoPlayerDialog(
            post = post,
            onDismiss = { activeVideoPost = null }
        )
    }

    reportTargetPost?.let { post ->
        ReportFeedPostDialog(
            post = post,
            onDismiss = { reportTargetPost = null },
            onSubmit = { reason, details ->
                viewModel.reportFeedPost(post, reason, details)
                reportTargetPost = null
            }
        )
    }

    deleteTargetPost?.let { post ->
        ConfirmDeleteDialog(
            title = "Delete Post?",
            message = "This will permanently remove this community post for everyone.",
            onDismiss = { deleteTargetPost = null },
            onConfirm = {
                viewModel.deleteFeedPost(post.id)
                deleteTargetPost = null
            }
        )
    }
}

@Composable
private fun ComposerShortcut(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    TextButton(onClick = onClick) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun FeedPostCard(
    post: FeedPost,
    viewModel: MasjidViewModel,
    onCommentClick: () -> Unit,
    onEditClick: () -> Unit,
    onReportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onOpenImage: () -> Unit,
    onPlayYouTube: (String) -> Unit,
    onPlayVideo: (FeedPost) -> Unit,
    onShareClick: () -> Unit
) {
    val likedByMe by viewModel.observeLikedByMe(post.id).collectAsStateWithLifecycle(initialValue = false)
    val authorRole = MemberRole.safeValueOf(post.authorRole)
    val isAdminAuthor = authorRole == MemberRole.ADMIN
    val isAuthor = post.authorId == viewModel.currentUserId
    val canEdit = isAuthor || viewModel.adminAccess
    val canDelete = viewModel.adminAccess || isAuthor
    val canReport = !isAuthor
    val mediaType = FeedMediaType.safeValueOf(post.mediaType)
    val base64Bitmap = remember(post.imageBase64) {
        if (post.imageBase64.isNotBlank()) MediaUtils.decodeBase64ToBitmap(post.imageBase64) else null
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Author Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val initials = post.authorName
                    .split(' ')
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    .take(2)
                    .joinToString("")
                    .ifEmpty { "MU" }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            if (isAdminAuthor) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primaryContainer,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isAdminAuthor) Color.White else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isAdminAuthor) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified Admin",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                        } else if (authorRole != MemberRole.MEMBER) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = authorRole.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(post.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = FeedCategory.safeValueOf(post.category).label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (canEdit) {
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier.testTag("edit_post_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit post",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    if (canReport) {
                        IconButton(
                            onClick = onReportClick,
                            modifier = Modifier.testTag("report_post_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = "Report post for admin review",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.testTag("delete_post_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete post",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (post.title.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Attached Media Rendering (Inline Video, Photo Picker Base64, Image URL, YouTube Stream, Video URL)
            val hasInlineVideo = post.videoBase64.isNotBlank()
            when {
                hasInlineVideo || (mediaType == FeedMediaType.VIDEO && post.mediaUrl.isNotBlank()) -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF071A14))
                            .clickable { onPlayVideo(post) }
                            .testTag("play_video_${post.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (base64Bitmap != null) {
                            Image(
                                bitmap = base64Bitmap.asImageBitmap(),
                                contentDescription = post.title.ifBlank { "Video preview" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0x66062018))
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(0xE60B3B2E),
                            modifier = Modifier.size(58.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play video clip",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xCC0B3B2E),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = if (hasInlineVideo) "Community Video · Tap to play" else "Video · Tap to stream",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                base64Bitmap != null -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenImage)
                            .testTag("open_image_${post.id}")
                    ) {
                        Image(
                            bitmap = base64Bitmap.asImageBitmap(),
                            contentDescription = post.title.ifBlank { "Community photo — tap to expand" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xB80B3B2E),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.ZoomOutMap, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Text("Tap to view", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }
                mediaType == FeedMediaType.IMAGE && post.mediaUrl.isNotBlank() -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenImage)
                            .testTag("open_image_${post.id}")
                    ) {
                        AsyncImage(
                            model = post.mediaUrl,
                            contentDescription = post.title.ifBlank { "Attached image — tap to expand" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xB80B3B2E),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.ZoomOutMap, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Text("Tap to view", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }
                mediaType == FeedMediaType.YOUTUBE && post.mediaUrl.isNotBlank() -> {
                    val ytId = remember(post.mediaUrl) { MediaUtils.extractYouTubeVideoId(post.mediaUrl) }
                    if (ytId != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onPlayYouTube(ytId) }
                                .testTag("play_youtube_${post.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = MediaUtils.youTubeThumbnailUrl(ytId),
                                contentDescription = "YouTube video thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0x55062018))
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xE60B3B2E),
                                modifier = Modifier.size(58.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Play YouTube video",
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xCC0B3B2E),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "YouTube · Tap to stream",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${post.likeCount} likes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${post.commentCount} comments · ${post.shareCount} shares", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Like / Comment / Share Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(
                    onClick = { viewModel.toggleLikePost(post.id, likedByMe) },
                    modifier = Modifier.weight(1f).testTag("like_post_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (likedByMe) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "Like",
                        tint = if (likedByMe) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (likedByMe) "Liked" else "Like",
                        color = if (likedByMe) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onCommentClick,
                    modifier = Modifier.weight(1f).testTag("comment_post_button_${post.id}")
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Comment", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                    onClick = onShareClick,
                    modifier = Modifier.weight(1f).testTag("share_post_button_${post.id}")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun MediaImageViewerDialog(
    post: FeedPost,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val base64Bitmap = remember(post.imageBase64) {
        if (post.imageBase64.isNotBlank()) MediaUtils.decodeBase64ToBitmap(post.imageBase64) else null
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF071A14)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = post.title.ifBlank { post.authorName },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${post.authorName} · ${post.dateLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close viewer", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        base64Bitmap != null -> {
                            Image(
                                bitmap = base64Bitmap.asImageBitmap(),
                                contentDescription = post.title.ifBlank { "Community photo" },
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        post.mediaUrl.isNotBlank() -> {
                            AsyncImage(
                                model = post.mediaUrl,
                                contentDescription = post.title.ifBlank { "Post image" },
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0D261E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = post.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun YouTubePlayerDialog(
    videoId: String,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF071A14)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("YouTube Stream", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Row {
                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId"))
                            runCatching { context.startActivity(intent) }
                        }) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = "Open in YouTube", tint = Color.White)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close video", tint = Color.White)
                        }
                    }
                }
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            settings.userAgentString =
                                "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                            webChromeClient = WebChromeClient()
                            webViewClient = WebViewClient()
                            loadDataWithBaseURL(
                                "https://www.youtube.com",
                                MediaUtils.youTubeEmbedHtml(videoId),
                                "text/html",
                                "utf-8",
                                null
                            )
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.destroy()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId"))
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.align(Alignment.End).padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Trouble loading? Open in YouTube app", color = ChampagneGold)
                }
            }
        }
    }
}

@Composable
private fun DirectVideoPlayerDialog(
    post: FeedPost,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    var resolvedUri by remember(post.id, post.videoBase64, post.mediaUrl) {
        mutableStateOf<Uri?>(
            if (post.videoBase64.isBlank() && post.mediaUrl.isNotBlank()) Uri.parse(post.mediaUrl) else null
        )
    }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(post.id, post.videoBase64) {
        if (post.videoBase64.isNotBlank()) {
            MediaUtils.writeBase64VideoToTempFile(context, post.videoBase64, post.id)
                .onSuccess { file -> resolvedUri = Uri.fromFile(file) }
                .onFailure { err -> loadError = err.localizedMessage ?: "Unable to prepare video clip." }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF071A14)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = post.title.ifBlank { "Community Video" },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close video", tint = Color.White)
                    }
                }
                when {
                    loadError != null -> {
                        Text(
                            text = loadError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    resolvedUri == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                    else -> {
                        val playUri = resolvedUri!!
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setVideoURI(playUri)
                                    setOnPreparedListener { start() }
                                    setOnErrorListener { _, _, _ ->
                                        loadError = "Unable to stream this video clip."
                                        true
                                    }
                                }
                            },
                            onRelease = { it.stopPlayback() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedPostEditorDialog(
    initialPost: FeedPost? = null,
    onDismiss: () -> Unit,
    onDraftWithGemini: suspend (String) -> Result<String>,
    onSubmit: (String, String, FeedCategory, FeedMediaType, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEditing = initialPost != null
    var title by remember(initialPost?.id) { mutableStateOf(initialPost?.title ?: "") }
    var content by remember(initialPost?.id) { mutableStateOf(initialPost?.content ?: "") }
    var category by remember(initialPost?.id) { mutableStateOf(FeedCategory.safeValueOf(initialPost?.category)) }
    var mediaType by remember(initialPost?.id) { mutableStateOf(FeedMediaType.safeValueOf(initialPost?.mediaType)) }
    var mediaUrl by remember(initialPost?.id) { mutableStateOf(initialPost?.mediaUrl ?: "") }
    var imageBase64 by remember(initialPost?.id) { mutableStateOf(initialPost?.imageBase64 ?: "") }
    var videoBase64 by remember(initialPost?.id) { mutableStateOf(initialPost?.videoBase64 ?: "") }
    var isCompressing by remember { mutableStateOf(false) }
    var isDrafting by remember { mutableStateOf(false) }
    var statusError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCompressing = true
            statusError = null
            scope.launch {
                MediaUtils.compressUriToBase64(context, uri)
                    .onSuccess { b64 ->
                        imageBase64 = b64
                        videoBase64 = ""
                        mediaUrl = ""
                        mediaType = FeedMediaType.IMAGE
                    }
                    .onFailure { err ->
                        statusError = err.localizedMessage ?: "Could not load selected photo."
                    }
                isCompressing = false
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCompressing = true
            statusError = null
            scope.launch {
                MediaUtils.readCompactVideoToBase64(context, uri)
                    .onSuccess { (vidB64, thumbB64) ->
                        videoBase64 = vidB64
                        imageBase64 = thumbB64
                        mediaUrl = ""
                        mediaType = FeedMediaType.VIDEO
                    }
                    .onFailure { err ->
                        statusError = err.localizedMessage ?: "Could not prepare selected video clip."
                    }
                isCompressing = false
            }
        }
    }

    val pickedPreview = remember(imageBase64) {
        if (imageBase64.isNotBlank()) MediaUtils.decodeBase64ToBitmap(imageBase64) else null
    }

    val urlValid = when (mediaType) {
        FeedMediaType.NONE -> true
        FeedMediaType.IMAGE -> imageBase64.isNotBlank() || MediaUtils.isSafeHttpsUrl(mediaUrl)
        FeedMediaType.YOUTUBE -> MediaUtils.extractYouTubeVideoId(mediaUrl) != null
        FeedMediaType.VIDEO -> videoBase64.isNotBlank() || MediaUtils.isSafeHttpsUrl(mediaUrl)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) "Edit Community Post" else "Create Community Post",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FeedCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Topic (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("feed_post_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Write a reflection, ayah, or lecture notes...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("feed_post_content_input")
                )

                Text("Attach Media (Optional)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FeedMediaType.entries.forEach { type ->
                        FilterChip(
                            selected = mediaType == type,
                            onClick = {
                                mediaType = type
                                statusError = null
                                if (type == FeedMediaType.NONE) {
                                    mediaUrl = ""
                                    imageBase64 = ""
                                    videoBase64 = ""
                                } else if (type != FeedMediaType.VIDEO) {
                                    videoBase64 = ""
                                }
                            },
                            label = { Text(type.label) }
                        )
                    }
                }

                if (mediaType == FeedMediaType.IMAGE) {
                    FilledTonalButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isCompressing,
                        modifier = Modifier.fillMaxWidth().testTag("pick_feed_photo_button")
                    ) {
                        if (isCompressing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (isCompressing) "Optimizing photo..." else "Upload Photo from Device")
                    }
                    if (pickedPreview != null) {
                        Image(
                            bitmap = pickedPreview.asImageBitmap(),
                            contentDescription = "Selected photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        TextButton(onClick = { imageBase64 = "" }) {
                            Text("Remove selected photo")
                        }
                    } else {
                        OutlinedTextField(
                            value = mediaUrl,
                            onValueChange = { mediaUrl = it },
                            label = { Text("Or paste Image URL (https://...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (mediaType == FeedMediaType.YOUTUBE) {
                    OutlinedTextField(
                        value = mediaUrl,
                        onValueChange = { mediaUrl = it },
                        label = { Text("YouTube URL (watch, youtu.be, shorts, live)") },
                        singleLine = true,
                        isError = mediaUrl.isNotBlank() && !urlValid,
                        modifier = Modifier.fillMaxWidth().testTag("youtube_url_input")
                    )
                } else if (mediaType == FeedMediaType.VIDEO) {
                    FilledTonalButton(
                        onClick = {
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        enabled = !isCompressing,
                        modifier = Modifier.fillMaxWidth().testTag("pick_feed_video_button")
                    ) {
                        if (isCompressing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (isCompressing) "Preparing video clip..." else "Upload Video Clip (up to 330 KB)")
                    }
                    if (videoBase64.isNotBlank()) {
                        if (pickedPreview != null) {
                            Image(
                                bitmap = pickedPreview.asImageBitmap(),
                                contentDescription = "Video frame preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Video clip ready (${videoBase64.length * 3 / 4096} KB)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = {
                                videoBase64 = ""
                                imageBase64 = ""
                            }) {
                                Text("Remove clip")
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = mediaUrl,
                            onValueChange = { mediaUrl = it },
                            label = { Text("Or paste Video URL (https://...mp4)") },
                            singleLine = true,
                            isError = mediaUrl.isNotBlank() && !urlValid,
                            modifier = Modifier.fillMaxWidth().testTag("video_url_input")
                        )
                    }
                }

                FilledTonalButton(
                    onClick = {
                        isDrafting = true
                        statusError = null
                        val topic = title.ifBlank { content.ifBlank { "${category.label} reflection for our mosque community" } }
                        scope.launch {
                            onDraftWithGemini(topic)
                                .onSuccess { draft -> content = draft }
                                .onFailure { err -> statusError = err.localizedMessage ?: "Gemini could not draft right now." }
                            isDrafting = false
                        }
                    },
                    enabled = !isDrafting,
                    modifier = Modifier.fillMaxWidth().testTag("draft_with_gemini_button")
                ) {
                    if (isDrafting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(if (isDrafting) "Drafting with Gemini..." else "Draft with Gemini AI")
                }

                if (statusError != null) {
                    Text(
                        text = statusError ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(title, content, category, mediaType, mediaUrl, imageBase64, videoBase64)
                },
                enabled = content.trim().length >= 5 && !isDrafting && !isCompressing && urlValid,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("submit_feed_post_button")
            ) {
                Text(if (isEditing) "Save Changes" else "Post Live")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CommentsDialog(
    post: FeedPost,
    viewModel: MasjidViewModel,
    onDismiss: () -> Unit
) {
    val comments by viewModel.observeComments(post.id).collectAsStateWithLifecycle(initialValue = emptyList())
    var commentText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Comments", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = post.title.ifBlank { post.authorName },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (comments.isEmpty()) {
                    Text(
                        text = "No comments yet. Share a respectful reflection!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(comments, key = { it.id }) { comment ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = comment.authorName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = comment.dateLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = comment.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Add a comment...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_text_input")
                    )
                    IconButton(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                viewModel.addComment(post.id, commentText)
                                commentText = ""
                            }
                        },
                        enabled = commentText.isNotBlank(),
                        modifier = Modifier.testTag("submit_comment_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = "Send comment",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
