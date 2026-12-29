package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ParkBuddyRepository
import com.example.model.BookingPass
import com.example.model.MapFilterState
import com.example.model.OwnerStats
import com.example.model.ParkingLot
import com.example.model.ParkingSlot
import com.example.model.PassStatus
import com.example.model.SortOption
import com.example.model.UserRole
import com.example.model.VehicleType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ActiveModal {
    NONE,
    SLOT_BOOKING,
    MY_PASSES,
    RECEIPT,
    IMAGE_GALLERY,
    MAP_SETTINGS,
    ADD_LOT_DIALOG,
    DIRECTIONS_GUIDE
}

enum class MapDisplayStyle(val title: String, val description: String) {
    STANDARD("Standard City", "Clear streets with high-contrast parking clusters"),
    DARK_NAV("Dark Cockpit", "Night driving mode with neon cyan highlights"),
    SATELLITE("Satellite Hybrid", "Realistic aerial view with parking lot layout")
}

class ParkBuddyViewModel : ViewModel() {

    val userRole: StateFlow<UserRole> = ParkBuddyRepository.userRole
    val filterState: StateFlow<MapFilterState> = ParkBuddyRepository.filterState
    val allLots: StateFlow<List<ParkingLot>> = ParkBuddyRepository.lots
    val passes: StateFlow<List<BookingPass>> = ParkBuddyRepository.passes

    private val _isMapView = MutableStateFlow(true)
    val isMapView: StateFlow<Boolean> = _isMapView.asStateFlow()

    private val _activeModal = MutableStateFlow(ActiveModal.NONE)
    val activeModal: StateFlow<ActiveModal> = _activeModal.asStateFlow()

    private val _selectedLot = MutableStateFlow<ParkingLot?>(null)
    val selectedLot: StateFlow<ParkingLot?> = _selectedLot.asStateFlow()

    private val _selectedSlot = MutableStateFlow<ParkingSlot?>(null)
    val selectedSlot: StateFlow<ParkingSlot?> = _selectedSlot.asStateFlow()

    private val _selectedPass = MutableStateFlow<BookingPass?>(null)
    val selectedPass: StateFlow<BookingPass?> = _selectedPass.asStateFlow()

    private val _mapDisplayStyle = MutableStateFlow(MapDisplayStyle.STANDARD)
    val mapDisplayStyle: StateFlow<MapDisplayStyle> = _mapDisplayStyle.asStateFlow()

    private val _mockApiKey = MutableStateFlow("AIzaSyB_PARKBUDDY_PREVIEW_DEMO_KEY")
    val mockApiKey: StateFlow<String> = _mockApiKey.asStateFlow()

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage.asStateFlow()

    val filteredLots: StateFlow<List<ParkingLot>> = combine(allLots, filterState) { _, _ ->
        ParkBuddyRepository.getFilteredLots()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activePassCount: StateFlow<Int> = passes.combine(passes) { passList, _ ->
        passList.count { it.status == PassStatus.ACTIVE }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val ownerStats: StateFlow<OwnerStats> = combine(allLots, passes) { _, _ ->
        ParkBuddyRepository.getOwnerStats()
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        OwnerStats(
            totalEarnings = 428.50,
            activeReservations = 1,
            totalSpaces = 88,
            occupiedSpaces = 29,
            occupancyRate = 33,
            todayRevenue = 112.00
        )
    )

    fun toggleRole() {
        val newRole = if (userRole.value == UserRole.DRIVER) UserRole.OWNER else UserRole.DRIVER
        ParkBuddyRepository.setUserRole(newRole)
        _snackBarMessage.value = if (newRole == UserRole.OWNER) "Switched to Space Owner Dashboard" else "Switched to Driver Mode"
    }

    fun toggleViewMode() {
        _isMapView.value = !_isMapView.value
    }

    fun openModal(modal: ActiveModal) {
        _activeModal.value = modal
    }

    fun closeModal() {
        _activeModal.value = ActiveModal.NONE
    }

    fun selectLot(lot: ParkingLot) {
        _selectedLot.value = lot
    }

    fun clearSelectedLot() {
        _selectedLot.value = null
    }

    fun openSlotBooking(lot: ParkingLot, preselectedSlot: ParkingSlot? = null) {
        _selectedLot.value = lot
        _selectedSlot.value = preselectedSlot ?: lot.slots.firstOrNull { it.isAvailable }
        _activeModal.value = ActiveModal.SLOT_BOOKING
    }

    fun selectSlot(slot: ParkingSlot) {
        _selectedSlot.value = slot
    }

    fun openPassReceipt(pass: BookingPass) {
        _selectedPass.value = pass
        _activeModal.value = ActiveModal.RECEIPT
    }

    fun openDirections(lot: ParkingLot) {
        _selectedLot.value = lot
        _activeModal.value = ActiveModal.DIRECTIONS_GUIDE
    }

    fun openImageGallery(lot: ParkingLot) {
        _selectedLot.value = lot
        _activeModal.value = ActiveModal.IMAGE_GALLERY
    }

    fun updateSearchQuery(query: String) {
        ParkBuddyRepository.updateFilters { it.copy(searchQuery = query) }
    }

    fun updateVehicleType(vehicleType: VehicleType) {
        ParkBuddyRepository.updateFilters { it.copy(selectedVehicleType = vehicleType) }
    }

    fun toggleFilterEV() {
        ParkBuddyRepository.updateFilters { it.copy(filterOnlyEV = !it.filterOnlyEV) }
    }

    fun toggleFilterCovered() {
        ParkBuddyRepository.updateFilters { it.copy(filterOnlyCovered = !it.filterOnlyCovered) }
    }

    fun toggleFilterAvailable() {
        ParkBuddyRepository.updateFilters { it.copy(filterOnlyAvailable = !it.filterOnlyAvailable) }
    }

    fun setSortOption(sortOption: SortOption) {
        ParkBuddyRepository.updateFilters { it.copy(sortOption = sortOption) }
    }

    fun confirmBooking(
        lotId: String,
        slotCode: String,
        vehiclePlate: String,
        vehicleType: VehicleType,
        durationMinutes: Int,
        promoCode: String?
    ): Boolean {
        val pass = ParkBuddyRepository.bookSlot(
            lotId = lotId,
            slotCode = slotCode,
            vehiclePlate = vehiclePlate,
            vehicleType = vehicleType,
            durationMinutes = durationMinutes,
            promoCode = promoCode
        )

        if (pass != null) {
            _selectedPass.value = pass
            _activeModal.value = ActiveModal.RECEIPT
            _snackBarMessage.value = "Slot $slotCode booked successfully! Pass issued."
            // update selected lot reference
            _selectedLot.value = ParkBuddyRepository.lots.value.firstOrNull { it.id == lotId }
            return true
        } else {
            _snackBarMessage.value = "Unable to book slot: slot might already be reserved."
            return false
        }
    }

    fun extendPass(passId: String, extraMinutes: Int) {
        ParkBuddyRepository.extendPass(passId, extraMinutes)
        _snackBarMessage.value = "Pass extended by $extraMinutes minutes!"
        // update selected pass if open
        _selectedPass.value = ParkBuddyRepository.passes.value.firstOrNull { it.id == passId }
    }

    fun cancelPass(passId: String) {
        ParkBuddyRepository.cancelPass(passId)
        _snackBarMessage.value = "Pass cancelled and parking slot released."
        _selectedPass.value = ParkBuddyRepository.passes.value.firstOrNull { it.id == passId }
    }

    // Space Owner Actions
    fun addLotAsOwner(
        name: String,
        address: String,
        hourlyRate: Double,
        dailyRate: Double,
        totalSlots: Int,
        hasEvCharger: Boolean,
        isCovered: Boolean,
        description: String,
        ownerName: String = "My Host Profile"
    ) {
        val newLot = ParkBuddyRepository.addOwnerLot(
            name = name,
            address = address,
            hourlyRate = hourlyRate,
            dailyRate = dailyRate,
            totalSlots = totalSlots,
            hasEvCharger = hasEvCharger,
            isCovered = isCovered,
            description = description,
            ownerName = ownerName
        )
        _activeModal.value = ActiveModal.NONE
        _snackBarMessage.value = "New parking lot '${newLot.name}' created with $totalSlots slots!"
    }

    fun resetStateOnLogout() {
        _activeModal.value = ActiveModal.NONE
        _selectedLot.value = null
        _selectedSlot.value = null
        _selectedPass.value = null
    }

    fun showSnackbar(message: String) {
        _snackBarMessage.value = message
    }

    fun toggleSlotByOwner(lotId: String, slotCode: String) {
        ParkBuddyRepository.toggleSlotAvailability(lotId, slotCode)
        _snackBarMessage.value = "Updated slot $slotCode status"
    }

    fun updateLotRate(lotId: String, newRate: Double) {
        ParkBuddyRepository.updateLotRate(lotId, newRate)
        _snackBarMessage.value = "Hourly rate updated to $${String.format("%.2f", newRate)}/hr"
    }

    fun setMapStyle(style: MapDisplayStyle) {
        _mapDisplayStyle.value = style
    }

    fun setCustomApiKey(key: String) {
        _mockApiKey.value = key
        _snackBarMessage.value = "Google Maps API key saved successfully"
    }

    fun clearSnackbar() {
        _snackBarMessage.value = null
    }
}
