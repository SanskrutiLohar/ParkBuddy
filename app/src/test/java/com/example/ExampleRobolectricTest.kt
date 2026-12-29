package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ParkBuddyRepository
import com.example.model.PassStatus
import com.example.model.VehicleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context verifies ParkBuddy app name`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ParkBuddy", appName)
    }

    @Test
    fun `test repository loads lots and filters by EV charging`() {
        val lots = ParkBuddyRepository.lots.value
        assertTrue("Repository should have initial parking lots", lots.isNotEmpty())

        val firstLot = lots.first()
        assertNotNull(firstLot.name)
        assertTrue(firstLot.slots.isNotEmpty())

        // Test filtering
        ParkBuddyRepository.updateFilters { it.copy(filterOnlyEV = true) }
        val evLots = ParkBuddyRepository.getFilteredLots()
        assertTrue(evLots.all { it.amenities.any { amenity -> amenity.contains("EV") } })
    }

    @Test
    fun `test booking a parking slot updates slot and issues active pass`() {
        val lot = ParkBuddyRepository.lots.value.first()
        val availableSlot = lot.slots.first { it.isAvailable }

        val pass = ParkBuddyRepository.bookSlot(
            lotId = lot.id,
            slotCode = availableSlot.slotCode,
            vehiclePlate = "NY-TEST-100",
            vehicleType = VehicleType.EV,
            durationMinutes = 120,
            promoCode = "PARKBUDDY10"
        )

        assertNotNull("Booking pass must be created", pass)
        assertEquals(PassStatus.ACTIVE, pass!!.status)
        assertEquals(availableSlot.slotCode, pass.slotCode)
        assertTrue(pass.discountApplied > 0)

        // Verify slot is now occupied
        val updatedLot = ParkBuddyRepository.lots.value.first { it.id == lot.id }
        val updatedSlot = updatedLot.slots.first { it.slotCode == availableSlot.slotCode }
        assertEquals(false, updatedSlot.isAvailable)
    }

    @Test
    fun `test owner can add new lot and toggle slot availability`() {
        val initialLotCount = ParkBuddyRepository.lots.value.size
        val newLot = ParkBuddyRepository.addOwnerLot(
            name = "Test Plaza Garage",
            address = "500 Test Avenue",
            hourlyRate = 5.0,
            dailyRate = 35.0,
            totalSlots = 8,
            hasEvCharger = true,
            isCovered = true,
            description = "Test automated lot"
        )

        assertEquals("Test Plaza Garage", newLot.name)
        assertEquals(initialLotCount + 1, ParkBuddyRepository.lots.value.size)

        // Toggle first slot
        val firstSlotCode = newLot.slots.first().slotCode
        val wasAvailable = newLot.slots.first().isAvailable
        ParkBuddyRepository.toggleSlotAvailability(newLot.id, firstSlotCode)

        val updatedLot = ParkBuddyRepository.lots.value.first { it.id == newLot.id }
        val toggledSlot = updatedLot.slots.first { it.slotCode == firstSlotCode }
        assertEquals(!wasAvailable, toggledSlot.isAvailable)
    }
}
