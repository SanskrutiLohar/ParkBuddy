package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookingPass
import com.example.model.PassStatus
import com.example.ui.theme.ParkAmberWarning
import com.example.ui.theme.ParkBlueLight
import com.example.ui.theme.ParkEmeraldSuccess
import com.example.ui.theme.ParkRoseOccupied
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPassesModal(
    passes: List<BookingPass>,
    onDismiss: () -> Unit,
    onViewReceipt: (BookingPass) -> Unit,
    onExtendPass: (passId: String, extraMinutes: Int) -> Unit,
    onCancelPass: (passId: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val activePasses = passes.filter { it.status == PassStatus.ACTIVE }
    val pastPasses = passes.filter { it.status != PassStatus.ACTIVE }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("my_passes_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Parking Passes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Digital gate entry permits & scan codes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_passes_modal_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tabs for Active vs Past
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Text(
                            text = "Active Passes (${activePasses.size})",
                            fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier.testTag("tab_active_passes")
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Text(
                            text = "Past Passes (${pastPasses.size})",
                            fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier.testTag("tab_past_passes")
                )
            }

            // List of passes
            val displayedPasses = if (selectedTabIndex == 0) activePasses else pastPasses

            if (displayedPasses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = if (selectedTabIndex == 0) "No active parking passes right now" else "No past reservations found",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(displayedPasses) { pass ->
                        PassCard(
                            pass = pass,
                            isActive = pass.status == PassStatus.ACTIVE,
                            onViewReceipt = { onViewReceipt(pass) },
                            onExtend = { mins -> onExtendPass(pass.id, mins) },
                            onCancel = { onCancelPass(pass.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassCard(
    pass: BookingPass,
    isActive: Boolean,
    onViewReceipt: () -> Unit,
    onExtend: (Int) -> Unit,
    onCancel: () -> Unit
) {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(isActive) {
        while (isActive) {
            currentTime = System.currentTimeMillis()
            delay(1000)
        }
    }

    val remainingMillis = (pass.endTimeMillis - currentTime).coerceAtLeast(0)
    val remainingHours = (remainingMillis / (1000 * 60 * 60))
    val remainingMins = ((remainingMillis % (1000 * 60 * 60)) / (1000 * 60))
    val remainingSecs = ((remainingMillis % (1000 * 60)) / 1000)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pass_card_${pass.ticketNumber}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isActive) ParkEmeraldSuccess else Color.Gray)
                    )
                    Text(
                        text = if (isActive) "ACTIVE GATE PASS" else pass.status.name,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = if (isActive) ParkEmeraldSuccess else Color.Gray
                    )
                }

                Text(
                    text = pass.ticketNumber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Countdown timer banner if active
            if (isActive) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Time Remaining:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Text(
                            text = "${remainingHours}h ${remainingMins}m ${remainingSecs}s",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // QR Code & Barcode Scanner Area
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = pass.lotName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = pass.lotAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "Slot ${pass.slotCode}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = pass.vehiclePlate,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Visual QR Code Generator on Canvas
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                        .padding(6.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val matrixSize = 7
                        val cellW = size.width / matrixSize
                        val cellH = size.height / matrixSize

                        // QR Corner Finder Targets (top-left, top-right, bottom-left)
                        drawRect(color = Color.Black, topLeft = Offset(0f, 0f), size = Size(cellW * 2.5f, cellH * 2.5f))
                        drawRect(color = Color.White, topLeft = Offset(cellW * 0.5f, cellH * 0.5f), size = Size(cellW * 1.5f, cellH * 1.5f))
                        drawRect(color = Color.Black, topLeft = Offset(cellW * 0.8f, cellH * 0.8f), size = Size(cellW * 0.9f, cellH * 0.9f))

                        drawRect(color = Color.Black, topLeft = Offset(size.width - cellW * 2.5f, 0f), size = Size(cellW * 2.5f, cellH * 2.5f))
                        drawRect(color = Color.White, topLeft = Offset(size.width - cellW * 2f, cellH * 0.5f), size = Size(cellW * 1.5f, cellH * 1.5f))
                        drawRect(color = Color.Black, topLeft = Offset(size.width - cellW * 1.7f, cellH * 0.8f), size = Size(cellW * 0.9f, cellH * 0.9f))

                        drawRect(color = Color.Black, topLeft = Offset(0f, size.height - cellH * 2.5f), size = Size(cellW * 2.5f, cellH * 2.5f))
                        drawRect(color = Color.White, topLeft = Offset(cellW * 0.5f, size.height - cellH * 2f), size = Size(cellW * 1.5f, cellH * 1.5f))
                        drawRect(color = Color.Black, topLeft = Offset(cellW * 0.8f, size.height - cellH * 1.7f), size = Size(cellW * 0.9f, cellH * 0.9f))

                        // Center bits
                        drawRect(color = Color.Black, topLeft = Offset(cellW * 3.2f, cellH * 3.2f), size = Size(cellW * 1.2f, cellH * 1.2f))
                        drawRect(color = Color.Black, topLeft = Offset(cellW * 4.6f, cellH * 2.1f), size = Size(cellW * 0.9f, cellH * 0.9f))
                        drawRect(color = Color.Black, topLeft = Offset(cellW * 2.1f, cellH * 4.6f), size = Size(cellW * 0.9f, cellH * 0.9f))
                    }
                }
            }

            HorizontalDivider()

            // Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isActive) {
                    OutlinedButton(
                        onClick = { onExtend(30) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("extend_30m_button")
                    ) {
                        Icon(Icons.Default.MoreTime, null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+30m", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = { onExtend(60) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("extend_1h_button")
                    ) {
                        Icon(Icons.Default.MoreTime, null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+1h", fontSize = 12.sp)
                    }
                }

                Button(
                    onClick = onViewReceipt,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.weight(1f).testTag("view_receipt_button_${pass.ticketNumber}")
                ) {
                    Icon(Icons.Default.Receipt, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Receipt", fontSize = 12.sp)
                }

                if (isActive) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ParkRoseOccupied),
                        modifier = Modifier.testTag("cancel_pass_button_${pass.ticketNumber}")
                    ) {
                        Text("Cancel", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
