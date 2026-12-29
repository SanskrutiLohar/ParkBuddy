package com.example.data.firestore

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.BookingPass
import com.example.model.ParkingLot
import com.example.model.PassStatus
import com.example.model.SpotType
import com.example.model.VehicleType
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

private const val TAG = "FirestoreParkingSync"

class FirestoreParkingSync(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private var passesListener: ListenerRegistration? = null

    suspend fun saveUserProfile(
        userId: String,
        fullName: String,
        email: String,
        role: String
    ) {
        try {
            val userMap = mapOf(
                "fullName" to fullName,
                "email" to email.trim().lowercase(),
                "role" to role,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).set(userMap, SetOptions.merge()).await()
            Log.d(TAG, "User profile synced to Firestore: $userId")
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing user profile to Firestore", e)
        }
    }

    suspend fun saveLot(lot: ParkingLot, ownerUid: String) {
        try {
            val lotMap = mapOf(
                "name" to lot.name,
                "address" to lot.address,
                "hourlyRate" to lot.hourlyRate,
                "dailyRate" to lot.dailyRate,
                "totalSlots" to lot.totalSlots,
                "availableSlots" to lot.availableSlots,
                "amenities" to lot.amenities,
                "clearanceHeight" to lot.clearanceHeight,
                "ownerId" to ownerUid,
                "ownerName" to lot.ownerName,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("lots").document(lot.id).set(lotMap).await()
            Log.d(TAG, "Lot ${lot.id} saved to Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving lot to Firestore", e)
        }
    }

    suspend fun saveBookingPass(pass: BookingPass, userUid: String) {
        try {
            val passMap = mapOf(
                "ticketNumber" to pass.ticketNumber,
                "lotId" to pass.lotId,
                "lotName" to pass.lotName,
                "lotAddress" to pass.lotAddress,
                "slotCode" to pass.slotCode,
                "slotType" to pass.slotType.name,
                "vehiclePlate" to pass.vehiclePlate,
                "vehicleType" to pass.vehicleType.name,
                "startTimeMillis" to pass.startTimeMillis,
                "durationMinutes" to pass.durationMinutes,
                "endTimeMillis" to pass.endTimeMillis,
                "basePrice" to pass.basePrice,
                "serviceFee" to pass.serviceFee,
                "discountApplied" to pass.discountApplied,
                "totalPaid" to pass.totalPaid,
                "status" to pass.status.name,
                "qrPayload" to pass.qrPayload,
                "userId" to userUid,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("passes").document(pass.id).set(passMap).await()
            Log.d(TAG, "Booking pass ${pass.id} synced to Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving booking pass to Firestore", e)
        }
    }

    fun startListeningToPasses(
        userId: String,
        onPassesUpdated: (List<BookingPass>) -> Unit
    ) {
        stopListening()
        passesListener = db.collection("passes")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error observing passes from Firestore", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val passes = snapshot.documents.mapNotNull { doc ->
                        try {
                            BookingPass(
                                id = doc.id,
                                ticketNumber = doc.getString("ticketNumber") ?: "PB-00000",
                                lotId = doc.getString("lotId") ?: "lot_1",
                                lotName = doc.getString("lotName") ?: "Parking Facility",
                                lotAddress = doc.getString("lotAddress") ?: "",
                                slotCode = doc.getString("slotCode") ?: "A-01",
                                slotType = try {
                                    SpotType.valueOf(doc.getString("slotType") ?: "STANDARD")
                                } catch (e: Exception) {
                                    SpotType.STANDARD
                                },
                                vehiclePlate = doc.getString("vehiclePlate") ?: "UNKNOWN",
                                vehicleType = try {
                                    VehicleType.valueOf(doc.getString("vehicleType") ?: "SEDAN")
                                } catch (e: Exception) {
                                    VehicleType.SEDAN
                                },
                                startTimeMillis = doc.getLong("startTimeMillis") ?: System.currentTimeMillis(),
                                durationMinutes = (doc.getLong("durationMinutes") ?: 120L).toInt(),
                                endTimeMillis = doc.getLong("endTimeMillis") ?: (System.currentTimeMillis() + 7200000L),
                                basePrice = doc.getDouble("basePrice") ?: 5.0,
                                serviceFee = doc.getDouble("serviceFee") ?: 1.0,
                                discountApplied = doc.getDouble("discountApplied") ?: 0.0,
                                totalPaid = doc.getDouble("totalPaid") ?: 6.0,
                                status = try {
                                    PassStatus.valueOf(doc.getString("status") ?: "ACTIVE")
                                } catch (e: Exception) {
                                    PassStatus.ACTIVE
                                },
                                qrPayload = doc.getString("qrPayload") ?: "PARKBUDDY|VALID"
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (passes.isNotEmpty()) {
                        onPassesUpdated(passes)
                    }
                }
            }
    }

    fun stopListening() {
        passesListener?.remove()
        passesListener = null
    }
}
