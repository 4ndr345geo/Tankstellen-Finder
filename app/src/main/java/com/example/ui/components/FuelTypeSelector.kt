package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FuelType
import com.example.ui.theme.LocalTankColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FuelTypeSelector(
    selectedFuel: FuelType,
    onFuelSelected: (FuelType) -> Unit,
    modifier: Modifier = Modifier
) {
    val tankColors = LocalTankColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (tankColors.isHighContrast) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(16.dp)
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (tankColors.isHighContrast) 1f else 0.5f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.semantics(mergeDescendants = true) { heading() }
            ) {
                Icon(
                    imageVector = Icons.Default.LocalGasStation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Spritsorte wählen",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 4
            ) {
                FuelTabButton(
                    fuel = FuelType.E5,
                    color = tankColors.fuelE5,
                    isSelected = selectedFuel == FuelType.E5,
                    isHighContrast = tankColors.isHighContrast,
                    onClick = { onFuelSelected(FuelType.E5) },
                    modifier = Modifier.weight(1f)
                )

                FuelTabButton(
                    fuel = FuelType.E10,
                    color = tankColors.fuelE10,
                    isSelected = selectedFuel == FuelType.E10,
                    isHighContrast = tankColors.isHighContrast,
                    onClick = { onFuelSelected(FuelType.E10) },
                    modifier = Modifier.weight(1f)
                )

                FuelTabButton(
                    fuel = FuelType.DIESEL,
                    color = tankColors.fuelDiesel,
                    isSelected = selectedFuel == FuelType.DIESEL,
                    isHighContrast = tankColors.isHighContrast,
                    onClick = { onFuelSelected(FuelType.DIESEL) },
                    modifier = Modifier.weight(1f)
                )

                FuelTabButton(
                    fuel = FuelType.ALL,
                    color = MaterialTheme.colorScheme.secondary,
                    isSelected = selectedFuel == FuelType.ALL,
                    isHighContrast = tankColors.isHighContrast,
                    onClick = { onFuelSelected(FuelType.ALL) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = selectedFuel.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FuelTabButton(
    fuel: FuelType,
    color: Color,
    isSelected: Boolean,
    isHighContrast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val bg = if (isSelected) color else MaterialTheme.colorScheme.surface
    val contentColor = if (isSelected) {
        // Ensure white text on dark/rich accent or black text if background is bright
        val luminance = (0.299f * color.red + 0.587f * color.green + 0.114f * color.blue)
        if (luminance > 0.6f) Color.Black else Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = when {
                    isHighContrast && isSelected -> 2.dp
                    isHighContrast -> 1.5.dp
                    isSelected -> 0.dp
                    else -> 1.dp
                },
                color = if (isSelected && isHighContrast) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .clickable(
                role = Role.Tab,
                onClickLabel = "${fuel.displayName} auswählen",
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {
                selected = isSelected
                role = Role.Tab
                stateDescription = if (isSelected) "Ausgewählt" else "Nicht ausgewählt"
                contentDescription = "${fuel.displayName}, ${fuel.subtitle}"
            }
            .padding(vertical = 12.dp, horizontal = 6.dp)
            .testTag("fuel_tab_${fuel.apiParam}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(if (isSelected) contentColor else color, shape = CircleShape)
            )
            Text(
                text = fuel.shortName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                color = contentColor,
                fontSize = 13.sp
            )
        }
    }
}
