package com.focuspath.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.focuspath.app.ui.components.LocalReduceMotion
import com.focuspath.app.ui.viewmodel.TaskViewModel
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WaterTabFull(
    vm: TaskViewModel,
    isEnglish: Boolean,
    isPageActive: Boolean = true
) {
    val context = LocalContext.current
    val langCode = vm.languageCode.value
    fun st(tr: String, en: String, es: String = en): String {
        com.focuspath.app.util.AppStrings.tByEn(langCode, en)?.let { return it }
        return when (langCode) {
            "en" -> en
            "es" -> es
            "tr" -> tr
            else -> en
        }
    }
    val waterCups = vm.waterCupsDrunk.intValue
    val targetCups = 8
    val progress = (waterCups.toFloat() / targetCups).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        WaterWaveOrb(
            waterCups = waterCups,
            targetCups = targetCups,
            progress = progress,
            subtitle = st("Bugünkü Bardak", "Cups Today", "Vasos Hoy"),
            isPageActive = isPageActive
        )

        Button(
            onClick = { vm.drinkWater() },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1), contentColor = Color.White)
        ) {
            Icon(Icons.Default.LocalDrink, null)
            Spacer(Modifier.width(8.dp))

            val coinText = if (vm.isWaterRewardAvailable.value) " (+5 Coin)" else ""
            Text(
                text = st("SU İÇTİM", "I DRANK WATER", "BEBÍ AGUA") + coinText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Notifications, null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        st("Hatırlatıcı Ayarları", "Reminder Settings", "Ajustes de Recordatorio"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(st("Aktif", "Active", "Activo"))
                        Text(
                            st("Su içmemi hatırlat", "Remind me to drink water", "Recordarme beber agua"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                    Switch(
                        checked = vm.isWaterReminderEnabled.value,
                        onCheckedChange = { vm.setWaterReminder(it, vm.waterReminderInterval.intValue, context) }
                    )
                }

                if (vm.isWaterReminderEnabled.value) {
                    Column {
                        Text(
                            text = st("Aralık: ", "Interval: ", "Intervalo: ") + "${vm.waterReminderInterval.intValue} " + st("saat", "hours", "horas"),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Slider(
                            value = vm.waterReminderInterval.intValue.toFloat(),
                            onValueChange = { vm.setWaterReminder(true, it.toInt(), context) },
                            valueRange = 1f..12f,
                            steps = 11
                        )
                    }
                    WaterReminderDiagnostics(vm = vm, context = context)
                }
            }
        }

        Text(
            text = st(
                "Su içmek odaklanmayı artırır ve yorgunluğu azaltır.",
                "Drinking water improves focus and reduces fatigue.",
                "Beber agua mejora el enfoque y reduce la fatiga."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

/**
 * Animasyonlu çift katmanlı sinüs dalgası, kabarcıklar ve cam yansıması içeren su takip küresi.
 */
@Composable
private fun WaterWaveOrb(
    waterCups: Int,
    targetCups: Int,
    progress: Float,
    subtitle: String,
    isPageActive: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = 0)
        } else {
            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow)
        },
        label = "waterLevel"
    )

    val phase: Float
    val bubbleCycle: Float
    if (reduceMotion || !isPageActive) {
        phase = 0f
        bubbleCycle = 0f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "waterWave")
        val animatedPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wavePhase"
        )
        val animatedBubble by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bubbleCycle"
        )
        phase = animatedPhase
        bubbleCycle = animatedBubble
    }

    val isSubmerged = animatedProgress >= 0.48f
    val primaryTextColor by animateColorAsState(
        targetValue = if (isSubmerged) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 250),
        label = "waterPrimaryText"
    )
    val subtitleColor by animateColorAsState(
        targetValue = if (isSubmerged) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 250),
        label = "waterSubtitleText"
    )
    val dropTint by animateColorAsState(
        targetValue = if (isSubmerged) Color.White else Color(0xFF0288D1),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 250),
        label = "waterDropTint"
    )

    Box(
        modifier = Modifier
            .size(204.dp)
            .clip(CircleShape)
            .background(Color(0xFF0288D1).copy(alpha = 0.08f))
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color(0xFF0288D1).copy(alpha = 0.06f))
                .border(
                    width = 3.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFF81D4FA).copy(alpha = 0.55f),
                            Color(0xFF0288D1).copy(alpha = 0.35f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                if (animatedProgress > 0.005f) {
                    val waterLevelY = height * (1f - animatedProgress)
                    // 0% ve 100% seviyelerinde dalga genliğini yumuşakça sıfırla
                    val levelFactor = sin(animatedProgress * PI).toFloat().coerceIn(0f, 1f)
                    val baseAmplitude = if (reduceMotion) height * 0.015f else height * 0.042f
                    val frontAmplitude = baseAmplitude * levelFactor
                    val backAmplitude = frontAmplitude * 0.85f

                    val backPath = buildWavePath(
                        width = width,
                        height = height,
                        waterLevelY = waterLevelY - (frontAmplitude * 0.25f),
                        amplitude = backAmplitude,
                        frequency = 1.35f,
                        phase = -phase + 1.4f,
                        closeToBottom = true
                    )
                    drawPath(
                        path = backPath,
                        color = Color(0xFF81D4FA).copy(alpha = 0.45f)
                    )

                    val frontPath = buildWavePath(
                        width = width,
                        height = height,
                        waterLevelY = waterLevelY,
                        amplitude = frontAmplitude,
                        frequency = 1.6f,
                        phase = phase,
                        closeToBottom = true
                    )
                    drawPath(
                        path = frontPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF4FC3F7),
                                Color(0xFF0288D1),
                                Color(0xFF01579B)
                            ),
                            startY = (waterLevelY - frontAmplitude).coerceIn(0f, height),
                            endY = height
                        )
                    )

                    val crestPath = buildWavePath(
                        width = width,
                        height = height,
                        waterLevelY = waterLevelY,
                        amplitude = frontAmplitude,
                        frequency = 1.6f,
                        phase = phase,
                        closeToBottom = false
                    )
                    drawPath(
                        path = crestPath,
                        color = Color.White.copy(alpha = 0.38f),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    if (!reduceMotion && animatedProgress > 0.10f) {
                        val bubbles = listOf(
                            Triple(0.24f, 0.0f, 3.2.dp.toPx()),
                            Triple(0.45f, 0.35f, 2.2.dp.toPx()),
                            Triple(0.66f, 0.62f, 3.8.dp.toPx()),
                            Triple(0.78f, 0.18f, 2.5.dp.toPx())
                        )
                        clipPath(frontPath) {
                            bubbles.forEach { (xFraction, offset, radius) ->
                                val t = (bubbleCycle + offset) % 1f
                                val bx = width * xFraction + sin(t * 2f * PI.toFloat()) * 4.dp.toPx()
                                val by = height - (t * (height - waterLevelY))
                                drawCircle(
                                    color = Color.White.copy(alpha = (1f - t) * 0.32f),
                                    radius = radius,
                                    center = Offset(bx, by)
                                )
                            }
                        }
                    }
                }

                // Hafif cam parlama vurgusu
                drawArc(
                    color = Color.White.copy(alpha = 0.22f),
                    startAngle = 210f,
                    sweepAngle = 55f,
                    useCenter = false,
                    topLeft = Offset(width * 0.08f, height * 0.08f),
                    size = androidx.compose.ui.geometry.Size(width * 0.84f, height * 0.84f),
                    style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = dropTint,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "$waterCups / $targetCups",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = primaryTextColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor
                )
            }
        }
    }
}

private fun buildWavePath(
    width: Float,
    height: Float,
    waterLevelY: Float,
    amplitude: Float,
    frequency: Float,
    phase: Float,
    closeToBottom: Boolean
): Path {
    val path = Path()
    val step = 4f
    val twoPiFreq = (2.0 * PI * frequency).toFloat()

    fun waveY(x: Float): Float {
        val ratio = (x / width).coerceIn(0f, 1f)
        return waterLevelY + sin(twoPiFreq * ratio + phase) * amplitude
    }

    path.moveTo(0f, waveY(0f))
    var x = step
    while (x < width) {
        path.lineTo(x, waveY(x))
        x += step
    }
    path.lineTo(width, waveY(width))

    if (closeToBottom) {
        path.lineTo(width, height)
        path.lineTo(0f, height)
        path.close()
    }
    return path
}

@Composable
private fun WaterReminderDiagnostics(
    vm: TaskViewModel,
    context: android.content.Context
) {
    var tick by remember { mutableStateOf(0) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) tick++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val lc = vm.languageCode.value
    val notificationsOk = remember(tick) { com.focuspath.app.util.ReminderPermissions.notificationsEnabled(context) }
    val exactOk = remember(tick) { com.focuspath.app.util.ReminderPermissions.exactAlarmsAllowed(context) }
    val batteryOk = remember(tick) { com.focuspath.app.util.ReminderPermissions.batteryOptimizationIgnored(context) }
    val scheduled = remember(tick, vm.waterReminderInterval.intValue) {
        com.focuspath.app.util.ReminderUtil.isWaterReminderScheduled(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    Spacer(Modifier.height(4.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
    Spacer(Modifier.height(10.dp))

    Text(
        text = com.focuspath.app.util.AppLanguage.pick(lc, "Hatırlatıcı durumu", "Reminder status", "Estado del recordatorio"),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(6.dp))

    WaterStatusLine(notificationsOk, com.focuspath.app.util.AppLanguage.pick(lc, "Bildirim izni", "Notification permission", "Permiso de notificaciones"))
    WaterStatusLine(exactOk, com.focuspath.app.util.AppLanguage.pick(lc, "Kesin alarm izni", "Exact alarm permission", "Permiso de alarma exacta"))
    WaterStatusLine(batteryOk, com.focuspath.app.util.AppLanguage.pick(lc, "Pil optimizasyonu muafiyeti", "Battery optimization exemption", "Exención de optimización de batería"))
    WaterStatusLine(scheduled, com.focuspath.app.util.AppLanguage.pick(lc, "Alarm planlandı", "Alarm scheduled", "Alarma programada"))

    Spacer(Modifier.height(10.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = {
                if (!notificationsOk && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    com.focuspath.app.util.ReminderPermissions.openNotificationSettings(context)
                }
            },
            modifier = Modifier.weight(1f)
        ) {
            Text(com.focuspath.app.util.AppLanguage.pick(lc, "Bildirim", "Notifications", "Notificaciones"), style = MaterialTheme.typography.labelSmall)
        }
        OutlinedButton(
            onClick = { com.focuspath.app.util.ReminderPermissions.openExactAlarmSettings(context) },
            modifier = Modifier.weight(1f)
        ) {
            Text(com.focuspath.app.util.AppLanguage.pick(lc, "Kesin alarm", "Exact alarm", "Alarma exacta"), style = MaterialTheme.typography.labelSmall)
        }
        OutlinedButton(
            onClick = { com.focuspath.app.util.ReminderPermissions.openBatteryOptimizationSettings(context) },
            modifier = Modifier.weight(1f)
        ) {
            Text(com.focuspath.app.util.AppLanguage.pick(lc, "Pil", "Battery", "Batería"), style = MaterialTheme.typography.labelSmall)
        }
    }

    Spacer(Modifier.height(8.dp))

    Button(
        onClick = {
            com.focuspath.app.util.ReminderUtil.showWaterReminderNow(context)
            Toast.makeText(
                context,
                com.focuspath.app.util.AppLanguage.pick(lc, "Test bildirimi gönderildi", "Test notification sent", "Notificación de prueba enviada"),
                Toast.LENGTH_SHORT
            ).show()
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(com.focuspath.app.util.AppLanguage.pick(lc, "Şimdi test et", "Test now", "Probar ahora"))
    }
}

@Composable
private fun WaterStatusLine(ok: Boolean, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Text(text = if (ok) "✅" else "⚠️", fontSize = 12.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (ok) Color.Gray else Color(0xFFFFC107)
        )
    }
}
