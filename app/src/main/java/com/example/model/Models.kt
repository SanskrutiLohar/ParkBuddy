package com.example.model

enum class UserRole {
    DRIVER,
    OWNER
}

enum class SpotType(val label: String, val iconDescription: String) {
    STANDARD("Standard", "Regular Parking Slot"),
    EV_CHARGING("EV Fast Charge", "Electric Vehicle Charger Slot"),
    ACCESSIBLE("Accessible", "ADA / Accessible Reserved"),
    COVERED("Covered Deck", "Weather Protected Covered Slot"),
    COMPACT("Compact Only", "Compact / Motorcycle Slot")
}

enum class VehicleType(val label: String, val badge: String) {
    SEDAN("Sedan", "🚗"),
    SUV("SUV / Truck", "🚙"),
    EV("Electric (EV)", "⚡"),
    COMPACT("Compact", "🚙"),
    MOTORCYCLE("Motorcycle", "🏍️")
}

enum class PassStatus {
    ACTIVE,
    UPCOMING,
    COMPLETED,
    CANCELLED
}

enum class SortOption(val label: String) {
    NEAREST("Nearest"),
    PRICE_LOW("Lowest Price"),
    RATING("Top Rated")
}

data class ParkingSlot(
    val id: String,
    val slotCode: String, // e.g. "A-01", "B-03"
    val floorLevel: String, // e.g. "Level 1", "Basement"
    val type: SpotType,
    val isAvailable: Boolean,
    val priceMultiplier: Double = 1.0,
    val occupiedPlate: String? = null,
    val occupiedUntilMillis: Long? = null
)

data class ParkingLot(
    val id: String,
    val name: String,
    val address: String,
    val distanceKm: Double,
    val latitude: Double, // Normalized map coords or simulated lat/long
    val longitude: Double,
    val hourlyRate: Double,
    val dailyRate: Double,
    val rating: Double,
    val reviewCount: Int,
    val totalSlots: Int,
    val availableSlots: Int,
    val amenities: List<String>,
    val description: String,
    val clearanceHeight: String = "2.2 m (7 ft 2 in)",
    val operatingHours: String = "24/7 Access",
    val ownerId: String = "owner_default",
    val ownerName: String = "ParkBuddy Premier",
    val slots: List<ParkingSlot> = emptyList(),
    val tags: List<String> = emptyList()
)

data class BookingPass(
    val id: String,
    val ticketNumber: String,
    val lotId: String,
    val lotName: String,
    val lotAddress: String,
    val slotCode: String,
    val slotType: SpotType,
    val vehiclePlate: String,
    val vehicleType: VehicleType,
    val startTimeMillis: Long,
    val durationMinutes: Int,
    val endTimeMillis: Long,
    val basePrice: Double,
    val serviceFee: Double,
    val discountApplied: Double,
    val totalPaid: Double,
    val status: PassStatus,
    val qrPayload: String,
    val paymentMethod: String = "Apple Pay / Card (••• 4242)"
)

data class MapFilterState(
    val searchQuery: String = "",
    val selectedVehicleType: VehicleType = VehicleType.SEDAN,
    val filterOnlyEV: Boolean = false,
    val filterOnlyCovered: Boolean = false,
    val filterOnlyAvailable: Boolean = false,
    val maxHourlyRate: Double = 30.0,
    val sortOption: SortOption = SortOption.NEAREST
)

data class OwnerStats(
    val totalEarnings: Double,
    val activeReservations: Int,
    val totalSpaces: Int,
    val occupiedSpaces: Int,
    val occupancyRate: Int,
    val todayRevenue: Double
)
