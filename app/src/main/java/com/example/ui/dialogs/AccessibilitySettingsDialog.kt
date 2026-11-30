package com.example.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccessibilitySettings

@Composable
fun AccessibilitySettingsDialog(
    settings: AccessibilitySettings,
    onUpdateSettings: (AccessibilitySettings) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(
                    imageVector = Icons.Default.AccessibilityNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Barrierefreiheit",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Passe TankFinder für bessere Lesbarkeit, Screenreader (TalkBack) und ruhige Darstellung an.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AccessibilityToggleRow(
                    icon = Icons.Default.Contrast,
                    title = "Hoher Kontrast (WCAG AAA)",
                    description = "Maximale Farbkontraste und klare Rahmen um Karten und Tasten",
                    checked = settings.highContrast,
                    onCheckedChange = { onUpdateSettings(settings.copy(highContrast = it)) },
                    testTag = "a11y_high_contrast_switch"
                )

                AccessibilityToggleRow(
                    icon = Icons.Default.FormatSize,
                    title = "Große Schrift (+25 %)",
                    description = "Vergrößert Texte zusätzlich zur Android-Systemschrift",
                    checked = settings.largeText,
                    onCheckedChange = { onUpdateSettings(settings.copy(largeText = it)) },
                    testTag = "a11y_large_text_switch"
                )

                AccessibilityToggleRow(
                    icon = Icons.Default.SlowMotionVideo,
                    title = "Bewegungen reduzieren",
                    description = "Deaktiviert Farbwechsel-Animationen und Übergänge",
                    checked = settings.reduceMotion,
                    onCheckedChange = { onUpdateSettings(settings.copy(reduceMotion = it)) },
                    testTag = "a11y_reduce_motion_switch"
                )

                AccessibilityToggleRow(
                    icon = Icons.Default.TableChart,
                    title = "Tabellen bei Diagrammen",
                    description = "Zeigt 30-Tage- und 12-Monats-Werte direkt als zugängliche Tabelle",
                    checked = settings.showDataTables,
                    onCheckedChange = { onUpdateSettings(settings.copy(showDataTables = it)) },
                    testTag = "a11y_tables_switch"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "TalkBack & Tastatur-Unterstützung aktiv",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Alle Schaltflächen haben mindestens 48 dp Größe, klare Vorlesetexte für Preise (z. B. 1,989 Euro) und Schritt-Tasten für Diagramme.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onUpdateSettings(AccessibilitySettings()) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("a11y_reset_btn")
            ) {
                Text("Zurücksetzen")
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("a11y_close_btn")
            ) {
                Text("Fertig")
            }
        }
    )
}

@Composable
private fun AccessibilityToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null // Handled by parent toggleable row for clean single TalkBack focus
            )
        }
    }
}
