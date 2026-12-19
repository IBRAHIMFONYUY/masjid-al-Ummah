package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.AiResponseState
import com.example.data.getLocalDebugAppCheckSecret
import com.example.data.isAppCheckError
import com.example.data.tr
import com.example.ui.MasjidViewModel
import com.google.firebase.appcheck.FirebaseAppCheck

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiAssistantSheet(
    viewModel: MasjidViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    var prompt by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val quickPrompts = listOf(
        tr("Zakat al-Fitr vs al-Mal", "Zakat al-Fitr vs al-Mal", "الفرق بين زكاة الفطر والمال"),
        tr("Nikah preparation checklist", "Liste de préparation au Nikah", "قائمة التحضير للنكاح"),
        tr("Aqiqah naming ceremony steps", "Étapes de la cérémonie Aqiqah", "خطوات العقيقة والتسمية"),
        tr("Draft a Jumu'ah reminder", "Rédiger un rappel du Jumu'ah", "اكتب تذكيراً ليوم الجمعة"),
        tr("Tajweed tips for beginners", "Conseils de Tajweed débutant", "نصائح التجويد للمبتدئين")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = tr("Masjid Umar Assistant", "Assistant Masjid Umar", "مساعد مسجد عمر"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tr("Islamic knowledge, ceremonies & study help", "Science islamique, cérémonies et étude", "العلوم الإسلامية والمناسبات والمساعدة الدراسية"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Close assistant", "Fermer l'assistant", "إغلاق المساعد"))
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { q ->
                    AssistChip(
                        onClick = {
                            prompt = q
                            viewModel.askGemini(q)
                        },
                        label = { Text(q) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text(tr("Ask about Qur'an, Zakat, ceremonies...", "Posez une question (Coran, Zakat...)", "اسأل عن القرآن أو الزكاة أو المناسبات...")) },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gemini_prompt_input")
                )
                Button(
                    onClick = { viewModel.askGemini(prompt) },
                    enabled = prompt.isNotBlank() && aiState !is AiResponseState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.testTag("gemini_send_button")
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = tr("Ask", "Demander", "إرسال"), modifier = Modifier.size(18.dp))
                }
            }

            when (val state = aiState) {
                is AiResponseState.Idle -> {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tr(
                                "Assalamu Alaikum! Ask a question above or choose a quick topic. For specific legal rulings (fatwa), always consult Ameer Alhadji Joro Tume Mobtaru Fonyuy or the mosque leadership.",
                                "Assalamu Alaikum ! Posez une question ou choisissez un sujet. Pour les avis religieux (fatwa), consultez toujours la direction de la mosquée.",
                                "السلام عليكم! اطرح سؤالاً أو اختر موضوعاً سريعاً. وللفتاوى الخاصة يرجى استشارة إمام المسجد أو القيادة."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is AiResponseState.Loading -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = tr("Preparing response...", "Préparation de la réponse...", "جارٍ إعداد الإجابة..."),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is AiResponseState.Streaming -> {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        Text(
                            text = state.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp)
                        )
                    }
                }
                is AiResponseState.Success -> {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = state.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                val shareGuidanceTitle = tr("Share Guidance", "Partager le conseil", "مشاركة التوجيه")
                                TextButton(onClick = { viewModel.clearAiState() }) {
                                    Text(tr("Clear", "Effacer", "مسح"))
                                }
                                TextButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, state.text)
                                        }
                                        runCatching { context.startActivity(Intent.createChooser(intent, shareGuidanceTitle)) }
                                    }
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Share", "Partager", "مشاركة"))
                                }
                            }
                        }
                    }
                }
                is AiResponseState.Error -> {
                    AppCheckAwareErrorCard(message = state.message)
                }
            }
        }
    }
}

@Composable
fun AppCheckAwareErrorCard(
    message: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appCheckIssue = isAppCheckError(message)
    var debugSecret by remember(message) {
        mutableStateOf(if (BuildConfig.DEBUG && appCheckIssue) getLocalDebugAppCheckSecret(context) else null)
    }

    LaunchedEffect(message) {
        if (BuildConfig.DEBUG && appCheckIssue && debugSecret == null) {
            runCatching {
                FirebaseAppCheck.getInstance().getAppCheckToken(false)
                    .addOnCompleteListener {
                        debugSecret = getLocalDebugAppCheckSecret(context)
                    }
            }
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            if (BuildConfig.DEBUG && appCheckIssue) {
                Text(
                    text = "Debug build tip: Register this device's Debug App Check UUID in Firebase Console → App Check → Apps → Manage debug tokens.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                )
                val tokenValue = debugSecret
                if (!tokenValue.isNullOrBlank()) {
                    Text(
                        text = tokenValue,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    FilledTonalButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(ClipData.newPlainText("App Check Debug Token", tokenValue))
                                Toast.makeText(context, "Copied Debug App Check UUID", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("copy_app_check_debug_token_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Debug UUID")
                    }
                }
            }
        }
    }
}
