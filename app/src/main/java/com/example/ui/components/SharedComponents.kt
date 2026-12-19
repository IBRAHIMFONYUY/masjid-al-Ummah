package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.tr
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun formatUsdFromCents(cents: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(cents / 100.0)
}

fun formatUsd(dollars: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(dollars)
}

fun formatMoneyFromCents(cents: Long, currencyCode: String): String =
    formatMoney(cents / 100.0, currencyCode)

fun formatMoney(amount: Double, currencyCode: String): String {
    return if (currencyCode.equals("XAF", ignoreCase = true)) {
        val number = NumberFormat.getIntegerInstance(Locale.US).format(kotlin.math.round(amount).toLong())
        "$number FCFA"
    } else {
        NumberFormat.getCurrencyInstance(Locale.US).format(amount)
    }
}

fun currencyDisplaySymbol(currencyCode: String): String =
    if (currencyCode.equals("XAF", ignoreCase = true)) "FCFA" else "USD"

data class ZakatBreakdown(
    val netZakatable: Double,
    val meetsNisab: Boolean,
    val zakatDue: Double
)

fun computeZakatBreakdown(
    cash: Double,
    goldAndSilver: Double,
    investments: Double,
    debts: Double,
    nisabAmount: Double
): ZakatBreakdown {
    val safeCash = cash.coerceAtLeast(0.0)
    val safeGold = goldAndSilver.coerceAtLeast(0.0)
    val safeInvest = investments.coerceAtLeast(0.0)
    val safeDebts = debts.coerceAtLeast(0.0)
    val netZakatable = (safeCash + safeGold + safeInvest - safeDebts).coerceAtLeast(0.0)
    val meetsNisab = netZakatable >= nisabAmount
    val zakatDue = if (meetsNisab) netZakatable * 0.025 else 0.0
    return ZakatBreakdown(
        netZakatable = netZakatable,
        meetsNisab = meetsNisab,
        zakatDue = zakatDue
    )
}

fun extractTransactionRef(receiptText: String): String {
    val patterns = listOf(
        Regex("""\b(?:TxID|Txn|TXN|Ref|ID|Transaction\s*ID|Financial\s*Transaction\s*Id)\b\s*[:#\-]?\s*([A-Za-z0-9.\-]{5,32})""", RegexOption.IGNORE_CASE),
        Regex("""\b([A-Z]{2}\d{6}\.\d{4}\.[A-Z0-9]{4,10})\b"""),
        Regex("""\b(\d{8,16})\b""")
    )
    for (regex in patterns) {
        val match = regex.find(receiptText)?.groupValues?.getOrNull(1)
        if (!match.isNullOrBlank()) return match.take(40)
    }
    return ""
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun InfoBadge(
    label: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (action != null) {
                Spacer(modifier = Modifier.height(16.dp))
                action()
            }
        }
    }
}

@Composable
fun GeometricStarWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.42f
        val center = Offset(size.width / 2f, size.height / 2f)
        val stroke = Stroke(width = 1.5.dp.toPx())
        for (i in 0 until 8) {
            val angleA = (i * 45.0) * PI / 180.0
            val angleB = ((i + 3) * 45.0) * PI / 180.0
            val p1 = Offset(
                center.x + (cos(angleA) * radius).toFloat(),
                center.y + (sin(angleA) * radius).toFloat()
            )
            val p2 = Offset(
                center.x + (cos(angleB) * radius).toFloat(),
                center.y + (sin(angleB) * radius).toFloat()
            )
            drawLine(color = color, start = p1, end = p2, strokeWidth = stroke.width)
        }
        drawCircle(
            color = color,
            radius = radius * 0.58f,
            center = center,
            style = stroke
        )
    }
}

data class FundSlice(
    val label: String,
    val amountCents: Long,
    val color: Color
)

@Composable
fun FundDonutChart(
    slices: List<FundSlice>,
    totalLabel: String,
    centerSubtitle: String = tr("Verified", "Vérifié", "موثّق"),
    currencyCode: String = "XAF",
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.amountCents }.coerceAtLeast(1L)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
        label = "donut_sweep"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(124.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(124.dp)) {
                val strokeWidth = 14.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                var startAngle = -90f
                val activeSlices = slices.filter { it.amountCents > 0L }
                activeSlices.forEach { slice ->
                    val sweep = ((slice.amountCents.toFloat() / total.toFloat()) * 360f * progress)
                        .coerceAtLeast(2f)
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 4f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = totalLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = centerSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slices.forEach { slice ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(slice.color, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = slice.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatMoneyFromCents(slice.amountCents, currencyCode),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
