package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FuelType
import com.example.data.model.Station
import com.example.ui.theme.LocalTankColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StationCard(
    station: Station,
    selectedFuel: FuelType,
    isCheapest: Boolean,
    onToggleFavorite: (Station) -> Unit,
    onSelectStation: (Station) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tankColors = LocalTankColors.current
    val currentPrice = station.getPriceFor(selectedFuel)
    val stationDisplayName = station.brand.ifBlank { station.name }

    val targetBorderColor = when {
        isCheapest -> tankColors.priceCheapest
        tankColors.isHighContrast -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    }

    val cardBorderColor by if (tankColors.reduceMotion) {
        androidx.compose.runtime.remember(targetBorderColor) { androidx.compose.runtime.mutableStateOf(targetBorderColor) }
    } else {
        animateColorAsState(targetValue = targetBorderColor, label = "cardBorderColor")
    }

    val spokenStatus = if (station.isOpen) "Geöffnet" else "Geschlossen"
    val spokenPrice = when {
        !station.isOpen -> "Geschlossen"
        currentPrice != null && currentPrice > 0.0 -> String.format(Locale.GERMANY, "%s: %.3f Euro", selectedFuel.displayName, currentPrice)
        else -> "${selectedFuel.displayName}: Preis nicht verfügbar"
    }
    val spokenCheapest = if (isCheapest && currentPrice != null && currentPrice > 0.0) "Bester Preis. " else ""
    val cardSummaryDescription = "$stationDisplayName, ${station.name}, ${station.fullAddress}. " +
        "$spokenStatus. Entfernung ${String.format(Locale.GERMANY, "%.1f", station.dist)} Kilometer. " +
        "$spokenCheapest$spokenPrice."

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("station_card_${station.id}")
            .border(
                width = if (isCheapest || tankColors.isHighContrast) 2.dp else 0.75.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                role = Role.Button,
                onClickLabel = "Details und 30-Tage-Verlauf für $stationDisplayName öffnen"
            ) { onSelectStation(station) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCheapest) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Brand badge, Name, Cheapest Tag, Favorite
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .semantics(mergeDescendants = true) {
                            contentDescription = cardSummaryDescription
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandBadge(brand = station.brand)

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        FlowRow(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stationDisplayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (isCheapest && currentPrice != null && currentPrice > 0.0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = tankColors.priceCheapest.copy(alpha = 0.14f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, tankColors.priceCheapest)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = tankColors.priceCheapest,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "Bester Preis",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tankColors.priceCheapest,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = station.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Favorite button (minimum 48x48dp guaranteed by IconButton)
                IconButton(
                    onClick = { onToggleFavorite(station) },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics {
                            stateDescription = if (station.isFavorite) "Als Favorit gespeichert" else "Kein Favorit"
                            contentDescription = if (station.isFavorite) {
                                "$stationDisplayName aus Favoriten entfernen"
                            } else {
                                "$stationDisplayName zu Favoriten hinzufügen"
                            }
                        }
                        .testTag("fav_btn_${station.id}")
                ) {
                    Icon(
                        imageVector = if (station.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (station.isFavorite) tankColors.statusClosed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Middle section: Address + Status + Price highlight
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = station.fullAddress,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusIndicator(isOpen = station.isOpen)

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = String.format(Locale.GERMANY, "Entfernung %.1f Kilometer", station.dist)
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = String.format(Locale.GERMANY, "%.1f km", station.dist),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                PriceTag(
                    price = currentPrice,
                    isOpen = station.isOpen,
                    fuelName = selectedFuel.shortName
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Other fuel prices breakdown bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (tankColors.isHighContrast) 1f else 0.55f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniPriceBadge("Diesel", station.diesel, tankColors.fuelDiesel, selectedFuel == FuelType.DIESEL, Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                )
                MiniPriceBadge("Super E5", station.e5, tankColors.fuelE5, selectedFuel == FuelType.E5, Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                )
                MiniPriceBadge("Super E10", station.e10, tankColors.fuelE10, selectedFuel == FuelType.E10, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Actions: Navigation, Details & 30T-Historie, Share (48dp touch targets & clear labels)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { launchNavigation(context, station) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 104.dp, minHeight = 48.dp)
                        .semantics {
                            contentDescription = "Route zu $stationDisplayName in Karten-App starten"
                        }
                        .testTag("nav_btn_${station.id}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Route", style = MaterialTheme.typography.labelLarge)
                }

                FilledTonalButton(
                    onClick = { onSelectStation(station) },
                    modifier = Modifier
                        .weight(1.2f)
                        .defaultMinSize(minWidth = 128.dp, minHeight = 48.dp)
                        .semantics {
                            contentDescription = "30-Tage-Preishistorie und Details für $stationDisplayName öffnen"
                        }
                        .testTag("history_btn_${station.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("30T-Historie", style = MaterialTheme.typography.labelMedium)
                }

                FilledTonalIconButton(
                    onClick = { shareStation(context, station, selectedFuel) },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics {
                            contentDescription = "Preise von $stationDisplayName teilen"
                        }
                        .testTag("share_btn_${station.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PriceTag(
    price: Double?,
    isOpen: Boolean,
    fuelName: String,
    modifier: Modifier = Modifier
) {
    val tankColors = LocalTankColors.current
    val spokenText = when {
        !isOpen -> "$fuelName: Geschlossen"
        price == null || price <= 0.0 -> "$fuelName: Keine Angabe"
        else -> String.format(Locale.GERMANY, "%s: %.3f Euro pro Liter", fuelName, price)
    }

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = spokenText
        },
        shape = RoundedCornerShape(12.dp),
        color = if (isOpen && price != null && price > 0.0) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = fuelName,
                style = MaterialTheme.typography.labelSmall,
                color = if (isOpen && price != null && price > 0.0) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = FontWeight.SemiBold
            )

            if (!isOpen) {
                Text(
                    text = "Geschlossen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tankColors.statusClosed,
                    fontWeight = FontWeight.Bold
                )
            } else if (price == null || price <= 0.0) {
                Text(
                    text = "k.A.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            } else {
                val fullFormatted = String.format(Locale.US, "%.3f", price)
                val basePart = fullFormatted.substring(0, fullFormatted.length - 1)
                val lastDigit = fullFormatted.last().toString()

                val annotatedPrice = buildAnnotatedString {
                    append(basePart.replace('.', ','))
                    withStyle(
                        SpanStyle(
                            fontSize = 13.sp,
                            baselineShift = BaselineShift.Superscript,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(lastDigit)
                    }
                    append(" €")
                }

                Text(
                    text = annotatedPrice,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
            }
        }
    }
}

@Composable
fun MiniPriceBadge(
    label: String,
    price: Double?,
    accentColor: Color,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val spoken = if (price != null && price > 0.0) {
        String.format(Locale.GERMANY, "%s: %.3f Euro", label, price)
    } else {
        "$label: nicht verfügbar"
    }

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = spoken
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp
        )
        Text(
            text = if (price != null && price > 0.0) {
                val full = String.format(Locale.US, "%.3f", price)
                val base = full.substring(0, full.length - 1).replace('.', ',')
                val ninth = full.last()
                "$base$ninth €"
            } else {
                "—"
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
            fontSize = 12.sp
        )
    }
}

@Composable
fun BrandBadge(brand: String) {
    val upper = brand.uppercase()
    val (bg, fg) = when {
        upper.contains("ARAL") -> Pair(Color(0xFF003399), Color.White)
        upper.contains("SHELL") -> Pair(Color(0xFFFFD100), Color(0xFF1E293B))
        upper.contains("JET") -> Pair(Color(0xFFFFEE00), Color(0xFF003087))
        upper.contains("TOTAL") -> Pair(Color(0xFFB91C1C), Color.White)
        upper.contains("ESSO") -> Pair(Color(0xFFB91C1C), Color.White)
        upper.contains("HEM") -> Pair(Color(0xFF005A9C), Color.White)
        upper.contains("AVIA") -> Pair(Color(0xFFB91C1C), Color.White)
        upper.contains("STAR") -> Pair(Color(0xFFB91C1C), Color.White)
        upper.contains("AGIP") || upper.contains("ENI") -> Pair(Color(0xFFFFDD00), Color.Black)
        else -> Pair(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
    }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clearAndSetSemantics {}, // Decorative initials already spoken via station brand text
        contentAlignment = Alignment.Center
    ) {
        val initials = brand.take(2).uppercase().ifBlank { "TS" }
        Text(
            text = initials,
            color = fg,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp
        )
    }
}

@Composable
fun StatusIndicator(isOpen: Boolean) {
    val tankColors = LocalTankColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(if (isOpen) tankColors.statusOpen else tankColors.statusClosed, shape = CircleShape)
        )
        Text(
            text = if (isOpen) "Geöffnet" else "Geschlossen",
            style = MaterialTheme.typography.labelSmall,
            color = if (isOpen) tankColors.statusOpen else tankColors.statusClosed,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun hasValidCoordinates(lat: Double, lng: Double): Boolean {
    return lat.isFinite() && lng.isFinite() &&
        (lat != 0.0 || lng != 0.0) &&
        lat in -90.0..90.0 && lng in -180.0..180.0
}

private fun launchNavigation(context: Context, station: Station) {
    val encodedAddress = Uri.encode("${station.name}, ${station.fullAddress}")
    val geoUri = if (hasValidCoordinates(station.lat, station.lng)) {
        Uri.parse("geo:${station.lat},${station.lng}?q=${station.lat},${station.lng}($encodedAddress)")
    } else {
        Uri.parse("geo:0,0?q=$encodedAddress")
    }

    val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    val chooser = Intent.createChooser(intent, "Navigations-App auswählen").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        context.startActivity(chooser)
    } catch (_: Exception) {
        val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode("${station.name}, ${station.fullAddress}"))
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (_: ActivityNotFoundException) {
            // No maps or browser app installed
        }
    }
}

private fun shareStation(context: Context, station: Station, fuel: FuelType) {
    val priceStr = station.getPriceFor(fuel)?.let { String.format(Locale.GERMANY, "%.3f €", it) } ?: "k.A."
    val text = """
        Gefunden mit TankFinder:
        ${station.brand} Tankstelle
        ${station.fullAddress}
        Aktueller Preis für ${fuel.displayName}: $priceStr
        Entfernung: ${String.format(Locale.GERMANY, "%.1f km", station.dist)}
    """.trimIndent()

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    try {
        context.startActivity(Intent.createChooser(sendIntent, "Tankstelle teilen").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    } catch (_: ActivityNotFoundException) {
        // Ignore if no share handler is available
    }
}
