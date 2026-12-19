package com.example.ui.screens

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.LivePrayerData
import com.example.data.QiblaCalculator
import com.example.data.tr
import com.example.ui.components.InfoBadge
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaCompassSheet(
    prayerData: LivePrayerData,
    onEditLocation: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current

    val qiblaBearing = remember(prayerData.latitude, prayerData.longitude) {
        QiblaCalculator.calculateQiblaBearing(prayerData.latitude, prayerData.longitude)
    }
    val distanceKm = remember(prayerData.latitude, prayerData.longitude) {
        QiblaCalculator.calculateDistanceKm(prayerData.latitude, prayerData.longitude)
    }
    val qiblaCardinal = remember(qiblaBearing) {
        QiblaCalculator.cardinalDirection(qiblaBearing)
    }

    val declination = remember(prayerData.latitude, prayerData.longitude) {
        runCatching {
            GeomagneticField(
                prayerData.latitude.toFloat(),
                prayerData.longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        }.getOrDefault(0f)
    }

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val rotationSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }
    val accelSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val magneticSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }
    val hasSensorHardware = rotationSensor != null || (accelSensor != null && magneticSensor != null)

    var smoothedAzimuth by remember { mutableFloatStateOf(0f) }
    var hasFirstReading by remember { mutableStateOf(false) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var wasAligned by remember { mutableStateOf(false) }

    DisposableEffect(sensorManager, lifecycleOwner, declination, hasSensorHardware) {
        if (sensorManager == null || !hasSensorHardware) {
            onDispose { }
        } else {
            val rotationMatrix = FloatArray(9)
            val orientationAngles = FloatArray(3)
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMagnetic = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val azimuthDeg: Float? = when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            runCatching {
                                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                                Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            }.getOrNull()
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            val len = minOf(event.values.size, 3)
                            System.arraycopy(event.values, 0, gravity, 0, len)
                            hasGravity = len == 3
                            if (hasMagnetic && hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                                Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            } else null
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            val len = minOf(event.values.size, 3)
                            System.arraycopy(event.values, 0, geomagnetic, 0, len)
                            hasMagnetic = len == 3
                            if (hasGravity && hasMagnetic && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                                Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            } else null
                        }
                        else -> null
                    }

                    if (azimuthDeg != null) {
                        val trueNorthDeg = QiblaCalculator.normalizeDegrees(azimuthDeg + declination)
                        if (!hasFirstReading) {
                            smoothedAzimuth = trueNorthDeg
                            hasFirstReading = true
                        } else {
                            smoothedAzimuth = QiblaCalculator.lowPassCircularAngle(smoothedAzimuth, trueNorthDeg, 0.18f)
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                        sensorAccuracy = accuracy
                    }
                }
            }

            fun registerSensors() {
                if (rotationSensor != null) {
                    sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
                } else {
                    accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                    magneticSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                }
            }

            fun unregisterSensors() {
                sensorManager.unregisterListener(listener)
            }

            registerSensors()
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> registerSensors()
                    Lifecycle.Event.ON_PAUSE -> unregisterSensors()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                unregisterSensors()
            }
        }
    }

    val signedDiff = QiblaCalculator.shortestAngularDiff(smoothedAzimuth.toDouble(), qiblaBearing)
    val isAligned = hasFirstReading && abs(signedDiff) <= 5.0

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val statusContainerColor by animateColorAsState(
        targetValue = if (isAligned) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        label = "qibla_status_color"
    )
    val statusContentColor by animateColorAsState(
        targetValue = if (isAligned) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface,
        label = "qibla_status_text_color"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("qibla_compass_screen"),
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = tr("Qibla Compass", "Boussole Qibla", "بوصلة القبلة"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${prayerData.city}, ${prayerData.country}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_qibla_compass_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = tr("Close Qibla compass", "Fermer la boussole", "إغلاق البوصلة")
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onEditLocation,
                            modifier = Modifier.testTag("qibla_edit_city_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditLocationAlt,
                                contentDescription = tr("Change city for Qibla", "Changer de ville", "تغيير المدينة")
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Status / Guidance Banner
                    Surface(
                        color = statusContainerColor,
                        contentColor = statusContentColor,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    !hasSensorHardware -> Icons.Rounded.SensorsOff
                                    isAligned -> Icons.Rounded.CheckCircle
                                    else -> Icons.Rounded.Explore
                                },
                                contentDescription = null
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                val title = when {
                                    !hasSensorHardware -> tr("Compass sensor unavailable", "Capteur boussole indisponible", "مستشعر البوصلة غير متوفر")
                                    !hasFirstReading -> tr("Reading compass sensor...", "Lecture de la boussole...", "جارٍ قراءة المستشعر...")
                                    isAligned -> tr("Aligned with Qibla", "Aligné vers la Qibla", "متجه نحو القبلة")
                                    signedDiff > 0 -> tr("Turn right ${abs(signedDiff).roundToInt()}°", "Tournez à droite ${abs(signedDiff).roundToInt()}°", "استدر يميناً ${abs(signedDiff).roundToInt()}°")
                                    else -> tr("Turn left ${abs(signedDiff).roundToInt()}°", "Tournez à gauche ${abs(signedDiff).roundToInt()}°", "استدر يساراً ${abs(signedDiff).roundToInt()}°")
                                }
                                val subtitle = when {
                                    !hasSensorHardware -> tr(
                                        "Showing True North Qibla angle (${qiblaBearing.roundToInt()}° $qiblaCardinal) for ${prayerData.city}.",
                                        "Angle Qibla Nord vrai (${qiblaBearing.roundToInt()}° $qiblaCardinal) pour ${prayerData.city}.",
                                        "زاوية القبلة من الشمال الحقيقي (${qiblaBearing.roundToInt()}° $qiblaCardinal) لمدينة ${prayerData.city}."
                                    )
                                    !hasFirstReading -> tr("Hold your device flat away from metal objects.", "Tenez l'appareil à plat loin du métal.", "أمسك الجهاز بشكل مسطح بعيداً عن المعادن.")
                                    isAligned -> tr("Your device is facing Al-Masjid al-Haram in Makkah.", "Votre appareil fait face à La Mecque.", "جهازك متجه نحو المسجد الحرام في مكة.")
                                    else -> tr(
                                        "Heading ${smoothedAzimuth.roundToInt()}° · Qibla is ${qiblaBearing.roundToInt()}° $qiblaCardinal",
                                        "Cap ${smoothedAzimuth.roundToInt()}° · Qibla : ${qiblaBearing.roundToInt()}° $qiblaCardinal",
                                        "الاتجاه ${smoothedAzimuth.roundToInt()}° · القبلة ${qiblaBearing.roundToInt()}° $qiblaCardinal"
                                    )
                                }
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = statusContentColor.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    if (hasSensorHardware && sensorAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(
                                    text = tr(
                                        "Magnetic interference detected — move your phone in a figure-8 to calibrate.",
                                        "Interférence magnétique — déplacez le téléphone en forme de 8 pour calibrer.",
                                        "تم رصد تداخل مغناطيسي — حرّك الهاتف على شكل رقم 8 للمعايرة."
                                    ),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    // Live Compass Dial Canvas
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    val tertiaryColor = MaterialTheme.colorScheme.tertiary
                    val outlineColor = MaterialTheme.colorScheme.outlineVariant
                    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
                    val dialSurfaceColor = MaterialTheme.colorScheme.surfaceContainerLow

                    val displayAzimuth = if (hasFirstReading) smoothedAzimuth else 0f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .widthIn(max = 320.dp)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = (minOf(size.width, size.height) / 2f) - 16f

                            // Outer dial plate
                            drawCircle(
                                color = dialSurfaceColor,
                                radius = radius,
                                center = center
                            )
                            drawCircle(
                                color = if (isAligned) primaryColor else outlineColor,
                                radius = radius,
                                center = center,
                                style = Stroke(width = if (isAligned) 8f else 3f)
                            )

                            // Fixed top phone alignment notch
                            drawLine(
                                color = if (isAligned) primaryColor else tertiaryColor,
                                start = Offset(center.x, center.y - radius - 10f),
                                end = Offset(center.x, center.y - radius + 16f),
                                strokeWidth = 6f,
                                cap = StrokeCap.Round
                            )

                            // Rotating compass rose (True North anchored by -displayAzimuth)
                            rotate(degrees = -displayAzimuth, pivot = center) {
                                for (deg in 0 until 360 step 15) {
                                    val rad = Math.toRadians(deg.toDouble() - 90.0)
                                    val isMajor = deg % 90 == 0
                                    val isMedium = deg % 45 == 0
                                    val innerR = when {
                                        isMajor -> radius - 28f
                                        isMedium -> radius - 18f
                                        else -> radius - 10f
                                    }
                                    val start = Offset(
                                        x = center.x + (innerR * cos(rad)).toFloat(),
                                        y = center.y + (innerR * sin(rad)).toFloat()
                                    )
                                    val end = Offset(
                                        x = center.x + ((radius - 4f) * cos(rad)).toFloat(),
                                        y = center.y + ((radius - 4f) * sin(rad)).toFloat()
                                    )
                                    drawLine(
                                        color = if (deg == 0) secondaryColor else onSurfaceColor.copy(alpha = if (isMajor) 0.7f else 0.28f),
                                        start = start,
                                        end = end,
                                        strokeWidth = if (isMajor) 5f else 2f,
                                        cap = StrokeCap.Round
                                    )
                                }

                                // Qibla needle drawn inside compass-rose frame at exact qiblaBearing
                                rotate(degrees = qiblaBearing.toFloat(), pivot = center) {
                                    val needleColor = if (isAligned) primaryColor else tertiaryColor
                                    val tipY = center.y - radius + 34f
                                    val tailY = center.y + radius * 0.36f
                                    val wingWidth = 18f

                                    val pointerPath = Path().apply {
                                        moveTo(center.x, tipY)
                                        lineTo(center.x + wingWidth, center.y)
                                        lineTo(center.x, center.y + 18f)
                                        lineTo(center.x - wingWidth, center.y)
                                        close()
                                    }
                                    drawPath(path = pointerPath, color = needleColor)

                                    drawLine(
                                        color = outlineColor,
                                        start = Offset(center.x, center.y + 16f),
                                        end = Offset(center.x, tailY),
                                        strokeWidth = 6f,
                                        cap = StrokeCap.Round
                                    )

                                    // Kaaba square badge near Qibla tip
                                    drawCircle(
                                        color = secondaryColor,
                                        radius = 12f,
                                        center = Offset(center.x, tipY + 14f)
                                    )
                                }
                            }

                            // Center pivot
                            drawCircle(
                                color = primaryColor,
                                radius = 12f,
                                center = center
                            )
                            drawCircle(
                                color = dialSurfaceColor,
                                radius = 5f,
                                center = center
                            )
                        }

                        // Subtle center bearing readout at bottom inside ring
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 36.dp)
                        ) {
                            InfoBadge(
                                label = tr(
                                    "Qibla ${qiblaBearing.roundToInt()}° $qiblaCardinal",
                                    "Qibla ${qiblaBearing.roundToInt()}° $qiblaCardinal",
                                    "القبلة ${qiblaBearing.roundToInt()}° $qiblaCardinal"
                                ),
                                containerColor = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (isAligned) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    // Coordinates & Distance Card
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = tr("QIBLA DIRECTION", "DIRECTION QIBLA", "اتجاه القبلة"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.1f° %s", qiblaBearing, qiblaCardinal) +
                                            " (${tr("True North", "Nord vrai", "الشمال الحقيقي")})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = tr("DISTANCE TO KAABA", "DISTANCE À LA KAABA", "المسافة للكعبة"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%,d km", distanceKm),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%s: %s, %s (%.4f°, %.4f°) · %s %+.1f°",
                                    tr("Reference", "Référence", "المرجع"),
                                    prayerData.city,
                                    prayerData.country,
                                    prayerData.latitude,
                                    prayerData.longitude,
                                    tr("Magnetic declination", "Déclinaison magnétique", "الانحراف المغناطيسي"),
                                    declination
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = onEditLocation,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.EditLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Update Reference City", "Changer la ville de référence", "تحديث المدينة المرجعية"))
                            }
                        }
                    }

                    Text(
                        text = tr(
                            "Tip: Keep your device parallel to the ground and away from magnetic phone cases for highest accuracy.",
                            "Astuce : Gardez votre appareil à plat et loin des coques magnétiques.",
                            "نصيحة: حافظ على الجهاز مستوياً وبعيداً عن الأغطية المغناطيسية لأعلى دقة."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
