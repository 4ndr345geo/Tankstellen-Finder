package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FuelType
import com.example.data.model.StationPriceHistory
import com.example.ui.theme.LocalTankColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PriceHistoryChart(
    history: StationPriceHistory,
    selectedFuel: FuelType,
    onFuelChange: (FuelType) -> Unit,
    modifier: Modifier = Modifier
) {
    val tankColors = LocalTankColors.current
    val points = history.points
    if (points.isEmpty()) return

    var selectedPointIndex by remember(history) { mutableStateOf(points.size - 1) }
    var localShowTable by remember(tankColors.showDataTables) { mutableStateOf(tankColors.showDataTables) }

    val fuelColor = when (selectedFuel) {
        FuelType.DIESEL -> tankColors.fuelDiesel
        FuelType.E5 -> tankColors.fuelE5
        FuelType.E10 -> tankColors.fuelE10
        FuelType.ALL -> MaterialTheme.colorScheme.primary
    }

    val safeIdx = selectedPointIndex.coerceIn(0, points.size - 1)
    val activePoint = points[safeIdx]
    val diff = history.priceDiff30Days
    val isDrop = diff <= 0
    val trendColor = if (isDrop) tankColors.statusOpen else tankColors.statusClosed

    val chartSummary = "30-Tage Preisverlauf für ${selectedFuel.displayName}. " +
        "Tiefstpreis ${String.format(Locale.GERMANY, "%.3f", history.minPrice)} Euro, " +
        "Durchschnitt ${String.format(Locale.GERMANY, "%.3f", history.avgPrice)} Euro, " +
        "Höchstpreis ${String.format(Locale.GERMANY, "%.3f", history.maxPrice)} Euro. " +
        "Trend: ${String.format(Locale.GERMANY, "%+.1f", diff * 100)} Cent."

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (tankColors.isHighContrast) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                } else Modifier
            )
            .testTag("price_history_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Preisentwicklung (30 Tage)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = trendColor.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = String.format(Locale.GERMANY, "30-Tage Trend: %+.1f Cent", diff * 100)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (isDrop) Icons.Default.TrendingDown else Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = trendColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = String.format(Locale.GERMANY, "%+.1f ct", diff * 100),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = trendColor,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Fuel Selector chips with 48dp minimum height
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(FuelType.E5, FuelType.E10, FuelType.DIESEL).forEach { fuel ->
                    val isSelected = selectedFuel == fuel
                    val chipBg = when (fuel) {
                        FuelType.E5 -> tankColors.fuelE5
                        FuelType.E10 -> tankColors.fuelE10
                        FuelType.DIESEL -> tankColors.fuelDiesel
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val chipTextOnSelected = if ((0.299f * chipBg.red + 0.587f * chipBg.green + 0.114f * chipBg.blue) > 0.6f) {
                        Color.Black
                    } else Color.White

                    FilterChip(
                        selected = isSelected,
                        onClick = { onFuelChange(fuel) },
                        label = { Text(fuel.displayName, fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics {
                                stateDescription = if (isSelected) "Ausgewählt" else "Nicht ausgewählt"
                            }
                            .testTag("chart_fuel_${fuel.apiParam}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipBg,
                            selectedLabelColor = chipTextOnSelected
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Active / Hovered Point Details Banner with prev/next step controls (accessible alternative to touch-dragging)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (tankColors.isHighContrast) 1f else 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (safeIdx > 0) selectedPointIndex = safeIdx - 1 },
                        enabled = safeIdx > 0,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("chart_prev_day_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Vorheriger Tag"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .semantics(mergeDescendants = true) {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = "${activePoint.fullDateFormatted}: ${String.format(Locale.GERMANY, "%.3f", activePoint.price)} Euro"
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = activePoint.fullDateFormatted,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (activePoint.dayOffset == 0) "Aktueller Preis" else "Tagesdurchschnitt",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = String.format(Locale.GERMANY, "%.3f €", activePoint.price),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = fuelColor
                        )
                    }

                    IconButton(
                        onClick = { if (safeIdx < points.size - 1) selectedPointIndex = safeIdx + 1 },
                        enabled = safeIdx < points.size - 1,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("chart_next_day_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Nächster Tag"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Canvas Chart with explicit accessibility description
            val minP = history.minPrice - 0.015
            val maxP = history.maxPrice + 0.015
            val rangeP = (maxP - minP).coerceAtLeast(0.04)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .semantics {
                        contentDescription = chartSummary
                    }
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                            val index = ((points.size - 1) * fraction).toInt()
                            selectedPointIndex = index.coerceIn(0, points.size - 1)
                        }
                    }
                    .pointerInput(points) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                            val index = ((points.size - 1) * fraction).toInt()
                            selectedPointIndex = index.coerceIn(0, points.size - 1)
                        }
                    }
                    .testTag("chart_canvas")
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val paddingBottom = 20.dp.toPx()
                    val chartHeight = h - paddingBottom

                    val gridSteps = 3
                    for (step in 0..gridSteps) {
                        val y = (chartHeight / gridSteps) * step
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.28f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    val path = Path()
                    val fillPath = Path()
                    val stepX = w / (points.size - 1).coerceAtLeast(1).toFloat()

                    fun getY(price: Double): Float {
                        val normalized = ((price - minP) / rangeP).coerceIn(0.0, 1.0)
                        return (chartHeight * (1.0 - normalized)).toFloat()
                    }

                    points.forEachIndexed { i, pt ->
                        val x = i * stepX
                        val y = getY(pt.price)

                        if (i == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, chartHeight)
                            fillPath.lineTo(x, y)
                        } else {
                            val prevX = (i - 1) * stepX
                            val prevY = getY(points[i - 1].price)
                            val cx = (prevX + x) / 2f
                            path.cubicTo(cx, prevY, cx, y, x, y)
                            fillPath.cubicTo(cx, prevY, cx, y, x, y)
                        }
                    }

                    fillPath.lineTo(w, chartHeight)
                    fillPath.close()

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(fuelColor.copy(alpha = 0.3f), fuelColor.copy(alpha = 0.02f)),
                            startY = 0f,
                            endY = chartHeight
                        )
                    )

                    drawPath(
                        path = path,
                        color = fuelColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    history.minPricePoint?.let { minPt ->
                        val idx = points.indexOf(minPt)
                        if (idx >= 0) {
                            val x = idx * stepX
                            val y = getY(minPt.price)
                            drawCircle(color = tankColors.statusOpen, radius = 5.dp.toPx(), center = Offset(x, y))
                            drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(x, y))
                        }
                    }

                    history.maxPricePoint?.let { maxPt ->
                        val idx = points.indexOf(maxPt)
                        if (idx >= 0) {
                            val x = idx * stepX
                            val y = getY(maxPt.price)
                            drawCircle(color = tankColors.statusClosed, radius = 5.dp.toPx(), center = Offset(x, y))
                            drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(x, y))
                        }
                    }

                    val activeX = safeIdx * stepX
                    val activeY = getY(points[safeIdx].price)

                    drawLine(
                        color = fuelColor.copy(alpha = 0.85f),
                        start = Offset(activeX, 0f),
                        end = Offset(activeX, chartHeight),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )
                    drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(activeX, activeY))
                    drawCircle(color = fuelColor, radius = 4.dp.toPx(), center = Offset(activeX, activeY))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(points.first().dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (points.size > 9) {
                    Text(points[9].dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (points.size > 19) {
                    Text(points[19].dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(points.last().dateLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryMetric(
                    title = "30T-Tiefstpreis",
                    value = String.format(Locale.GERMANY, "%.3f €", history.minPrice),
                    date = history.minPricePoint?.dateLabel ?: "",
                    color = tankColors.statusOpen,
                    modifier = Modifier.weight(1f)
                )

                SummaryMetric(
                    title = "30T-Durchschnitt",
                    value = String.format(Locale.GERMANY, "%.3f €", history.avgPrice),
                    date = "30 Tage",
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                SummaryMetric(
                    title = "30T-Höchstpreis",
                    value = String.format(Locale.GERMANY, "%.3f €", history.maxPrice),
                    date = history.maxPricePoint?.dateLabel ?: "",
                    color = tankColors.statusClosed,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { localShowTable = !localShowTable },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("toggle_30d_table_btn"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TableChart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (localShowTable) "Wertetabelle ausblenden" else "Alle 30 Tage als Tabelle anzeigen")
            }

            if (localShowTable) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "30-Tage Preisliste (${selectedFuel.displayName})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    points.reversed().forEach { pt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "${pt.fullDateFormatted}: ${String.format(Locale.GERMANY, "%.3f", pt.price)} Euro"
                                },
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = pt.fullDateFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.GERMANY, "%.3f €", pt.price),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetric(
    title: String,
    value: String,
    date: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$title: $value${if (date.isNotBlank()) " am $date" else ""}"
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        if (date.isNotBlank()) {
            Text(
                text = date,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}
