package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.AuthRepository
import com.example.data.auth.AuthResult
import com.example.data.auth.ParkBuddyDatabase
import com.example.model.UserRole
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AuthRepositoryTest {

    private lateinit var database: ParkBuddyDatabase
    private lateinit var authRepository: AuthRepository
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, ParkBuddyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = context.getSharedPreferences("test_parkbuddy_session", Context.MODE_PRIVATE)
        authRepository = AuthRepository(database.userDao(), prefs)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `sign up succeeds with valid credentials`() = runTest {
        val result = authRepository.signUp(
            fullName = "Sarah Connor",
            email = "sarah@skynet.com",
            phone = "5551234567",
            password = "SecretPassword1",
            role = UserRole.DRIVER
        )

        assertTrue("Sign up should return Success", result is AuthResult.Success)
        val success = result as AuthResult.Success
        assertEquals("Sarah Connor", success.user.fullName)
        assertEquals("sarah@skynet.com", success.user.email)
        assertEquals(UserRole.DRIVER.name, success.user.role)
        assertTrue(success.isNewAccount)
    }

    @Test
    fun `duplicate email sign up fails`() = runTest {
        // First sign up
        val firstResult = authRepository.signUp(
            fullName = "John Doe",
            email = "john@example.com",
            phone = null,
            password = "Password123",
            role = UserRole.DRIVER
        )
        assertTrue(firstResult is AuthResult.Success)

        // Attempt second sign up with same email (different case and spaces)
        val duplicateResult = authRepository.signUp(
            fullName = "John Duplicate",
            email = " JOHN@example.com ",
            phone = null,
            password = "Password456",
            role = UserRole.OWNER
        )

        assertTrue("Duplicate registration should return Error", duplicateResult is AuthResult.Error)
        val error = duplicateResult as AuthResult.Error
        assertTrue(error.message.contains("already registered", ignoreCase = true))
    }

    @Test
    fun `login with correct password and matching role succeeds`() = runTest {
        val password = "SecurePassword99"
        authRepository.signUp(
            fullName = "Marcus Vance",
            email = "marcus@domain.com",
            phone = null,
            password = password,
            role = UserRole.OWNER
        )

        val loginResult = authRepository.login(
            email = "marcus@domain.com",
            password = password,
            role = UserRole.OWNER,
            rememberMe = true
        )

        assertTrue("Login should succeed", loginResult is AuthResult.Success)
        val user = (loginResult as AuthResult.Success).user
        assertEquals("Marcus Vance", user.fullName)
        assertEquals(UserRole.OWNER.name, user.role)
    }

    @Test
    fun `login with wrong password fails without revealing detail`() = runTest {
        authRepository.signUp(
            fullName = "Alice Smith",
            email = "alice@domain.com",
            phone = null,
            password = "RealPassword123",
            role = UserRole.DRIVER
        )

        val loginResult = authRepository.login(
            email = "alice@domain.com",
            password = "WrongPassword999",
            role = UserRole.DRIVER
        )

        assertTrue("Wrong password should return Error", loginResult is AuthResult.Error)
        val error = loginResult as AuthResult.Error
        assertEquals("Incorrect email or password", error.message)
    }

    @Test
    fun `login with correct password but wrong role returns RoleMismatch`() = runTest {
        val password = "OwnerPassword123"
        authRepository.signUp(
            fullName = "Robert Owner",
            email = "robert@owner.com",
            phone = null,
            password = password,
            role = UserRole.OWNER
        )

        // User tries logging in with correct credentials but selects DRIVER role
        val loginResult = authRepository.login(
            email = "robert@owner.com",
            password = password,
            role = UserRole.DRIVER
        )

        assertTrue("Role mismatch should be identified", loginResult is AuthResult.RoleMismatch)
        val mismatch = loginResult as AuthResult.RoleMismatch
        assertEquals("Parking Owner", mismatch.actualRole)
    }

    @Test
    fun `passwords are never stored in plain text in database`() = runTest {
        val rawPassword = "SuperSecretPassword123!"
        authRepository.signUp(
            fullName = "Clark Kent",
            email = "clark@dailyplanet.com",
            phone = null,
            password = rawPassword,
            role = UserRole.DRIVER
        )

        val storedUser = database.userDao().findByEmail("clark@dailyplanet.com")
        assertNotNull("User must be stored in database", storedUser)
        assertNotEquals("Password must NOT equal raw password", rawPassword, storedUser!!.passwordHash)
        assertFalse("Password hash must not contain raw password string", storedUser.passwordHash.contains(rawPassword))
        assertTrue("Salt must be stored for PBKDF2 verification", storedUser.salt.isNotBlank())
        assertTrue("Hash must be a valid non-empty string", storedUser.passwordHash.isNotBlank())
    }
}
