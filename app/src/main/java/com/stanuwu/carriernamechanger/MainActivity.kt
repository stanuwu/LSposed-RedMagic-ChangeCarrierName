package com.stanuwu.carriernamechanger

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import com.stanuwu.carriernamechanger.ui.theme.CarrierNameChangerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarrierNameChangerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(context = this)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(context: Context) {
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }
    var carrierText by remember { mutableStateOf(prefs.getString("carrier_text", "") ?: "") }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", false)) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Carrier Name Changer",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Replace RedMagic's status-bar carrier label.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (enabled) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (enabled) "Replacement active" else "Replacement off",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (enabled) "Restart System UI after making changes" else "Original carrier text is shown",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            enabled = it
                            prefs.edit { putBoolean("enabled", it) }
                        }
                    )
                }
            }

            OutlinedTextField(
                value = carrierText,
                onValueChange = {
                    carrierText = it
                    prefs.edit { putString("carrier_text", it) }
                },
                enabled = enabled,
                singleLine = true,
                label = { Text("Carrier text") },
                supportingText = { Text("Leave empty to hide the label completely.") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { restartSystemUi(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restart System UI")
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Developed by stanuwu",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, "https://github.com/stanuwu".toUri())
                    )
                }
            )
        }
    }
}

private fun restartSystemUi(context: Context) {
    Thread {
        try {
            val exitCode = ProcessBuilder("su", "-c", "killall com.android.systemui")
                .redirectErrorStream(true)
                .start()
                .waitFor()
            if (exitCode != 0) {
                (context as? ComponentActivity)?.runOnUiThread {
                    Toast.makeText(context, "Root command failed ($exitCode)", Toast.LENGTH_LONG).show()
                }
            }
        } catch (_: Exception) {
            (context as? ComponentActivity)?.runOnUiThread {
                Toast.makeText(context, "Unable to restart System UI", Toast.LENGTH_LONG).show()
            }
        }
    }.start()
}
