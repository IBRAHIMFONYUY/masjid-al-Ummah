package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.FeedCategory
import com.example.data.tr
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.abs

private val Context.feedBookmarksPrefs by preferencesDataStore(name = "feed_bookmarks_prefs")
private val SAVED_POST_IDS_KEY = stringSetPreferencesKey("saved_post_ids")

object FeedBookmarksStore {
    fun observeSavedPostIds(context: Context): Flow<Set<String>> =
        context.applicationContext.feedBookmarksPrefs.data.map { prefs ->
            prefs[SAVED_POST_IDS_KEY] ?: emptySet()
        }

    suspend fun toggleBookmark(context: Context, postId: String) {
        context.applicationContext.feedBookmarksPrefs.edit { prefs ->
            val current = prefs[SAVED_POST_IDS_KEY]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(postId)) {
                current.remove(postId)
            }
            prefs[SAVED_POST_IDS_KEY] = current
        }
    }
}

enum class FeedSortMode { LATEST, TRENDING, MEDIA, SAVED }

data class FeedContributor(
    val authorId: String,
    val name: String,
    val isAdmin: Boolean,
    val postCount: Int
)

private val FeedAvatarColors = listOf(
    Color(0xFF0E6245),
    Color(0xFF1F7A6E),
    Color(0xFFB38728),
    Color(0xFF2B5D7C),
    Color(0xFF6B4E71),
    Color(0xFF9C4A3B)
)

fun feedCategoryIcon(category: FeedCategory?): ImageVector = when (category) {
    null -> Icons.Rounded.DynamicFeed
    FeedCategory.QURAN -> Icons.Rounded.MenuBook
    FeedCategory.HADITH -> Icons.Rounded.AutoStories
    FeedCategory.REMINDER -> Icons.Rounded.NotificationsActive
    FeedCategory.REFLECTION -> Icons.Rounded.Lightbulb
    FeedCategory.EDUCATION -> Icons.Rounded.School
    FeedCategory.COMMUNITY -> Icons.Rounded.Groups
}

@Composable
fun FeedAvatarCircle(
    name: String,
    isAdmin: Boolean,
    isSelected: Boolean = false,
    sizeDp: Int = 42,
    modifier: Modifier = Modifier
) {
    val initials = name
        .split(' ')
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
        .ifEmpty { "MU" }
    val bgColor = if (isAdmin) Color(0xFFB38728) else FeedAvatarColors[abs(name.hashCode()) % FeedAvatarColors.size]
    val ringColor = when {
        isSelected -> ChampagneGold
        isAdmin -> ChampagneGold.copy(alpha = 0.85f)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (ringColor != Color.Transparent) Modifier.border(2.5.dp, ringColor, CircleShape)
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

@Composable
fun FeedHeroBanner(
    title: String,
    subtitle: String,
    livePostCount: Int,
    unreadNotificationCount: Int = 0,
    searchQuery: String,
    isSearchExpanded: Boolean,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenGemini: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF072B21),
                            Color(0xFF0D4D3A),
                            Color(0xFF14634C)
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            // Subtle decorative geometric accent ring in the background
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 34.dp, y = (-34).dp)
                    .border(1.5.dp, ChampagneGold.copy(alpha = 0.16f), CircleShape)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .alpha(if (livePostCount > 0) dotAlpha else 0.7f)
                                        .background(ChampagneGold, CircleShape)
                                )
                                Text(
                                    text = tr(
                                        "$livePostCount live posts",
                                        "$livePostCount publications en direct",
                                        "$livePostCount منشور مباشر"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("feed_notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = tr("Notifications", "Notifications", "الإشعارات"),
                                    tint = Color.White
                                )
                            }
                            if (unreadNotificationCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = ChampagneGold,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 6.dp, end = 6.dp)
                                ) {
                                    Text(
                                        text = if (unreadNotificationCount > 9) "9+" else "$unreadNotificationCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ChampagneGoldInk,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onToggleSearch,
                            modifier = Modifier.testTag("feed_search_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isSearchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = tr("Search posts", "Rechercher", "بحث"),
                                tint = Color.White
                            )
                        }
                        Surface(
                            onClick = onOpenGemini,
                            shape = RoundedCornerShape(50),
                            color = ChampagneGold,
                            modifier = Modifier.testTag("feed_open_gemini_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = tr("Ask Assistant", "Demander à l'assistant", "اسأل المساعد"),
                                    tint = ChampagneGoldInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = tr("Ask AI", "IA", "اسأل"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGoldInk
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isSearchExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        tr(
                            "Search reminders, authors, or topics...",
                            "Rechercher des rappels, auteurs ou thèmes...",
                            "ابحث عن تذكيرات أو كتّاب أو مواضيع..."
                        )
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = tr("Clear search", "Effacer", "مسح"))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_search_input")
            )
        }
    }
}

@Composable
fun FeedContributorsStrip(
    currentUserName: String,
    contributors: List<FeedContributor>,
    selectedAuthorId: String?,
    onCreatePost: () -> Unit,
    onSelectAuthor: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Leading "+ Share" personal story button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onCreatePost)
                .padding(vertical = 4.dp)
                .testTag("feed_story_create_button")
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                FeedAvatarCircle(
                    name = currentUserName,
                    isAdmin = false,
                    isSelected = false,
                    sizeDp = 52
                )
                Surface(
                    shape = CircleShape,
                    color = ChampagneGold,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                    modifier = Modifier.size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = ChampagneGoldInk,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = tr("Share", "Publier", "شارك"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        // Active contributors derived strictly from real live posts
        contributors.forEach { person ->
            val isSelected = selectedAuthorId == person.authorId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(66.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        onSelectAuthor(if (isSelected) null else person.authorId)
                    }
                    .padding(vertical = 4.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.5.dp,
                                color = if (isSelected) ChampagneGold else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                shape = CircleShape
                            )
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FeedAvatarCircle(
                            name = person.name,
                            isAdmin = person.isAdmin,
                            isSelected = false,
                            sizeDp = 46
                        )
                    }
                    if (person.isAdmin) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(18.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.padding(1.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = person.name.substringBefore(' '),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun FeedSortChipsRow(
    sortMode: FeedSortMode,
    savedCount: Int,
    onSelectSort: (FeedSortMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val items = listOf(
            Triple(FeedSortMode.LATEST, Icons.Rounded.Schedule, tr("Latest", "Récents", "الأحدث")),
            Triple(FeedSortMode.TRENDING, Icons.Rounded.LocalFireDepartment, tr("Trending", "Populaires", "الأكثر تفاعلاً")),
            Triple(FeedSortMode.MEDIA, Icons.Rounded.PlayCircle, tr("Media", "Médias", "وسائط")),
            Triple(
                FeedSortMode.SAVED,
                Icons.Rounded.Bookmark,
                if (savedCount > 0) tr("Saved ($savedCount)", "Enregistrés ($savedCount)", "المحفوظات ($savedCount)")
                else tr("Saved", "Enregistrés", "المحفوظات")
            )
        )
        items.forEach { (mode, icon, label) ->
            val selected = sortMode == mode
            FilterChip(
                selected = selected,
                onClick = { onSelectSort(mode) },
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("feed_sort_${mode.name.lowercase()}")
            )
        }
    }
}

@Composable
fun HeartBurstOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(tween(120)),
        exit = scaleOut(tween(180)) + fadeOut(tween(180)),
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = null,
            tint = Color(0xFFE53935),
            modifier = Modifier.size(72.dp)
        )
    }
}
