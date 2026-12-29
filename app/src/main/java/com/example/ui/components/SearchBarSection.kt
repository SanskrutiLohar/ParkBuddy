package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MapFilterState
import com.example.model.SortOption
import com.example.model.VehicleType
import com.example.ui.theme.ParkEmeraldSuccess
import com.example.ui.theme.ParkPurpleEV

@Composable
fun SearchBarSection(
    filterState: MapFilterState,
    onQueryChange: (String) -> Unit,
    onVehicleTypeSelected: (VehicleType) -> Unit,
    onToggleEV: () -> Unit,
    onToggleCovered: () -> Unit,
    onToggleAvailable: () -> Unit,
    onSortChange: (SortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Search Input Field
        OutlinedTextField(
            value = filterState.searchQuery,
            onValueChange = onQueryChange,
            placeholder = { Text("Search location, venue, street...", fontSize = 14.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (filterState.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear search",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_location_input")
        )

        // Vehicle Type Selector Tabs
        ScrollableTabRow(
            selectedTabIndex = VehicleType.values().indexOf(filterState.selectedVehicleType),
            edgePadding = 0.dp,
            divider = {},
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            VehicleType.values().forEach { vType ->
                val isSelected = filterState.selectedVehicleType == vType
                Tab(
                    selected = isSelected,
                    onClick = { onVehicleTypeSelected(vType) },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = vType.badge, fontSize = 14.sp)
                            Text(
                                text = vType.label,
                                fontSize = 13.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    modifier = Modifier.testTag("vehicle_tab_${vType.name.lowercase()}")
                )
            }
        }

        // Quick Filter Chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // EV Charger Chip
            FilterChip(
                selected = filterState.filterOnlyEV,
                onClick = onToggleEV,
                label = { Text("EV Supercharge", fontSize = 12.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.ElectricBolt,
                        contentDescription = "EV Charging",
                        tint = if (filterState.filterOnlyEV) ParkPurpleEV else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ParkPurpleEV.copy(alpha = 0.15f),
                    selectedLabelColor = ParkPurpleEV
                ),
                modifier = Modifier.testTag("filter_ev_chip")
            )

            // Covered Deck Chip
            FilterChip(
                selected = filterState.filterOnlyCovered,
                onClick = onToggleCovered,
                label = { Text("Covered Garage", fontSize = 12.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Garage,
                        contentDescription = "Covered",
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.testTag("filter_covered_chip")
            )

            // Available Now Chip
            FilterChip(
                selected = filterState.filterOnlyAvailable,
                onClick = onToggleAvailable,
                label = { Text("Available Now", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ParkEmeraldSuccess.copy(alpha = 0.15f),
                    selectedLabelColor = ParkEmeraldSuccess
                ),
                modifier = Modifier.testTag("filter_available_chip")
            )

            // Sort Cycle Button
            FilterChip(
                selected = true,
                onClick = {
                    val nextSort = when (filterState.sortOption) {
                        SortOption.NEAREST -> SortOption.PRICE_LOW
                        SortOption.PRICE_LOW -> SortOption.RATING
                        SortOption.RATING -> SortOption.NEAREST
                    }
                    onSortChange(nextSort)
                },
                label = { Text(filterState.sortOption.label, fontSize = 12.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = "Sort By",
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.testTag("sort_chip")
            )
        }
    }
}
