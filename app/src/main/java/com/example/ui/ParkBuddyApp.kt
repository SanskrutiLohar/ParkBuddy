package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.auth.UserEntity
import com.example.model.UserRole
import com.example.ui.components.AddLotDialog
import com.example.ui.components.ApiKeyModal
import com.example.ui.components.DirectionsGuideModal
import com.example.ui.components.MapViewScreen
import com.example.ui.components.MyPassesModal
import com.example.ui.components.OwnerDashboardScreen
import com.example.ui.components.ParkBuddyTopBar
import com.example.ui.components.ParkingCard
import com.example.ui.components.ReceiptModal
import com.example.ui.components.SearchBarSection
import com.example.ui.components.SeatBookingModal
import com.example.ui.components.SpotImageGalleryModal

@Composable
fun ParkBuddyApp(
    currentUser: UserEntity,
    onLogout: () -> Unit,
    viewModel: ParkBuddyViewModel = viewModel()
) {
    val userRole by viewModel.userRole.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val filteredLots by viewModel.filteredLots.collectAsState()
    val allLots by viewModel.allLots.collectAsState()
    val passes by viewModel.passes.collectAsState()
    val activePassCount by viewModel.activePassCount.collectAsState()
    val isMapView by viewModel.isMapView.collectAsState()
    val selectedLot by viewModel.selectedLot.collectAsState()
    val selectedSlot by viewModel.selectedSlot.collectAsState()
    val selectedPass by viewModel.selectedPass.collectAsState()
    val activeModal by viewModel.activeModal.collectAsState()
    val ownerStats by viewModel.ownerStats.collectAsState()
    val mapStyle by viewModel.mapDisplayStyle.collectAsState()
    val apiKey by viewModel.mockApiKey.collectAsState()
    val snackbarMsg by viewModel.snackBarMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parkbuddy_scaffold"),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ParkBuddyTopBar(
                currentUser = currentUser,
                currentRole = userRole,
                activePassCount = activePassCount,
                isMapView = isMapView,
                onToggleViewMode = { viewModel.toggleViewMode() },
                onOpenPasses = { viewModel.openModal(ActiveModal.MY_PASSES) },
                onOpenMapSettings = { viewModel.openModal(ActiveModal.MAP_SETTINGS) },
                onLogout = {
                    viewModel.resetStateOnLogout()
                    onLogout()
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (userRole) {
                UserRole.DRIVER -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Search & Filter header section
                        SearchBarSection(
                            filterState = filterState,
                            onQueryChange = { viewModel.updateSearchQuery(it) },
                            onVehicleTypeSelected = { viewModel.updateVehicleType(it) },
                            onToggleEV = { viewModel.toggleFilterEV() },
                            onToggleCovered = { viewModel.toggleFilterCovered() },
                            onToggleAvailable = { viewModel.toggleFilterAvailable() },
                            onSortChange = { viewModel.setSortOption(it) }
                        )

                        // Main Content: Interactive Map View OR List View
                        if (isMapView) {
                            MapViewScreen(
                                lots = filteredLots,
                                selectedLot = selectedLot,
                                mapStyle = mapStyle,
                                onSelectLot = { viewModel.selectLot(it) },
                                onBookLot = { viewModel.openSlotBooking(it) },
                                onCycleMapStyle = {
                                    val next = when (mapStyle) {
                                        MapDisplayStyle.STANDARD -> MapDisplayStyle.DARK_NAV
                                        MapDisplayStyle.DARK_NAV -> MapDisplayStyle.SATELLITE
                                        MapDisplayStyle.SATELLITE -> MapDisplayStyle.STANDARD
                                    }
                                    viewModel.setMapStyle(next)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            // List View of Parking Lots
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                            ) {
                                items(filteredLots) { lot ->
                                    ParkingCard(
                                        lot = lot,
                                        onSelectLot = { viewModel.selectLot(lot) },
                                        onBookSlot = { viewModel.openSlotBooking(lot) },
                                        onViewDirections = { viewModel.openDirections(lot) },
                                        onViewGallery = { viewModel.openImageGallery(lot) },
                                        modifier = Modifier.padding(bottom = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                UserRole.OWNER -> {
                    // Owner Operations Dashboard
                    OwnerDashboardScreen(
                        stats = ownerStats,
                        myLots = allLots.filter { it.ownerId == "owner_default" },
                        passes = passes,
                        onAddNewLot = { viewModel.openModal(ActiveModal.ADD_LOT_DIALOG) },
                        onToggleSlot = { lotId, slotCode -> viewModel.toggleSlotByOwner(lotId, slotCode) },
                        onUpdateRate = { lotId, newRate -> viewModel.updateLotRate(lotId, newRate) }
                    )
                }
            }

            // MODALS / BOTTOM SHEETS
            when (activeModal) {
                ActiveModal.SLOT_BOOKING -> {
                    selectedLot?.let { lot ->
                        SeatBookingModal(
                            lot = lot,
                            initiallySelectedSlot = selectedSlot,
                            onDismiss = { viewModel.closeModal() },
                            onConfirmBooking = { slotCode, plate, vType, durationMin, promo ->
                                viewModel.confirmBooking(lot.id, slotCode, plate, vType, durationMin, promo)
                            }
                        )
                    }
                }

                ActiveModal.MY_PASSES -> {
                    MyPassesModal(
                        passes = passes,
                        onDismiss = { viewModel.closeModal() },
                        onViewReceipt = { pass -> viewModel.openPassReceipt(pass) },
                        onExtendPass = { passId, mins -> viewModel.extendPass(passId, mins) },
                        onCancelPass = { passId -> viewModel.cancelPass(passId) }
                    )
                }

                ActiveModal.RECEIPT -> {
                    selectedPass?.let { pass ->
                        ReceiptModal(
                            pass = pass,
                            onDismiss = { viewModel.closeModal() },
                            onShare = { /* simulated share action */ }
                        )
                    }
                }

                ActiveModal.IMAGE_GALLERY -> {
                    selectedLot?.let { lot ->
                        SpotImageGalleryModal(
                            lot = lot,
                            onDismiss = { viewModel.closeModal() }
                        )
                    }
                }

                ActiveModal.MAP_SETTINGS -> {
                    ApiKeyModal(
                        currentApiKey = apiKey,
                        currentMapStyle = mapStyle,
                        onDismiss = { viewModel.closeModal() },
                        onSelectMapStyle = { viewModel.setMapStyle(it) },
                        onSaveApiKey = { viewModel.setCustomApiKey(it) }
                    )
                }

                ActiveModal.ADD_LOT_DIALOG -> {
                    AddLotDialog(
                        onDismiss = { viewModel.closeModal() },
                        onConfirm = { name, addr, rate, daily, slots, ev, covered, desc ->
                            viewModel.addLotAsOwner(
                                name = name,
                                address = addr,
                                hourlyRate = rate,
                                dailyRate = daily,
                                totalSlots = slots,
                                hasEvCharger = ev,
                                isCovered = covered,
                                description = desc,
                                ownerName = currentUser.fullName
                            )
                        }
                    )
                }

                ActiveModal.DIRECTIONS_GUIDE -> {
                    selectedLot?.let { lot ->
                        DirectionsGuideModal(
                            lot = lot,
                            onDismiss = { viewModel.closeModal() }
                        )
                    }
                }

                ActiveModal.NONE -> { /* No modal displayed */ }
            }
        }
    }
}
