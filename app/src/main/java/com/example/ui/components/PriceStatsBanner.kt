package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalTankColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PriceStatsBanner(
    cheapestPrice: Double?,
    averagePrice: Double?,
    highestPrice: Double?,
    maxSavings50L: Double?,
    stationCount: Int,
    modifier: Modifier = Modifier
) {
    if (cheapestPrice == null) return
    val tankColors = LocalTankColors.current

    val cheapestStr = String.format(Locale.GERMANY, "%.3f €", cheapestPrice)
    val avgStr = averagePrice?.let { String.format(Locale.GERMANY, "%.3f €", it) } ?: "—"
    val highStr = highestPrice?.let { String.format(Locale.GERMANY, "%.3f €", it) } ?: "—"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (tankColors.isHighContrast) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                } else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.semantics(mergeDescendants = true) { heading() }
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = tankColors.priceCheapest,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Preisvergleich ($stationCount Tankstellen)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (maxSavings50L != null && maxSavings50L > 0.0) {
                    val savingsText = String.format(Locale.GERMANY, "bis zu %.2f € sparen (50L)", maxSavings50L)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = tankColors.savingsBg
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Bei 50 Litern bis zu ${String.format(Locale.GERMANY, "%.2f", maxSavings50L)} Euro sparen"
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Savings,
                                contentDescription = null,
                                tint = tankColors.savingsText,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = savingsText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tankColors.savingsText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(
                    label = "Günstigste",
                    value = cheapestStr,
                    spokenValue = String.format(Locale.GERMANY, "Günstigster Preis: %.3f Euro", cheapestPrice),
                    color = tankColors.priceCheapest,
                    isHighlight = true,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                )

                StatItem(
                    label = "Durchschnitt",
                    value = avgStr,
                    spokenValue = averagePrice?.let {
                        String.format(Locale.GERMANY, "Durchschnittspreis: %.3f Euro", it)
                    } ?: "Durchschnittspreis nicht verfügbar",
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                )

                StatItem(
                    label = "Teuerste",
                    value = highStr,
                    spokenValue = highestPrice?.let {
                        String.format(Locale.GERMANY, "Teuerster Preis: %.3f Euro", it)
                    } ?: "Teuerster Preis nicht verfügbar",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    spokenValue: String,
    color: Color,
    isHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = spokenValue
        }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isHighlight) FontWeight.Black else FontWeight.Bold,
            color = color,
            fontSize = if (isHighlight) 16.sp else 14.sp
        )
    }
}
