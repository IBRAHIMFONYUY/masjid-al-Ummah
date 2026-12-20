package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.ChampagneGold
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.CloudinaryService
import com.example.data.FeedCategory
import com.example.data.FeedMediaType
import com.example.data.FeedPost
import com.example.data.MediaUtils
import com.example.data.MemberRole
import com.example.data.PostReportReason
import com.example.data.UiState
import com.example.data.LocalAppLanguage
import com.example.data.tr
import com.example.data.trText
import com.example.ui.MasjidViewModel
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.FeedAvatarCircle
import com.example.ui.components.FeedBookmarksStore
import com.example.ui.components.FeedCommentsBottomSheet
import com.example.ui.components.FeedContributor
import com.example.ui.components.FeedContributorsStrip
import com.example.ui.components.FeedHeroBanner
import com.example.ui.components.FeedSortChipsRow
import com.example.ui.components.FeedSortMode
import com.example.ui.components.HeartBurstOverlay
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ReportFeedPostDialog
import com.example.ui.components.feedCategoryIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: MasjidViewModel,
    onOpenGemini: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val postsState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isFeedRefreshing.collectAsStateWithLifecycle()
    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val savedPostIds by FeedBookmarksStore.observeSavedPostIds(context)
        .collectAsStateWithLifecycle(initialValue = emptySet())

    var selectedCategory by remember { mutableStateOf<FeedCategory?>(null) }
    var selectedAuthorId by remember { mutableStateOf<String?>(null) }
    var sortMode by remember { mutableStateOf(FeedSortMode.LATEST) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }

    var showComposer by remember { mutableStateOf(false) }
    var composerInitialCategory by remember { mutableStateOf<FeedCategory?>(null) }
    var composerInitialMediaType by remember { mutableStateOf<FeedMediaType?>(null) }
    var editingPost by remember { mutableStateOf<FeedPost?>(null) }
    var lightboxPost by remember { mutableStateOf<FeedPost?>(null) }
    var commentTargetPost by remember { mutableStateOf<FeedPost?>(null) }
    var reportTargetPost by remember { mutableStateOf<FeedPost?>(null) }
    var deleteTargetPost by remember { mutableStateOf<FeedPost?>(null) }
    var activeYouTubeId by remember { mutableStateOf<String?>(null) }
    var activeVideoPost by remember { mutableStateOf<FeedPost?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val showScrollToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }

    val allPosts = (postsState as? UiState.Success)?.data.orEmpty()
    val contributors = remember(allPosts) {
        allPosts
            .groupBy { it.authorId.ifBlank { it.authorName } }
            .map { (key, list) ->
                val sample = list.first()
                FeedContributor(
                    authorId = key,
                    name = sample.authorName,
                    isAdmin = MemberRole.safeValueOf(sample.authorRole) == MemberRole.ADMIN,
                    postCount = list.size
                )
            }
            .sortedWith(compareByDescending<FeedContributor> { it.isAdmin }.thenByDescending { it.postCount })
            .take(12)
    }
    val categoryCounts = remember(allPosts) {
        allPosts.groupingBy { FeedCategory.safeValueOf(it.category) }.eachCount()
    }

    fun openComposer(category: FeedCategory? = null, mediaType: FeedMediaType? = null) {
        composerInitialCategory = category
        composerInitialMediaType = mediaType
        editingPost = null
        showComposer = true
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshFeed() },
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Emerald Gradient Hero Header + Live Search
                item(key = "feed_hero") {
                    FeedHeroBanner(
                        title = stringResource(R.string.feed_title),
                        subtitle = stringResource(R.string.feed_subtitle),
                        livePostCount = allPosts.size,
                        unreadNotificationCount = unreadNotificationCount,
                        searchQuery = searchQuery,
                        isSearchExpanded = isSearchExpanded,
                        onToggleSearch = {
                            isSearchExpanded = !isSearchExpanded
                            if (!isSearchExpanded) searchQuery = ""
                        },
                        onSearchQueryChange = { searchQuery = it },
                        onOpenNotifications = { showNotificationsSheet = true },
                        onOpenGemini = onOpenGemini
                    )
                }

                // Visible Offline / Cached Feed Status + Retry Pill
                if (!isOnline) {
                    item(key = "feed_offline_banner") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feed_offline_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr(
                                            "Offline Mode · Cached Feed",
                                            "Mode hors ligne · Fil en cache",
                                            "وضع عدم الاتصال · المنشورات المحفوظة"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = tr(
                                            "Showing ${allPosts.size} saved & cached posts. Pull down or tap Retry when online.",
                                            "Affichage de ${allPosts.size} publications en cache. Tirez vers le bas ou réessayez.",
                                            "يتم عرض ${allPosts.size} منشوراً مخزناً مؤقتاً. اسحب للتحديث أو اضغط إعادة المحاولة."
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                TextButton(
                                    onClick = { viewModel.refreshFeed() },
                                    modifier = Modifier.testTag("feed_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Retry", "Réessayer", "إعادة"))
                                }
                            }
                        }
                    }
                }

            // Stories-style Real Active Contributors Strip
            item(key = "feed_contributors") {
                FeedContributorsStrip(
                    currentUserName = viewModel.currentUserName,
                    contributors = contributors,
                    selectedAuthorId = selectedAuthorId,
                    onCreatePost = { openComposer() },
                    onSelectAuthor = { selectedAuthorId = it }
                )
            }

            // Interactive Composer Bar with Pre-Selected Quick Mode Shortcuts
            item(key = "feed_composer") {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openComposer() }
                        .testTag("open_feed_composer_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FeedAvatarCircle(
                                name = viewModel.currentUserName,
                                isAdmin = viewModel.adminAccess,
                                sizeDp = 42
                            )
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = stringResource(R.string.feed_composer_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ComposerShortcut(Icons.Rounded.AddPhotoAlternate, stringResource(R.string.feed_photo), MaterialTheme.colorScheme.primary) {
                                openComposer(mediaType = FeedMediaType.IMAGE)
                            }
                            ComposerShortcut(Icons.Rounded.PlayCircle, stringResource(R.string.feed_video), MaterialTheme.colorScheme.secondary) {
                                openComposer(mediaType = FeedMediaType.YOUTUBE)
                            }
                            ComposerShortcut(Icons.Rounded.Edit, stringResource(R.string.feed_reminder), MaterialTheme.colorScheme.onSurfaceVariant) {
                                openComposer(category = FeedCategory.REMINDER, mediaType = FeedMediaType.NONE)
                            }
                        }
                    }
                }
            }

            // Sort / Discovery Chips (Latest · Trending · Media · Saved)
            item(key = "feed_sort") {
                FeedSortChipsRow(
                    sortMode = sortMode,
                    savedCount = savedPostIds.size,
                    onSelectSort = { sortMode = it }
                )
            }

            // Category Filter Chips with Icons & Live Counts
            item(key = "feed_categories") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        leadingIcon = {
                            Icon(feedCategoryIcon(null), contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(
                                if (allPosts.isNotEmpty()) "${stringResource(R.string.feed_all_posts)} (${allPosts.size})"
                                else stringResource(R.string.feed_all_posts)
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FeedCategory.entries.forEach { cat ->
                        val count = categoryCounts[cat] ?: 0
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            leadingIcon = {
                                Icon(feedCategoryIcon(cat), contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(
                                    if (count > 0) "${localizedFeedCategory(cat)} ($count)"
                                    else localizedFeedCategory(cat)
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            // Active Filter Banner with one-tap clear
            val hasActiveFilter = selectedCategory != null || selectedAuthorId != null || searchQuery.isNotBlank() || sortMode == FeedSortMode.SAVED
            if (hasActiveFilter) {
                item(key = "feed_active_filter") {
                    val activeAuthorName = contributors.firstOrNull { it.authorId == selectedAuthorId }?.name
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = buildString {
                                    when {
                                        activeAuthorName != null -> append(tr("By $activeAuthorName", "Par $activeAuthorName", "بواسطة $activeAuthorName"))
                                        sortMode == FeedSortMode.SAVED -> append(tr("Viewing saved posts", "Publications enregistrées", "عرض المحفوظات"))
                                        selectedCategory != null -> append(localizedFeedCategory(selectedCategory!!))
                                        else -> append(tr("Search: \"$searchQuery\"", "Recherche : « $searchQuery »", "بحث: «$searchQuery»"))
                                    }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    selectedCategory = null
                                    selectedAuthorId = null
                                    searchQuery = ""
                                    isSearchExpanded = false
                                    if (sortMode == FeedSortMode.SAVED) sortMode = FeedSortMode.LATEST
                                }
                            ) {
                                Text(tr("Clear", "Effacer", "مسح"), fontWeight = FontWeight.Bold)
                            }
                        }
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
                        title = tr("Feed unavailable", "Fil indisponible", "الخلاصة غير متاحة"),
                        message = state.message,
                        action = {
                            Button(
                                onClick = { viewModel.refreshFeed() },
                                modifier = Modifier.testTag("feed_error_retry_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Retry", "Réessayer", "إعادة المحاولة"))
                            }
                        }
                    )
                }
                is UiState.Success -> {
                    val trimmedQuery = searchQuery.trim().lowercase()
                    val filteredBase = state.data.filter { post ->
                        val matchCat = selectedCategory == null || post.category == selectedCategory?.name
                        val matchAuthor = selectedAuthorId == null || post.authorId.ifBlank { post.authorName } == selectedAuthorId
                        val matchQuery = trimmedQuery.isEmpty() ||
                            post.title.lowercase().contains(trimmedQuery) ||
                            post.content.lowercase().contains(trimmedQuery) ||
                            post.authorName.lowercase().contains(trimmedQuery)
                        val matchMode = when (sortMode) {
                            FeedSortMode.MEDIA -> {
                                val mt = FeedMediaType.safeValueOf(post.mediaType)
                                post.videoBase64.isNotBlank() || post.imageBase64.isNotBlank() ||
                                    (mt != FeedMediaType.NONE && post.mediaUrl.isNotBlank())
                            }
                            FeedSortMode.SAVED -> post.id in savedPostIds
                            else -> true
                        }
                        matchCat && matchAuthor && matchQuery && matchMode
                    }
                    val filtered = when (sortMode) {
                        FeedSortMode.TRENDING -> filteredBase.sortedWith(
                            compareByDescending<FeedPost> { it.likeCount + (it.commentCount * 2) + it.shareCount }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                        else -> filteredBase
                    }

                    if (filtered.isEmpty()) {
                        item {
                            if (hasActiveFilter || sortMode == FeedSortMode.MEDIA) {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Forum,
                                    title = when (sortMode) {
                                        FeedSortMode.SAVED -> tr("No saved posts yet", "Aucune publication enregistrée", "لا توجد منشورات محفوظة بعد")
                                        else -> tr("No matching posts", "Aucune publication correspondante", "لا توجد منشورات مطابقة")
                                    },
                                    message = when (sortMode) {
                                        FeedSortMode.SAVED -> tr(
                                            "Tap the bookmark icon on any post to keep it handy here for offline reading.",
                                            "Appuyez sur le signet d'une publication pour la retrouver ici facilement.",
                                            "اضغط على أيقونة الحفظ في أي منشور للعودة إليه بسهولة هنا."
                                        )
                                        else -> tr(
                                            "Try clearing your filters or search to explore more community reminders.",
                                            "Essayez d'effacer vos filtres ou votre recherche pour voir plus de rappels.",
                                            "جرّب مسح الفلاتر أو البحث لعرض المزيد من مشاركات المجتمع."
                                        )
                                    },
                                    action = {
                                        Button(
                                            onClick = {
                                                selectedCategory = null
                                                selectedAuthorId = null
                                                searchQuery = ""
                                                isSearchExpanded = false
                                                sortMode = FeedSortMode.LATEST
                                            }
                                        ) {
                                            Text(tr("Show All Posts", "Voir tout", "عرض الكل"))
                                        }
                                    }
                                )
                            } else {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Forum,
                                    title = tr("Start the Islamic Feed", "Lancez le fil islamique", "ابدأ الخلاصة الإسلامية"),
                                    message = tr(
                                        "Share beneficial Qur'an reminders, photos, direct videos, or YouTube Islamic lectures synced in real time.",
                                        "Partagez des rappels du Coran, des photos, des vidéos directes ou des conférences YouTube synchronisées en temps réel.",
                                        "شارك تذكيرات قرآنية وصوراً ومقاطع فيديو مباشرة أو دروس يوتيوب متزامنة لحظياً."
                                    ),
                                    action = {
                                        Button(
                                            onClick = { openComposer() },
                                            modifier = Modifier.testTag("empty_create_post_button")
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(tr("Create Post", "Créer une publication", "إنشاء منشور"))
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { post ->
                            val isTopFeatured = sortMode == FeedSortMode.TRENDING && post.id == filtered.firstOrNull()?.id &&
                                (post.likeCount + post.commentCount) > 0
                            FeedPostCard(
                                post = post,
                                viewModel = viewModel,
                                isBookmarked = post.id in savedPostIds,
                                isFeatured = isTopFeatured,
                                onToggleBookmark = {
                                    scope.launch { FeedBookmarksStore.toggleBookmark(context, post.id) }
                                },
                                onCategoryClick = { cat ->
                                    selectedCategory = if (selectedCategory == cat) null else cat
                                },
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
                                        append("\n\n— Masjidul Umar (${post.authorName})")
                                    }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(sendIntent, "Share"))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Animated Scroll-to-Top Floating Pill
        AnimatedVisibility(
            visible = showScrollToTop,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 94.dp)
        ) {
            Surface(
                onClick = {
                    scope.launch { listState.animateScrollToItem(0) }
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 6.dp,
                modifier = Modifier.testTag("feed_scroll_top_button")
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = tr("Scroll to top", "Retour en haut", "العودة إلى الأعلى"),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
        }
    }

    if (showComposer || editingPost != null) {
        val currentEdit = editingPost
        FeedPostEditorDialog(
            initialPost = currentEdit,
            initialCategory = composerInitialCategory,
            initialMediaType = composerInitialMediaType,
            onDismiss = {
                showComposer = false
                editingPost = null
                composerInitialCategory = null
                composerInitialMediaType = null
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
                composerInitialCategory = null
                composerInitialMediaType = null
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
        FeedCommentsBottomSheet(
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

    if (showNotificationsSheet) {
        NotificationsSheet(
            viewModel = viewModel,
            onDismiss = { showNotificationsSheet = false }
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
            title = tr("Delete Post?", "Supprimer la publication ?", "حذف المنشور؟"),
            message = tr(
                "This will permanently remove this community post for everyone.",
                "Cela supprimera définitivement cette publication pour tout le monde.",
                "سيؤدي هذا إلى حذف هذا المنشور نهائياً للجميع."
            ),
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
    isBookmarked: Boolean,
    isFeatured: Boolean,
    onToggleBookmark: () -> Unit,
    onCategoryClick: (FeedCategory) -> Unit,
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
    val postCategory = FeedCategory.safeValueOf(post.category)
    val base64Bitmap by androidx.compose.runtime.produceState<android.graphics.Bitmap?>(initialValue = null, post.imageBase64) {
        value = if (post.imageBase64.isNotBlank()) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                MediaUtils.decodeBase64ToBitmap(post.imageBase64)
            }
        } else {
            null
        }
    }
    val bmp = base64Bitmap

    var isExpanded by remember(post.id) { mutableStateOf(false) }
    var showDoubleTapHeart by remember(post.id) { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (likedByMe) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "postHeartScale"
    )
    LaunchedEffect(showDoubleTapHeart) {
        if (showDoubleTapHeart) {
            delay(650L)
            showDoubleTapHeart = false
        }
    }

    val isLongText = post.content.length > 220

    val cardShape = RoundedCornerShape(22.dp)
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isFeatured) Modifier.border(1.5.dp, ChampagneGold.copy(alpha = 0.7f), cardShape)
                else Modifier
            )
            .animateContentSize(),
        shape = cardShape,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (isFeatured) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ChampagneGold.copy(alpha = 0.22f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = tr("★ Top Trending Post", "★ Publication populaire", "★ الأكثر تفاعلاً"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                // Author Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeedAvatarCircle(
                        name = post.authorName,
                        isAdmin = isAdminAuthor,
                        sizeDp = 42
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = post.authorName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isAdminAuthor) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = tr("Verified Admin", "Admin vérifié", "مشرف موثّق"),
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else if (authorRole != MemberRole.MEMBER) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = localizedFeedRole(authorRole),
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
                            Surface(
                                onClick = { onCategoryClick(postCategory) },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = feedCategoryIcon(postCategory),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = localizedFeedCategory(postCategory),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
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
                                    contentDescription = tr("Edit post", "Modifier la publication", "تعديل المنشور"),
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
                                    contentDescription = tr("Report post for admin review", "Signaler la publication", "الإبلاغ عن المنشور للمراجعة"),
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
                                    contentDescription = tr("Delete post", "Supprimer la publication", "حذف المنشور"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Double-tap-to-like content region
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(post.id, likedByMe) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (!likedByMe) {
                                        viewModel.toggleLikePost(post.id, false)
                                    }
                                    showDoubleTapHeart = true
                                }
                            )
                        }
                ) {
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
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (isExpanded || !isLongText) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isLongText) {
                        TextButton(
                            onClick = { isExpanded = !isExpanded },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isExpanded) tr("Show less", "Voir moins", "عرض أقل") else tr("Read more", "Lire la suite", "اقرأ المزيد"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Attached Media Rendering (Inline Video, Photo Picker Base64, Image URL, YouTube Stream, Video URL)
                val hasInlineVideo = post.videoBase64.isNotBlank()
                when {
                    hasInlineVideo || (mediaType == FeedMediaType.VIDEO && post.mediaUrl.isNotBlank()) -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(196.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF071A14))
                                .clickable { onPlayVideo(post) }
                                .testTag("play_video_${post.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = post.title.ifBlank { tr("Video preview", "Aperçu vidéo", "معاينة الفيديو") },
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0x66062018))
                                )
                            } else if (MediaUtils.isCloudinaryUrl(post.mediaUrl)) {
                                AsyncImage(
                                    model = MediaUtils.cloudinaryVideoPosterUrl(post.mediaUrl),
                                    contentDescription = post.title.ifBlank { tr("Video preview", "Aperçu vidéo", "معاينة الفيديو") },
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0x55062018))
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
                                        contentDescription = tr("Play video clip", "Lire la vidéo", "تشغيل الفيديو"),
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
                                    text = if (hasInlineVideo) tr("Community Video · Tap to play", "Vidéo communautaire · Lire", "فيديو المجتمع · اضغط للتشغيل") else tr("Video · Tap to stream", "Vidéo · Lancer la lecture", "فيديو · اضغط للمشاهدة"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    bmp != null -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 290.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .pointerInput(post.id, likedByMe) {
                                    detectTapGestures(
                                        onTap = { onOpenImage() },
                                        onDoubleTap = {
                                            if (!likedByMe) viewModel.toggleLikePost(post.id, false)
                                            showDoubleTapHeart = true
                                        }
                                    )
                                }
                                .testTag("open_image_${post.id}")
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = post.title.ifBlank { tr("Community photo — tap to expand", "Photo — appuyez pour agrandir", "صورة المجتمع — اضغط للتكبير") },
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
                                    Text(tr("Tap to view", "Voir", "عرض"), style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                    mediaType == FeedMediaType.IMAGE && post.mediaUrl.isNotBlank() -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 290.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .pointerInput(post.id, likedByMe) {
                                    detectTapGestures(
                                        onTap = { onOpenImage() },
                                        onDoubleTap = {
                                            if (!likedByMe) viewModel.toggleLikePost(post.id, false)
                                            showDoubleTapHeart = true
                                        }
                                    )
                                }
                                .testTag("open_image_${post.id}")
                        ) {
                            AsyncImage(
                                model = MediaUtils.optimizeCloudinaryUrl(post.mediaUrl),
                                contentDescription = post.title.ifBlank { tr("Attached image — tap to expand", "Image jointe — appuyez pour agrandir", "صورة مرفقة — اضغط للتكبير") },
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
                                    Text(tr("Tap to view", "Voir", "عرض"), style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                    mediaType == FeedMediaType.YOUTUBE && post.mediaUrl.isNotBlank() -> {
                        val ytId = remember(post.mediaUrl) { MediaUtils.extractYouTubeVideoId(post.mediaUrl) }
                        if (ytId != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onPlayYouTube(ytId) }
                                    .testTag("play_youtube_${post.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = MediaUtils.youTubeThumbnailUrl(ytId),
                                    contentDescription = tr("YouTube video thumbnail", "Miniature YouTube", "صورة فيديو يوتيوب"),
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
                                            contentDescription = tr("Play YouTube video", "Lire la vidéo YouTube", "تشغيل فيديو يوتيوب"),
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
                                        text = tr("YouTube · Tap to stream", "YouTube · Lancer le flux", "يوتيوب · اضغط للمشاهدة"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (post.likeCount > 0L) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            tr("${post.likeCount} likes", "${post.likeCount} j'aime", "${post.likeCount} إعجاب"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        tr(
                            "${post.commentCount} comments · ${post.shareCount} shares",
                            "${post.commentCount} commentaires · ${post.shareCount} partages",
                            "${post.commentCount} تعليقات · ${post.shareCount} مشاركات"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Lively comment CTA strip inviting users into the bottom sheet
                if (post.commentCount > 0L) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        onClick = onCommentClick,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = tr(
                                    "View ${post.commentCount} comments · join the discussion",
                                    "Voir les ${post.commentCount} commentaires · participer",
                                    "عرض ${post.commentCount} تعليقات · شارك في النقاش"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Like / Comment / Share / Bookmark Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { viewModel.toggleLikePost(post.id, likedByMe) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("like_post_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = tr("Like", "J'aime", "إعجاب"),
                            tint = if (likedByMe) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(19.dp)
                                .scale(heartScale)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (likedByMe) tr("Liked", "Aimé", "أعجبني") else tr("Like", "J'aime", "إعجاب"),
                            color = if (likedByMe) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (likedByMe) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                    TextButton(
                        onClick = onCommentClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_post_button_${post.id}")
                    ) {
                        Icon(
                            Icons.Outlined.ChatBubbleOutline,
                            contentDescription = tr("Comment", "Commenter", "تعليق"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(tr("Comment", "Commenter", "تعليق"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(
                        onClick = onShareClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_post_button_${post.id}")
                    ) {
                        Icon(
                            Icons.Outlined.Share,
                            contentDescription = tr("Share", "Partager", "مشاركة"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(tr("Share", "Partager", "مشاركة"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_post_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isBookmarked) tr("Remove saved post", "Retirer des favoris", "إزالة من المحفوظات") else tr("Save post", "Enregistrer", "حفظ المنشور"),
                            tint = if (isBookmarked) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Double-tap heart burst overlay
            HeartBurstOverlay(
                visible = showDoubleTapHeart,
                modifier = Modifier.align(Alignment.Center)
            )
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
                        Icon(Icons.Rounded.Close, contentDescription = tr("Close viewer", "Fermer", "إغلاق"), tint = Color.White)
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
                                contentDescription = post.title.ifBlank { tr("Community photo", "Photo communautaire", "صورة المجتمع") },
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        post.mediaUrl.isNotBlank() -> {
                            AsyncImage(
                                model = MediaUtils.optimizeCloudinaryUrl(post.mediaUrl),
                                contentDescription = post.title.ifBlank { tr("Post image", "Image de la publication", "صورة المنشور") },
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
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var playerMode by remember(videoId) { mutableStateOf("EMBED") }
    var isPlayerReady by remember(videoId, playerMode) { mutableStateOf(false) }
    var embedErrorCode by remember(videoId, playerMode) { mutableStateOf<String?>(null) }
    var autoSwitchedToWeb by remember(videoId) { mutableStateOf(false) }
    var fullscreenView by remember(videoId) { mutableStateOf<View?>(null) }
    var fullscreenCallback by remember(videoId) { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val appOrigin = remember(context) { "https://${context.packageName}" }
    val watchUrl = "https://www.youtube.com/watch?v=$videoId"
    val embedUrl = remember(videoId, appOrigin) { MediaUtils.youTubeEmbedUrl(videoId, appOrigin) }
    val mobileWatchUrl = remember(videoId) { MediaUtils.youTubeMobileWatchUrl(videoId) }

    fun exitFullscreen() {
        runCatching { fullscreenCallback?.onCustomViewHidden() }
        fullscreenView = null
        fullscreenCallback = null
    }

    BackHandler {
        if (fullscreenView != null) {
            exitFullscreen()
        } else {
            onDismiss()
        }
    }

    fun openExternalYouTube(url: String = watchUrl) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    Dialog(
        onDismissRequest = {
            exitFullscreen()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF071A14)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = tr("YouTube Stream", "Flux YouTube", "بث يوتيوب"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Row {
                            IconButton(onClick = { openExternalYouTube() }) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = tr("Open in YouTube", "Ouvrir dans YouTube", "فتح في يوتيوب"),
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = {
                                exitFullscreen()
                                onDismiss()
                            }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = tr("Close video", "Fermer la vidéo", "إغلاق الفيديو"),
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Mode switcher so streams that restrict embedding still play inside the app modal
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = playerMode == "EMBED",
                            onClick = {
                                autoSwitchedToWeb = false
                                playerMode = "EMBED"
                            },
                            label = {
                                Text(tr("Embedded", "Intégré", "مدمج"), fontWeight = FontWeight.SemiBold)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFF0E2B22),
                                labelColor = Color.White.copy(alpha = 0.85f),
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = Color(0xFF1A1405)
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = playerMode == "WEB",
                            onClick = { playerMode = "WEB" },
                            label = {
                                Text(tr("Live Web", "Web direct", "مشغل الويب"), fontWeight = FontWeight.SemiBold)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFF0E2B22),
                                labelColor = Color.White.copy(alpha = 0.85f),
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = Color(0xFF1A1405)
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }

                    if (autoSwitchedToWeb && playerMode == "WEB") {
                        Text(
                            text = tr(
                                "Switched to Live Web player because embedding is restricted on this stream.",
                                "Passage au lecteur Web direct car l'intégration est restreinte pour ce flux.",
                                "تم التبديل إلى مشغل الويب لأن التضمين مقيد في هذا البث."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }

                    val playerModifier = if (playerMode == "EMBED") {
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 380.dp, max = 520.dp)
                            .height(440.dp)
                    }

                    Box(
                        modifier = playerModifier.background(Color(0xFF071A14)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (embedErrorCode == null) {
                            key(videoId, playerMode) {
                                AndroidView(
                                    factory = { ctx ->
                                        WebView(ctx).apply {
                                            setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                            setBackgroundColor(android.graphics.Color.parseColor("#071A14"))
                                            settings.apply {
                                                javaScriptEnabled = true
                                                domStorageEnabled = true
                                                loadWithOverviewMode = true
                                                useWideViewPort = true
                                                mediaPlaybackRequiresUserGesture = false
                                                javaScriptCanOpenWindowsAutomatically = false
                                                setSupportMultipleWindows(false)
                                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                                cacheMode = WebSettings.LOAD_DEFAULT
                                            }
                                            runCatching {
                                                CookieManager.getInstance().setAcceptCookie(true)
                                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                                            }
                                            addJavascriptInterface(object {
                                                @JavascriptInterface
                                                fun onReady() {
                                                    mainHandler.post { isPlayerReady = true }
                                                }

                                                @JavascriptInterface
                                                fun onError(code: String?) {
                                                    mainHandler.post {
                                                        if (playerMode == "EMBED") {
                                                            autoSwitchedToWeb = true
                                                            playerMode = "WEB"
                                                        } else {
                                                            isPlayerReady = true
                                                            embedErrorCode = code?.ifBlank { "error" } ?: "error"
                                                        }
                                                    }
                                                }
                                            }, "AndroidYouTube")
                                            webChromeClient = object : WebChromeClient() {
                                                override fun getDefaultVideoPoster(): Bitmap =
                                                    Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

                                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                                    if (newProgress >= 90) {
                                                        mainHandler.post { isPlayerReady = true }
                                                    }
                                                }

                                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                                    if (view != null) {
                                                        fullscreenView = view
                                                        fullscreenCallback = callback
                                                    }
                                                }

                                                override fun onHideCustomView() {
                                                    exitFullscreen()
                                                }
                                            }
                                            webViewClient = object : WebViewClient() {
                                                override fun shouldOverrideUrlLoading(
                                                    view: WebView?,
                                                    request: WebResourceRequest?
                                                ): Boolean {
                                                    val uri = request?.url ?: return false
                                                    val scheme = uri.scheme?.lowercase().orEmpty()
                                                    val host = uri.host?.lowercase().orEmpty()
                                                    if (scheme == "http" || scheme == "https") {
                                                        val isAllowedHost = host.contains("youtube.com") ||
                                                            host.contains("youtu.be") ||
                                                            host.contains("googlevideo.com") ||
                                                            host.contains("google.com") ||
                                                            host.contains("gstatic.com") ||
                                                            host.contains("googleusercontent.com") ||
                                                            host.contains("ytimg.com")
                                                        if (isAllowedHost) return false
                                                    }
                                                    openExternalYouTube(uri.toString())
                                                    return true
                                                }

                                                override fun onPageFinished(view: WebView?, url: String?) {
                                                    super.onPageFinished(view, url)
                                                    if (playerMode == "EMBED") {
                                                        // Detect YouTube Error 150/152/153 or embedding-disabled banners
                                                        view?.evaluateJavascript(
                                                            """
                                                            (function() {
                                                              setTimeout(function() {
                                                                try {
                                                                  var txt = (document.body && document.body.innerText) || '';
                                                                  var errEl = document.querySelector('.ytp-error, .ytp-error-content');
                                                                  if (errEl || txt.indexOf('Video unavailable') !== -1 ||
                                                                      txt.indexOf('Playback on other websites') !== -1 ||
                                                                      txt.indexOf('Error 15') !== -1 ||
                                                                      txt.indexOf('error 15') !== -1) {
                                                                    if (window.AndroidYouTube && window.AndroidYouTube.onError) {
                                                                      window.AndroidYouTube.onError('embed_blocked');
                                                                    }
                                                                  } else {
                                                                    if (window.AndroidYouTube && window.AndroidYouTube.onReady) {
                                                                      window.AndroidYouTube.onReady();
                                                                    }
                                                                  }
                                                                } catch (e) {}
                                                              }, 900);
                                                            })();
                                                            """.trimIndent(),
                                                            null
                                                        )
                                                    } else {
                                                        mainHandler.post { isPlayerReady = true }
                                                    }
                                                }

                                                override fun onReceivedError(
                                                    view: WebView?,
                                                    request: WebResourceRequest?,
                                                    error: WebResourceError?
                                                ) {
                                                    super.onReceivedError(view, request, error)
                                                    if (request?.isForMainFrame == true) {
                                                        mainHandler.post {
                                                            if (playerMode == "EMBED") {
                                                                autoSwitchedToWeb = true
                                                                playerMode = "WEB"
                                                            } else {
                                                                embedErrorCode = "network"
                                                                isPlayerReady = true
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            if (playerMode == "EMBED") {
                                                // Pass explicit Referer header to prevent YouTube Error 153 in Android WebView
                                                loadUrl(embedUrl, mapOf("Referer" to "$appOrigin/"))
                                            } else {
                                                loadUrl(mobileWatchUrl)
                                            }
                                        }
                                    },
                                    onRelease = { webView ->
                                        exitFullscreen()
                                        runCatching { webView.removeJavascriptInterface("AndroidYouTube") }
                                        runCatching { webView.loadUrl("about:blank") }
                                        runCatching { webView.stopLoading() }
                                        runCatching { webView.destroy() }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        if (!isPlayerReady && embedErrorCode == null) {
                            AsyncImage(
                                model = MediaUtils.youTubeThumbnailUrl(videoId),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0x88071A14)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = ChampagneGold)
                            }
                        }

                        if (embedErrorCode != null) {
                            AsyncImage(
                                model = MediaUtils.youTubeThumbnailUrl(videoId),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xCC071A14))
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = tr(
                                        "This stream could not load in-app right now.",
                                        "Ce flux n'a pas pu être chargé dans l'application pour le moment.",
                                        "تعذر تحميل هذا البث داخل التطبيق حالياً."
                                    ),
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(
                                        onClick = {
                                            embedErrorCode = null
                                            isPlayerReady = false
                                            playerMode = if (playerMode == "EMBED") "WEB" else "EMBED"
                                        }
                                    ) {
                                        Text(tr("Retry", "Réessayer", "إعادة المحاولة"))
                                    }
                                    Button(
                                        onClick = { openExternalYouTube() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ChampagneGold,
                                            contentColor = Color(0xFF1A1405)
                                        )
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(tr("Watch on YouTube", "Regarder sur YouTube", "شاهد على يوتيوب"), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { openExternalYouTube() }) {
                            Text(
                                tr("Open in YouTube app", "Ouvrir dans l'app YouTube", "افتح في تطبيق يوتيوب"),
                                color = ChampagneGold
                            )
                        }
                    }
                }
            }

            // Fullscreen WebView custom view overlay
            fullscreenView?.let { custom ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    AndroidView(
                        factory = { custom },
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { exitFullscreen() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = tr("Exit fullscreen", "Quitter le plein écran", "الخروج من ملء الشاشة"),
                            tint = Color.White
                        )
                    }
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
    val appLanguage = LocalAppLanguage.current
    var resolvedUri by remember(post.id, post.videoBase64, post.mediaUrl) {
        mutableStateOf<Uri?>(
            if (post.videoBase64.isBlank() && post.mediaUrl.isNotBlank()) {
                Uri.parse(MediaUtils.optimizeCloudinaryVideoUrl(post.mediaUrl))
            } else null
        )
    }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(post.id, post.videoBase64) {
        if (post.videoBase64.isNotBlank()) {
            MediaUtils.writeBase64VideoToTempFile(context, post.videoBase64, post.id)
                .onSuccess { file -> resolvedUri = Uri.fromFile(file) }
                .onFailure { err ->
                    loadError = err.localizedMessage ?: trText(
                        appLanguage,
                        "Unable to prepare video clip.",
                        "Impossible de préparer la vidéo.",
                        "تعذر تجهيز مقطع الفيديو."
                    )
                }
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
                        text = post.title.ifBlank { tr("Community Video", "Vidéo communautaire", "فيديو المجتمع") },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = tr("Close video", "Fermer la vidéo", "إغلاق الفيديو"), tint = Color.White)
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
                        val playUri = resolvedUri ?: return@Column
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setVideoURI(playUri)
                                    setOnPreparedListener { start() }
                                    setOnErrorListener { _, _, _ ->
                                        loadError = trText(
                                            appLanguage,
                                            "Unable to stream this video clip.",
                                            "Impossible de lire cette vidéo.",
                                            "تعذر تشغيل مقطع الفيديو هذا."
                                        )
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
    initialCategory: FeedCategory? = null,
    initialMediaType: FeedMediaType? = null,
    onDismiss: () -> Unit,
    onDraftWithGemini: suspend (String) -> Result<String>,
    onSubmit: (String, String, FeedCategory, FeedMediaType, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    val isEditing = initialPost != null
    var title by remember(initialPost?.id) { mutableStateOf(initialPost?.title ?: "") }
    var content by remember(initialPost?.id) { mutableStateOf(initialPost?.content ?: "") }
    var category by remember(initialPost?.id, initialCategory) {
        mutableStateOf(
            if (initialPost != null) FeedCategory.safeValueOf(initialPost.category)
            else initialCategory ?: FeedCategory.REMINDER
        )
    }
    var mediaType by remember(initialPost?.id, initialMediaType) {
        mutableStateOf(
            if (initialPost != null) FeedMediaType.safeValueOf(initialPost.mediaType)
            else initialMediaType ?: FeedMediaType.NONE
        )
    }
    var mediaUrl by remember(initialPost?.id) { mutableStateOf(initialPost?.mediaUrl ?: "") }
    var imageBase64 by remember(initialPost?.id) { mutableStateOf(initialPost?.imageBase64 ?: "") }
    var videoBase64 by remember(initialPost?.id) { mutableStateOf(initialPost?.videoBase64 ?: "") }
    var isUploadingMedia by remember { mutableStateOf(false) }
    var uploadedMediaBytes by remember { mutableStateOf(0L) }
    var isDrafting by remember { mutableStateOf(false) }
    var statusError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isUploadingMedia = true
            statusError = null
            scope.launch {
                CloudinaryService.uploadMediaUri(context, uri, isVideo = false)
                    .onSuccess { uploaded ->
                        mediaUrl = uploaded.optimizedUrl
                        uploadedMediaBytes = uploaded.bytes
                        imageBase64 = ""
                        videoBase64 = ""
                        mediaType = FeedMediaType.IMAGE
                    }
                    .onFailure { err ->
                        statusError = err.localizedMessage ?: trText(
                            appLanguage,
                            "Could not upload photo to Cloudinary.",
                            "Impossible d'envoyer la photo vers Cloudinary.",
                            "تعذر رفع الصورة إلى Cloudinary."
                        )
                    }
                isUploadingMedia = false
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isUploadingMedia = true
            statusError = null
            scope.launch {
                CloudinaryService.uploadMediaUri(context, uri, isVideo = true)
                    .onSuccess { uploaded ->
                        mediaUrl = uploaded.optimizedUrl
                        uploadedMediaBytes = uploaded.bytes
                        videoBase64 = ""
                        imageBase64 = ""
                        mediaType = FeedMediaType.VIDEO
                    }
                    .onFailure { err ->
                        statusError = err.localizedMessage ?: trText(
                            appLanguage,
                            "Could not upload video to Cloudinary.",
                            "Impossible d'envoyer la vidéo vers Cloudinary.",
                            "تعذر رفع الفيديو إلى Cloudinary."
                        )
                    }
                isUploadingMedia = false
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
                text = if (isEditing) tr("Edit Community Post", "Modifier la publication", "تعديل المنشور") else tr("Create Community Post", "Créer une publication", "إنشاء منشور جديد"),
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
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(localizedFeedCategory(cat)) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("Title / Topic (optional)", "Titre / Sujet (optionnel)", "العنوان / الموضوع (اختياري)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("feed_post_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(tr("Write a reflection, ayah, or lecture notes...", "Écrivez un rappel, un verset ou des notes...", "اكتب تذكيراً أو آية أو فائدة...")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("feed_post_content_input")
                )

                Text(tr("Attach Media (Optional)", "Joindre un média (Optionnel)", "إرفاق وسائط (اختياري)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FeedMediaType.entries.forEach { type ->
                        FilterChip(
                            selected = mediaType == type,
                            onClick = {
                                val changed = mediaType != type
                                mediaType = type
                                statusError = null
                                if (type == FeedMediaType.NONE || changed) {
                                    mediaUrl = ""
                                    imageBase64 = ""
                                    videoBase64 = ""
                                    uploadedMediaBytes = 0L
                                }
                            },
                            label = { Text(localizedFeedMediaType(type)) }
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
                        enabled = !isUploadingMedia,
                        modifier = Modifier.fillMaxWidth().testTag("pick_feed_photo_button")
                    ) {
                        if (isUploadingMedia) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isUploadingMedia) {
                                tr("Uploading HD photo...", "Envoi HD en cours...", "جاري رفع الصورة بجودة عالية...")
                            } else {
                                tr("Upload HD Photo (Cloudinary)", "Envoyer une photo HD", "رفع صورة عالية الجودة")
                            }
                        )
                    }
                    when {
                        MediaUtils.isCloudinaryUrl(mediaUrl) -> {
                            AsyncImage(
                                model = MediaUtils.optimizeCloudinaryUrl(mediaUrl),
                                contentDescription = tr("Uploaded HD photo preview", "Aperçu photo HD", "معاينة الصورة"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(
                                        "HD photo ready on Cloudinary CDN",
                                        "Photo HD prête sur Cloudinary CDN",
                                        "الصورة جاهزة على Cloudinary"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = {
                                    mediaUrl = ""
                                    uploadedMediaBytes = 0L
                                }) {
                                    Text(tr("Remove", "Retirer", "إزالة"))
                                }
                            }
                        }
                        pickedPreview != null -> {
                            Image(
                                bitmap = pickedPreview.asImageBitmap(),
                                contentDescription = tr("Selected photo preview", "Aperçu photo", "معاينة الصورة"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            TextButton(onClick = { imageBase64 = "" }) {
                                Text(tr("Remove selected photo", "Retirer la photo", "إزالة الصورة"))
                            }
                        }
                        else -> {
                            OutlinedTextField(
                                value = mediaUrl,
                                onValueChange = { mediaUrl = it },
                                label = { Text(tr("Or paste Image URL (https://...)", "Ou coller un lien d'image (https://...)", "أو الصق رابط الصورة (https://...)")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else if (mediaType == FeedMediaType.YOUTUBE) {
                    OutlinedTextField(
                        value = mediaUrl,
                        onValueChange = { mediaUrl = it },
                        label = { Text(tr("YouTube URL (watch, youtu.be, shorts, live)", "Lien YouTube (watch, youtu.be, shorts, live)", "رابط يوتيوب (watch, youtu.be, shorts, live)")) },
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
                        enabled = !isUploadingMedia,
                        modifier = Modifier.fillMaxWidth().testTag("pick_feed_video_button")
                    ) {
                        if (isUploadingMedia) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isUploadingMedia) {
                                tr("Uploading HD video...", "Envoi vidéo HD...", "جاري رفع الفيديو...")
                            } else {
                                tr("Upload HD Video (up to 60 MB)", "Envoyer une vidéo HD (max 60 Mo)", "رفع فيديو عالي الجودة (حتى 60 م.ب)")
                            }
                        )
                    }
                    when {
                        MediaUtils.isCloudinaryUrl(mediaUrl) -> {
                            AsyncImage(
                                model = MediaUtils.cloudinaryVideoPosterUrl(mediaUrl),
                                contentDescription = tr("Uploaded video preview", "Aperçu vidéo HD", "معاينة الفيديو"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            val sizeLabel = if (uploadedMediaBytes > 0L) {
                                " (${String.format(java.util.Locale.US, "%.1f", uploadedMediaBytes / (1024.0 * 1024.0))} MB)"
                            } else ""
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(
                                        "HD video hosted on Cloudinary$sizeLabel",
                                        "Vidéo HD hébergée sur Cloudinary$sizeLabel",
                                        "الفيديو جاهز على Cloudinary$sizeLabel"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = {
                                    mediaUrl = ""
                                    uploadedMediaBytes = 0L
                                }) {
                                    Text(tr("Remove", "Retirer", "إزالة"))
                                }
                            }
                        }
                        videoBase64.isNotBlank() -> {
                            if (pickedPreview != null) {
                                Image(
                                    bitmap = pickedPreview.asImageBitmap(),
                                    contentDescription = tr("Video frame preview", "Aperçu vidéo", "معاينة الفيديو"),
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
                                    text = tr("Video clip ready (${videoBase64.length * 3 / 4096} KB)", "Clip prêt (${videoBase64.length * 3 / 4096} Ko)", "المقطع جاهز (${videoBase64.length * 3 / 4096} ك.ب)"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = {
                                    videoBase64 = ""
                                    imageBase64 = ""
                                }) {
                                    Text(tr("Remove clip", "Retirer le clip", "إزالة المقطع"))
                                }
                            }
                        }
                        else -> {
                            OutlinedTextField(
                                value = mediaUrl,
                                onValueChange = { mediaUrl = it },
                                label = { Text(tr("Or paste Video URL (https://...mp4)", "Ou coller un lien vidéo (https://...mp4)", "أو الصق رابط الفيديو (https://...mp4)")) },
                                singleLine = true,
                                isError = mediaUrl.isNotBlank() && !urlValid,
                                modifier = Modifier.fillMaxWidth().testTag("video_url_input")
                            )
                        }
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
                                .onFailure { err -> statusError = err.localizedMessage ?: trText(appLanguage, "Gemini could not draft right now.", "Impossible de rédiger pour le moment.", "تعذر إعداد المسودة الآن.") }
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
                    Text(if (isDrafting) tr("Drafting with Gemini...", "Rédaction en cours...", "جاري الصياغة...") else tr("Draft with Gemini AI", "Rédiger avec Gemini AI", "صياغة بالذكاء الاصطناعي"))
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
                    val normalizedUrl = if (mediaType == FeedMediaType.IMAGE || mediaType == FeedMediaType.VIDEO) {
                        MediaUtils.optimizeCloudinaryUrl(mediaUrl.trim())
                    } else {
                        mediaUrl.trim()
                    }
                    onSubmit(title, content, category, mediaType, normalizedUrl, imageBase64, videoBase64)
                },
                enabled = content.trim().length >= 5 && !isDrafting && !isUploadingMedia && urlValid,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("submit_feed_post_button")
            ) {
                Text(if (isEditing) tr("Save Changes", "Enregistrer", "حفظ التعديلات") else tr("Post Live", "Publier", "نشر"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
    )
}

@Composable
private fun localizedFeedCategory(category: FeedCategory): String = when (category) {
    FeedCategory.QURAN -> tr("Qur'an", "Coran", "القرآن")
    FeedCategory.HADITH -> tr("Hadith", "Hadith", "الحديث")
    FeedCategory.REMINDER -> tr("Reminder", "Rappel", "تذكير")
    FeedCategory.REFLECTION -> tr("Reflection", "Réflexion", "تأمل")
    FeedCategory.EDUCATION -> tr("Madarassatu", "Madarassatu", "المدرسة")
    FeedCategory.COMMUNITY -> tr("Community", "Communauté", "المجتمع")
}

@Composable
private fun localizedFeedMediaType(type: FeedMediaType): String = when (type) {
    FeedMediaType.NONE -> tr("Text", "Texte", "نص")
    FeedMediaType.IMAGE -> tr("Photo", "Photo", "صورة")
    FeedMediaType.YOUTUBE -> "YouTube"
    FeedMediaType.VIDEO -> tr("Video", "Vidéo", "فيديو")
}

@Composable
private fun localizedFeedRole(role: MemberRole): String = localizedMemberRoleLabel(role)
