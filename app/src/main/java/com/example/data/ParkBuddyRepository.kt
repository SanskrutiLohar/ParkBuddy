package com.example.data

import com.example.model.BookingPass
import com.example.model.MapFilterState
import com.example.model.OwnerStats
import com.example.model.ParkingLot
import com.example.model.ParkingSlot
import com.example.model.PassStatus
import com.example.model.SortOption
import com.example.model.SpotType
import com.example.model.UserRole
import com.example.model.VehicleType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object ParkBuddyRepository {

    private const val DEFAULT_OWNER_ID = "owner_default"

    private val _userRole = MutableStateFlow(UserRole.DRIVER)
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    private val _filterState = MutableStateFlow(MapFilterState())
    val filterState: StateFlow<MapFilterState> = _filterState.asStateFlow()

    private val _lots = MutableStateFlow<List<ParkingLot>>(emptyList())
    val lots: StateFlow<List<ParkingLot>> = _lots.asStateFlow()

    private val _passes = MutableStateFlow<List<BookingPass>>(emptyList())
    val passes: StateFlow<List<BookingPass>> = _passes.asStateFlow()

    init {
        initializeData()
    }

    private fun initializeData() {
        val initialLots = listOf(
            ParkingLot(
                id = "lot_1",
                name = "Grand Central SkyPark",
                address = "450 Lexington Ave, Central District",
                distanceKm = 0.4,
                latitude = 40.7527,
                longitude = -73.9772,
                hourlyRate = 4.50,
                dailyRate = 32.00,
                rating = 4.9,
                reviewCount = 348,
                totalSlots = 24,
                availableSlots = 14,
                amenities = listOf("EV Fast Charge (150kW)", "Covered Deck", "24/7 Security", "CCTV Monitored", "Valet Assist"),
                description = "Modern multi-tier covered garage directly opposite Grand Central. Automated license plate recognition gates and 8 rapid DC fast-chargers.",
                clearanceHeight = "2.3 m (7 ft 6 in)",
                operatingHours = "Open 24/7",
                ownerId = DEFAULT_OWNER_ID,
                ownerName = "SkyPark Urban Mobility",
                slots = generateSlotsForLot("lot_1", 24, hasEv = true, isCovered = true)
            ),
            ParkingLot(
                id = "lot_2",
                name = "Metro Plaza Covered Garage",
                address = "120 Pine Street, Financial Hub",
                distanceKm = 0.8,
                latitude = 40.7565,
                longitude = -73.9810,
                hourlyRate = 3.50,
                dailyRate = 25.00,
                rating = 4.7,
                reviewCount = 215,
                totalSlots = 18,
                availableSlots = 9,
                amenities = listOf("Covered Deck", "Accessible ADA", "CCTV Monitored", "Car Wash Onsite"),
                description = "Secure underground garage beneath Metro Plaza Tower. Well-lit parking bays with broad aisles and direct elevator access to street level.",
                clearanceHeight = "2.1 m (6 ft 11 in)",
                operatingHours = "5:30 AM - Midnight",
                ownerId = DEFAULT_OWNER_ID,
                ownerName = "Metro Parking Co.",
                slots = generateSlotsForLot("lot_2", 18, hasEv = false, isCovered = true)
            ),
            ParkingLot(
                id = "lot_3",
                name = "Tech Hub EV SuperPark",
                address = "88 Innovation Way, Silicon Quarter",
                distanceKm = 1.3,
                latitude = 40.7489,
                longitude = -73.9680,
                hourlyRate = 5.00,
                dailyRate = 35.00,
                rating = 4.9,
                reviewCount = 512,
                totalSlots = 20,
                availableSlots = 11,
                amenities = listOf("EV Fast Charge (150kW)", "Solar Canopy", "App Gate Sync", "24/7 Security", "Complimentary Air"),
                description = "State-of-the-art green mobility hub powered by solar canopies. Features 12 dedicated ultra-fast EV stalls and lounge with high-speed WiFi.",
                clearanceHeight = "2.5 m (8 ft 2 in)",
                operatingHours = "Open 24/7",
                ownerId = "owner_green_mobility",
                ownerName = "GreenGrid Parking",
                slots = generateSlotsForLot("lot_3", 20, hasEv = true, isCovered = true)
            ),
            ParkingLot(
                id = "lot_4",
                name = "Waterfront Harbor Open Lot",
                address = "300 Marina Boulevard, Pier 7",
                distanceKm = 2.1,
                latitude = 40.7600,
                longitude = -73.9980,
                hourlyRate = 2.50,
                dailyRate = 18.00,
                rating = 4.5,
                reviewCount = 142,
                totalSlots = 30,
                availableSlots = 21,
                amenities = listOf("Oversized SUV Friendly", "CCTV Monitored", "Easy Turnaround", "Near Ferry"),
                description = "Spacious outdoor surface lot situated right beside the waterfront boardwalk and ferry terminals. Best budget spot for large trucks and SUVs.",
                clearanceHeight = "Unlimited (Open Air)",
                operatingHours = "Open 24/7",
                ownerId = DEFAULT_OWNER_ID,
                ownerName = "Harbor City Parking",
                slots = generateSlotsForLot("lot_4", 30, hasEv = false, isCovered = false)
            ),
            ParkingLot(
                id = "lot_5",
                name = "Midtown Express Valet Bay",
                address = "750 Broadway, Arts & Theater",
                distanceKm = 2.7,
                latitude = 40.7445,
                longitude = -73.9890,
                hourlyRate = 6.00,
                dailyRate = 42.00,
                rating = 4.8,
                reviewCount = 389,
                totalSlots = 16,
                availableSlots = 5,
                amenities = listOf("Full Valet Service", "Covered Deck", "24/7 Security", "Car Wash Onsite", "Pre-heated Bay"),
                description = "Premium curbside valet drop-off. Professional staff parks your vehicle in our secured climate-controlled vault.",
                clearanceHeight = "2.2 m (7 ft 2 in)",
                operatingHours = "Open 24/7",
                ownerId = DEFAULT_OWNER_ID,
                ownerName = "Midtown Luxury Valet",
                slots = generateSlotsForLot("lot_5", 16, hasEv = true, isCovered = true)
            )
        )
        _lots.value = initialLots

        // Sample initial passes
        val now = System.currentTimeMillis()
        val samplePasses = listOf(
            BookingPass(
                id = "pass_active_1",
                ticketNumber = "PB-94281",
                lotId = "lot_1",
                lotName = "Grand Central SkyPark",
                lotAddress = "450 Lexington Ave, Central District",
                slotCode = "A-03",
                slotType = SpotType.EV_CHARGING,
                vehiclePlate = "7XYZ-982",
                vehicleType = VehicleType.EV,
                startTimeMillis = now - (45 * 60 * 1000L),
                durationMinutes = 180, // 3 hours
                endTimeMillis = now + (135 * 60 * 1000L),
                basePrice = 13.50,
                serviceFee = 1.25,
                discountApplied = 2.00,
                totalPaid = 12.75,
                status = PassStatus.ACTIVE,
                qrPayload = "PARKBUDDY|LOT1|SLOTA03|PB-94281|VALID",
                paymentMethod = "Apple Pay (•••• 8912)"
            ),
            BookingPass(
                id = "pass_past_1",
                ticketNumber = "PB-81044",
                lotId = "lot_2",
                lotName = "Metro Plaza Covered Garage",
                lotAddress = "120 Pine Street, Financial Hub",
                slotCode = "B-02",
                slotType = SpotType.STANDARD,
                vehiclePlate = "7XYZ-982",
                vehicleType = VehicleType.SEDAN,
                startTimeMillis = now - (28 * 60 * 60 * 1000L),
                durationMinutes = 120,
                endTimeMillis = now - (26 * 60 * 60 * 1000L),
                basePrice = 7.00,
                serviceFee = 1.00,
                discountApplied = 0.00,
                totalPaid = 8.00,
                status = PassStatus.COMPLETED,
                qrPayload = "PARKBUDDY|LOT2|SLOTB02|PB-81044|EXPIRED",
                paymentMethod = "Visa (•••• 4242)"
            )
        )
        _passes.value = samplePasses
    }

    private fun generateSlotsForLot(
        lotId: String,
        total: Int,
        hasEv: Boolean,
        isCovered: Boolean
    ): List<ParkingSlot> {
        val list = mutableListOf<ParkingSlot>()
        val rows = listOf("A", "B", "C", "D")
        var currentCount = 0

        for (row in rows) {
            val perRow = (total / rows.size).coerceAtLeast(4)
            for (num in 1..perRow) {
                if (currentCount >= total) break
                currentCount++

                val code = "$row-0$num"
                val type = when {
                    num == 1 -> SpotType.ACCESSIBLE
                    hasEv && (num == 2 || num == 3) -> SpotType.EV_CHARGING
                    isCovered -> SpotType.COVERED
                    else -> SpotType.STANDARD
                }

                // Deterministically make some slots occupied for realistic visual layout
                val isOccupied = (currentCount % 3 == 0) || (currentCount == 5)
                val dummyPlate = if (isOccupied) "CA-${(100..999).random()}-${('A'..'Z').random()}${('A'..'Z').random()}" else null

                list.add(
                    ParkingSlot(
                        id = "${lotId}_slot_$code",
                        slotCode = code,
                        floorLevel = if (row in listOf("A", "B")) "Floor 1 (Ground)" else "Floor 2 (Deck)",
                        type = type,
                        isAvailable = !isOccupied,
                        priceMultiplier = if (type == SpotType.EV_CHARGING) 1.25 else 1.0,
                        occupiedPlate = dummyPlate,
                        occupiedUntilMillis = if (isOccupied) System.currentTimeMillis() + 3600000L else null
                    )
                )
            }
        }
        return list
    }

    fun setUserRole(role: UserRole) {
        _userRole.value = role
    }

    fun updateFilters(update: (MapFilterState) -> MapFilterState) {
        _filterState.value = update(_filterState.value)
    }

    fun bookSlot(
        lotId: String,
        slotCode: String,
        vehiclePlate: String,
        vehicleType: VehicleType,
        durationMinutes: Int,
        promoCode: String?
    ): BookingPass? {
        val currentLots = _lots.value.toMutableList()
        val lotIndex = currentLots.indexOfFirst { it.id == lotId }
        if (lotIndex == -1) return null

        val lot = currentLots[lotIndex]
        val slotIndex = lot.slots.indexOfFirst { it.slotCode == slotCode }
        if (slotIndex == -1) return null

        val slot = lot.slots[slotIndex]
        if (!slot.isAvailable) return null

        // Mark slot as occupied
        val updatedSlot = slot.copy(
            isAvailable = false,
            occupiedPlate = vehiclePlate.uppercase().trim(),
            occupiedUntilMillis = System.currentTimeMillis() + (durationMinutes * 60 * 1000L)
        )
        val updatedSlots = lot.slots.toMutableList().apply { set(slotIndex, updatedSlot) }
        val updatedLot = lot.copy(
            slots = updatedSlots,
            availableSlots = updatedSlots.count { it.isAvailable }
        )
        currentLots[lotIndex] = updatedLot
        _lots.value = currentLots

        // Pricing calculation
        val hours = (durationMinutes / 60.0).coerceAtLeast(0.5)
        val basePrice = lot.hourlyRate * hours * slot.priceMultiplier
        val serviceFee = 1.00
        val discount = if (!promoCode.isNullOrBlank() && promoCode.trim().uppercase() in listOf("PARKBUDDY10", "BUDDY20", "SAVE5")) {
            (basePrice * 0.20).coerceAtLeast(1.50)
        } else {
            0.0
        }
        val total = (basePrice + serviceFee - discount).coerceAtLeast(1.0)

        val ticketNum = "PB-" + (10000..99999).random()
        val pass = BookingPass(
            id = UUID.randomUUID().toString(),
            ticketNumber = ticketNum,
            lotId = lot.id,
            lotName = lot.name,
            lotAddress = lot.address,
            slotCode = slot.slotCode,
            slotType = slot.type,
            vehiclePlate = vehiclePlate.uppercase().trim(),
            vehicleType = vehicleType,
            startTimeMillis = System.currentTimeMillis(),
            durationMinutes = durationMinutes,
            endTimeMillis = System.currentTimeMillis() + (durationMinutes * 60 * 1000L),
            basePrice = basePrice,
            serviceFee = serviceFee,
            discountApplied = discount,
            totalPaid = total,
            status = PassStatus.ACTIVE,
            qrPayload = "PARKBUDDY|LOT:${lot.id}|SLOT:${slot.slotCode}|TICKET:$ticketNum|VALID",
            paymentMethod = "Apple Pay / Google Pay (Verified)"
        )

        _passes.value = listOf(pass) + _passes.value
        return pass
    }

    fun extendPass(passId: String, extraMinutes: Int) {
        val currentPasses = _passes.value.toMutableList()
        val index = currentPasses.indexOfFirst { it.id == passId }
        if (index != -1) {
            val pass = currentPasses[index]
            val extraHours = extraMinutes / 60.0
            val extraCost = 4.0 * extraHours
            val updated = pass.copy(
                durationMinutes = pass.durationMinutes + extraMinutes,
                endTimeMillis = pass.endTimeMillis + (extraMinutes * 60 * 1000L),
                totalPaid = pass.totalPaid + extraCost
            )
            currentPasses[index] = updated
            _passes.value = currentPasses
        }
    }

    fun cancelPass(passId: String) {
        val currentPasses = _passes.value.toMutableList()
        val index = currentPasses.indexOfFirst { it.id == passId }
        if (index != -1) {
            val pass = currentPasses[index]
            val updated = pass.copy(status = PassStatus.CANCELLED)
            currentPasses[index] = updated
            _passes.value = currentPasses

            // Release slot back to available
            releaseSlot(pass.lotId, pass.slotCode)
        }
    }

    private fun releaseSlot(lotId: String, slotCode: String) {
        val currentLots = _lots.value.toMutableList()
        val lotIndex = currentLots.indexOfFirst { it.id == lotId }
        if (lotIndex != -1) {
            val lot = currentLots[lotIndex]
            val slotIndex = lot.slots.indexOfFirst { it.slotCode == slotCode }
            if (slotIndex != -1) {
                val slot = lot.slots[slotIndex]
                val updatedSlot = slot.copy(
                    isAvailable = true,
                    occupiedPlate = null,
                    occupiedUntilMillis = null
                )
                val updatedSlots = lot.slots.toMutableList().apply { set(slotIndex, updatedSlot) }
                currentLots[lotIndex] = lot.copy(
                    slots = updatedSlots,
                    availableSlots = updatedSlots.count { it.isAvailable }
                )
                _lots.value = currentLots
            }
        }
    }

    // Owner operations
    fun addOwnerLot(
        name: String,
        address: String,
        hourlyRate: Double,
        dailyRate: Double,
        totalSlots: Int,
        hasEvCharger: Boolean,
        isCovered: Boolean,
        description: String,
        ownerName: String = "My Host Profile"
    ): ParkingLot {
        val newLotId = "lot_" + UUID.randomUUID().toString().take(6)
        val amenitiesList = mutableListOf<String>()
        if (hasEvCharger) amenitiesList.add("EV Fast Charge (150kW)")
        if (isCovered) amenitiesList.add("Covered Deck")
        amenitiesList.addAll(listOf("24/7 Security", "CCTV Monitored", "App Access"))

        val slots = generateSlotsForLot(newLotId, totalSlots, hasEvCharger, isCovered)
        val newLot = ParkingLot(
            id = newLotId,
            name = name.ifBlank { "My Parking Facility" },
            address = address.ifBlank { "100 Broadway Ave" },
            distanceKm = 1.0,
            latitude = 40.7500 + (Math.random() - 0.5) * 0.02,
            longitude = -73.9800 + (Math.random() - 0.5) * 0.02,
            hourlyRate = hourlyRate.coerceAtLeast(1.0),
            dailyRate = dailyRate.coerceAtLeast(10.0),
            rating = 5.0,
            reviewCount = 1,
            totalSlots = totalSlots,
            availableSlots = slots.count { it.isAvailable },
            amenities = amenitiesList,
            description = description.ifBlank { "Newly registered private parking facility managed via ParkBuddy Owner Dashboard." },
            clearanceHeight = if (isCovered) "2.3 m (7 ft 6 in)" else "Open Air",
            operatingHours = "Open 24/7",
            ownerId = DEFAULT_OWNER_ID,
            ownerName = ownerName.ifBlank { "My Host Profile" },
            slots = slots
        )

        _lots.value = listOf(newLot) + _lots.value
        return newLot
    }

    fun toggleSlotAvailability(lotId: String, slotCode: String) {
        val currentLots = _lots.value.toMutableList()
        val lotIndex = currentLots.indexOfFirst { it.id == lotId }
        if (lotIndex != -1) {
            val lot = currentLots[lotIndex]
            val slotIndex = lot.slots.indexOfFirst { it.slotCode == slotCode }
            if (slotIndex != -1) {
                val slot = lot.slots[slotIndex]
                val newAvailable = !slot.isAvailable
                val updatedSlot = slot.copy(
                    isAvailable = newAvailable,
                    occupiedPlate = if (!newAvailable) "RESERVED" else null
                )
                val updatedSlots = lot.slots.toMutableList().apply { set(slotIndex, updatedSlot) }
                currentLots[lotIndex] = lot.copy(
                    slots = updatedSlots,
                    availableSlots = updatedSlots.count { it.isAvailable }
                )
                _lots.value = currentLots
            }
        }
    }

    fun updateLotRate(lotId: String, newHourlyRate: Double) {
        val currentLots = _lots.value.toMutableList()
        val lotIndex = currentLots.indexOfFirst { it.id == lotId }
        if (lotIndex != -1) {
            currentLots[lotIndex] = currentLots[lotIndex].copy(
                hourlyRate = newHourlyRate.coerceAtLeast(0.50),
                dailyRate = (newHourlyRate * 7.5).coerceAtLeast(5.0)
            )
            _lots.value = currentLots
        }
    }

    fun getOwnerStats(): OwnerStats {
        val ownerLots = _lots.value.filter { it.ownerId == DEFAULT_OWNER_ID }
        val totalSpaces = ownerLots.sumOf { it.totalSlots }
        val availableSpaces = ownerLots.sumOf { it.availableSlots }
        val occupiedSpaces = totalSpaces - availableSpaces
        val occupancyRate = if (totalSpaces > 0) ((occupiedSpaces.toDouble() / totalSpaces) * 100).toInt() else 0

        // Owner's revenue calculated from booked passes + hourly estimates
        val ownerPasses = _passes.value.filter { pass ->
            ownerLots.any { it.id == pass.lotId }
        }
        val passRevenue = ownerPasses.sumOf { it.totalPaid }
        val estimatedDaily = occupiedSpaces * 14.50

        return OwnerStats(
            totalEarnings = 428.50 + passRevenue,
            activeReservations = ownerPasses.count { it.status == PassStatus.ACTIVE },
            totalSpaces = totalSpaces,
            occupiedSpaces = occupiedSpaces,
            occupancyRate = occupancyRate,
            todayRevenue = 112.00 + (passRevenue * 0.6)
        )
    }

    fun getFilteredLots(): List<ParkingLot> {
        val filter = _filterState.value
        return _lots.value.filter { lot ->
            val matchesQuery = filter.searchQuery.isBlank() ||
                    lot.name.contains(filter.searchQuery, ignoreCase = true) ||
                    lot.address.contains(filter.searchQuery, ignoreCase = true) ||
                    lot.amenities.any { it.contains(filter.searchQuery, ignoreCase = true) }

            val matchesEV = !filter.filterOnlyEV || lot.amenities.any { it.contains("EV", ignoreCase = true) }
            val matchesCovered = !filter.filterOnlyCovered || lot.amenities.any { it.contains("Covered", ignoreCase = true) }
            val matchesAvailable = !filter.filterOnlyAvailable || lot.availableSlots > 0
            val matchesPrice = lot.hourlyRate <= filter.maxHourlyRate

            matchesQuery && matchesEV && matchesCovered && matchesAvailable && matchesPrice
        }.sortedWith { a, b ->
            when (filter.sortOption) {
                SortOption.NEAREST -> a.distanceKm.compareTo(b.distanceKm)
                SortOption.PRICE_LOW -> a.hourlyRate.compareTo(b.hourlyRate)
                SortOption.RATING -> b.rating.compareTo(a.rating)
            }
        }
    }
}
