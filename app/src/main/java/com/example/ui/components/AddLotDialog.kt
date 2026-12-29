package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLotDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, address: String, hourlyRate: Double, dailyRate: Double, totalSlots: Int, hasEv: Boolean, isCovered: Boolean, description: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf("Silicon Tower Private Garage") }
    var address by remember { mutableStateOf("210 Venture Boulevard, Tech Corridor") }
    var hourlyRateStr by remember { mutableStateOf("4.00") }
    var totalSlotsStr by remember { mutableStateOf("16") }
    var hasEvCharger by remember { mutableStateOf(true) }
    var isCovered by remember { mutableStateOf(true) }
    var description by remember { mutableStateOf("Secured underground parking bays with RFID gate arm and EV charging stations.") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("add_lot_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Business,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "List New Parking Lot",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_add_lot_button")
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Facility / Lot Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_lot_name_input")
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address / Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_lot_address_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = hourlyRateStr,
                    onValueChange = { hourlyRateStr = it },
                    label = { Text("Hourly Rate ($)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("add_lot_rate_input")
                )
                OutlinedTextField(
                    value = totalSlotsStr,
                    onValueChange = { totalSlotsStr = it },
                    label = { Text("Total Parking Slots") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("add_lot_slots_input")
                )
            }

            // Amenities Checkboxes
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = hasEvCharger,
                    onCheckedChange = { hasEvCharger = it },
                    modifier = Modifier.testTag("add_lot_ev_checkbox")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Dedicated EV Fast Charging Stalls", fontSize = 14.sp)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = isCovered,
                    onCheckedChange = { isCovered = it },
                    modifier = Modifier.testTag("add_lot_covered_checkbox")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Covered / Weather-Protected Garage", fontSize = 14.sp)
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Driver Description & Gate Instructions") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("add_lot_description_input")
            )

            Button(
                onClick = {
                    val rate = hourlyRateStr.toDoubleOrNull() ?: 3.50
                    val slots = totalSlotsStr.toIntOrNull() ?: 12
                    onConfirm(
                        name,
                        address,
                        rate,
                        rate * 7,
                        slots,
                        hasEvCharger,
                        isCovered,
                        description
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_new_lot_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Publish Parking Lot", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
