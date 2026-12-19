package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FeedComment
import com.example.data.FeedPost
import com.example.data.tr
import com.example.ui.MasjidViewModel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import kotlinx.coroutines.delay
import kotlin.math.abs

internal enum class CommentSortMode { TOP, NEWEST }

internal fun groupFeedCommentsIntoThreads(
    comments: List<FeedComment>,
    sortMode: CommentSortMode
): Pair<List<FeedComment>, Map<String, List<FeedComment>>> {
    val topLevelRaw = comments.filter { it.parentCommentId.isBlank() }
    val topIds = topLevelRaw.mapTo(mutableSetOf()) { it.id }
    val repliesByParent = comments
        .filter { it.parentCommentId.isNotBlank() && it.parentCommentId in topIds }
        .groupBy { it.parentCommentId }
    val orphanReplies = comments.filter { it.parentCommentId.isNotBlank() && it.parentCommentId !in topIds }
    val allRoots = topLevelRaw + orphanReplies

    val sortedRoots = when (sortMode) {
        CommentSortMode.TOP -> allRoots.sortedWith(
            compareByDescending<FeedComment> { it.likeCount + (repliesByParent[it.id]?.size ?: 0) }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
        )
        CommentSortMode.NEWEST -> allRoots.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }
    return sortedRoots to repliesByParent
}

private val AvatarPalette = listOf(
    Color(0xFF0E6245),
    Color(0xFF1F7A6E),
    Color(0xFFB38728),
    Color(0xFF2B5D7C),
    Color(0xFF6B4E71),
    Color(0xFF9C4A3B)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedCommentsBottomSheet(
    post: FeedPost,
    viewModel: MasjidViewModel,
    onDismiss: () -> Unit
) {
    val comments by viewModel.observeComments(post.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }

    var commentText by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(CommentSortMode.TOP) }
    var replyingTo by remember { mutableStateOf<FeedComment?>(null) }
    var deleteTarget by remember { mutableStateOf<FeedComment?>(null) }
    val expandedThreads = remember { mutableStateMapOf<String, Boolean>() }

    // Group comments into top-level threads and nested replies
    val grouped = remember(comments, sortMode) {
        groupFeedCommentsIntoThreads(comments, sortMode)
    }
    val topComments = grouped.first
    val repliesByParent = grouped.second

    val quickChips = listOf(
        tr("MashaAllah ✨", "Mach'Allah ✨", "ما شاء الله ✨"),
        tr("Ameen 🤲", "Amine 🤲", "آمين 🤲"),
        tr("BarakAllahu Feek", "BarakAllahu Fik", "بارك الله فيك"),
        tr("JazakAllah Khair", "JazakAllah Khair", "جزاك الله خيراً"),
        "❤️",
        "🤲",
        "👍"
    )

    fun startReply(comment: FeedComment, threadRootId: String) {
        replyingTo = comment.copy(parentCommentId = threadRootId)
        runCatching { focusRequester.requestFocus() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 680.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Sheet Header with live count badge & sort chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = tr("Comments", "Commentaires", "التعليقات"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${comments.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = tr("Close comments", "Fermer les commentaires", "إغلاق التعليقات")
                        )
                    }
                }

                // Mini post preview + Sort toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = post.title.ifBlank { post.content }.take(48),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = sortMode == CommentSortMode.TOP,
                            onClick = { sortMode = CommentSortMode.TOP },
                            label = { Text(tr("Top", "Populaires", "الأبرز"), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = sortMode == CommentSortMode.NEWEST,
                            onClick = { sortMode = CommentSortMode.NEWEST },
                            label = { Text(tr("Newest", "Récents", "الأحدث"), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Comments List
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (topComments.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Forum,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Text(
                            text = tr("Start the conversation", "Lancez la discussion", "ابدأ النقاش"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(
                                "Be the first to share a kind reflection, du'a, or question below.",
                                "Soyez le premier à partager une belle réflexion, une dou'a ou une question.",
                                "كن أول من يشارك بكلمة طيبة أو دعاء أو سؤال في الأسفل."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(topComments, key = { it.id }) { comment ->
                            val replies = repliesByParent[comment.id].orEmpty()
                            val isExpanded = expandedThreads[comment.id] ?: (replies.size <= 2)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                CommentThreadRow(
                                    post = post,
                                    comment = comment,
                                    viewModel = viewModel,
                                    isReply = false,
                                    onReply = { startReply(comment, comment.id) },
                                    onDelete = { deleteTarget = comment }
                                )

                                if (replies.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier.padding(start = 22.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (isExpanded) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(IntrinsicSize.Min)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(2.dp)
                                                        .fillMaxHeight()
                                                        .background(MaterialTheme.colorScheme.outlineVariant)
                                                )
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(start = 10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    replies.forEach { reply ->
                                                        CommentThreadRow(
                                                            post = post,
                                                            comment = reply,
                                                            viewModel = viewModel,
                                                            isReply = true,
                                                            onReply = { startReply(reply, comment.id) },
                                                            onDelete = { deleteTarget = reply }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (replies.size > 2 || !isExpanded) {
                                            Row(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable { expandedThreads[comment.id] = !isExpanded }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(18.dp)
                                                        .height(1.5.dp)
                                                        .background(MaterialTheme.colorScheme.outlineVariant)
                                                )
                                                Text(
                                                    text = if (isExpanded) {
                                                        tr("Hide replies", "Masquer les réponses", "إخفاء الردود")
                                                    } else {
                                                        tr(
                                                            "View ${replies.size} ${if (replies.size == 1) "reply" else "replies"}",
                                                            "Voir ${replies.size} ${if (replies.size == 1) "réponse" else "réponses"}",
                                                            "عرض ${replies.size} ردود"
                                                        )
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Islamic & Emoji Reaction Strip (TikTok style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickChips.forEach { chip ->
                    Surface(
                        onClick = {
                            commentText = if (commentText.isBlank()) chip else "${commentText.trimEnd()} $chip"
                        },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Replying-to indicator bar
            AnimatedVisibility(visible = replyingTo != null) {
                val target = replyingTo
                if (target != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tr(
                                    "Replying to @${target.authorName}",
                                    "Réponse à @${target.authorName}",
                                    "الرد على @${target.authorName}"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { replyingTo = null }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = tr("Cancel reply", "Annuler la réponse", "إلغاء الرد"),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Sticky Modern Pill Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommentAvatar(
                    name = viewModel.currentUserName,
                    isPostAuthor = viewModel.currentUserId == post.authorId,
                    sizeDp = 36
                )
                TextField(
                    value = commentText,
                    onValueChange = { if (it.length <= 600) commentText = it },
                    placeholder = {
                        Text(
                            text = replyingTo?.let {
                                tr("Reply to ${it.authorName}...", "Répondre à ${it.authorName}...", "اكتب رداً لـ ${it.authorName}...")
                            } ?: tr("Add a comment...", "Ajouter un commentaire...", "أضف تعليقاً..."),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .testTag("comment_text_input")
                )
                val canSend = commentText.isNotBlank()
                Surface(
                    shape = CircleShape,
                    color = if (canSend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            val clean = commentText.trim()
                            if (clean.isNotEmpty()) {
                                val target = replyingTo
                                val parentId = target?.parentCommentId?.ifBlank { target.id } ?: ""
                                val replyName = target?.authorName ?: ""
                                viewModel.addComment(
                                    postId = post.id,
                                    text = clean,
                                    parentCommentId = parentId,
                                    replyToName = replyName
                                )
                                if (parentId.isNotBlank()) {
                                    expandedThreads[parentId] = true
                                }
                                commentText = ""
                                replyingTo = null
                            }
                        },
                        enabled = canSend,
                        modifier = Modifier.testTag("submit_comment_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = tr("Send comment", "Envoyer le commentaire", "إرسال التعليق"),
                            tint = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Comment?", "Supprimer le commentaire ?", "حذف التعليق؟"),
            message = tr(
                "This comment will be removed for everyone in the community.",
                "Ce commentaire sera supprimé pour toute la communauté.",
                "سيُحذف هذا التعليق للجميع في المجتمع."
            ),
            onDismiss = { deleteTarget = null },
            onConfirm = {
                viewModel.deleteComment(post.id, target.id)
                deleteTarget = null
            }
        )
    }
}

@Composable
private fun CommentThreadRow(
    post: FeedPost,
    comment: FeedComment,
    viewModel: MasjidViewModel,
    isReply: Boolean,
    onReply: () -> Unit,
    onDelete: () -> Unit
) {
    val likedByMe by viewModel.observeCommentLikedByMe(post.id, comment.id)
        .collectAsStateWithLifecycle(initialValue = false)
    val isPostAuthor = comment.authorId == post.authorId
    val canDelete = comment.authorId == viewModel.currentUserId || viewModel.adminAccess

    var showDoubleTapHeart by remember { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (likedByMe) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "commentHeartScale"
    )

    LaunchedEffect(showDoubleTapHeart) {
        if (showDoubleTapHeart) {
            delay(650L)
            showDoubleTapHeart = false
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CommentAvatar(
            name = comment.authorName,
            isPostAuthor = isPostAuthor,
            sizeDp = if (isReply) 28 else 36
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(comment.id, likedByMe) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (!likedByMe) {
                                    viewModel.toggleLikeComment(post.id, comment.id, false)
                                }
                                showDoubleTapHeart = true
                            }
                        )
                    }
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = comment.authorName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isPostAuthor) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ChampagneGold.copy(alpha = 0.25f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = ChampagneGoldInk,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = tr("Author", "Auteur", "الكاتب"),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = ChampagneGoldInk,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Highlight @replyToName mention cleanly
                        val displayBody = remember(comment.text, comment.replyToName) {
                            buildAnnotatedString {
                                if (comment.replyToName.isNotBlank()) {
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0E6245)
                                        )
                                    ) {
                                        append("@${comment.replyToName} ")
                                    }
                                }
                                append(comment.text)
                            }
                        }
                        Text(
                            text = displayBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // TikTok-style double-tap floating heart burst
                androidx.compose.animation.AnimatedVisibility(
                    visible = showDoubleTapHeart,
                    enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(42.dp)
                    )
                }
            }

            // Action strip: Timestamp · Reply · Delete
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(start = 6.dp)
            ) {
                Text(
                    text = comment.dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onReply)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Reply,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = tr("Reply", "Répondre", "رد"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = tr("Delete comment", "Supprimer le commentaire", "حذف التعليق"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Right-side TikTok-style Heart button + live count
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(48.dp)
        ) {
            IconButton(
                onClick = { viewModel.toggleLikeComment(post.id, comment.id, likedByMe) },
                modifier = Modifier.testTag("like_comment_button_${comment.id}")
            ) {
                Icon(
                    imageVector = if (likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (likedByMe) tr("Unlike comment", "Retirer le j'aime", "إلغاء الإعجاب") else tr("Like comment", "Aimer le commentaire", "أعجبني"),
                    tint = if (likedByMe) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .scale(heartScale)
                )
            }
            if (comment.likeCount > 0L) {
                Text(
                    text = "${comment.likeCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (likedByMe) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (likedByMe) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun CommentAvatar(
    name: String,
    isPostAuthor: Boolean,
    sizeDp: Int
) {
    val initials = name
        .split(' ')
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
        .ifEmpty { "MU" }
    val bgColor = AvatarPalette[abs(name.hashCode()) % AvatarPalette.size]

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (isPostAuthor) Modifier.border(2.dp, ChampagneGold, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontSize = (sizeDp * 0.36f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}
