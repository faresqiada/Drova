package com.example.presentation.auth

import android.app.Activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.di.ServiceLocator
import com.example.domain.model.CaptainMode
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.AuthResult
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val user: User) : AuthUiState
    data class PendingApproval(val messageAr: String, val messageEn: String) : AuthUiState

    data class ApplicationRejected(val messageAr: String, val messageEn: String) : AuthUiState

    /** Signed in but no profile yet: the app has to collect it before entry. */
    data class NeedsProfile(val role: UserRole) : AuthUiState
    data class Error(val messageAr: String, val messageEn: String) : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository
) : ViewModel() {

    val selectedRole: StateFlow<UserRole> = authRepository.selectedRole
    val currentUser: StateFlow<User?> = authRepository.currentUser
    val firebaseUid: StateFlow<String?> = authRepository.firebaseUid

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /**
     * Cold start: if Android still holds a signed-in Firebase user, the app reopens on that
     * account's screen instead of asking for the login again. The session then lasts until the
     * person signs out themselves.
     */
    fun restoreSession(onResolved: (UserRole?) -> Unit) {
        viewModelScope.launch {
            val result = authRepository.restoreSession()
            if (result is AuthResult.Success) {
                authRepository.setSelectedRole(result.user.role)
                _uiState.value = AuthUiState.Success(result.user)
                onResolved(result.user.role)
            } else {
                onResolved(null)
            }
        }
    }

    fun selectRole(role: UserRole) {
        authRepository.setSelectedRole(role)
        _uiState.value = AuthUiState.Idle
    }

    fun quickSwitchRole(role: UserRole) {
        authRepository.quickSwitchRole(role)
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInWithGoogle(activity)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun completePhoneSignIn(firebaseUser: FirebaseUser) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.completePhoneSignIn(firebaseUser)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun login(phoneOrEmail: String, pinOrPassword: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.login(phoneOrEmail, pinOrPassword)) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(result.user)
                }
                is AuthResult.PendingApproval -> {
                    _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                }
                is AuthResult.NeedsProfile -> {
                    _uiState.value = AuthUiState.NeedsProfile(result.role)
                }
                is AuthResult.ApplicationRejected -> {
                    _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
                }
            }
        }
    }

    fun registerWithEmail(email: String, password: String, fullName: String, phone: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.registerWithEmail(email, password, fullName, phone)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun registerCustomer(fullName: String, phone: String, city: String, district: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.registerCustomer(fullName, phone, city, district)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun registerRestaurant(
        businessName: String,
        managerName: String,
        phone: String,
        commercialRegister: String,
        address: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.registerRestaurant(businessName, managerName, phone, commercialRegister, address)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun registerCaptain(
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        captainMode: CaptainMode
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.registerCaptain(fullName, phone, nationalId, vehicleType, captainMode)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun saveCustomerProfile(fullName: String, phone: String, address: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.saveCustomerProfile(fullName, phone, address)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun saveRestaurantProfile(
        businessName: String,
        phone: String,
        address: String,
        instagram: String,
        facebook: String,
        tiktok: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (
                val result = authRepository.saveRestaurantProfile(
                    businessName, phone, address, instagram, facebook, tiktok
                )
            ) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun registerCaptainWithDocuments(
        email: String,
        password: String,
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        cardPhotoBase64: String,
        driverLicensePhotoBase64: String,
        vehicleLicensePhotoBase64: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.registerCaptainWithDocuments(
                email, password, fullName, phone, nationalId, vehicleType,
                cardPhotoBase64, driverLicensePhotoBase64, vehicleLicensePhotoBase64
            )
            when (result) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    fun submitCaptainDocuments(
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        cardPhotoBase64: String,
        driverLicensePhotoBase64: String,
        vehicleLicensePhotoBase64: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.submitCaptainDocuments(
                fullName, phone, nationalId, vehicleType,
                cardPhotoBase64, driverLicensePhotoBase64, vehicleLicensePhotoBase64
            )
            when (result) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.messageAr, result.messageEn)
            }
        }
    }

    /** Re-reads the applicant's state so the waiting screen can move on by itself. */
    fun refreshApplicationState() {
        viewModelScope.launch {
            when (val result = authRepository.currentApplicationState()) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.PendingApproval -> _uiState.value = AuthUiState.PendingApproval(result.messageAr, result.messageEn)
                is AuthResult.NeedsProfile -> _uiState.value = AuthUiState.NeedsProfile(result.role)
                is AuthResult.ApplicationRejected -> _uiState.value = AuthUiState.ApplicationRejected(result.messageAr, result.messageEn)
                is AuthResult.Error -> Unit
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState.Idle
        }
    }
}
