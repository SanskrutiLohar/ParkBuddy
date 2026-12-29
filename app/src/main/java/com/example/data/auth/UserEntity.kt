package com.example.data.auth

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val passwordHash: String,
    val salt: String,
    val role: String, // Stored as UserRole name (DRIVER or OWNER)
    val createdAt: Long = System.currentTimeMillis()
)
