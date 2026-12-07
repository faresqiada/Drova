package com.example

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.domain.model.CaptainMode
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.AuthResult
import com.example.presentation.auth.AuthViewModel
import com.example.presentation.auth.LoginScreen
import com.example.presentation.auth.RegisterScreen
import com.example.presentation.roleselection.RoleSelectionScreen
import com.example.presentation.splash.SplashScreen
import com.example.presentation.welcome.WelcomeScreen
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the screens the app actually ships - the real composables, inside the real
 * DrovaTheme - and writes a PNG per screen into app/src/test/app-screenshots/.
 * This is deliberately separate from DrovaScreensScreenshotTest, which renders the
 * design-board mockups in presentation/customer/design/.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class DrovaAppScreensScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun capture(name: String, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            DrovaTheme {
                content()
            }
        }
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/app-screenshots/$name.png")
    }

    @Test
    fun splash() = capture("app-01-splash") {
        SplashScreen(onSplashFinished = {})
    }

    @Test
    fun welcome() = capture("app-02-welcome") {
        WelcomeScreen(onGetStartedClick = {}, onLoginClick = {})
    }

    @Test
    fun roleSelection() = capture("app-03-role-selection") {
        RoleSelectionScreen(
            currentSelectedRole = UserRole.CUSTOMER,
            onRoleSelected = {},
            onContinueClick = {},
            onBackClick = {}
        )
    }

    @Test
    fun login() = capture("app-04-login") {
        LoginScreen(
            authViewModel = AuthViewModel(ScreenshotAuthRepository()),
            onLoginSuccess = {},
            onNavigateToRegister = {},
            onChangeRoleClick = {},
            onBackClick = {}
        )
    }

    @Test
    fun register() = capture("app-05-register") {
        RegisterScreen(
            authViewModel = AuthViewModel(ScreenshotAuthRepository()),
            onRegisterSuccess = {},
            onNavigateToLogin = {},
            onChangeRoleClick = {},
            onBackClick = {}
        )
    }
}

/** Quiet stand-in for the Firebase-backed repository so the auth screens can be rendered. */
private class ScreenshotAuthRepository : AuthRepository {
    private val role = MutableStateFlow(UserRole.CUSTOMER)
    override val currentUser: StateFlow<User?> = MutableStateFlow(null)
    override val firebaseUid: StateFlow<String?> = MutableStateFlow(null)
    override val selectedRole: StateFlow<UserRole> = role

    override fun setSelectedRole(role: UserRole) {
        this.role.value = role
    }

    override suspend fun login(phoneOrEmail: String, pinOrPassword: String): AuthResult =
        AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun signInWithGoogle(activity: Activity): AuthResult =
        AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun hasAdminClaim(): Boolean = false

    override suspend fun registerCustomer(
        fullName: String,
        phone: String,
        city: String,
        district: String
    ): AuthResult = AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun registerRestaurant(
        businessName: String,
        managerName: String,
        phone: String,
        commercialRegister: String,
        address: String
    ): AuthResult = AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun registerCaptain(
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        captainMode: CaptainMode
    ): AuthResult = AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun logout() = Unit

    override fun quickSwitchRole(role: UserRole) {
        this.role.value = role
    }
}
