package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.ImamRequest
import com.example.data.ImamRequestStatus
import com.example.data.ImamRequestTopic
import com.example.data.ImamRequestType
import com.example.data.LocalAppLanguage
import com.example.data.UiState
import com.example.data.tr
import com.example.data.trText
import com.example.ui.MasjidViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImamInboxSheet(
    viewModel: MasjidViewModel,
    canAnswerQueue: Boolean,
    isAdmin: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val appLanguage = LocalAppLanguage.current
    val myRequestsState by viewModel.myImamRequestsState.collectAsStateWithLifecycle()
    val queueState by viewModel.allImamRequestsState.collectAsStateWithLifecycle()
    val profileState by viewModel.memberProfileState.collectAsStateWithLifecycle()
    val memberName = (profileState as? UiState.Success)?.data?.displayName?.ifBlank { "Member" } ?: "Member"

    val tabs = remember(canAnswerQueue, appLanguage) {
        buildList {
            add(trText(appLanguage, "Ask / Book", "Demander", "اسأل / احجز"))
            add(trText(appLanguage, "My Inbox", "Ma boîte", "صندوقي"))
            if (canAnswerQueue) add(trText(appLanguage, "Imam Queue", "File Imam", "رسائل الأعضاء"))
        }
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var replyTarget by remember { mutableStateOf<ImamRequest?>(null) }
    var deleteTarget by remember { mutableStateOf<ImamRequest?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.QuestionAnswer, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Private Imam Inbox", "Boîte Privée Imam", "صندوق الإمام الخاص"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            "Confidential Q&A & counseling requests",
                            "Questions religieuses & rendez-vous confidentiels",
                            "فتاوى خاصة وحجز استشارات بسرية تامة"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_imam_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Close", "Fermer", "إغلاق"))
                }
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        modifier = Modifier.testTag("imam_tab_$index")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            when (selectedTab) {
                0 -> AskImamForm(
                    memberName = memberName,
                    appLanguage = appLanguage,
                    onSubmit = { type, topic, subject, message, prefDate, prefTime, anonymous ->
                        viewModel.submitImamRequest(
                            senderName = memberName,
                            requestType = type,
                            topic = topic,
                            subject = subject,
                            message = message,
                            preferredDate = prefDate,
                            preferredTime = prefTime,
                            anonymous = anonymous
                        )
                        selectedTab = 1
                    }
                )
                1 -> ImamRequestsList(
                    state = myRequestsState,
                    appLanguage = appLanguage,
                    isQueue = false,
                    canDelete = true,
                    onReply = { replyTarget = it },
                    onDelete = { deleteTarget = it }
                )
                2 -> ImamRequestsList(
                    state = queueState,
                    appLanguage = appLanguage,
                    isQueue = true,
                    canDelete = isAdmin,
                    onReply = { replyTarget = it },
                    onDelete = { deleteTarget = it }
                )
            }
        }
    }

    replyTarget?.let { req ->
        ImamReplyDialog(
            request = req,
            staffName = memberName,
            onDismiss = { replyTarget = null },
            onSend = { status, reply, scheduledSlot ->
                viewModel.replyToImamRequest(
                    targetUserId = req.userId,
                    requestId = req.id,
                    status = status,
                    imamReply = reply,
                    repliedByName = memberName,
                    scheduledSlot = scheduledSlot
                )
                replyTarget = null
            }
        )
    }

    deleteTarget?.let { req ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(tr("Delete message?", "Supprimer ce message ?", "حذف الرسالة؟")) },
            text = { Text(req.subject) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteImamRequest(req.userId, req.id)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(tr("Delete", "Supprimer", "حذف"))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(tr("Cancel", "Annuler", "إلغاء"))
                }
            }
        )
    }
}

@Composable
private fun AskImamForm(
    memberName: String,
    appLanguage: AppLanguage,
    onSubmit: (ImamRequestType, ImamRequestTopic, String, String, String, String, Boolean) -> Unit
) {
    var requestType by remember { mutableStateOf(ImamRequestType.FATWA_QA) }
    var topic by remember { mutableStateOf(ImamRequestTopic.WORSHIP) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var preferredDate by remember { mutableStateOf("") }
    var preferredTime by remember { mutableStateOf("") }
    var anonymous by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = tr(
                        "Private & confidential: only you and the Mosque Imam/educators can read this thread.",
                        "Privé & confidentiel : seuls vous et l'Imam/équipe éducative pouvez lire ce message.",
                        "خاص وسري: لا يمكن لأحد الاطلاع على رسالتك سواك وإمام المسجد."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ImamRequestType.entries.forEach { t ->
                FilterChip(
                    selected = requestType == t,
                    onClick = { requestType = t },
                    label = {
                        Text(
                            if (t == ImamRequestType.FATWA_QA) tr("Religious Q&A", "Question religieuse", "سؤال / فتوى")
                            else tr("Book Counseling", "Rendez-vous conseil", "حجز استشارة")
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                )
            }
        }

        Text(tr("Topic", "Sujet", "الموضوع"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ImamRequestTopic.entries) { item ->
                FilterChip(
                    selected = topic == item,
                    onClick = { topic = item },
                    label = { Text(localizedTopic(item, appLanguage)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text(tr("Subject *", "Objet *", "عنوان الرسالة *")) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("imam_subject_input")
        )

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text(tr("Your question or request *", "Votre question ou demande *", "سؤالك أو تفاصيل الطلب *")) },
            minLines = 4,
            maxLines = 8,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("imam_message_input")
        )

        if (requestType == ImamRequestType.COUNSELING) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = preferredDate,
                    onValueChange = { preferredDate = it },
                    label = { Text(tr("Preferred Day", "Jour souhaité", "اليوم المفضل")) },
                    placeholder = { Text("Friday") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = preferredTime,
                    onValueChange = { preferredTime = it },
                    label = { Text(tr("Preferred Time", "Heure souhaitée", "الوقت المفضل")) },
                    placeholder = { Text("After Asr") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Ask Anonymously", "Rester anonyme", "إرسال دون ذكر الاسم"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (anonymous) tr("Your name will be hidden", "Votre nom sera masqué", "سيبقى اسمك مخفيًا")
                        else tr("Sending as $memberName", "Envoi en tant que $memberName", "الإرسال باسم $memberName"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = anonymous, onCheckedChange = { anonymous = it })
            }
        }

        errorText?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
        }

        Button(
            onClick = {
                if (subject.isBlank() || message.isBlank()) {
                    errorText = trText(
                        appLanguage,
                        "Please enter both a subject and message.",
                        "Veuillez renseigner l'objet et le message.",
                        "يرجى كتابة العنوان ونص الرسالة."
                    )
                } else {
                    errorText = null
                    onSubmit(requestType, topic, subject, message, preferredDate, preferredTime, anonymous)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_imam_request_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(tr("Send Privately to Imam", "Envoyer en privé à l'Imam", "إرسال بسرية للإمام"), fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ImamRequestsList(
    state: UiState<List<ImamRequest>>,
    appLanguage: AppLanguage,
    isQueue: Boolean,
    canDelete: Boolean,
    onReply: (ImamRequest) -> Unit,
    onDelete: (ImamRequest) -> Unit
) {
    when (state) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
            }
        }
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Rounded.MarkEmailRead,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (isQueue) tr("Imam queue is clear", "Aucune demande en attente", "لا توجد رسائل معلقة")
                            else tr("No private messages yet", "Aucun message privé", "لا توجد رسائل خاصة بعد"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isQueue) tr("Member questions and counseling requests will appear here.", "Les questions et demandes apparaîtront ici.", "ستظهر أسئلة الأعضاء وطلبات الاستشارة هنا.")
                            else tr("Use the Ask / Book tab to submit a confidential question.", "Utilisez l'onglet Demander pour écrire en privé.", "استخدم تبويب اسأل/احجز لإرسال سؤالك بسرية."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.data, key = { "${it.userId}_${it.id}" }) { req ->
                        ImamRequestCard(
                            request = req,
                            appLanguage = appLanguage,
                            isQueue = isQueue,
                            canDelete = canDelete,
                            onReply = { onReply(req) },
                            onDelete = { onDelete(req) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImamRequestCard(
    request: ImamRequest,
    appLanguage: AppLanguage,
    isQueue: Boolean,
    canDelete: Boolean,
    onReply: () -> Unit,
    onDelete: () -> Unit
) {
    val status = ImamRequestStatus.safeValueOf(request.status)
    val topic = ImamRequestTopic.safeValueOf(request.topic)
    val reqType = ImamRequestType.safeValueOf(request.requestType)
    val statusColor = when (status) {
        ImamRequestStatus.SUBMITTED -> Color(0xFF9C721E)
        ImamRequestStatus.ANSWERED -> Color(0xFF1B7A56)
        ImamRequestStatus.SCHEDULED -> Color(0xFF1D6A54)
        ImamRequestStatus.CLOSED -> Color(0xFF5D7268)
    }
    ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.14f)) {
                        Text(
                            text = localizedStatus(status, appLanguage),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(
                            text = localizedTopic(topic, appLanguage),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("Delete", "Supprimer", "حذف"), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Text(request.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                text = buildString {
                    if (isQueue) append(if (request.anonymous) trText(appLanguage, "Anonymous Member", "Membre anonyme", "عضو مجهول") else request.senderName).append(" · ")
                    append(if (reqType == ImamRequestType.COUNSELING) trText(appLanguage, "Counseling", "Conseil", "استشارة") else trText(appLanguage, "Q&A", "Question", "سؤال"))
                    if (request.dateLabel.isNotBlank()) append(" · ").append(request.dateLabel)
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(request.message, style = MaterialTheme.typography.bodySmall)
            if (request.preferredDate.isNotBlank() || request.preferredTime.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = listOf(request.preferredDate, request.preferredTime).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (request.imamReply.isNotBlank() || request.scheduledSlot.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = tr("Response · ", "Réponse · ", "الرد · ") + request.repliedByName.ifBlank { "Imam" },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (request.scheduledSlot.isNotBlank()) {
                            Text(
                                text = "${tr("Scheduled", "Confirmé", "الموعد المحدد")}: ${request.scheduledSlot}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (request.imamReply.isNotBlank()) {
                            Text(request.imamReply, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (isQueue) {
                Button(onClick = onReply, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Reply, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Reply / Schedule", "Répondre / Planifier", "رد / تحديد موعد"))
                }
            }
        }
    }
}

@Composable
private fun ImamReplyDialog(
    request: ImamRequest,
    staffName: String,
    onDismiss: () -> Unit,
    onSend: (ImamRequestStatus, String, String) -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    var status by remember {
        mutableStateOf(
            if (ImamRequestType.safeValueOf(request.requestType) == ImamRequestType.COUNSELING) {
                ImamRequestStatus.SCHEDULED
            } else {
                ImamRequestStatus.ANSWERED
            }
        )
    }
    var reply by remember { mutableStateOf(request.imamReply) }
    var scheduledSlot by remember { mutableStateOf(request.scheduledSlot) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Respond Privately", "Réponse confidentielle", "الرد بسرية")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(request.subject, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(ImamRequestStatus.ANSWERED, ImamRequestStatus.SCHEDULED, ImamRequestStatus.CLOSED)) { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(localizedStatus(st, appLanguage)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
                OutlinedTextField(
                    value = scheduledSlot,
                    onValueChange = { scheduledSlot = it },
                    label = { Text(tr("Appointment Slot (optional)", "Créneau (optionnel)", "الموعد (اختياري)")) },
                    placeholder = { Text("Sat, May 10 · After Maghrib") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reply,
                    onValueChange = { reply = it },
                    label = { Text(tr("Response as $staffName", "Réponse ($staffName)", "الرد باسم $staffName")) },
                    minLines = 3,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSend(status, reply, scheduledSlot) }) {
                Text(tr("Send Reply", "Envoyer", "إرسال الرد"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancel", "Annuler", "إلغاء"))
            }
        }
    )
}

private fun localizedTopic(topic: ImamRequestTopic, lang: AppLanguage): String = when (topic) {
    ImamRequestTopic.WORSHIP -> trText(lang, "Worship", "Culte", "العبادة")
    ImamRequestTopic.FAMILY -> trText(lang, "Family", "Famille", "الأسرة")
    ImamRequestTopic.MARRIAGE -> trText(lang, "Marriage", "Mariage", "الزواج")
    ImamRequestTopic.YOUTH -> trText(lang, "Youth", "Jeunesse", "الشباب")
    ImamRequestTopic.FINANCE -> trText(lang, "Finance", "Finance", "المعاملات")
    ImamRequestTopic.NEW_MUSLIM -> trText(lang, "New Muslim", "Nouveau musulman", "مسلم جديد")
    ImamRequestTopic.GENERAL -> trText(lang, "General", "Général", "عام")
}

private fun localizedStatus(status: ImamRequestStatus, lang: AppLanguage): String = when (status) {
    ImamRequestStatus.SUBMITTED -> trText(lang, "Submitted", "Envoyé", "قيد الانتظار")
    ImamRequestStatus.ANSWERED -> trText(lang, "Answered", "Répondu", "تمت الإجابة")
    ImamRequestStatus.SCHEDULED -> trText(lang, "Scheduled", "Planifié", "موعد محدد")
    ImamRequestStatus.CLOSED -> trText(lang, "Closed", "Clôturé", "مغلق")
}
