package com.example.domain.repository

import android.app.Activity

import com.example.domain.model.CaptainMode
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.StateFlow

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class PendingApproval(val messageAr: String, val messageEn: String) : AuthResult()
    data class Error(val messageAr: String, val messageEn: String) : AuthResult()
}

interface AuthRepository {
    val currentUser: StateFlow<User?>
    val firebaseUid: StateFlow<String?>
    val selectedRole: StateFlow<UserRole>

    fun setSelectedRole(role: UserRole)
    suspend fun login(phoneOrEmail: String, pinOrPassword: String): AuthResult
    suspend fun signInWithGoogle(activity: Activity): AuthResult

    /**
     * Create a Firebase account with email and password (the free sign-up path) and continue
     * straight into the role the user picked. Customers get their /users profile written here;
     * captains and restaurants submit a role request for admin approval.
     */
    suspend fun registerWithEmail(
        email: String,
        password: String,
        fullName: String,
        phone: String
    ): AuthResult = AuthResult.Error(
        messageAr = "إنشاء الحساب بالبريد الإلكتروني غير متاح.",
        messageEn = "Email sign-up is unavailable."
    )
    suspend fun completePhoneSignIn(firebaseUser: FirebaseUser): AuthResult = AuthResult.Error(
        messageAr = "تسجيل الدخول برقم الهاتف غير متاح.",
        messageEn = "Phone sign-in is unavailable."
    )
    suspend fun hasAdminClaim(): Boolean
    suspend fun registerCustomer(fullName: String, phone: String, city: String, district: String): AuthResult
    suspend fun registerRestaurant(businessName: String, managerName: String, phone: String, commercialRegister: String, address: String): AuthResult
    suspend fun registerCaptain(fullName: String, phone: String, nationalId: String, vehicleType: String, captainMode: CaptainMode): AuthResult
    suspend fun logout()
    fun quickSwitchRole(role: UserRole)
}
