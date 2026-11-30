package com.example.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FederalState
import com.example.data.model.FuelType
import com.example.data.model.HolidayType
import com.example.data.model.MonthlyPriceStat
import com.example.ui.FuelUiState
import com.example.ui.FuelViewModel
import com.example.ui.components.TwelveMonthChart
import com.example.ui.theme.LocalTankColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TwelveMonthStatsTab(
    state: FuelUiState,
    viewModel: FuelViewModel
) {
    val tankColors = LocalTankColors.current
    val history = state.twelveMonthHistory
    var selectedMonthIndex by remember { mutableIntStateOf(11) }
    var showStateDropdown by remember { mutableStateOf(false) }

    if (history == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Lade 12-Monats-Statistik...")
        }
        return
    }

    val selectedMonth = history.monthlyStats.getOrNull(selectedMonthIndex) ?: history.monthlyStats.last()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Controls: Bundesland Picker & Fuel Picker
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (tankColors.isHighContrast) {
                            Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        } else Modifier
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.semantics(mergeDescendants = true) { heading() }) {
                            Text(
                                text = "Standort & Bundesland",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${history.state.fullName} (${history.state.shortCode})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box {
                            OutlinedButton(
                                onClick = { showStateDropdown = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .semantics {
                                        contentDescription = "Bundesland ändern, aktuell ${history.state.fullName}"
                                    }
                                    .testTag("state_picker_btn")
                            ) {
                                Text("Bundesland ändern", style = MaterialTheme.typography.labelMedium)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }

                            DropdownMenu(
                                expanded = showStateDropdown,
                                onDismissRequest = { showStateDropdown = false }
                            ) {
                                FederalState.entries.forEach { fState ->
                                    DropdownMenuItem(
                                        text = { Text("${fState.fullName} (${fState.shortCode})") },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                        onClick = {
                                            viewModel.setStatState(fState)
                                            showStateDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(FuelType.E5, FuelType.E10, FuelType.DIESEL).forEach { fuel ->
                            val isSelected = state.selectedStatFuel == fuel
                            val chipBg = when (fuel) {
                                FuelType.E5 -> tankColors.fuelE5
                                FuelType.E10 -> tankColors.fuelE10
                                FuelType.DIESEL -> tankColors.fuelDiesel
                                else -> MaterialTheme.colorScheme.primary
                            }
                            val chipText = if ((0.299f * chipBg.red + 0.587f * chipBg.green + 0.114f * chipBg.blue) > 0.6f) {
                                Color.Black
                            } else Color.White

                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setStatFuel(fuel) },
                                label = { Text(fuel.displayName, fontSize = 12.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .semantics {
                                        stateDescription = if (isSelected) "Ausgewählt" else "Nicht ausgewählt"
                                    }
                                    .testTag("stat_fuel_${fuel.apiParam}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipBg,
                                    selectedLabelColor = chipText
                                )
                            )
                        }
                    }
                }
            }
        }

        // Vacation Price Effect Highlight Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Ferien-Aufschlag in ${history.state.fullName}: ${String.format(Locale.GERMANY, "%+.1f", history.vacationPricePremiumCt)} Cent pro Liter teurer als in der Nebensaison."
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, tankColors.oilAccent.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(tankColors.oilAccent, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BeachAccess,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ferien-Aufschlag am Standort",
                            style = MaterialTheme.typography.labelSmall,
                            color = tankColors.oilText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.GERMANY, "%+.1f Cent / Liter", history.vacationPricePremiumCt),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = tankColors.oilText
                        )
                        Text(
                            text = "In den Schulferien in ${history.state.shortCode} war Sprit im Schnitt spürbar teurer als in der Nebensaison.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Brent Crude Oil Price & Margin Correlation Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (tankColors.isHighContrast) {
                            Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        } else Modifier
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.semantics(mergeDescendants = true) { heading() }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(tankColors.oilAccent.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OilBarrel,
                                    contentDescription = null,
                                    tint = tankColors.oilText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Brent Rohöl & Preisbildung",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Internationaler Benchmark für Europa",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = tankColors.oilAccent.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "${history.oilCorrelationPercentage}% Korrelation",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tankColors.oilText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Aktuell Brent Rohöl: ${String.format(Locale.GERMANY, "%.1f", history.currentOilPriceUsd)} Dollar pro Barrel"
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (tankColors.isHighContrast) 1f else 0.55f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Aktuell (Brent)", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format(Locale.US, "$%.1f", history.currentOilPriceUsd),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = tankColors.oilText
                                )
                                Text("/ Barrel (159 L)", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "12-Monats-Spanne: ${String.format(Locale.GERMANY, "%.0f", history.minOilPriceUsd)} bis ${String.format(Locale.GERMANY, "%.0f", history.maxOilPriceUsd)} Dollar"
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (tankColors.isHighContrast) 1f else 0.55f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("12M-Spanne", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${String.format(Locale.US, "$%.0f", history.minOilPriceUsd)}–${String.format(Locale.US, "$%.0f", history.maxOilPriceUsd)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Ø ${String.format(Locale.US, "$%.1f", history.avgOilPriceUsd)}/bbl", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        val crudeEurL = history.monthlyStats.lastOrNull()?.brentOilEurPerLiter ?: 0.43
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Rohöl pro Liter: ${String.format(Locale.GERMANY, "%.2f", crudeEurL)} Euro reiner Warenwert"
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (tankColors.isHighContrast) 1f else 0.55f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Rohöl / Liter", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format(Locale.GERMANY, "%.2f €", crudeEurL),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("reiner Warenwert", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Price Composition Bar with full accessible description
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription = "Zusammensetzung des Tankstellenpreises pro Liter: 38 Prozent Rohöl, 50 Prozent Steuern und CO2, 12 Prozent Marge und Logistik."
                        }
                    ) {
                        Text(
                            text = "Zusammensetzung des Tankstellenpreises (~1 Liter)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                        ) {
                            Box(modifier = Modifier.weight(0.38f).fillMaxSize().background(tankColors.oilAccent))
                            Box(modifier = Modifier.weight(0.50f).fillMaxSize().background(tankColors.taxAccent))
                            Box(modifier = Modifier.weight(0.12f).fillMaxSize().background(tankColors.statusOpen))
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("38% Rohöl", fontSize = 11.sp, color = tankColors.oilText, fontWeight = FontWeight.Bold)
                            Text("50% Steuern/CO₂", fontSize = 11.sp, color = tankColors.taxAccent, fontWeight = FontWeight.Bold)
                            Text("12% Marge/Logistik", fontSize = 11.sp, color = tankColors.statusOpen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            TwelveMonthChart(
                history = history,
                selectedMonthIndex = selectedMonthIndex,
                onSelectMonth = { selectedMonthIndex = it }
            )
        }

        item {
            MonthDetailCard(
                stat = selectedMonth,
                state = history.state
            )
        }

        // 12-Month Summary Metrics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Jahrestief: ${history.lowestMonth?.let { String.format(Locale.GERMANY, "%.3f Euro im %s", it.avgPrice, it.monthFullLabel) } ?: "nicht verfügbar"}"
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.TrendingDown, contentDescription = null, tint = tankColors.statusOpen, modifier = Modifier.size(16.dp))
                            Text("Jahrestief", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = history.lowestMonth?.let { String.format(Locale.GERMANY, "%.3f €", it.avgPrice) } ?: "—",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = tankColors.statusOpen
                        )
                        Text(
                            text = history.lowestMonth?.monthShortLabel ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Jahreshöchst: ${history.highestMonth?.let { String.format(Locale.GERMANY, "%.3f Euro im %s", it.avgPrice, it.monthFullLabel) } ?: "nicht verfügbar"}"
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = tankColors.statusClosed, modifier = Modifier.size(16.dp))
                            Text("Jahreshöchst", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = history.highestMonth?.let { String.format(Locale.GERMANY, "%.3f €", it.avgPrice) } ?: "—",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = tankColors.statusClosed
                        )
                        Text(
                            text = history.highestMonth?.monthShortLabel ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "12-Monats-Schnitt: ${String.format(Locale.GERMANY, "%.3f", history.overallAvgPrice)} Euro bei ${history.totalHolidaysInPeriod} Ereignissen"
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("12M-Schnitt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format(Locale.GERMANY, "%.3f €", history.overallAvgPrice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${history.totalHolidaysInPeriod} Ereignisse",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Alle 12 Monate im Detail",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
        }

        items(history.monthlyStats.reversed()) { stat ->
            MonthRowItem(
                stat = stat,
                isSelected = stat == selectedMonth,
                onClick = {
                    val idx = history.monthlyStats.indexOf(stat)
                    if (idx >= 0) selectedMonthIndex = idx
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthDetailCard(
    stat: MonthlyPriceStat,
    state: FederalState
) {
    val tankColors = LocalTankColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (tankColors.isHighContrast) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                } else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.semantics(mergeDescendants = true) { heading() }) {
                    Text(
                        text = stat.monthFullLabel,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (stat.isVacationMonth) "Ferienmonat in ${state.shortCode}" else "Regulärer Monat (Nebensaison)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (stat.isVacationMonth) tankColors.oilText else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Ø ${String.format(Locale.GERMANY, "%.3f €", stat.avgPrice)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Min: ${String.format(Locale.GERMANY, "%.3f €", stat.minPrice)} | Max: ${String.format(Locale.GERMANY, "%.3f €", stat.maxPrice)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tankColors.oilAccent.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                val crudePercent = ((stat.brentOilEurPerLiter / stat.avgPrice) * 100).toInt()
                Row(
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Brent Rohöl Monatsdurchschnitt: ${String.format(Locale.GERMANY, "%.1f", stat.brentOilUsd)} Dollar pro Barrel, entspricht ${String.format(Locale.GERMANY, "%.2f", stat.brentOilEurPerLiter)} Euro pro Liter, $crudePercent Prozent des Spritpreises."
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OilBarrel,
                            contentDescription = null,
                            tint = tankColors.oilText,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Brent Rohöl (Monatsdurchschnitt)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tankColors.oilText
                            )
                            Text(
                                text = "Entspricht ca. ${String.format(Locale.GERMANY, "%.2f €", stat.brentOilEurPerLiter)}/L ($crudePercent% des Spritpreises)",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = String.format(Locale.US, "$%.1f / bbl", stat.brentOilUsd),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = tankColors.oilText
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            if (stat.holidays.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Keine gesetzlichen Feiertage oder Hauptferien in diesem Monat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = "Ferien & Feiertage in ${state.fullName}:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                stat.holidays.forEach { event ->
                    val isVacation = event.type == HolidayType.SCHOOL_VACATION
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isVacation) tankColors.oilAccent.copy(alpha = 0.12f) else tankColors.statusOpen.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .semantics(mergeDescendants = true) {},
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isVacation) Icons.Default.BeachAccess else Icons.Default.Celebration,
                                    contentDescription = null,
                                    tint = if (isVacation) tankColors.oilText else tankColors.statusOpen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text(
                                        text = event.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isVacation) tankColors.oilText else tankColors.statusOpen
                                    )
                                    if (event.isFederalStateSpecific) {
                                        Text(
                                            text = "Regionaler Feiertag in ${state.shortCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Text(
                                text = event.dateDisplay,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthRowItem(
    stat: MonthlyPriceStat,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tankColors = LocalTankColors.current
    val eventsSummary = stat.holidays.joinToString(", ") { it.name }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .border(
                width = if (isSelected || tankColors.isHighContrast) 2.dp else 0.75.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                role = Role.RadioButton,
                onClickLabel = "${stat.monthFullLabel} Details anzeigen",
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {
                selected = isSelected
                stateDescription = if (isSelected) "Ausgewählt" else "Nicht ausgewählt"
                contentDescription = "${stat.monthFullLabel}: Durchschnitt ${String.format(Locale.GERMANY, "%.3f", stat.avgPrice)} Euro, Rohöl ${String.format(Locale.GERMANY, "%.1f", stat.brentOilUsd)} Dollar" +
                    if (eventsSummary.isNotBlank()) ". Ereignisse: $eventsSummary" else ""
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stat.monthFullLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (stat.isVacationMonth) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = tankColors.oilAccent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "Ferien",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = tankColors.oilText,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }

                    val holidaysCount = stat.holidays.count { it.type == HolidayType.PUBLIC_HOLIDAY }
                    if (holidaysCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = tankColors.statusOpen.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "$holidaysCount Feiertag${if (holidaysCount > 1) "e" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = tankColors.statusOpen,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (eventsSummary.isNotBlank()) {
                    Text(
                        text = eventsSummary,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format(Locale.GERMANY, "%.3f €", stat.avgPrice),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(3.dp),
                        color = tankColors.oilAccent.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = String.format(Locale.US, "Öl: $%.1f", stat.brentOilUsd),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = tankColors.oilText,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = "${String.format(Locale.GERMANY, "%.2f", stat.minPrice)}–${String.format(Locale.GERMANY, "%.2f", stat.maxPrice)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
