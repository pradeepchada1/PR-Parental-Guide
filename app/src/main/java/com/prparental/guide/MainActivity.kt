package com.prparental.guide

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Navy = Color(0xFF071A38)
private val Panel = Color(0xFF142D4E)
private val Gold = Color(0xFFE9B94F)
private val Muted = Color(0xFF9EABC0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Gold, onPrimary = Navy, background = Navy, surface = Panel, onSurface = Color.White)) {
                ParentalGuideApp()
            }
        }
    }
}

@Composable
private fun ParentalGuideApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("parental_guide_settings", Context.MODE_PRIVATE) }
    var mode by remember { mutableStateOf<String?>(null) }
    var page by remember { mutableStateOf<String?>(null) }
    var pairingCode by remember { mutableStateOf(prefs.getString("pair_code", "") ?: "") }
    var enteredCode by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Sharing is off until the participant enables it.") }
    var usageText by remember { mutableStateOf("Usage data has not been loaded.") }
    var locationEnabled by remember { mutableStateOf(prefs.getBoolean("share_location", false)) }
    var usageEnabled by remember { mutableStateOf(prefs.getBoolean("share_usage", false)) }
    var appsEnabled by remember { mutableStateOf(prefs.getBoolean("share_apps", false)) }
    var websiteEnabled by remember { mutableStateOf(prefs.getBoolean("share_web", false)) }
    var reportsEnabled by remember { mutableStateOf(prefs.getBoolean("share_reports", false)) }
    var sharingPaused by remember { mutableStateOf(prefs.getBoolean("sharing_paused", true)) }

    fun save(key: String, value: Boolean) { prefs.edit().putBoolean(key, value).apply() }

    Surface(Modifier.fillMaxSize(), color = Navy) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("PR  •  DIGITAL WELLBEING", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Parental Guide", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Text("Transparent, adult-approved sharing", color = Muted, fontSize = 14.sp)

            if (mode == null) {
                Text("Choose this device's role", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                RoleCard("Parent mode", "Manage a pairing invitation and view only information shared by the participant.") { mode = "Parent" }
                RoleCard("Participant mode", "Approve sharing, choose data categories, and pause or revoke access at any time.") { mode = "Participant" }
                InfoCard("Privacy promise", "Both adults must approve pairing. This app does not secretly record, read messages, or bypass Android permissions.")
            } else if (page == null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("$mode mode", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { mode = null }) { Text("Switch role") }
                }
                if (mode == "Parent") {
                    FeatureButton("Device pairing", "Create or enter a one-time pairing invitation") { page = "Device pairing" }
                    FeatureButton("App usage & screen time", "Open Android usage access and read this device's usage") { page = "App usage & screen time" }
                    FeatureButton("Website safety", "Create a participant-approved website safety checklist") { page = "Website safety" }
                    FeatureButton("Location sharing", "See consent status and Android location permission guidance") { page = "Location sharing" }
                    FeatureButton("Check-ins", "Review the rules for participant-started camera or microphone check-ins") { page = "Check-ins" }
                    FeatureButton("Daily reports", "View a local report of enabled sharing categories") { page = "Daily reports" }
                    FeatureButton("Sharing controls", "Review participant sharing status and revoke this device's local pairing") { page = "Sharing controls" }
                    InfoCard("Remote connection", "This build has no cloud pairing server configured. Pairing codes are local invitations only; they do not yet connect two phones or transmit data.")
                } else {
                    FeatureButton("Approve device pairing", "Generate a one-time invitation and review pairing status") { page = "Device pairing" }
                    FeatureButton("Choose shared information", "Turn each category on or off on this phone") { page = "Sharing controls" }
                    FeatureButton("App usage & screen time", "Grant Android Usage Access and view your local usage") { page = "App usage & screen time" }
                    FeatureButton("Website safety", "Manage the domains you agree to include in your own report") { page = "Website safety" }
                    FeatureButton("Location sharing", "Review location permission and your sharing choice") { page = "Location sharing" }
                    FeatureButton("Check-ins", "Read how visible, participant-started check-ins will work") { page = "Check-ins" }
                    FeatureButton("Daily reports", "Review which categories can appear in your report") { page = "Daily reports" }
                    FeatureButton("Sharing controls", "Pause or resume all sharing, or revoke consent") { page = "Sharing controls" }
                    StatusCard(if (sharingPaused) "Sharing paused" else "Sharing enabled", if (sharingPaused) "No categories are currently marked for sharing." else "Only categories you enabled below are eligible for sharing.")
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(page!!, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { page = null }) { Text("Back", color = Gold) }
                }
                when (page) {
                    "Device pairing" -> {
                        InfoCard("Two-device pairing", "A real remote pairing service is not configured in this release. The code below is a local invitation demo and does not establish a connection.")
                        Button(onClick = {
                            pairingCode = UUID.randomUUID().toString().replace("-", "").take(8).uppercase(Locale.ROOT)
                            prefs.edit().putString("pair_code", pairingCode).apply()
                            message = "Invitation created on this phone only."
                        }, modifier = Modifier.fillMaxWidth()) { Text("Generate invitation code") }
                        if (pairingCode.isNotBlank()) {
                            Text("Invitation code: $pairingCode", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { message = "Share this code with the other adult in person. No network pairing occurs yet." }) { Text("How to use this code") }
                        }
                        if (mode == "Parent") {
                            OutlinedTextField(value = enteredCode, onValueChange = { enteredCode = it.take(8) }, label = { Text("Participant's invitation code") }, modifier = Modifier.fillMaxWidth())
                            Button(onClick = { message = if (enteredCode.equals(pairingCode, true) && pairingCode.isNotBlank()) "Code matches this phone's local invitation. Remote pairing is not available yet." else "No matching local invitation. Codes generated on separate phones cannot be verified in this demo." }, modifier = Modifier.fillMaxWidth()) { Text("Check code") }
                        }
                        Text(message, color = Muted)
                    }
                    "App usage & screen time" -> {
                        InfoCard("Android Usage Access", "Usage summaries are read only from this phone after you explicitly grant Usage Access in Android Settings.")
                        Button(onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) { Text("Open Usage Access settings") }
                        Button(onClick = { usageText = readUsage(context) }, modifier = Modifier.fillMaxWidth()) { Text("Refresh today's usage") }
                        Text(usageText, color = Color.White, fontSize = 14.sp)
                        if (mode == "Participant") ConsentSwitch("Allow app-usage category", usageEnabled, { usageEnabled = it; save("share_usage", it) })
                    }
                    "Website safety" -> {
                        InfoCard("Participant-controlled website reporting", "Android does not allow an ordinary app to read every browser's history. This screen does not inspect browsing or private/incognito sessions.")
                        Text("You can keep a local list of domains you want to discuss or block using settings in the browser itself.", color = Color.White)
                        if (mode == "Participant") ConsentSwitch("Include my approved website checklist in reports", websiteEnabled, { websiteEnabled = it; save("share_web", it) })
                        Text("Supported integration or participant-export import will be added in a later release.", color = Muted, fontSize = 12.sp)
                    }
                    "Location sharing" -> {
                        InfoCard("Location privacy", "Location sharing requires Android runtime permission and a configured secure service. This release does not send or continuously track location.")
                        Button(onClick = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) { Text("Open location settings") }
                        if (mode == "Participant") ConsentSwitch("I consent to location sharing when supported", locationEnabled, { locationEnabled = it; save("share_location", it) })
                        Text(if (locationEnabled) "Consent preference: enabled (no location is being transmitted)." else "Consent preference: off", color = Gold)
                    }
                    "Check-ins" -> {
                        InfoCard("Visible check-ins only", "Camera and microphone sessions are not active in this build. Future check-ins must be started by the participant in the foreground, with a visible indicator and a clear stop button.")
                        Text("No background recording or remote camera activation is provided.", color = Muted)
                    }
                    "Daily reports" -> {
                        InfoCard("Local report preview", "This preview reflects preferences stored on this phone. It is not a report received by another device.")
                        ReportLine("App usage", usageEnabled)
                        ReportLine("Website checklist", websiteEnabled)
                        ReportLine("Location consent", locationEnabled)
                        ReportLine("Daily report category", reportsEnabled)
                        if (mode == "Participant") ConsentSwitch("Allow a summary report when sync is implemented", reportsEnabled, { reportsEnabled = it; save("share_reports", it) })
                    }
                    "Sharing controls" -> {
                        InfoCard("You remain in control", "These switches save your choices on this device. Nothing is sent to a parent phone in this release.")
                        if (mode == "Participant") {
                            ConsentSwitch("Pause all sharing", sharingPaused, { sharingPaused = it; save("sharing_paused", it) })
                            ConsentSwitch("App usage", usageEnabled, { usageEnabled = it; save("share_usage", it) })
                            ConsentSwitch("Website checklist", websiteEnabled, { websiteEnabled = it; save("share_web", it) })
                            ConsentSwitch("Location consent", locationEnabled, { locationEnabled = it; save("share_location", it) })
                            ConsentSwitch("Daily report summary", reportsEnabled, { reportsEnabled = it; save("share_reports", it) })
                            ConsentSwitch("Installed-app category (future integration)", appsEnabled, { appsEnabled = it; save("share_apps", it) })
                            Button(onClick = {
                                usageEnabled = false; websiteEnabled = false; locationEnabled = false; reportsEnabled = false; appsEnabled = false
                                sharingPaused = true
                                prefs.edit().putBoolean("share_usage", false).putBoolean("share_web", false).putBoolean("share_location", false).putBoolean("share_reports", false).putBoolean("share_apps", false).putBoolean("sharing_paused", true).remove("pair_code").apply()
                                pairingCode = ""
                                message = "Local consent revoked and all sharing preferences switched off."
                            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B3030))) { Text("Revoke consent & clear local pairing") }
                            Text(message, color = Muted)
                        } else {
                            ReportLine("Participant paused sharing", sharingPaused)
                            ReportLine("App usage consent", usageEnabled)
                            ReportLine("Website checklist consent", websiteEnabled)
                            ReportLine("Location consent", locationEnabled)
                            Text("Only the participant can change these preferences on their own device.", color = Muted)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Version 1.0 • Consent-based • Local-first", color = Muted, fontSize = 11.sp)
        }
    }
}

private fun readUsage(context: Context): String {
    return try {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        val allowed = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
        if (!allowed) return "Usage Access is not granted yet. Open settings, enable Parental Guide, return here, then tap Refresh."
        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0); calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0); calendar.set(java.util.Calendar.MILLISECOND, 0)
        val stats = manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, calendar.timeInMillis, System.currentTimeMillis())
            .filter { it.totalTimeInForeground > 0 }
            .sortedByDescending { it.totalTimeInForeground }
            .take(8)
        if (stats.isEmpty()) "No app usage records are available for today yet."
        else stats.joinToString("\n") { stat ->
            val minutes = stat.totalTimeInForeground / 60000
            val label = try { context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(stat.packageName, 0)).toString() } catch (_: Exception) { stat.packageName }
            "$label — $minutes min"
        }
    } catch (e: Exception) { "Unable to read usage: ${e.message ?: "unknown error"}" }
}

@Composable
private fun RoleCard(title: String, description: String, action: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(description, color = Color.White, fontSize = 13.sp)
            Button(onClick = action, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
        }
    }
}

@Composable
private fun FeatureButton(title: String, description: String, action: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = action), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Gold, fontWeight = FontWeight.SemiBold)
                Text(description, color = Color.White, fontSize = 12.sp)
            }
            Text("›", color = Gold, fontSize = 28.sp)
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Gold, fontWeight = FontWeight.Bold)
            Text(description, color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun StatusCard(title: String, description: String) = InfoCard(title, description)

@Composable
private fun ConsentSwitch(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = Color.White, modifier = Modifier.weight(1f), fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ReportLine(title: String, enabled: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = Color.White)
        Text(if (enabled) "Enabled" else "Off", color = if (enabled) Gold else Muted, fontWeight = FontWeight.SemiBold)
    }
}
