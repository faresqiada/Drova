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

    /** The application was reviewed and refused; the reason is shown to the applicant. */
    data class ApplicationRejected(val messageAr: String, val messageEn: String) : AuthResult()

    /** Signed in, but this account has no profile yet: the app has to collect it before entry. */
    data class NeedsProfile(val role: UserRole) : AuthResult()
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
    /**
     * Rebuilds the in-memory session from the Firebase user Android already keeps on disk, so a
     * restart or a swipe from the recents list does not sign the account out. Null when nobody is
     * signed in; any other outcome means the stored session could not be trusted.
     */
    suspend fun restoreSession(): AuthResult? = null

    suspend fun hasAdminClaim(): Boolean
    suspend fun registerCustomer(fullName: String, phone: String, city: String, district: String): AuthResult
    suspend fun registerRestaurant(businessName: String, managerName: String, phone: String, commercialRegister: String, address: String): AuthResult
    suspend fun registerCaptain(fullName: String, phone: String, nationalId: String, vehicleType: String, captainMode: CaptainMode): AuthResult
    /** Writes the customer's profile (name, phone, full address) for the signed-in account. */
    suspend fun saveCustomerProfile(fullName: String, phone: String, address: String): AuthResult =
        AuthResult.Error(
            messageAr = "حفظ بيانات العميل غير متاح.",
            messageEn = "Saving the customer profile is unavailable."
        )

    /**
     * Writes the restaurant profile and opens the dashboard straight away: a restaurant does not
     * wait for approval.
     */
    suspend fun saveRestaurantProfile(
        businessName: String,
        phone: String,
        address: String,
        instagram: String,
        facebook: String,
        tiktok: String
    ): AuthResult = AuthResult.Error(
        messageAr = "حفظ بيانات المطعم غير متاح.",
        messageEn = "Saving the restaurant profile is unavailable."
    )

    /**
     * Creates a captain account with its documents (ID card, driver licence, vehicle licence) and
     * submits it for review. The account cannot use captain screens until it is approved.
     */
    suspend fun registerCaptainWithDocuments(
        email: String,
        password: String,
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        cardPhotoBase64: String,
        driverLicensePhotoBase64: String,
        vehicleLicensePhotoBase64: String
    ): AuthResult = AuthResult.Error(
        messageAr = "تسجيل الكابتن غير متاح.",
        messageEn = "Captain registration is unavailable."
    )

    /** Sends the documents for an account that is already signed in (Google or an existing one). */
    suspend fun submitCaptainDocuments(
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        cardPhotoBase64: String,
        driverLicensePhotoBase64: String,
        vehicleLicensePhotoBase64: String
    ): AuthResult = AuthResult.Error(
        messageAr = "إرسال المستندات غير متاح.",
        messageEn = "Sending the documents is unavailable."
    )

    /** Reads the signed-in applicant's current state for the waiting screen. */
    suspend fun currentApplicationState(): AuthResult = AuthResult.Error(
        messageAr = "قراءة حالة الطلب غير متاحة.",
        messageEn = "Reading the application state is unavailable."
    )

    suspend fun logout()
    fun quickSwitchRole(role: UserRole)
}
