package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessible
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ParkingLot
import com.example.model.ParkingSlot
import com.example.model.SpotType
import com.example.model.VehicleType
import com.example.ui.theme.ParkAmberWarning
import com.example.ui.theme.ParkBlueLight
import com.example.ui.theme.ParkCyanAccent
import com.example.ui.theme.ParkEmeraldDark
import com.example.ui.theme.ParkEmeraldSuccess
import com.example.ui.theme.ParkPurpleEV
import com.example.ui.theme.ParkRoseOccupied

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatBookingModal(
    lot: ParkingLot,
    initiallySelectedSlot: ParkingSlot?,
    onDismiss: () -> Unit,
    onConfirmBooking: (slotCode: String, plate: String, vehicleType: VehicleType, durationMin: Int, promoCode: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedSlot by remember {
        mutableStateOf(initiallySelectedSlot ?: lot.slots.firstOrNull { it.isAvailable })
    }
    var selectedFloor by remember { mutableStateOf("Floor 1 (Ground)") }
    var durationMinutes by remember { mutableIntStateOf(120) } // Default 2 hours
    var vehiclePlate by remember { mutableStateOf("CA-748-YZ") }
    var selectedVehicleType by remember { mutableStateOf(VehicleType.SEDAN) }
    var promoCodeInput by remember { mutableStateOf("PARKBUDDY10") }
    var isPromoApplied by remember { mutableStateOf(true) }

    val floors = listOf("Floor 1 (Ground)", "Floor 2 (Deck)")
    val currentFloorSlots = lot.slots.filter { it.floorLevel == selectedFloor }

    // Pricing math
    val hours = (durationMinutes / 60.0).coerceAtLeast(0.5)
    val multiplier = selectedSlot?.priceMultiplier ?: 1.0
    val baseFare = lot.hourlyRate * hours * multiplier
    val serviceFee = 1.00
    val discount = if (isPromoApplied) (baseFare * 0.20).coerceAtLeast(1.50) else 0.0
    val totalAmount = (baseFare + serviceFee - discount).coerceAtLeast(1.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("seat_booking_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Reserve Specific Slot",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = lot.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_booking_modal_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Floor Switcher Tabs
            TabRow(
                selectedTabIndex = floors.indexOf(selectedFloor),
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("floor_switcher_tabs")
            ) {
                floors.forEach { floor ->
                    Tab(
                        selected = selectedFloor == floor,
                        onClick = { selectedFloor = floor },
                        text = {
                            Text(
                                text = floor,
                                fontWeight = if (selectedFloor == floor) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Slot Legend Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = ParkEmeraldSuccess, label = "Available")
                LegendItem(color = MaterialTheme.colorScheme.primary, label = "Selected")
                LegendItem(color = ParkPurpleEV, label = "EV Fast")
                LegendItem(color = ParkCyanAccent, label = "Accessible")
                LegendItem(color = Color.Gray, label = "Occupied")
            }

            // Interactive Parking Lot Architectural Grid Map
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Driveway Banner
                    DrivewayBanner(label = "GATE ENTRANCE ➔ ONE WAY AISLE")

                    // Row A Slots (Top Bay)
                    val rowA = currentFloorSlots.take(currentFloorSlots.size / 2)
                    SlotAisle(
                        slots = rowA,
                        selectedSlot = selectedSlot,
                        onSelect = { slot ->
                            if (slot.isAvailable) selectedSlot = slot
                        }
                    )

                    // Central Driveway
                    DrivewayBanner(label = "DRIVEWAY • SPEED LIMIT 10 KM/H ➔")

                    // Row B Slots (Bottom Bay)
                    val rowB = currentFloorSlots.drop(currentFloorSlots.size / 2)
                    SlotAisle(
                        slots = rowB,
                        selectedSlot = selectedSlot,
                        onSelect = { slot ->
                            if (slot.isAvailable) selectedSlot = slot
                        }
                    )

                    DrivewayBanner(label = "EXIT GATE ➔ STREET ACCESS")
                }
            }

            // Selected Slot Detail Card
            if (selectedSlot != null) {
                val slot = selectedSlot!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = slot.slotCode,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Column {
                                Text(
                                    text = "Slot ${slot.slotCode} • ${slot.type.label}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedFloor} • Rate $${String.format("%.2f", lot.hourlyRate * slot.priceMultiplier)}/hr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ParkEmeraldSuccess.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "Selected",
                                color = ParkEmeraldSuccess,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Duration Selector Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Select Parking Duration",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val durationOptions = listOf(
                        60 to "1 Hour",
                        120 to "2 Hours",
                        180 to "3 Hours",
                        240 to "4 Hours",
                        480 to "Full Day (8h)"
                    )
                    durationOptions.forEach { (mins, label) ->
                        FilterChip(
                            selected = durationMinutes == mins,
                            onClick = { durationMinutes = mins },
                            label = { Text(label, fontSize = 13.sp) },
                            modifier = Modifier.testTag("duration_chip_$mins")
                        )
                    }
                }
            }

            // License Plate & Vehicle Specs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = vehiclePlate,
                    onValueChange = { vehiclePlate = it.uppercase() },
                    label = { Text("Vehicle License Plate") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vehicle_plate_input")
                )
            }

            // Promo Code Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = promoCodeInput,
                    onValueChange = { promoCodeInput = it.uppercase() },
                    label = { Text("Promo Code (Try: PARKBUDDY10)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = ParkEmeraldSuccess
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("promo_code_input")
                )

                OutlinedButton(
                    onClick = {
                        isPromoApplied = promoCodeInput.trim() in listOf("PARKBUDDY10", "BUDDY20", "SAVE5")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("apply_promo_button")
                ) {
                    Text(if (isPromoApplied) "Applied" else "Apply")
                }
            }

            // Price Breakdown Summary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PriceRow(label = "Parking Base Fare (${String.format("%.1f", hours)} hrs)", value = "$${String.format("%.2f", baseFare)}")
                    PriceRow(label = "ParkBuddy Smart Access Fee", value = "$${String.format("%.2f", serviceFee)}")
                    if (isPromoApplied && discount > 0) {
                        PriceRow(
                            label = "Promo Discount (20% OFF)",
                            value = "-$${String.format("%.2f", discount)}",
                            valueColor = ParkEmeraldSuccess
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Payable",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$${String.format("%.2f", totalAmount)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Confirm & Book Button
            Button(
                onClick = {
                    val code = selectedSlot?.slotCode ?: return@Button
                    onConfirmBooking(
                        code,
                        vehiclePlate.ifBlank { "CA-999-ZZ" },
                        selectedVehicleType,
                        durationMinutes,
                        if (isPromoApplied) promoCodeInput else null
                    )
                },
                enabled = selectedSlot != null && selectedSlot!!.isAvailable,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_booking_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Confirm Reservation • $${String.format("%.2f", totalAmount)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DrivewayBanner(label: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}

@Composable
private fun SlotAisle(
    slots: List<ParkingSlot>,
    selectedSlot: ParkingSlot?,
    onSelect: (ParkingSlot) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(slots) { slot ->
            val isSelected = selectedSlot?.slotCode == slot.slotCode
            val (bgColor, borderColor) = when {
                isSelected -> MaterialTheme.colorScheme.primary to Color.White
                !slot.isAvailable -> Color(0xFF64748B).copy(alpha = 0.25f) to Color(0xFF94A3B8).copy(alpha = 0.4f)
                slot.type == SpotType.EV_CHARGING -> ParkPurpleEV.copy(alpha = 0.15f) to ParkPurpleEV
                slot.type == SpotType.ACCESSIBLE -> ParkCyanAccent.copy(alpha = 0.15f) to ParkCyanAccent
                else -> ParkEmeraldSuccess.copy(alpha = 0.15f) to ParkEmeraldSuccess
            }

            Box(
                modifier = Modifier
                    .width(66.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .border(if (isSelected) 2.5.dp else 1.5.dp, borderColor, RoundedCornerShape(8.dp))
                    .clickable(enabled = slot.isAvailable) { onSelect(slot) }
                    .padding(4.dp)
                    .testTag("slot_bay_${slot.slotCode}"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    // Top Slot Type Icon
                    Box(modifier = Modifier.size(16.dp)) {
                        when (slot.type) {
                            SpotType.EV_CHARGING -> Icon(Icons.Default.ElectricBolt, null, tint = if (isSelected) Color.White else ParkPurpleEV, modifier = Modifier.size(16.dp))
                            SpotType.ACCESSIBLE -> Icon(Icons.Default.Accessible, null, tint = if (isSelected) Color.White else ParkCyanAccent, modifier = Modifier.size(16.dp))
                            else -> Icon(Icons.Default.LocalParking, null, tint = if (isSelected) Color.White else ParkEmeraldSuccess, modifier = Modifier.size(14.dp))
                        }
                    }

                    // Slot Code
                    Text(
                        text = slot.slotCode,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isSelected) Color.White else if (!slot.isAvailable) Color.Gray else MaterialTheme.colorScheme.onSurface
                    )

                    // Status Pill
                    Text(
                        text = if (!slot.isAvailable) "Occupied" else if (isSelected) "Selected" else "Open",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else if (!slot.isAvailable) Color.Gray else ParkEmeraldDark
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PriceRow(label: String, value: String, valueColor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (valueColor != Color.Unspecified) valueColor else MaterialTheme.colorScheme.onSurface)
    }
}
