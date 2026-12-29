package com.example.data.auth

import android.content.Context
import android.content.SharedPreferences
import com.example.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class AuthResult {
    data class Success(val user: UserEntity, val isNewAccount: Boolean = false) : AuthResult()
    data class Error(val message: String) : AuthResult()
    data class RoleMismatch(val actualRole: String) : AuthResult()
}

class AuthRepository(
    private val userDao: UserDao,
    private val sharedPreferences: SharedPreferences? = null
) {

    companion object {
        private const val PREFS_NAME = "parkbuddy_session"
        private const val KEY_USER_ID = "logged_in_user_id"
        private const val KEY_REMEMBER_ME = "remember_me"

        @Volatile
        private var INSTANCE: AuthRepository? = null

        fun getInstance(context: Context): AuthRepository {
            return INSTANCE ?: synchronized(this) {
                val db = ParkBuddyDatabase.getInstance(context)
                val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val instance = AuthRepository(db.userDao(), prefs)
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun seedDemoAccountsIfEmpty() = withContext(Dispatchers.IO) {
        val existingDriver = userDao.findByEmail("driver@parkbuddy.com")
        if (existingDriver == null) {
            val driverSalt = SecurityUtils.generateSalt()
            val driverHash = SecurityUtils.hashPassword("Driver@123", driverSalt)
            userDao.insert(
                UserEntity(
                    fullName = "Alex Mercer",
                    email = "driver@parkbuddy.com",
                    phone = "5551234567",
                    passwordHash = driverHash,
                    salt = driverSalt,
                    role = UserRole.DRIVER.name
                )
            )
        }

        val existingOwner = userDao.findByEmail("owner@parkbuddy.com")
        if (existingOwner == null) {
            val ownerSalt = SecurityUtils.generateSalt()
            val ownerHash = SecurityUtils.hashPassword("Owner@123", ownerSalt)
            userDao.insert(
                UserEntity(
                    fullName = "Elena Vance",
                    email = "owner@parkbuddy.com",
                    phone = "5559876543",
                    passwordHash = ownerHash,
                    salt = ownerSalt,
                    role = UserRole.OWNER.name
                )
            )
        }
    }

    suspend fun signUp(
        fullName: String,
        email: String,
        phone: String?,
        password: String,
        role: UserRole
    ): AuthResult = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()

        // Check if email already registered
        val existing = userDao.findByEmail(cleanEmail)
        if (existing != null) {
            return@withContext AuthResult.Error("This email address is already registered.")
        }

        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(password, salt)

        val newUser = UserEntity(
            fullName = fullName.trim(),
            email = cleanEmail,
            phone = phone?.trim()?.ifBlank { null },
            passwordHash = hash,
            salt = salt,
            role = role.name
        )

        val insertedId = userDao.insert(newUser)
        val createdUser = newUser.copy(id = insertedId)

        // Automatically persist session on sign up
        sharedPreferences?.edit()?.apply {
            putLong(KEY_USER_ID, insertedId)
            putBoolean(KEY_REMEMBER_ME, true)
            apply()
        }

        AuthResult.Success(createdUser, isNewAccount = true)
    }

    suspend fun login(
        email: String,
        password: String,
        role: UserRole,
        rememberMe: Boolean = false
    ): AuthResult = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()

        val user = userDao.findByEmail(cleanEmail)
        if (user == null) {
            return@withContext AuthResult.Error("Incorrect email or password")
        }

        val isPasswordValid = SecurityUtils.verifyPassword(password, user.salt, user.passwordHash)
        if (!isPasswordValid) {
            return@withContext AuthResult.Error("Incorrect email or password")
        }

        // Check role match
        if (user.role != role.name) {
            val displayRole = if (user.role == UserRole.DRIVER.name) "Driver" else "Parking Owner"
            return@withContext AuthResult.RoleMismatch(displayRole)
        }

        // Save session if rememberMe checked
        if (rememberMe) {
            sharedPreferences?.edit()?.apply {
                putLong(KEY_USER_ID, user.id)
                putBoolean(KEY_REMEMBER_ME, true)
                apply()
            }
        } else {
            sharedPreferences?.edit()?.apply {
                remove(KEY_USER_ID)
                remove(KEY_REMEMBER_ME)
                apply()
            }
        }

        AuthResult.Success(user, isNewAccount = false)
    }

    suspend fun currentUser(): UserEntity? = withContext(Dispatchers.IO) {
        val isRemembered = sharedPreferences?.getBoolean(KEY_REMEMBER_ME, false) ?: false
        if (!isRemembered) return@withContext null

        val userId = sharedPreferences?.getLong(KEY_USER_ID, -1L) ?: -1L
        if (userId <= 0) return@withContext null

        userDao.findById(userId)
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        sharedPreferences?.edit()?.clear()?.apply()
    }
}
