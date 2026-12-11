package com.focuspath.app.ui.screens.task

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import com.focuspath.app.ui.components.CoolGoogleSignInButton
import com.focuspath.app.ui.components.ProfileImage
import com.focuspath.app.ui.theme.AccentRed
import com.focuspath.app.ui.theme.AccentYellow
import com.focuspath.app.ui.theme.TerminalGreen
import com.focuspath.app.ui.viewmodel.TaskViewModel

@Composable
fun SettingsTab(
    vm: TaskViewModel,
    lang: Map<String, String>,
    isEnglish: Boolean,
    onToggleLanguage: () -> Unit,
    onLoginClick: () -> Unit
) {
    val context = LocalContext.current
    var showReminders by remember { mutableStateOf(false) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let { vm.updateProfilePicture(it) }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = lang["settings"] ?: "Settings", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (vm.isPremium.value) TerminalGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface), border = BorderStroke(2.dp, if (vm.isPremium.value) TerminalGreen else AccentYellow.copy(alpha = 0.5f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = lang["premiumTitle"] ?: "", style = MaterialTheme.typography.titleMedium, color = if (vm.isPremium.value) TerminalGreen else AccentYellow, fontWeight = FontWeight.Bold)
                        Text(text = if (vm.isPremium.value) (lang["premiumActive"] ?: "") else (lang["premiumDesc"] ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (!vm.isPremium.value) {
                        Button(onClick = { vm.buyPremium() }, colors = ButtonDefaults.buttonColors(containerColor = AccentYellow)) { Text(lang["upgrade"] ?: "", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    } else {
                        Icon(Icons.Default.Verified, null, tint = TerminalGreen)
                    }
                }
            }
        }

        if (com.focuspath.app.ui.components.AdMobConsentManager.privacyOptionsRequired) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) "Privacy Options" else "Gizlilik Seçenekleri",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEnglish) "Manage your ad consent preferences" else "Reklam onay tercihlerini yönet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    TextButton(
                        onClick = {
                            (context as? android.app.Activity)?.let { act ->
                                com.focuspath.app.ui.components.AdMobConsentManager.showPrivacyOptionsForm(act)
                            }
                        }
                    ) {
                        Text(if (isEnglish) "Open" else "Aç", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (!vm.isPremium.value) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, AccentYellow.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang["freeRewards"] ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                color = AccentYellow,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = lang["watchEarnDesc"] ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = {
                                (context as? android.app.Activity)?.let { act ->
                                    com.focuspath.app.ui.components.AdMobRewardedManager.showAd(act) {
                                        vm.addXp(20)
                                        vm.addCoins(50)
                                        Toast.makeText(context, lang["rewardsSuccess"] ?: "", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(lang["watchEarn"] ?: "", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(lang["appearance"] ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(lang["themeLabel"] ?: "", color = MaterialTheme.colorScheme.onSurface)
                    Switch(checked = vm.isDarkMode.value, onCheckedChange = { vm.toggleTheme() })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(lang["langLabel"] ?: "Language", color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        com.focuspath.app.util.AppLanguage.SUPPORTED.forEach { code ->
                            FilterChip(
                                selected = vm.languageCode.value == code,
                                onClick = {
                                    if (vm.languageCode.value != code) {
                                        vm.setLanguage(code)
                                        onToggleLanguage()
                                    }
                                },
                                label = { Text("${com.focuspath.app.util.AppLanguage.LANGUAGE_FLAGS[code]} ${com.focuspath.app.util.AppLanguage.LANGUAGE_NAMES[code]}", maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(lang["notifSound"] ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(lang["endSessionNotif"] ?: "")
                    Switch(checked = vm.isNotificationEnabled.value, onCheckedChange = { vm.setNotificationEnabled(it) })
                }

                Spacer(Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lang["dailyReminder"] ?: "")
                        Text(lang["dailyReminderDesc"] ?: "", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Switch(checked = vm.isDailyReminderEnabled.value, onCheckedChange = { vm.setDailyReminderEnabled(context, it) })
                }

                if (vm.isDailyReminderEnabled.value) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = (lang["reminderTime"] ?: "") + " " + String.format("%02d:00", vm.dailyReminderHour.intValue), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Slider(value = vm.dailyReminderHour.intValue.toFloat(), onValueChange = { vm.setDailyReminderHour(context, it.toInt()) }, valueRange = 6f..23f, steps = 16)
                }
                
                Spacer(Modifier.height(8.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lang["autoDnd"] ?: "")
                        Text(lang["autoDndDesc"] ?: "", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Switch(checked = vm.isAutoDndEnabled.value, onCheckedChange = { vm.setAutoDndEnabled(context, it) })
                }

                Spacer(Modifier.height(12.dp))
                Text(lang["ambientSounds"] ?: "", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lang["ambientRain"] ?: "")
                        Text(lang["ambientRainDesc"] ?: "", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Switch(checked = vm.isRainEnabled.value, onCheckedChange = { vm.toggleRain() })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lang["ambientFireplace"] ?: "")
                        Text(lang["ambientFireplaceDesc"] ?: "", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Switch(checked = vm.isFireplaceEnabled.value, onCheckedChange = { vm.toggleFireplace() })
                }
                
                Spacer(Modifier.height(12.dp))
                Text(text = (lang["alarmVolume"] ?: "") + "${(vm.alarmVolume.floatValue * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Slider(value = vm.alarmVolume.floatValue, onValueChange = { vm.setAlarmVolume(it) }, valueRange = 0f..1f)
                
                Spacer(Modifier.height(12.dp))
                Text(lang["alarmSound"] ?: "", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("default" to "🎶", "beep" to "🔔", "alarm" to "🚨").forEach { (id, icon) ->
                        Surface(onClick = { vm.setAlarmSound(id) }, shape = RoundedCornerShape(12.dp), color = if (vm.alarmSound.value == id) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(0.3f), border = BorderStroke(1.dp, if (vm.alarmSound.value == id) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color.Gray.copy(0.2f)), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) { Text(icon, fontSize = 20.sp) }
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(lang["healthWellness"] ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lang["waterReminder"] ?: "")
                        Text(lang["waterReminderDesc"] ?: "", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                  Switch(
                        checked = vm.isWaterReminderEnabled.value, 
                        onCheckedChange = { vm.setWaterReminder(it, vm.waterReminderInterval.intValue, context) }
                    )
                }

                if (vm.isWaterReminderEnabled.value) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = (lang["reminderInterval"] ?: "") + "${vm.waterReminderInterval.intValue} " + (lang["hours"] ?: ""), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Slider(
                        value = vm.waterReminderInterval.intValue.toFloat(),
                        onValueChange = { vm.setWaterReminder(true, it.toInt(), context) },
                        valueRange = 1f..12f,
                        steps = 11,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Hatırlatıcılar", "Reminders", "Recordatorios"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = com.focuspath.app.util.AppLanguage.pick(
                        vm.languageCode.value,
                        "Ders ve toplantı hatırlatıcıları ekle, her gün veya seçtiğin günlerde tekrarla.",
                        "Add class and meeting reminders, repeat daily or on the days you pick.",
                        "Añade recordatorios de clases y reuniones, repite a diario o en los días que elijas."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { showReminders = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Hatırlatıcıları Yönet", "Manage Reminders", "Gestionar Recordatorios"),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(lang["account"] ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                if (vm.isLoggedIn.value) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProfileImage(
                                photoUrl = vm.userPhotoUrl.value,
                                name = vm.userName.value,
                                email = vm.userEmail.value,
                                size = 48.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(vm.userName.value, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text(vm.userEmail.value, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 12.sp)
                            }
                        }
                        
                        if (vm.isUploadingProfile.value) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            TextButton(onClick = { 
                                galleryLauncher.launch("image/*")
                            }) {
                                Text(lang["change"] ?: "", fontSize = 12.sp)
                            }
                        }
                    }
                    Button(onClick = { vm.logoutGoogle(context) }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentRed)) { Text(lang["logout"] ?: "", color = Color.White) }
                } else {
                    Button(onClick = onLoginClick, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(lang["login"] ?: "Login") }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = lang["aiInsights"] ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = lang["smartBreak"] ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = vm.getSmartBreakSuggestion(isEnglish),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang["distractionAnalysis"] ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (vm.isAnalyzingDistractions.value) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Row {
                            TextButton(onClick = { vm.analyzeDistractionsWithAi(isEnglish) }) {
                                Text(lang["analyzeDistractions"] ?: "", fontSize = 11.sp)
                            }
                            TextButton(onClick = { vm.generateWeeklyFocusReport(isEnglish) }) {
                                Text(lang["weeklyReport"] ?: "", fontSize = 11.sp)
                            }
                        }
                    }
                }
                
                vm.distractionAnalysis.value?.let { analysis ->
                    Text(
                        text = analysis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    )
                } ?: run {
                    Text(
                        text = lang["logDistractions"] ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showReminders) {
        RemindersDialog(onDismiss = { showReminders = false })
    }
}

@Composable
fun RemindersDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val reminders = remember { mutableStateOf(com.focuspath.app.util.ReminderScheduler.all(context)) }
    val showAddDialog = remember { mutableStateOf(false) }
    val newTitle = remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hatırlatıcılar") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
                if (reminders.value.isEmpty()) {
                    Text("Henüz hatırlatıcı eklenmemiş.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(reminders.value) { reminder ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(reminder.title, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(reminder.timeMillis)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = reminder.enabled,
                                    onCheckedChange = { checked ->
                                        val updated = reminder.copy(enabled = checked)
                                        com.focuspath.app.util.ReminderScheduler.save(context, updated)
                                        reminders.value = com.focuspath.app.util.ReminderScheduler.all(context)
                                    }
                                )
                                IconButton(onClick = {
                                    com.focuspath.app.util.ReminderScheduler.delete(context, reminder.id)
                                    reminders.value = com.focuspath.app.util.ReminderScheduler.all(context)
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Sil")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { showAddDialog.value = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Yeni Hatırlatıcı Ekle")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Kapat")
            }
        }
    )

    if (showAddDialog.value) {
        AlertDialog(
            onDismissRequest = { showAddDialog.value = false },
            title = { Text("Yeni Hatırlatıcı") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newTitle.value,
                        onValueChange = { newTitle.value = it },
                        label = { Text("Başlık") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newTitle.value.isNotBlank()) {
                        val newReminder = com.focuspath.app.util.Reminder(
                            id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                            title = newTitle.value,
                            timeMillis = System.currentTimeMillis() + 3600 * 1000L,
                            enabled = true
                        )
                        com.focuspath.app.util.ReminderScheduler.save(context, newReminder)
                        reminders.value = com.focuspath.app.util.ReminderScheduler.all(context)
                        newTitle.value = ""
                        showAddDialog.value = false
                    }
                }) {
                    Text("Ekle")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog.value = false }) {
                    Text("İptal")
                }
            }
        )
    }
}

@Composable
fun DeleteAccountSection(vm: TaskViewModel) {
    val context = LocalContext.current
    var showDeleteAccount by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showDeleteAccount = true },
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentRed)
    ) {
        Text(
            com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Hesabımı Sil", "Delete My Account", "Eliminar mi cuenta"),
            color = AccentRed,
            fontWeight = FontWeight.Bold
        )
    }

    if (showDeleteAccount) {
        var deletePassword by remember { mutableStateOf("") }
        var deleteError by remember { mutableStateOf("") }
        var deleteLoading by remember { mutableStateOf(false) }
        val usesPassword = vm.accountUsesPassword()
        AlertDialog(
            onDismissRequest = { if (!deleteLoading) showDeleteAccount = false },
            title = {
                Text(
                    com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Hesabı Sil", "Delete Account", "Eliminar cuenta"),
                    color = AccentRed
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        com.focuspath.app.util.AppLanguage.pick(
                            vm.languageCode.value,
                            "Hesabın ve buluttaki tüm verilerin (görevler, arkadaşlar, liderlik tablosu kaydı) kalıcı olarak silinecek. Bu işlem geri alınamaz.",
                            "Your account and all cloud data (tasks, friends, leaderboard entry) will be permanently deleted. This cannot be undone.",
                            "Tu cuenta y todos los datos en la nube (tareas, amigos, clasificación) se eliminarán permanentemente. Esta acción no se puede deshacer."
                        ),
                        fontSize = 12.sp
                    )
                    if (usesPassword) {
                        OutlinedTextField(
                            value = deletePassword,
                            onValueChange = { deletePassword = it },
                            label = { Text(com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Şifre", "Password", "Contraseña")) },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            singleLine = true
                        )
                    }
                    if (deleteError.isNotEmpty()) {
                        Text(deleteError, color = AccentRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        deleteLoading = true
                        deleteError = ""
                        vm.deleteAccount(
                            deletePassword.takeIf { it.isNotBlank() },
                            onSuccess = {
                                deleteLoading = false
                                showDeleteAccount = false
                                Toast.makeText(
                                    context,
                                    com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Hesabın silindi.", "Your account was deleted.", "Tu cuenta fue eliminada."),
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            onError = { deleteError = it; deleteLoading = false }
                        )
                    },
                    enabled = !deleteLoading && (!usesPassword || deletePassword.isNotBlank()),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                ) {
                    if (deleteLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text(
                            com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Kalıcı Olarak Sil", "Delete Permanently", "Eliminar permanentemente"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccount = false }, enabled = !deleteLoading) {
                    Text(com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Vazgeç", "Cancel", "Cancelar"))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}
