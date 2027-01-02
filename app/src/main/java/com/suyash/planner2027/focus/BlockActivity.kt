package com.suyash.planner2027.focus

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.suyash.planner2027.ui.theme.Planner2027Theme

/** Full-screen cover shown when a watched app is over its limit. Back goes home, never to the blocked app. */
class BlockActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reason = intent.getStringExtra(EXTRA_REASON) ?: "Daily limit reached"
        val appLabel = runCatching {
            val pkg = intent.getStringExtra(EXTRA_PKG) ?: return@runCatching null
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
        }.getOrNull()

        onBackPressedDispatcher.addCallback(this) { goHome() }

        setContent {
            Planner2027Theme(themeMode = 2) { // always the dark, calm variant
                BlockScreen(appLabel, reason, onBack = { goHome() })
            }
        }
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    companion object {
        const val EXTRA_PKG = "pkg"
        const val EXTRA_REASON = "reason"
    }
}

@Composable
private fun BlockScreen(appLabel: String?, reason: String, onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(reason,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary)
            Spacer(Modifier.height(12.dp))
            Text(appLabel ?: "This app",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Text("You're out of time here for today. Back to your 2027 goals \u2014 the habit is the goal.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))
            Button(onClick = onBack) { Text("Back to what matters") }
        }
    }
}
