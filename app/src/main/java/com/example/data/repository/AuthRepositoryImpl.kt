package com.example.data.repository

import android.app.Activity
import com.example.core.result.DrovaResult
import com.example.data.auth.FirebaseGoogleSignInManager
import com.example.data.seed.CnmnFactorySeed
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.example.data.auth.GoogleSignInException
import com.example.data.local.source.SessionManager
import com.example.data.remote.dto.*
import com.example.data.remote.source.AuthRemoteDataSource
import com.example.domain.model.DrovaLoginIdentity
import com.example.domain.model.CaptainMode
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.AuthResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val sessionManager: SessionManager = SessionManager(),
    private val remoteDataSource: AuthRemoteDataSource? = null,
    private val googleSignInManager: FirebaseGoogleSignInManager = FirebaseGoogleSignInManager()
) : AuthRepository {

    override val selectedRole: StateFlow<UserRole> = sessionManager.selectedRole
    override val currentUser: StateFlow<User?> = sessionManager.currentUser
    override val firebaseUid: StateFlow<String?> = sessionManager.firebaseUid

    override fun setSelectedRole(role: UserRole) {
        sessionManager.setSelectedRole(role)
    }

    override suspend fun restoreSession(): AuthResult? {
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?: return null
        // Firebase keeps the user on disk; the app's own session lives only in memory, so it is
        // rebuilt here from the verified Firestore profile on every cold start.
        return completeVerifiedFirebaseUser(firebaseUser)
    }

    override suspend fun hasAdminClaim(): Boolean = try {
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?: return false
        firebaseUser.getIdToken(false).await()?.claims?.get("admin") == true
    } catch (_: Exception) {
        false
    }

    override fun quickSwitchRole(role: UserRole) {
        // Role switching must come from a verified authenticated session, never from demo data.
        return
    }

    /**
     * Resolve authorization exclusively from Firestore /users/{FirebaseUID}.
     * A missing or unknown role is an authentication error, never a Customer fallback.
     */
    private suspend fun completeVerifiedFirebaseUser(
        firebaseUser: FirebaseUser,
        autoProvisionCustomer: Boolean = false
    ): AuthResult {
        return try {
            val tokenResult = firebaseUser.getIdToken(false).await()
                ?: return AuthResult.Error(
                    messageAr = "تعذر الحصول على جلسة Firebase صالحة.",
                    messageEn = "Could not obtain a valid Firebase session."
                )
            val idToken = tokenResult.token
                ?: return AuthResult.Error(
                    messageAr = "تعذر الحصول على رمز Firebase صالح.",
                    messageEn = "Could not obtain a valid Firebase token."
                )

            val userDocument = FirebaseFirestore.getInstance()
                .collection("users")
                .document(firebaseUser.uid)
            var document = userDocument.get().await()

            val accountEmail = firebaseUser.email?.trim().orEmpty()
            // The captain account is one fixed address. Its profile is created on first sign-in with
            // the role the rules allow for that address only, so the captain never needs a custom
            // claim (which can only be set with admin credentials).
            val isCaptainAccount = accountEmail.equals(CAPTAIN_ACCOUNT_EMAIL, ignoreCase = true)
            if (!document.exists() && (autoProvisionCustomer || isCaptainAccount)) {
                val profile = hashMapOf<String, Any>(
                    "role" to if (isCaptainAccount) "CAPTAIN" else "CUSTOMER"
                )
                accountEmail.takeIf { it.isNotBlank() }?.let { profile["email"] = it }
                firebaseUser.displayName?.takeIf { it.isNotBlank() }?.let { profile["full_name"] = it }
                userDocument.set(profile).await()
                document = userDocument.get().await()
            }

            if (!document.exists()) {
                return AuthResult.Error(
                    messageAr = "لا يوجد ملف مستخدم موثق لهذا الحساب في DROVA.",
                    messageEn = "No verified DROVA user profile exists for this account."
                )
            }

            fun text(vararg keys: String): String? = keys.asSequence()
                .mapNotNull { key -> document.getString(key) }
                .firstOrNull { it.isNotBlank() }

            val roleValue = text("role")?.trim()?.uppercase()
            val role = when (roleValue) {
                "CUSTOMER" -> UserRole.CUSTOMER
                "CAPTAIN" -> UserRole.CAPTAIN
                "RESTAURANT" -> UserRole.RESTAURANT
                "ADMIN" -> UserRole.ADMIN
                "CAPTAIN_REJECTED", "RESTAURANT_REJECTED" -> return AuthResult.ApplicationRejected(
                    messageAr = text("rejection_reason")
                        ?.let { "تم رفض طلبك. السبب: $it" }
                        ?: "تم رفض طلبك. تواصل مع الإدارة لمعرفة السبب.",
                    messageEn = text("rejection_reason")
                        ?.let { "Your application was rejected. Reason: $it" }
                        ?: "Your application was rejected. Contact the administration for the reason."
                )
                "CAPTAIN_PENDING", "RESTAURANT_PENDING" -> return AuthResult.PendingApproval(
                    messageAr = "طلبك تحت المراجعة. أول ما تتم الموافقة هيتفتح حسابك على طول.",
                    messageEn = "Your application is under review. As soon as it is approved your account opens."
                )
                else -> return AuthResult.Error(
                    messageAr = "دور الحساب غير معروف أو غير موثق في Firestore.",
                    messageEn = "The account role is missing or not recognized in Firestore."
                )
            }

            val user = User(
                id = firebaseUser.uid,
                fullName = text("full_name", "fullName")
                    ?: firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: firebaseUser.email?.substringBefore("@")?.ifBlank { null }
                    ?: "DROVA User",
                phone = text("phone") ?: firebaseUser.phoneNumber.orEmpty(),
                email = text("email") ?: firebaseUser.email.orEmpty(),
                role = role,
                city = text("city") ?: "القاهرة",
                district = text("district") ?: "المعادي",
                businessName = text("business_name", "businessName"),
                commercialRegister = text("commercial_register", "commercialRegister"),
                captainMode = when (text("captain_mode", "captainMode")?.uppercase()) {
                    "SHIFT_MODE" -> CaptainMode.SHIFT_MODE
                    else -> CaptainMode.FREE_MODE
                },
                isOnline = document.getBoolean("is_online")
                    ?: document.getBoolean("isOnline")
                    ?: true,
                vehicleType = text("vehicle_type", "vehicleType") ?: "دراجة نارية (موتوسيكل)"
            )

            sessionManager.setFirebaseUid(firebaseUser.uid)
            sessionManager.setAuthToken(idToken)
            sessionManager.setCurrentUser(user)

            // The restaurant owner's own session performs the one-time menu seed. Skipped when the
            // document already exists, so later edits are never overwritten.
            if (role == UserRole.RESTAURANT) {
                com.example.data.seed.CnmnFirstRunSeed.seedIfMissing(firebaseUser.uid)
            }

            AuthResult.Success(user)
        } catch (_: Exception) {
            AuthResult.Error(
                messageAr = "تعذر قراءة ملف الدور من Firestore. لا يمكن فتح لوحة غير موثقة.",
                messageEn = "Could not read the role profile from Firestore. An unverified dashboard cannot be opened."
            )
        }
    }

    override suspend fun signInWithGoogle(activity: Activity): AuthResult {
        val result = googleSignInManager.signIn(activity)
        val firebaseUser = result.getOrElse { error ->
            val signInError = error as? GoogleSignInException
            return AuthResult.Error(
                messageAr = signInError?.messageAr ?: "فشل تسجيل الدخول عبر Google. حاول مرة أخرى.",
                messageEn = signInError?.messageEn ?: "Google Sign-In failed. Please try again."
            )
        }

        // A signed-in account with no profile is sent to the screen that collects it.
        val existingProfile = FirebaseFirestore.getInstance()
            .collection("users")
            .document(firebaseUser.uid)
            .get()
            .await()
        if (!existingProfile.exists()) {
            return if (selectedRole.value == UserRole.ADMIN) {
                completeVerifiedFirebaseUser(firebaseUser)
            } else {
                AuthResult.NeedsProfile(selectedRole.value)
            }
        }

        return when (selectedRole.value) {
            UserRole.CUSTOMER -> completeVerifiedFirebaseUser(firebaseUser)
            UserRole.ADMIN -> completeVerifiedFirebaseUser(firebaseUser)
            UserRole.CAPTAIN, UserRole.RESTAURANT -> {
                val existing = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(firebaseUser.uid)
                    .get()
                    .await()
                val existingRole = existing.getString("role")?.trim()?.uppercase()
                if (existing.exists() && existingRole == selectedRole.value.name) {
                    completeVerifiedFirebaseUser(firebaseUser)
                } else if (existing.exists() && existingRole in setOf("CAPTAIN", "RESTAURANT", "ADMIN")) {
                    AuthResult.Error(
                        messageAr = "هذا الحساب مرتبط بدور ${existingRole}. لا يمكن تغيير الدور من شاشة الدخول.",
                        messageEn = "This account is already assigned to $existingRole. The role cannot be changed from sign-in."
                    )
                } else {
                    createRoleRequest(firebaseUser, selectedRole.value)
                }
            }
        }
    }

    private suspend fun createRoleRequest(
        firebaseUser: FirebaseUser,
        role: UserRole,
        phone: String? = null
    ): AuthResult {
        return try {
            val requestId = "${firebaseUser.uid}_${role.name}"
            val request = mutableMapOf<String, Any>(
                "requesterUid" to firebaseUser.uid,
                "requestedRole" to role.name,
                "status" to "PENDING",
                "email" to (firebaseUser.email ?: ""),
                "fullName" to (firebaseUser.displayName ?: ""),
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            phone?.trim()?.takeIf { it.isNotBlank() }?.let { request["phone"] = it }
            FirebaseFirestore.getInstance().collection("role_requests").document(requestId).set(
                request,
                com.google.firebase.firestore.SetOptions.merge()
            ).await()
            AuthResult.PendingApproval(
                messageAr = "تم إرسال طلب ${role.titleAr} إلى الإدارة. سيتم فتح اللوحة بعد الموافقة.",
                messageEn = "Your ${role.titleEn} request was sent to Admin. The dashboard opens after approval."
            )
        } catch (_: Exception) {
            AuthResult.Error(
                messageAr = "تعذر إرسال طلب الاعتماد. تحقق من اتصال Firebase.",
                messageEn = "Could not submit the approval request. Check the Firebase connection."
            )
        }
    }

    override suspend fun completePhoneSignIn(firebaseUser: FirebaseUser): AuthResult {
        return completeVerifiedFirebaseUser(firebaseUser)
    }

    private fun firebaseEmailLoginError(error: Exception): AuthResult.Error {
        val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
        return when (code) {
            "ERROR_INVALID_EMAIL" -> AuthResult.Error(
                messageAr = "صيغة البريد الإلكتروني غير صحيحة.",
                messageEn = "The email address format is invalid."
            )
            "ERROR_USER_NOT_FOUND", "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> AuthResult.Error(
                messageAr = "البريد الإلكتروني أو كلمة المرور غير صحيحة في Firebase.",
                messageEn = "The Firebase email or password is incorrect."
            )
            "ERROR_USER_DISABLED" -> AuthResult.Error(
                messageAr = "حساب Firebase هذا معطل.",
                messageEn = "This Firebase account is disabled."
            )
            "ERROR_NETWORK_REQUEST_FAILED" -> AuthResult.Error(
                messageAr = "تعذر الاتصال بـ Firebase. تحقق من الإنترنت وحاول مرة أخرى.",
                messageEn = "Could not reach Firebase. Check the internet connection and try again."
            )
            "ERROR_TOO_MANY_REQUESTS" -> AuthResult.Error(
                messageAr = "تم إيقاف المحاولات مؤقتًا بسبب كثرة المحاولات. حاول لاحقًا.",
                messageEn = "Too many attempts. Please try again later."
            )
            else -> AuthResult.Error(
                messageAr = if (code.isBlank())
                    "فشل تسجيل الدخول عبر Firebase. تحقق من بيانات الحساب وحاول مرة أخرى."
                else
                    "فشل تسجيل الدخول عبر Firebase ($code).",
                messageEn = if (code.isBlank())
                    "Firebase sign-in failed. Verify the account credentials and try again."
                else
                    "Firebase sign-in failed ($code)."
            )
        }
    }

    override suspend fun login(phoneOrEmail: String, pinOrPassword: String): AuthResult {
        val trimmed = phoneOrEmail.trim()
        val normalizedPassword = pinOrPassword.trim()
        if (trimmed.isEmpty()) {
            return AuthResult.Error(
                messageAr = "يرجى إدخال رقم الهاتف أو البريد الإلكتروني",
                messageEn = "Please enter your phone number or email"
            )
        }
        if (normalizedPassword.length < 4) {
            return AuthResult.Error(
                messageAr = "كلمة المرور يجب أن لا تقل عن 4 رموز",
                messageEn = "Password must be at least 4 characters"
            )
        }

        // A restaurant signs in with its phone. Firebase accounts are keyed by email, so the phone
        // is mapped to the one fixed address for that phone and the account keeps the same email.
        val loginEmail = DrovaLoginIdentity.emailFor(trimmed)
        if (loginEmail != null) {
            try {
                val firebaseUser = FirebaseAuth.getInstance()
                    .signInWithEmailAndPassword(loginEmail, normalizedPassword)
                    .await()
                    .user
                    ?: return AuthResult.Error(
                        messageAr = "تعذر العثور على حساب Firebase.",
                        messageEn = "Firebase account was not found."
                    )
                // A verified account with no profile yet is sent to the screen that collects it.
                val profile = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(firebaseUser.uid)
                    .get()
                    .await()
                if (!profile.exists()) return AuthResult.NeedsProfile(selectedRole.value)
                return completeVerifiedFirebaseUser(firebaseUser)
            } catch (error: Exception) {
                // Do not fall through to the legacy server for email accounts. That would
                // hide the real Firebase error and could produce a misleading login result.
                return firebaseEmailLoginError(error)
            }
        }

        // Non-email legacy credentials may still authenticate through the old API.
        remoteDataSource?.let { remote ->
            when (val remoteResult = remote.login(LoginRequestDto(phoneOrEmail = trimmed, password = pinOrPassword, role = selectedRole.value.name))) {
                is DrovaResult.Success -> {
                    val userDto = remoteResult.data.user
                    val token = remoteResult.data.token
                    if (userDto != null) {
                        val domainUser = userDto.toDomain()
                        if (domainUser.role == UserRole.ADMIN && !hasAdminClaim()) {
                            return AuthResult.Error(
                                messageAr = "لا يمكن فتح جلسة Admin بدون Firebase custom claim.",
                                messageEn = "An Admin session requires a verified Firebase custom claim."
                            )
                        }
                        FirebaseAuth.getInstance().currentUser?.uid?.let(sessionManager::setFirebaseUid)
                        sessionManager.setCurrentUser(domainUser)
                        sessionManager.setAuthToken(token)
                        return AuthResult.Success(domainUser)
                    }
                }
                is DrovaResult.Error -> {
                    // Fall back to local authentication
                }
                DrovaResult.Loading -> {}
            }
        }

        return AuthResult.Error(
            messageAr = "تعذر تسجيل الدخول من الخادم. استخدم OTP أو تحقق من بيانات الحساب.",
            messageEn = "Server authentication failed. Use OTP or verify the account credentials."
        )
    }

    private fun firebaseEmailSignUpError(error: Exception): AuthResult.Error {
        val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
        return when (code) {
            "ERROR_EMAIL_ALREADY_IN_USE" -> AuthResult.Error(
                messageAr = "هذا البريد مسجل بالفعل. سجّل الدخول بدل إنشاء حساب جديد.",
                messageEn = "This email is already registered. Sign in instead."
            )
            "ERROR_INVALID_EMAIL" -> AuthResult.Error(
                messageAr = "صيغة البريد الإلكتروني غير صحيحة.",
                messageEn = "The email address format is invalid."
            )
            "ERROR_WEAK_PASSWORD" -> AuthResult.Error(
                messageAr = "كلمة المرور ضعيفة. استخدم 6 رموز على الأقل.",
                messageEn = "The password is too weak. Use at least 6 characters."
            )
            "ERROR_OPERATION_NOT_ALLOWED" -> AuthResult.Error(
                messageAr = "تسجيل الدخول بالبريد وكلمة المرور غير مفعّل في مشروع Firebase.",
                messageEn = "Email and password sign-in is not enabled for this Firebase project."
            )
            "ERROR_NETWORK_REQUEST_FAILED" -> AuthResult.Error(
                messageAr = "تعذر الاتصال بـ Firebase. تحقق من الإنترنت وحاول مرة أخرى.",
                messageEn = "Could not reach Firebase. Check the internet connection and try again."
            )
            else -> AuthResult.Error(
                messageAr = if (code.isBlank())
                    "تعذر إنشاء الحساب. تحقق من البيانات وحاول مرة أخرى."
                else
                    "تعذر إنشاء الحساب ($code).",
                messageEn = if (code.isBlank())
                    "Could not create the account. Check the details and try again."
                else
                    "Could not create the account ($code)."
            )
        }
    }

    override suspend fun registerWithEmail(
        email: String,
        password: String,
        fullName: String,
        phone: String
    ): AuthResult {
        val trimmedEmail = email.trim()
        if (!trimmedEmail.contains("@") || trimmedEmail.length < 5) {
            return AuthResult.Error(
                messageAr = "صيغة البريد الإلكتروني غير صحيحة.",
                messageEn = "The email address format is invalid."
            )
        }
        if (password.length < 6) {
            return AuthResult.Error(
                messageAr = "كلمة المرور يجب أن تكون 6 رموز على الأقل.",
                messageEn = "Password must be at least 6 characters."
            )
        }
        if (fullName.isBlank()) {
            return AuthResult.Error(
                messageAr = "يرجى كتابة الاسم.",
                messageEn = "Please enter your name."
            )
        }

        val role = selectedRole.value
        if (role == UserRole.ADMIN) {
            return AuthResult.Error(
                messageAr = "يتم إنشاء حسابات المديرين من خلال لوحة الإدارة فقط.",
                messageEn = "Admin accounts are created through the admin control layer only."
            )
        }

        val firebaseUser = try {
            FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(trimmedEmail, password)
                .await()
                .user
                ?: return AuthResult.Error(
                    messageAr = "تعذر إنشاء حساب Firebase.",
                    messageEn = "Firebase did not create the account."
                )
        } catch (error: Exception) {
            return firebaseEmailSignUpError(error)
        }

        try {
            firebaseUser.updateProfile(
                com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(fullName.trim())
                    .build()
            ).await()
        } catch (_: Exception) {
            // A missing display name never blocks account creation.
        }

        if (role != UserRole.CUSTOMER) {
            return createRoleRequest(firebaseUser, role, phone)
        }

        return try {
            val userDocument = FirebaseFirestore.getInstance()
                .collection("users")
                .document(firebaseUser.uid)
            userDocument.set(
                mapOf(
                    "role" to "CUSTOMER",
                    "email" to trimmedEmail,
                    "full_name" to fullName.trim()
                )
            ).await()
            // The phone number is a profile field, never a sign-in method.
            if (phone.isNotBlank()) {
                userDocument.update(
                    mapOf(
                        "phone" to phone.trim(),
                        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                ).await()
            }
            completeVerifiedFirebaseUser(firebaseUser)
        } catch (_: Exception) {
            AuthResult.Error(
                messageAr = "تم إنشاء الحساب لكن تعذر حفظ الملف الشخصي. سجّل الدخول وحاول مرة أخرى.",
                messageEn = "The account was created but the profile could not be saved. Sign in and try again."
            )
        }
    }

    override suspend fun registerCustomer(
        fullName: String,
        phone: String,
        city: String,
        district: String
    ): AuthResult {
        if (fullName.isBlank() || phone.isBlank()) {
            return AuthResult.Error("يرجى ملء جميع الحقول المطلوبة", "Please fill all required fields")
        }

        remoteDataSource?.let { remote ->
            when (val remoteResult = remote.registerCustomer(
                CustomerRegisterRequestDto(fullName = fullName, phone = phone, city = city, district = district)
            )) {
                is DrovaResult.Success -> {
                    remoteResult.data.user?.let { userDto ->
                        val user = userDto.toDomain()
                        sessionManager.setCurrentUser(user)
                        sessionManager.setAuthToken(remoteResult.data.token)
                        return AuthResult.Success(user)
                    }
                }
                is DrovaResult.Error -> {}
                DrovaResult.Loading -> {}
            }
        }

        return AuthResult.Error(
            messageAr = "تعذر إنشاء الحساب من الخادم. لا يمكن استخدام تسجيل تجريبي.",
            messageEn = "Server registration failed. Demo registration is disabled."
        )
    }

    override suspend fun registerRestaurant(
        businessName: String,
        managerName: String,
        phone: String,
        commercialRegister: String,
        address: String
    ): AuthResult {
        if (businessName.isBlank() || managerName.isBlank() || phone.isBlank()) {
            return AuthResult.Error("يرجى إدخال اسم المطعم والمسؤول ورقم الهاتف", "Please fill required restaurant details")
        }

        remoteDataSource?.let { remote ->
            when (val remoteResult = remote.registerRestaurant(
                RestaurantRegisterRequestDto(
                    businessName = businessName,
                    managerName = managerName,
                    phone = phone,
                    commercialRegister = commercialRegister,
                    address = address
                )
            )) {
                is DrovaResult.Success -> {
                    remoteResult.data.user?.let { userDto ->
                        val user = userDto.toDomain()
                        sessionManager.setCurrentUser(user)
                        sessionManager.setAuthToken(remoteResult.data.token)
                        return AuthResult.Success(user)
                    }
                }
                is DrovaResult.Error -> {}
                DrovaResult.Loading -> {}
            }
        }

        return AuthResult.Error(
            messageAr = "تعذر إنشاء حساب المطعم من الخادم. لا يمكن استخدام تسجيل تجريبي.",
            messageEn = "Server restaurant registration failed. Demo registration is disabled."
        )
    }

    override suspend fun registerCaptain(
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        captainMode: CaptainMode
    ): AuthResult {
        if (fullName.isBlank() || phone.isBlank() || nationalId.isBlank()) {
            return AuthResult.Error("يرجى إدخال الاسم ورقم الهاتف والرقم القومي", "Please fill captain registration details")
        }

        remoteDataSource?.let { remote ->
            when (val remoteResult = remote.registerCaptain(
                CaptainRegisterRequestDto(
                    fullName = fullName,
                    phone = phone,
                    nationalId = nationalId,
                    vehicleType = vehicleType,
                    captainMode = captainMode.name
                )
            )) {
                is DrovaResult.Success -> {
                    remoteResult.data.user?.let { userDto ->
                        val user = userDto.toDomain()
                        sessionManager.setCurrentUser(user)
                        sessionManager.setAuthToken(remoteResult.data.token)
                        return AuthResult.Success(user)
                    }
                }
                is DrovaResult.Error -> {}
                DrovaResult.Loading -> {}
            }
        }

        return AuthResult.Error(
            messageAr = "تعذر تسجيل الكابتن من الخادم. لا يمكن استخدام تسجيل تجريبي.",
            messageEn = "Server captain registration failed. Demo registration is disabled."
        )
    }

    override suspend fun logout() {
        googleSignInManager.signOut()
        remoteDataSource?.let {
            try { it.logout() } catch (e: Exception) {}
        }
        delay(150)
        sessionManager.clearSession()
    }
    override suspend fun currentApplicationState(): AuthResult {
        val firebaseUser = FirebaseAuth.getInstance().currentUser
            ?: return AuthResult.Error(
                messageAr = "انتهت الجلسة. سجّل الدخول من جديد.",
                messageEn = "The session ended. Please sign in again."
            )
        return try {
            completeVerifiedFirebaseUser(firebaseUser)
        } catch (_: Exception) {
            AuthResult.Error(
                messageAr = "تعذر تحديث حالة الطلب.",
                messageEn = "Could not refresh the application state."
            )
        }
    }

    override suspend fun saveCustomerProfile(
        fullName: String,
        phone: String,
        address: String
    ): AuthResult {
        val firebaseUser = FirebaseAuth.getInstance().currentUser
            ?: return AuthResult.Error(
                messageAr = "انتهت الجلسة. سجّل الدخول من جديد.",
                messageEn = "The session ended. Please sign in again."
            )
        return try {
            val profile = mutableMapOf<String, Any>(
                "role" to "CUSTOMER",
                "full_name" to fullName.trim(),
                "phone" to phone.trim(),
                "address" to address.trim()
            )
            firebaseUser.email?.takeIf { it.isNotBlank() }?.let { profile["email"] = it }
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(firebaseUser.uid)
                .set(profile)
                .await()
            completeVerifiedFirebaseUser(firebaseUser)
        } catch (_: Exception) {
            AuthResult.Error(
                messageAr = "تعذر حفظ البيانات. حاول مرة أخرى.",
                messageEn = "Could not save the profile. Please try again."
            )
        }
    }

    override suspend fun saveRestaurantProfile(
        businessName: String,
        phone: String,
        address: String,
        instagram: String,
        facebook: String,
        tiktok: String
    ): AuthResult {
        val firebaseUser = FirebaseAuth.getInstance().currentUser
            ?: return AuthResult.Error(
                messageAr = "انتهت الجلسة. سجّل الدخول من جديد.",
                messageEn = "The session ended. Please sign in again."
            )
        return try {
            val profile = mutableMapOf<String, Any>(
                "role" to "RESTAURANT",
                "business_name" to businessName.trim(),
                "phone" to phone.trim(),
                "address" to address.trim()
            )
            firebaseUser.email?.takeIf { it.isNotBlank() }?.let { profile["email"] = it }
            if (instagram.isNotBlank()) profile["instagram"] = instagram.trim()
            if (facebook.isNotBlank()) profile["facebook"] = facebook.trim()
            if (tiktok.isNotBlank()) profile["tiktok"] = tiktok.trim()
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(firebaseUser.uid)
                .set(profile)
                .await()

            // The restaurant document opens at once: a restaurant does not wait for approval.
            val restaurant = mutableMapOf<String, Any>(
                "ownerUid" to firebaseUser.uid,
                "nameAr" to businessName.trim(),
                "nameEn" to businessName.trim(),
                "categoryAr" to "",
                "categoryEn" to "",
                "phone" to phone.trim(),
                "addressAr" to address.trim(),
                "isOpen" to true,
                "minOrderEgp" to 0.0,
                "deliveryFeeEgp" to 0.0,
                "deliveryTimeMin" to 30
            )
            // The one real menu we have is Cnmn factory's; any other restaurant starts empty.
            if (businessName.contains("cnmn", ignoreCase = true)) {
                restaurant["menu"] = CnmnFactorySeed.restaurant.menu.map { item ->
                    mapOf(
                        "id" to item.id,
                        "nameAr" to item.nameAr,
                        "nameEn" to item.nameEn,
                        "descriptionAr" to item.descriptionAr,
                        "price" to item.price,
                        "category" to item.category,
                        "isAvailable" to item.isAvailable,
                        "preparationTimeMin" to item.preparationTimeMin
                    )
                }
            }
            FirebaseFirestore.getInstance()
                .collection("restaurants")
                .document(firebaseUser.uid)
                .set(restaurant)
                .await()

            completeVerifiedFirebaseUser(firebaseUser)
        } catch (_: Exception) {
            AuthResult.Error(
                messageAr = "تعذر حفظ بيانات المطعم. حاول مرة أخرى.",
                messageEn = "Could not save the restaurant profile. Please try again."
            )
        }
    }

    override suspend fun submitCaptainDocuments(
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        cardPhotoBase64: String,
        driverLicensePhotoBase64: String,
        vehicleLicensePhotoBase64: String
    ): AuthResult {
        val firebaseUser = FirebaseAuth.getInstance().currentUser
            ?: return AuthResult.Error(
                messageAr = "انتهت الجلسة. سجّل الدخول من جديد.",
                messageEn = "The session ended. Please sign in again."
            )
        return submitCaptainApplication(
            firebaseUser = firebaseUser,
            fullName = fullName,
            phone = phone,
            nationalId = nationalId,
            vehicleType = vehicleType,
            cardPhotoBase64 = cardPhotoBase64,
            driverLicensePhotoBase64 = driverLicensePhotoBase64,
            vehicleLicensePhotoBase64 = vehicleLicensePhotoBase64
        )
    }

    override suspend fun registerCaptainWithDocuments(
        email: String,
        password: String,
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        cardPhotoBase64: String,
        driverLicensePhotoBase64: String,
        vehicleLicensePhotoBase64: String
    ): AuthResult {
        return try {
            val created = FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email.trim(), password)
                .await()
                .user
                ?: return AuthResult.Error(
                    messageAr = "تعذر إنشاء الحساب.",
                    messageEn = "Could not create the account."
                )
            submitCaptainApplication(
                firebaseUser = created,
                fullName = fullName,
                phone = phone,
                nationalId = nationalId,
                vehicleType = vehicleType,
                cardPhotoBase64 = cardPhotoBase64,
                driverLicensePhotoBase64 = driverLicensePhotoBase64,
                vehicleLicensePhotoBase64 = vehicleLicensePhotoBase64
            )
        } catch (error: Exception) {
            firebaseEmailLoginError(error)
        }
    }

    /**
     * Uploads the three documents, writes a profile in the waiting state and opens a review
     * request. Nothing here grants captain powers: that happens when the review approves it.
     */
    private suspend fun submitCaptainApplication(
        firebaseUser: FirebaseUser,
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        cardPhotoBase64: String,
        driverLicensePhotoBase64: String,
        vehicleLicensePhotoBase64: String
    ): AuthResult {
        return try {
            if (cardPhotoBase64.isBlank() || driverLicensePhotoBase64.isBlank() || vehicleLicensePhotoBase64.isBlank()) {
                return AuthResult.Error(
                    messageAr = "صور المستندات ناقصة. جرّب تختارهم تاني.",
                    messageEn = "The document photos are missing. Please pick them again."
                )
            }
            // The documents live inside the applicant's own profile, which only they and an admin
            // can read. No storage bucket is involved.
            val documents = mapOf(
                "card" to cardPhotoBase64,
                "driver_license" to driverLicensePhotoBase64,
                "vehicle_license" to vehicleLicensePhotoBase64
            )

            FirebaseFirestore.getInstance()
                .collection("users")
                .document(firebaseUser.uid)
                .set(
                    mapOf(
                        "role" to "CAPTAIN_PENDING",
                        "full_name" to fullName.trim(),
                        "phone" to phone.trim(),
                        "national_id" to nationalId.trim(),
                        "vehicle_type" to vehicleType,
                        "email" to (firebaseUser.email ?: ""),
                        "documents" to documents
                    )
                )
                .await()

            FirebaseFirestore.getInstance()
                .collection("role_requests")
                .document("${firebaseUser.uid}_CAPTAIN")
                .set(
                    mapOf(
                        "requesterUid" to firebaseUser.uid,
                        "requestedRole" to "CAPTAIN",
                        "status" to "PENDING",
                        "email" to (firebaseUser.email ?: ""),
                        "fullName" to fullName.trim(),
                        "phone" to phone.trim(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            AuthResult.PendingApproval(
                messageAr = "تم استلام طلبك وصور مستنداتك. طلبك تحت المراجعة، وأول ما تتم الموافقة هيتفتح حسابك.",
                messageEn = "Your application and documents were received. It is under review; your account opens once it is approved."
            )
        } catch (_: Exception) {
            AuthResult.Error(
                messageAr = "تعذر إرسال الطلب. تأكد من الصور والاتصال وحاول مرة أخرى.",
                messageEn = "Could not submit the application. Check the photos and your connection, then try again."
            )
        }
    }
}

/** The single captain account. The Firestore rules allow a CAPTAIN profile for this address only. */
private const val CAPTAIN_ACCOUNT_EMAIL = "qiada2022+drova.captain@gmail.com"
