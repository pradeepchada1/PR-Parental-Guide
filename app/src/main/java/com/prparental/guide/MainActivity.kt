package com.prparental.guide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF071A38)
private val Gold = Color(0xFFE9B94F)
private val Muted = Color(0xFF9EABC0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Gold, onPrimary = Navy, background = Navy, surface = Color(0xFF102747), onSurface = Color.White)) {
                ParentalGuideApp()
            }
        }
    }
}

@Composable
private fun ParentalGuideApp() {
    var selectedMode by rememberSaveable { mutableStateOf<String?>(null) }
    var showConsentInfo by rememberSaveable { mutableStateOf(false) }
    Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
        Column(modifier = Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Spacer(Modifier.height(14.dp))
            Text("PR", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Parental Guide", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("A safer, more transparent digital-wellbeing partnership.", color = Muted, fontSize = 15.sp)
            if (selectedMode == null) {
                Text("Choose this device's role", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                RoleCard("Parent mode", "View information that a paired participant has chosen to share.") { selectedMode = "Parent" }
                RoleCard("Participant mode", "Choose what to share, approve pairing, and control or stop sharing.") { selectedMode = "Participant" }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF142D4E)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Privacy comes first", color = Gold, fontWeight = FontWeight.Bold)
                        Text("Both adults must approve pairing. Sharing is visible and can be paused or revoked at any time.", color = Color.White)
                        OutlinedButton(onClick = { showConsentInfo = !showConsentInfo }) { Text(if (showConsentInfo) "Hide details" else "How consent works") }
                        if (showConsentInfo) Text("No hidden monitoring, secret recording, message capture, or permission bypass. Camera and microphone check-ins require an explicit, visible session.", color = Muted, fontSize = 13.sp)
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(selectedMode + " dashboard", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { selectedMode = null }) { Text("Switch") }
                }
                FeatureCard("Device pairing", "Pairing with a QR code and approval on both devices.")
                FeatureCard("App usage & screen time", "Participant-authorized usage summaries.")
                FeatureCard("Website safety", "Supported browser integrations and participant-approved reports.")
                FeatureCard("Location sharing", "Only while the participant has enabled location sharing.")
                FeatureCard("Check-ins", "Visible camera or microphone sessions accepted by the participant.")
                FeatureCard("Daily reports", "A summary of the categories selected for sharing.")
                FeatureCard("Sharing controls", "Review permissions, pause sharing, or revoke access.")
                Text("Setup screens and integrations are being added in staged releases.", color = Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("Version 1.0 • Consent-based • Local-first foundation", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun RoleCard(title: String, description: String, action: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF142D4E)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(description, color = Color.White, fontSize = 13.sp)
            Button(onClick = action, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
        }
    }
}

@Composable
private fun FeatureCard(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF142D4E)), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(horizontal = 15.dp, vertical = 12.dp)) {
            Text(title, color = Gold, fontWeight = FontWeight.SemiBold)
            Text(description, color = Color.White, fontSize = 12.sp)
        }
    }
}
