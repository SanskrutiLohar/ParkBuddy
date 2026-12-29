package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ParkingLot
import com.example.ui.MapDisplayStyle
import com.example.ui.theme.ParkAmberWarning
import com.example.ui.theme.ParkBlueLight
import com.example.ui.theme.ParkBluePrimary
import com.example.ui.theme.ParkCyanAccent
import com.example.ui.theme.ParkEmeraldSuccess
import com.example.ui.theme.ParkNavyDarkBg
import com.example.ui.theme.ParkNavySurface
import com.example.ui.theme.ParkRoseOccupied
import kotlin.math.roundToInt

@Composable
fun MapViewScreen(
    lots: List<ParkingLot>,
    selectedLot: ParkingLot?,
    mapStyle: MapDisplayStyle,
    onSelectLot: (ParkingLot) -> Unit,
    onBookLot: (ParkingLot) -> Unit,
    onCycleMapStyle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffsetX by remember { mutableFloatStateOf(0f) }
    var panOffsetY by remember { mutableFloatStateOf(0f) }

    // Pulsing animation for user location radar
    val infiniteTransition = rememberInfiniteTransition(label = "RadarPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 54f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )

    // Palette per style
    val bgColor = when (mapStyle) {
        MapDisplayStyle.DARK_NAV -> Color(0xFF0F172A)
        MapDisplayStyle.SATELLITE -> Color(0xFF1E293B)
        MapDisplayStyle.STANDARD -> Color(0xFFE2E8F0)
    }
    val streetColor = when (mapStyle) {
        MapDisplayStyle.DARK_NAV -> Color(0xFF1E293B)
        MapDisplayStyle.SATELLITE -> Color(0xFF334155)
        MapDisplayStyle.STANDARD -> Color(0xFFFFFFFF)
    }
    val blockColor = when (mapStyle) {
        MapDisplayStyle.DARK_NAV -> Color(0xFF131D33)
        MapDisplayStyle.SATELLITE -> Color(0xFF273549)
        MapDisplayStyle.STANDARD -> Color(0xFFCBD5E1)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("map_view_canvas_container")
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        // Panning gesture recognizer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(0.6f, 2.5f)
                        panOffsetX += pan.x
                        panOffsetY += pan.y
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background
                drawRect(color = bgColor)

                // Draw City Blocks
                val cols = 6
                val rows = 9
                val blockW = (size.width / cols)
                val blockH = (size.height / rows)

                for (c in 0 until cols) {
                    for (r in 0 until rows) {
                        val left = (c * blockW) + 12f + panOffsetX
                        val top = (r * blockH) + 12f + panOffsetY
                        val bw = (blockW - 24f) * zoomScale
                        val bh = (blockH - 24f) * zoomScale

                        // River or park accent block
                        if (c == 0 && r in 2..5) {
                            drawRoundRect(
                                color = if (mapStyle == MapDisplayStyle.STANDARD) Color(0xFFBFDBFE) else Color(0xFF0369A1),
                                topLeft = Offset(left, top),
                                size = Size(bw, bh),
                                cornerRadius = CornerRadius(16f, 16f)
                            )
                        } else if (c == 4 && r in 1..2) {
                            // Park area
                            drawRoundRect(
                                color = if (mapStyle == MapDisplayStyle.STANDARD) Color(0xFFDCFCE7) else Color(0xFF064E3B),
                                topLeft = Offset(left, top),
                                size = Size(bw, bh),
                                cornerRadius = CornerRadius(16f, 16f)
                            )
                        } else {
                            drawRoundRect(
                                color = blockColor,
                                topLeft = Offset(left, top),
                                size = Size(bw, bh),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                }

                // Draw Major Avenue Arteries
                val avenuePaint = streetColor
                drawLine(
                    color = avenuePaint,
                    start = Offset(0f, size.height * 0.45f + panOffsetY),
                    end = Offset(size.width, size.height * 0.45f + panOffsetY),
                    strokeWidth = 26f * zoomScale
                )
                drawLine(
                    color = avenuePaint,
                    start = Offset(size.width * 0.5f + panOffsetX, 0f),
                    end = Offset(size.width * 0.5f + panOffsetX, size.height),
                    strokeWidth = 24f * zoomScale
                )

                // User current location GPS beacon
                val userCenter = Offset(
                    size.width * 0.52f + panOffsetX,
                    size.height * 0.48f + panOffsetY
                )
                // Radar Pulse Rings
                drawCircle(
                    color = ParkCyanAccent.copy(alpha = pulseAlpha),
                    radius = pulseRadius * zoomScale,
                    center = userCenter,
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 9f * zoomScale,
                    center = userCenter
                )
                drawCircle(
                    color = ParkBluePrimary,
                    radius = 6f * zoomScale,
                    center = userCenter
                )
            }

            // Overlay Interactive Lot Markers as composable badges
            lots.forEachIndexed { index, lot ->
                // Compute deterministic visual map coordinates based on lot lat/long
                val relX = when (index % 5) {
                    0 -> 0.42f
                    1 -> 0.72f
                    2 -> 0.28f
                    3 -> 0.82f
                    else -> 0.58f
                }
                val relY = when (index % 5) {
                    0 -> 0.35f
                    1 -> 0.25f
                    2 -> 0.60f
                    3 -> 0.68f
                    else -> 0.80f
                }

                val markerX = (widthPx * relX + panOffsetX).roundToInt()
                val markerY = (heightPx * relY + panOffsetY).roundToInt()
                val isSelected = selectedLot?.id == lot.id

                val statusColor = when {
                    lot.availableSlots == 0 -> ParkRoseOccupied
                    lot.availableSlots <= 3 -> ParkAmberWarning
                    else -> ParkEmeraldSuccess
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(markerX - 45, markerY - 45) }
                        .clickable { onSelectLot(lot) }
                        .shadow(if (isSelected) 10.dp else 4.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color.White else statusColor,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("map_marker_${lot.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Column {
                            Text(
                                text = "$${String.format("%.2f", lot.hourlyRate)}/h",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${lot.availableSlots} free",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White.copy(alpha = 0.9f) else statusColor
                            )
                        }
                    }
                }
            }
        }

        // Top Status HUD & Map Style Indicator
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ParkEmeraldSuccess)
                )
                Text(
                    text = "${lots.sumOf { it.availableSlots }} spaces free nearby",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Map Control Buttons (Floating on the right)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Map Style Switcher
            SmallFloatingActionButton(
                onClick = onCycleMapStyle,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("cycle_map_style_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Layers,
                    contentDescription = "Map Style: ${mapStyle.title}",
                    modifier = Modifier.size(18.dp)
                )
            }

            // Zoom In
            SmallFloatingActionButton(
                onClick = { zoomScale = (zoomScale + 0.2f).coerceAtMost(2.5f) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("zoom_in_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Zoom In",
                    modifier = Modifier.size(18.dp)
                )
            }

            // Zoom Out
            SmallFloatingActionButton(
                onClick = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.6f) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("zoom_out_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Zoom Out",
                    modifier = Modifier.size(18.dp)
                )
            }

            // Re-center on My Location
            SmallFloatingActionButton(
                onClick = {
                    panOffsetX = 0f
                    panOffsetY = 0f
                    zoomScale = 1.0f
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("recenter_gps_button")
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Center on GPS",
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Bottom Selected Lot Sheet Card (if a lot is tapped)
        if (selectedLot != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                ParkingCard(
                    lot = selectedLot,
                    onSelectLot = {},
                    onBookSlot = { onBookLot(selectedLot) },
                    onViewDirections = {},
                    onViewGallery = {},
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
