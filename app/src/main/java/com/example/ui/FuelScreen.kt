package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FuelType
import com.example.data.model.SortOption
import com.example.ui.components.FuelTypeSelector
import com.example.ui.components.PriceStatsBanner
import com.example.ui.components.RadiusSelector
import com.example.ui.components.StationCard
import com.example.ui.dialogs.AccessibilitySettingsDialog
import com.example.ui.dialogs.CityPickerDialog
import com.example.ui.dialogs.StationDetailSheet
import com.example.ui.dialogs.WebviewDialog
import com.example.ui.tabs.TwelveMonthStatsTab
import com.example.ui.theme.LocalTankColors
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelScreen(
    viewModel: FuelViewModel,
    onRequestGpsPermission: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val tankColors = LocalTankColors.current

    BackHandler(enabled = state.selectedTab != 0) {
        viewModel.setSelectedTab(0)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            heading()
                            contentDescription = "TankFinder Version 1.2.0, Spritpreise MTS-K"
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalGasStation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "TankFinder",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ) {
                                    Text(
                                        text = "v1.2.0",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Spritpreise MTS-K",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.setShowAccessibilityDialog(true) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("accessibility_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessibilityNew,
                            contentDescription = "Barrierefreiheit-Einstellungen öffnen",
                            tint = if (
                                state.accessibilitySettings.highContrast ||
                                state.accessibilitySettings.largeText ||
                                state.accessibilitySettings.reduceMotion ||
                                state.accessibilitySettings.showDataTables
                            ) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }

                    IconButton(
                        onClick = { viewModel.setShowWebviewDialog(true) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("webview_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Barrierefreie Web-Version anzeigen",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = { viewModel.fetchStations() },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("refresh_btn")
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(20.dp)
                                    .semantics { contentDescription = "Preise werden aktualisiert" },
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Preise aktualisieren"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = state.selectedTab == 0,
                    onClick = { viewModel.setSelectedTab(0) },
                    icon = { Icon(Icons.Default.LocalGasStation, contentDescription = null) },
                    label = { Text("Preise") },
                    modifier = Modifier
                        .semantics {
                            contentDescription = "Reiter Preise"
                        }
                        .testTag("tab_stations")
                )
                NavigationBarItem(
                    selected = state.selectedTab == 1,
                    onClick = { viewModel.setSelectedTab(1) },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    label = {
                        Text(if (state.favorites.isNotEmpty()) "Favoriten (${state.favorites.size})" else "Favoriten")
                    },
                    modifier = Modifier
                        .semantics {
                            contentDescription = "Reiter Favoriten, ${state.favorites.size} gespeichert"
                        }
                        .testTag("tab_favorites")
                )
                NavigationBarItem(
                    selected = state.selectedTab == 2,
                    onClick = { viewModel.setSelectedTab(2) },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    label = { Text("12M-Statistik") },
                    modifier = Modifier
                        .semantics {
                            contentDescription = "Reiter 12-Monats-Statistik und Rohöl"
                        }
                        .testTag("tab_12m_stats")
                )
                NavigationBarItem(
                    selected = state.selectedTab == 3,
                    onClick = { viewModel.setSelectedTab(3) },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
                    label = { Text("Rechner") },
                    modifier = Modifier
                        .semantics {
                            contentDescription = "Reiter Spar-Rechner und Tipps"
                        }
                        .testTag("tab_calculator")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(
                    if (tankColors.isHighContrast) {
                        Modifier.background(MaterialTheme.colorScheme.background)
                    } else Modifier
                )
        ) {
            when (state.selectedTab) {
                0 -> StationsTabContent(
                    state = state,
                    viewModel = viewModel,
                    onRequestGpsPermission = onRequestGpsPermission
                )
                1 -> FavoritesTabContent(
                    state = state,
                    viewModel = viewModel
                )
                2 -> TwelveMonthStatsTab(
                    state = state,
                    viewModel = viewModel
                )
                3 -> CalculatorAndInfoTabContent(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }

    // Dialogs
    if (state.showAccessibilityDialog) {
        AccessibilitySettingsDialog(
            settings = state.accessibilitySettings,
            onUpdateSettings = { viewModel.updateAccessibilitySettings(it) },
            onDismiss = { viewModel.setShowAccessibilityDialog(false) }
        )
    }

    if (state.showCityPickerDialog) {
        CityPickerDialog(
            onDismiss = { viewModel.setShowCityPickerDialog(false) },
            onUseGps = {
                onRequestGpsPermission()
                viewModel.triggerGpsLocate()
            },
            onSelectCity = { city ->
                viewModel.selectCity(city)
            }
        )
    }

    if (state.showWebviewDialog) {
        WebviewDialog(
            onDismissRequest = { viewModel.setShowWebviewDialog(false) }
        )
    }

    state.selectedStationForDetail?.let { station ->
        StationDetailSheet(
            station = station,
            history = state.detailPriceHistory,
            initialFuelType = state.detailHistoryFuelType,
            onFuelChange = { fuel -> viewModel.setDetailHistoryFuel(fuel) },
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onViewTwelveMonthStats = { viewModel.setSelectedTab(2) },
            onDismiss = { viewModel.clearSelectedStation() }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StationsTabContent(
    state: FuelUiState,
    viewModel: FuelViewModel,
    onRequestGpsPermission: () -> Unit
) {
    val tankColors = LocalTankColors.current
    val filteredList = state.filteredStations
    val cheapestPrice = state.cheapestPrice

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LocationCard(
                locationLabel = state.location.label,
                isRealGps = state.location.isRealGps,
                isLocating = state.isGpsLocating,
                onLocateClick = {
                    onRequestGpsPermission()
                    viewModel.triggerGpsLocate()
                },
                onChangeCityClick = {
                    viewModel.setShowCityPickerDialog(true)
                }
            )
        }

        item {
            FuelTypeSelector(
                selectedFuel = state.selectedFuel,
                onFuelSelected = { viewModel.setSelectedFuel(it) }
            )
        }

        item {
            RadiusSelector(
                currentRadiusKm = state.radiusKm,
                onRadiusChange = { viewModel.setRadius(it) }
            )
        }

        item {
            PriceStatsBanner(
                cheapestPrice = state.cheapestPrice,
                averagePrice = state.averagePrice,
                highestPrice = state.highestPrice,
                maxSavings50L = state.maxSavings50L,
                stationCount = filteredList.size
            )
        }

        item {
            SearchAndFilterSection(
                searchQuery = state.searchQuery,
                onSearchChange = { viewModel.setSearchQuery(it) },
                sortOption = state.sortOption,
                onSortChange = { viewModel.setSortOption(it) },
                onlyOpen = state.onlyOpen,
                onOnlyOpenChange = { viewModel.setOnlyOpen(it) }
            )
        }

        if (state.errorMessage != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Assertive },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Fehler",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = state.errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.dismissError() },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = "Fehlermeldung schließen",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        heading()
                        liveRegion = LiveRegionMode.Polite
                        contentDescription = "${filteredList.size} Tankstellen gefunden. MTS-K Live-Echtzeitpreise aktiv."
                    }
                ) {
                    Text(
                        text = "${filteredList.size} Tankstellen gefunden",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(tankColors.statusOpen, CircleShape)
                        )
                        Text(
                            text = "MTS-K Live-Echtzeitpreise aktiv",
                            style = MaterialTheme.typography.labelSmall,
                            color = tankColors.statusOpen,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }

                if (state.isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            liveRegion = LiveRegionMode.Polite
                        }
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Aktualisiere...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (!state.isLoading && filteredList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalGasStation,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Keine Tankstellen gefunden",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Vergrößere den Suchradius (z.B. auf 10 oder 15 km) oder deaktiviere den Filter 'Nur geöffnete'.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                viewModel.setRadius(15f)
                                viewModel.setOnlyOpen(false)
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Suchradius auf 15 km erweitern")
                        }
                    }
                }
            }
        }

        items(filteredList, key = { it.id }) { station ->
            val isCheapest = cheapestPrice != null &&
                station.getPriceFor(state.selectedFuel) == cheapestPrice &&
                cheapestPrice > 0.0

            StationCard(
                station = station,
                selectedFuel = state.selectedFuel,
                isCheapest = isCheapest,
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onSelectStation = { viewModel.selectStationForDetail(it) }
            )
        }

        item {
            AttributionFooter()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FavoritesTabContent(
    state: FuelUiState,
    viewModel: FuelViewModel
) {
    val tankColors = LocalTankColors.current
    val favorites = state.favorites

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.semantics(mergeDescendants = true) { heading() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = tankColors.statusClosed
                    )
                    Text(
                        text = "Gespeicherte Favoriten (${favorites.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (favorites.isNotEmpty()) {
                    FilledTonalButton(
                        onClick = { viewModel.refreshFavoritePrices() },
                        enabled = !state.isRefreshingFavorites,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        if (state.isRefreshingFavorites) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(16.dp)
                                    .semantics { contentDescription = "Favoritenpreise werden geprüft" },
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preise live prüfen", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (favorites.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = tankColors.statusClosed.copy(alpha = 0.65f)
                        )
                        Text(
                            text = "Noch keine Favoriten",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Tippe auf das Herz-Symbol bei einer Tankstelle in der Liste, um sie hier für den schnellen Zugriff zu speichern.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { viewModel.setSelectedTab(0) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Tankstellen ansehen")
                        }
                    }
                }
            }
        } else {
            items(favorites, key = { it.id }) { fav ->
                val liveStation = state.stations.find { it.id == fav.id } ?: fav
                StationCard(
                    station = liveStation.copy(isFavorite = true),
                    selectedFuel = state.selectedFuel,
                    isCheapest = false,
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onSelectStation = { viewModel.selectStationForDetail(it) }
                )
            }
        }
    }
}

@Composable
private fun CalculatorAndInfoTabContent(
    state: FuelUiState,
    viewModel: FuelViewModel
) {
    val tankColors = LocalTankColors.current
    var tankVolume by remember { mutableFloatStateOf(50f) }
    val cheapest = state.cheapestPrice ?: when (state.selectedFuel) {
        FuelType.DIESEL -> 2.229
        FuelType.E5 -> 1.989
        FuelType.E10 -> 1.929
        FuelType.ALL -> 1.989
    }
    val highest = state.highestPrice ?: (cheapest + 0.12)
    val totalCostMin = (cheapest * tankVolume * 100).roundToInt() / 100.0
    val totalCostMax = (highest * tankVolume * 100).roundToInt() / 100.0
    val potentialSavings = (totalCostMax - totalCostMin).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.semantics(mergeDescendants = true) { heading() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Tankfüllung & Ersparnis-Rechner",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Tankvolumen deines Autos: ${tankVolume.toInt()} Liter",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                        }
                    )

                    Slider(
                        value = tankVolume,
                        onValueChange = { tankVolume = (it / 5).roundToInt() * 5f },
                        valueRange = 20f..100f,
                        steps = 15,
                        modifier = Modifier
                            .semantics {
                                contentDescription = "Tankvolumen einstellen, aktuell ${tankVolume.toInt()} Liter"
                                stateDescription = "${tankVolume.toInt()} Liter"
                            }
                            .testTag("tank_volume_slider")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.semantics(mergeDescendants = true) {
                                contentDescription = "Günstigste Tankfüllung: ${String.format(Locale.GERMANY, "%.2f", totalCostMin)} Euro"
                            }
                        ) {
                            Text("Günstigste Füllung", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format(Locale.GERMANY, "%.2f €", totalCostMin), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = tankColors.priceCheapest)
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.semantics(mergeDescendants = true) {
                                contentDescription = "Teuerste Tankfüllung: ${String.format(Locale.GERMANY, "%.2f", totalCostMax)} Euro"
                            }
                        ) {
                            Text("Teuerste Füllung", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format(Locale.GERMANY, "%.2f €", totalCostMax), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = tankColors.savingsBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = String.format(
                                    Locale.GERMANY,
                                    "Mögliche Ersparnis bis zu %.2f Euro bei %d Litern für %s",
                                    potentialSavings,
                                    tankVolume.toInt(),
                                    state.selectedFuel.displayName
                                )
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Mögliche Ersparnis beim Tanken:",
                                style = MaterialTheme.typography.labelMedium,
                                color = tankColors.savingsText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = String.format(Locale.GERMANY, "bis zu %.2f €", potentialSavings),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = tankColors.savingsText
                            )
                            Text(
                                text = "bei einer einzigen Tankfüllung von ${tankVolume.toInt()}L für ${state.selectedFuel.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tankColors.savingsText.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.semantics(mergeDescendants = true) { heading() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Tipps zum günstigen Tanken",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "• Zeitfenster beachten: Sprit ist in Deutschland statistisch zwischen 18:00 und 22:00 Uhr am günstigsten.\n• Morgens teurer: Zwischen 6:00 und 9:00 Uhr sind die Preise oft um bis zu 10–15 Cent pro Liter höher.\n• Autobahntankstellen meiden: Tankstellen an Autobahnen sind oft 20–30 Cent pro Liter teurer als Stationen an der nächsten Ausfahrt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 64.dp)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Barrierefreie Web-Version öffnen"
                    ) { viewModel.setShowWebviewDialog(true) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Aufrufbare Web-Version",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Interaktives Web-Dashboard mit Live-Preisen & Rohöl-Charts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledTonalButton(
                        onClick = { viewModel.setShowWebviewDialog(true) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Öffnen")
                    }
                }
            }
        }

        item {
            AttributionFooter()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocationCard(
    locationLabel: String,
    isRealGps: Boolean,
    isLocating: Boolean,
    onLocateClick: () -> Unit,
    onChangeCityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tankColors = LocalTankColors.current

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
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${if (isRealGps) "Mein Handy-Standort" else "Ausgewählter Ort"}: $locationLabel"
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (isRealGps) tankColors.statusOpen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRealGps) Icons.Default.MyLocation else Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (isRealGps) tankColors.statusOpen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isRealGps) "Mein Handy-Standort" else "Ausgewählter Ort",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isRealGps) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(tankColors.statusOpen, shape = CircleShape)
                            )
                        }
                    }

                    Text(
                        text = locationLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onLocateClick,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("gps_locate_btn")
                ) {
                    if (isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(18.dp)
                                .semantics { contentDescription = "GPS-Standort wird ermittelt" },
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "GPS-Standort aktualisieren",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Button(
                    onClick = onChangeCityClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("change_city_btn")
                ) {
                    Text("Ort wählen", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchAndFilterSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    sortOption: SortOption,
    onSortChange: (SortOption) -> Unit,
    onlyOpen: Boolean,
    onOnlyOpenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val tankColors = LocalTankColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            label = { Text("Tankstellen filtern") },
            placeholder = { Text("Tankstelle, Marke oder Straße...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "Suchfilter löschen")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("station_search_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
            )
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = sortOption == SortOption.PRICE,
                onClick = {
                    val next = if (sortOption == SortOption.PRICE) SortOption.DISTANCE else SortOption.PRICE
                    onSortChange(next)
                },
                label = {
                    Text(if (sortOption == SortOption.PRICE) "Günstigste" else "Nächste")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .semantics {
                        contentDescription = "Sortierung umschalten, aktuell: ${sortOption.label}"
                        stateDescription = sortOption.label
                    }
                    .testTag("sort_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )

            FilterChip(
                selected = onlyOpen,
                onClick = { onOnlyOpenChange(!onlyOpen) },
                label = { Text("Nur geöffnet") },
                leadingIcon = {
                    if (onlyOpen) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .semantics {
                        stateDescription = if (onlyOpen) "Aktiv, nur geöffnete Tankstellen" else "Inaktiv, alle Tankstellen"
                    }
                    .testTag("filter_only_open_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = tankColors.statusOpen.copy(alpha = 0.16f),
                    selectedLabelColor = tankColors.statusOpen
                )
            )
        }
    }
}

@Composable
private fun AttributionFooter(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Datenquelle: Tankerkönig (CC BY 4.0) & MTS-K",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Markttransparenzstelle für Kraftstoffe des Bundeskartellamtes",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
