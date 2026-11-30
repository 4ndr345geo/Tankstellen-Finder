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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TableChart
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
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FuelType
import com.example.data.model.HolidayType
import com.example.data.model.TwelveMonthHistory
import com.example.ui.theme.LocalTankColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TwelveMonthChart(
    history: TwelveMonthHistory,
    selectedMonthIndex: Int,
    onSelectMonth: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tankColors = LocalTankColors.current
    val months = history.monthlyStats
    if (months.isEmpty()) return

    var showOilCurve by remember { mutableStateOf(true) }
    var localShowTable by remember(tankColors.showDataTables) { mutableStateOf(tankColors.showDataTables) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val fuelColor = when (history.fuelType) {
        FuelType.DIESEL -> tankColors.fuelDiesel
        FuelType.E5 -> tankColors.fuelE5
        FuelType.E10 -> tankColors.fuelE10
        FuelType.ALL -> primaryColor
    }
    val oilColor = tankColors.oilText

    val minP = (history.overallMinPrice - 0.02).coerceAtLeast(1.0)
    val maxP = history.overallMaxPrice + 0.02
    val rangeP = (maxP - minP).coerceAtLeast(0.08)

    val minOil = (history.minOilPriceUsd - 3.0).coerceAtLeast(50.0)
    val maxOil = history.maxOilPriceUsd + 3.0
    val rangeOil = (maxOil - minOil).coerceAtLeast(10.0)

    val safeMonthIdx = selectedMonthIndex.coerceIn(0, months.size - 1)
    val activeMonth = months[safeMonthIdx]

    val chartSummary = "12-Monats-Verlauf für ${history.fuelType.displayName} in ${history.state.fullName}. " +
        "Durchschnitt ${String.format(Locale.GERMANY, "%.3f", history.overallAvgPrice)} Euro pro Liter. " +
        "Ausgewählt: ${activeMonth.monthFullLabel}, Spritpreis ${String.format(Locale.GERMANY, "%.3f", activeMonth.avgPrice)} Euro, " +
        "Brent Rohöl ${String.format(Locale.GERMANY, "%.1f", activeMonth.brentOilUsd)} Dollar pro Barrel."

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (tankColors.isHighContrast) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                } else Modifier
            )
            .testTag("twelve_month_chart_card"),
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.semantics(mergeDescendants = true) { heading() }
                ) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "12M: Spritpreis vs. Rohöl",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                FilterChip(
                    selected = showOilCurve,
                    onClick = { showOilCurve = !showOilCurve },
                    label = { Text("Rohöl Brent ($)", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.OilBarrel,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .semantics {
                            stateDescription = if (showOilCurve) "Eingeblendet" else "Ausgeblendet"
                        }
                        .testTag("toggle_oil_curve_chip"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = tankColors.oilAccent.copy(alpha = 0.2f),
                        selectedLabelColor = tankColors.oilText,
                        selectedLeadingIconColor = tankColors.oilText
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Month Detail Banner with Prev / Next month buttons for full keyboard/TalkBack access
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
                        onClick = { if (safeMonthIdx > 0) onSelectMonth(safeMonthIdx - 1) },
                        enabled = safeMonthIdx > 0,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("chart_prev_month_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Vorheriger Monat"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .semantics(mergeDescendants = true) {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = "${activeMonth.monthFullLabel}, " +
                                    "${if (activeMonth.isVacationMonth) "Ferienmonat" else "Nebensaison"}. " +
                                    "Spritpreis ${String.format(Locale.GERMANY, "%.3f", activeMonth.avgPrice)} Euro pro Liter, " +
                                    "Rohöl Brent ${String.format(Locale.GERMANY, "%.1f", activeMonth.brentOilUsd)} Dollar pro Barrel."
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeMonth.monthFullLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (activeMonth.isVacationMonth) "Ferienmonat (${history.state.shortCode})" else "Nebensaison",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeMonth.isVacationMonth) tankColors.oilText else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Sprit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = String.format(Locale.GERMANY, "%.3f €", activeMonth.avgPrice),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = fuelColor
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Brent",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = String.format(Locale.GERMANY, "%.1f $", activeMonth.brentOilUsd),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = oilColor
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { if (safeMonthIdx < months.size - 1) onSelectMonth(safeMonthIdx + 1) },
                        enabled = safeMonthIdx < months.size - 1,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("chart_next_month_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Nächster Monat"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Legend indicators row
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(10.dp, 3.dp).background(fuelColor, RoundedCornerShape(1.dp)))
                    Text("Spritpreis (€/L)", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (showOilCurve) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(10.dp, 3.dp).background(oilColor, RoundedCornerShape(1.dp)))
                        Text("Rohöl Brent ($/bbl)", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = oilColor)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(6.dp).background(tankColors.oilAccent, CircleShape))
                    Text("Ferien", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = tankColors.oilText)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(6.dp).background(tankColors.statusOpen, CircleShape))
                    Text("Feiertag", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, color = tankColors.statusOpen)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Canvas Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .semantics {
                        contentDescription = chartSummary
                    }
                    .pointerInput(months) {
                        detectTapGestures { offset ->
                            val colW = size.width / months.size
                            val idx = (offset.x / colW).toInt().coerceIn(0, months.size - 1)
                            onSelectMonth(idx)
                        }
                    }
                    .pointerInput(months) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val colW = size.width / months.size
                            val idx = (change.position.x / colW).toInt().coerceIn(0, months.size - 1)
                            onSelectMonth(idx)
                        }
                    }
                    .testTag("twelve_month_canvas")
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val colWidth = w / months.size
                    val paddingBottom = 22.dp.toPx()
                    val chartHeight = h - paddingBottom

                    fun getFuelY(price: Double): Float {
                        val norm = ((price - minP) / rangeP).coerceIn(0.0, 1.0)
                        return (chartHeight * (1.0 - norm)).toFloat()
                    }

                    fun getOilY(usd: Double): Float {
                        val norm = ((usd - minOil) / rangeOil).coerceIn(0.0, 1.0)
                        return (chartHeight * (1.0 - norm)).toFloat()
                    }

                    months.forEachIndexed { i, stat ->
                        val colLeft = i * colWidth
                        if (stat.isVacationMonth) {
                            drawRect(
                                color = tankColors.oilAccent.copy(alpha = 0.14f),
                                topLeft = Offset(colLeft + 2.dp.toPx(), 0f),
                                size = Size(colWidth - 4.dp.toPx(), chartHeight)
                            )
                        }

                        if (i == safeMonthIdx) {
                            drawRect(
                                color = primaryColor.copy(alpha = 0.16f),
                                topLeft = Offset(colLeft, 0f),
                                size = Size(colWidth, chartHeight)
                            )
                            drawRect(
                                color = primaryColor,
                                topLeft = Offset(colLeft, chartHeight - 2.dp.toPx()),
                                size = Size(colWidth, 2.dp.toPx())
                            )
                        }
                    }

                    val steps = 3
                    for (s in 0..steps) {
                        val gy = (chartHeight / steps) * s
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.28f),
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                    }

                    months.forEachIndexed { i, stat ->
                        val cx = (i * colWidth) + (colWidth / 2f)
                        val yMin = getFuelY(stat.minPrice)
                        val yMax = getFuelY(stat.maxPrice)
                        drawLine(
                            color = fuelColor.copy(alpha = 0.28f),
                            start = Offset(cx, yMax),
                            end = Offset(cx, yMin),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    if (showOilCurve) {
                        val oilPath = Path()
                        months.forEachIndexed { i, stat ->
                            val cx = (i * colWidth) + (colWidth / 2f)
                            val cy = getOilY(stat.brentOilUsd)
                            if (i == 0) {
                                oilPath.moveTo(cx, cy)
                            } else {
                                val prevX = ((i - 1) * colWidth) + (colWidth / 2f)
                                val prevY = getOilY(months[i - 1].brentOilUsd)
                                val midX = (prevX + cx) / 2f
                                oilPath.cubicTo(midX, prevY, midX, cy, cx, cy)
                            }
                        }

                        drawPath(
                            path = oilPath,
                            color = oilColor,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                            )
                        )

                        months.forEachIndexed { i, stat ->
                            val cx = (i * colWidth) + (colWidth / 2f)
                            val cy = getOilY(stat.brentOilUsd)
                            drawCircle(color = oilColor, radius = 2.5.dp.toPx(), center = Offset(cx, cy))
                        }
                    }

                    val fuelPath = Path()
                    val fillPath = Path()

                    months.forEachIndexed { i, stat ->
                        val cx = (i * colWidth) + (colWidth / 2f)
                        val cy = getFuelY(stat.avgPrice)

                        if (i == 0) {
                            fuelPath.moveTo(cx, cy)
                            fillPath.moveTo(cx, chartHeight)
                            fillPath.lineTo(cx, cy)
                        } else {
                            val prevX = ((i - 1) * colWidth) + (colWidth / 2f)
                            val prevY = getFuelY(months[i - 1].avgPrice)
                            val midX = (prevX + cx) / 2f
                            fuelPath.cubicTo(midX, prevY, midX, cy, cx, cy)
                            fillPath.cubicTo(midX, prevY, midX, cy, cx, cy)
                        }
                    }

                    val lastCx = ((months.size - 1) * colWidth) + (colWidth / 2f)
                    fillPath.lineTo(lastCx, chartHeight)
                    fillPath.close()

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(fuelColor.copy(alpha = 0.28f), fuelColor.copy(alpha = 0.02f)),
                            startY = 0f,
                            endY = chartHeight
                        )
                    )

                    drawPath(
                        path = fuelPath,
                        color = fuelColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    months.forEachIndexed { i, stat ->
                        val cx = (i * colWidth) + (colWidth / 2f)
                        val cy = getFuelY(stat.avgPrice)
                        val isSel = i == safeMonthIdx

                        drawCircle(
                            color = if (isSel) Color.White else fuelColor,
                            radius = if (isSel) 6.dp.toPx() else 4.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                        if (isSel) {
                            drawCircle(color = fuelColor, radius = 4.dp.toPx(), center = Offset(cx, cy))
                        }

                        val holidayCount = stat.holidays.count { it.type == HolidayType.PUBLIC_HOLIDAY }
                        if (holidayCount > 0) {
                            drawCircle(color = tankColors.statusOpen, radius = 2.5.dp.toPx(), center = Offset(cx, 8.dp.toPx()))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                months.forEachIndexed { idx, stat ->
                    val isSel = idx == safeMonthIdx
                    val label = stat.monthShortLabel.split(" ")[0]
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Normal,
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { localShowTable = !localShowTable },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("toggle_12m_table_btn"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TableChart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (localShowTable) "12M-Tabelle ausblenden" else "Alle 12 Monate als Tabelle anzeigen")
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
                        text = "12-Monats Übersicht (${history.fuelType.displayName})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    months.forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "${m.monthFullLabel}: Sprit ${String.format(Locale.GERMANY, "%.3f", m.avgPrice)} Euro, Rohöl Brent ${String.format(Locale.GERMANY, "%.1f", m.brentOilUsd)} Dollar"
                                },
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = m.monthFullLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${String.format(Locale.GERMANY, "%.3f €", m.avgPrice)} | ${String.format(Locale.GERMANY, "%.1f $", m.brentOilUsd)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
