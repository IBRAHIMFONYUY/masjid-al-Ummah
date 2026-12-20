package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppNotification
import com.example.data.AppNotificationType
import com.example.data.UiState
import com.example.data.tr
import com.example.ui.MasjidViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk

private enum class NotificationFilter { ALL, SOCIAL, FINANCE_IMAM, EVENTS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    viewModel: MasjidViewModel,
    onNavigateNotification: ((AppNotification) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(NotificationFilter.ALL) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tr("Notifications", "Notifications", "الإشعارات"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (unreadCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ChampagneGold
                            ) {
                                Text(
                                    text = "$unreadCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGoldInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = tr(
                            "Likes, replies, donation status, Imam responses & reminders",
                            "J'aime, réponses, dons, réponses de l'Imam et rappels",
                            "الإعجابات والردود وحالة التبرعات وردود الإمام والتذكيرات"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (unreadCount > 0) {
                    TextButton(
                        onClick = { viewModel.markAllNotificationsRead() },
                        modifier = Modifier.testTag("mark_all_notifications_read")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Read all", "Tout lire", "قراءة الكل"))
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_notifications_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = tr("Close", "Fermer", "إغلاق")
                    )
                }
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == NotificationFilter.ALL,
                    onClick = { filter = NotificationFilter.ALL },
                    label = { Text(tr("All", "Tout", "الكل")) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = filter == NotificationFilter.SOCIAL,
                    onClick = { filter = NotificationFilter.SOCIAL },
                    label = { Text(tr("Likes & Replies", "J'aime & Réponses", "الإعجابات والردود")) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = filter == NotificationFilter.FINANCE_IMAM,
                    onClick = { filter = NotificationFilter.FINANCE_IMAM },
                    label = { Text(tr("Donations & Imam", "Dons & Imam", "التبرعات والإمام")) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = filter == NotificationFilter.EVENTS,
                    onClick = { filter = NotificationFilter.EVENTS },
                    label = { Text(tr("Events & Classes", "Événements", "الفعاليات والدروس")) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }

            when (val state = notificationsState) {
                is UiState.Loading -> {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.NotificationsNone,
                            title = tr("Notifications unavailable", "Notifications indisponibles", "الإشعارات غير متاحة"),
                            message = state.message
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(state.data, filter) {
                        state.data.filter { item ->
                            val type = AppNotificationType.safeValueOf(item.type)
                            when (filter) {
                                NotificationFilter.ALL -> true
                                NotificationFilter.SOCIAL ->
                                    type == AppNotificationType.POST_LIKE || type == AppNotificationType.COMMENT_REPLY
                                NotificationFilter.FINANCE_IMAM ->
                                    type == AppNotificationType.DONATION_STATUS || type == AppNotificationType.IMAM_REPLY
                                NotificationFilter.EVENTS ->
                                    type == AppNotificationType.EVENT_REMINDER || type == AppNotificationType.ANNOUNCEMENT
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Rounded.NotificationsNone,
                                title = tr("You're all caught up", "Vous êtes à jour", "لا توجد إشعارات جديدة"),
                                message = tr(
                                    "Alerts for post likes, comment replies, verified receipts, Imam responses, and event reminders will appear here.",
                                    "Les alertes pour les j'aime, réponses, reçus vérifiés, réponses de l'Imam et rappels d'événements s'afficheront ici.",
                                    "ستظهر هنا تنبيهات الإعجابات والردود وتوثيق التبرعات وردود الإمام وتذكيرات الفعاليات."
                                )
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { item ->
                                NotificationItemCard(
                                    item = item,
                                    onMarkRead = {
                                        if (!item.read) viewModel.markNotificationRead(item.id)
                                        onNavigateNotification?.invoke(item)
                                    },
                                    onDelete = { viewModel.deleteNotification(item.id) }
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
private fun NotificationItemCard(
    item: AppNotification,
    onMarkRead: () -> Unit,
    onDelete: () -> Unit
) {
    val type = AppNotificationType.safeValueOf(item.type)
    val icon: ImageVector = when (type) {
        AppNotificationType.POST_LIKE -> Icons.Rounded.Favorite
        AppNotificationType.COMMENT_REPLY -> Icons.AutoMirrored.Rounded.Reply
        AppNotificationType.DONATION_STATUS -> Icons.Rounded.VolunteerActivism
        AppNotificationType.EVENT_REMINDER -> Icons.Rounded.Event
        AppNotificationType.IMAM_REPLY -> Icons.Rounded.QuestionAnswer
        AppNotificationType.ANNOUNCEMENT, AppNotificationType.SYSTEM -> Icons.Rounded.Campaign
    }
    val tintColor: Color = when (type) {
        AppNotificationType.POST_LIKE -> Color(0xFFC62828)
        AppNotificationType.COMMENT_REPLY -> MaterialTheme.colorScheme.primary
        AppNotificationType.DONATION_STATUS -> Color(0xFF0E6245)
        AppNotificationType.EVENT_REMINDER -> MaterialTheme.colorScheme.secondary
        AppNotificationType.IMAM_REPLY -> Color(0xFF1F7A6E)
        AppNotificationType.ANNOUNCEMENT, AppNotificationType.SYSTEM -> MaterialTheme.colorScheme.primary
    }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onMarkRead)
            .testTag("notification_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (!item.read) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tintColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!item.read) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = tintColor.copy(alpha = 0.12f),
                        border = BorderStroke(0.5.dp, tintColor.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = localizedNotificationType(type),
                            style = MaterialTheme.typography.labelSmall,
                            color = tintColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = item.dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (!item.read) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!item.read) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MarkEmailRead,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = tr("Tap to mark read", "Appuyer pour marquer lu", "اضغط لتحديد كمقروء"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_notification_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = tr("Delete notification", "Supprimer la notification", "حذف الإشعار"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun localizedNotificationType(type: AppNotificationType): String = when (type) {
    AppNotificationType.POST_LIKE -> tr("Like", "J'aime", "إعجاب")
    AppNotificationType.COMMENT_REPLY -> tr("Reply", "Réponse", "رد")
    AppNotificationType.DONATION_STATUS -> tr("Baitul Mal", "Baitul Mal", "بيت المال")
    AppNotificationType.EVENT_REMINDER -> tr("Event", "Événement", "فعالية")
    AppNotificationType.IMAM_REPLY -> tr("Imam", "Imam", "الإمام")
    AppNotificationType.ANNOUNCEMENT -> tr("Notice", "Annonce", "إعلان")
    AppNotificationType.SYSTEM -> tr("Update", "Mise à jour", "تحديث")
}
