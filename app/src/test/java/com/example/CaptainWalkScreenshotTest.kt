package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.core.designsystem.DrovaRtlProvider
import com.example.domain.model.CancellationRequestStatus
import com.example.domain.model.CaptainArrival
import com.example.domain.model.CaptainCancellationRequest
import com.example.domain.model.DeliveryTask
import com.example.domain.model.OrderStatus
import com.example.presentation.captain.CaptainDashboardScreen
import com.example.presentation.captain.CaptainMainTab
import com.example.presentation.captain.CaptainViewModel
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The captain's card, step by step, rendered from the running screen. Each capture is the real
 * dashboard with the real view model; the only thing the harness supplies is the order and the
 * captain's own position, which is measured with the same function the app uses.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class CaptainWalkScreenshotTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private val restaurantLat = 30.0130
    private val restaurantLng = 30.9720

    private fun task(status: OrderStatus, id: String = "order-1") = DeliveryTask(
        orderId = id,
        orderNumber = "RD-1042",
        restaurantNameAr = "Cnmn Factory",
        restaurantAddressAr = "٦ أكتوبر — الحي الرابع",
        restaurantPhone = "01287966669",
        customerName = "مصطفى أحمد",
        customerPhone = "01017844126",
        customerAddressAr = "الحي الرابع مجاورة ٦ عمارة ٢٣٣ — شقة ٢٣٦",
        baseEarningsEgp = 25.0,
        bonusEgp = 7.5,
        orderTotalEgp = 140.0,
        status = status,
        itemsSummary = "١ × كلاسيك قرفة رول",
        restaurantLatitude = restaurantLat,
        restaurantLongitude = restaurantLng,
        dropoffLatitude = 30.0110,
        dropoffLongitude = 30.9760
    )

    /** How far the captain is from the restaurant door right now, in metres. */
    private fun distanceFromRestaurant(deltaLat: Double): Double =
        CaptainArrival.distanceMeters(restaurantLat + deltaLat, restaurantLng, restaurantLat, restaurantLng)!!

    private fun viewModel(captain: ScreenshotCaptainRepository): CaptainViewModel = CaptainViewModel(
        authRepository = ScreenshotAuthRepository(),
        captainRepository = captain,
        orderRepository = ScreenshotOrderRepository()
    )

    private fun capture(name: String, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    content()
                }
            }
        }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/app-screenshots/$name.png")
    }

    private fun captureTab(name: String, tab: CaptainMainTab, captain: ScreenshotCaptainRepository) {
        val viewModel = viewModel(captain)
        viewModel.selectTab(tab)
        capture(name) {
            CaptainDashboardScreen(
                onRoleSwitch = {},
                onLogout = {},
                onContactAdmin = {},
                captainViewModel = viewModel
            )
        }
    }

    @Test
    fun step1_theOfferShowsTheRestaurantTheDropOffAndTheOrderValue() {
        val captain = ScreenshotCaptainRepository()
        captain.availableTasks.value = listOf(task(OrderStatus.READY_FOR_PICKUP))
        captureTab("captain-walk-01-offer", CaptainMainTab.HOME, captain)
    }

    @Test
    fun step2_afterAcceptingHeSeesTheRestaurantLocationItsPhoneAndTheField() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.CAPTAIN_ASSIGNED)
        // About 260 m away: still on the way, so the field reads «التوجه للمطعم».
        captain.arrivalDistanceMeters.value = distanceFromRestaurant(0.00234)
        captureTab("captain-walk-02-heading-to-restaurant", CaptainMainTab.HOME, captain)
    }

    @Test
    fun step3_withinTwentyMetresTheFieldTurnsAndTheInvoiceAndCustomerAppear() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.CAPTAIN_ASSIGNED)
        captain.arrivalDistanceMeters.value = distanceFromRestaurant(0.000108)
        captureTab("captain-walk-03-at-restaurant", CaptainMainTab.HOME, captain)
    }

    @Test
    fun step4_afterArrivingTheFieldReadsCollected() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.CAPTAIN_ASSIGNED)
        captain.arrivalDistanceMeters.value = distanceFromRestaurant(0.000108)
        captain.arrivalConfirmed.value = true
        val invoice = invoicePhotoFixture()
        captureTabWithInvoice(
            "captain-walk-04-arrival-confirmed",
            CaptainMainTab.HOME,
            captain,
            invoice
        )
    }

    @Test
    fun step5_theOrderInHisHandShowsTheCustomerLocationPhoneAndDeliveryProof() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.PICKED_UP)
        captureTab("captain-walk-05-in-hand", CaptainMainTab.ACTIVE_TRIP, captain)
    }

    @Test
    fun step6_theLastFieldClosesTheTripWithTheProofPhotoOnTheCard() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.ON_THE_WAY)
        val proof = buildingPhotoFixture()
        captureTabWithDeliveryProof(
            "captain-walk-06-delivered-field",
            CaptainMainTab.ACTIVE_TRIP,
            captain,
            proof
        )
    }

    @Test
    fun deliveredCardSaysTheOrderIsDone() {
        val captain = ScreenshotCaptainRepository()
        // The trip left his active trips when the last field was pressed; the card he just closed
        // stays on the home page so the tap has somewhere to land.
        captain.justDelivered.value = task(OrderStatus.DELIVERED)
        captureTab("captain-walk-07-delivered", CaptainMainTab.HOME, captain)
    }

    @Test
    fun cancellationRequestShowsOnTheCard() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.PICKED_UP)
        captain.cancellationRequest.value = CaptainCancellationRequest(
            captainId = "cap_1",
            reason = "الطلب مش مطابق للفاتورة",
            requestedAtMillis = 0L,
            status = CancellationRequestStatus.PENDING
        )
        captureTab("captain-walk-08-cancellation-pending", CaptainMainTab.ACTIVE_TRIP, captain)
    }

    /** The twenty metre trigger, just outside: 25 m away the field still says «التوجه للمطعم». */
    @Test
    fun triggerTwentyMetresNotYet() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.CAPTAIN_ASSIGNED)
        captain.arrivalDistanceMeters.value = distanceFromRestaurant(0.000225) // about 25 m
        captureTab("captain-walk-09-trigger-25m", CaptainMainTab.HOME, captain)
    }

    /** The same card a few metres later: 12 m away the field has turned into «وصلت المطعم». */
    @Test
    fun triggerTwentyMetresFires() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.CAPTAIN_ASSIGNED)
        captain.arrivalDistanceMeters.value = distanceFromRestaurant(0.000108) // about 12 m
        captureTab("captain-walk-10-trigger-12m", CaptainMainTab.HOME, captain)
    }

    private fun captureTabWithInvoice(
        name: String,
        tab: CaptainMainTab,
        captain: ScreenshotCaptainRepository,
        invoice: File
    ) {
        val viewModel = viewModel(captain)
        viewModel.setInvoicePhoto("order-1", invoice)
        viewModel.selectTab(tab)
        capture(name) {
            CaptainDashboardScreen(
                onRoleSwitch = {},
                onLogout = {},
                onContactAdmin = {},
                captainViewModel = viewModel
            )
        }
    }

    private fun captureTabWithDeliveryProof(
        name: String,
        tab: CaptainMainTab,
        captain: ScreenshotCaptainRepository,
        proof: File
    ) {
        val viewModel = viewModel(captain)
        viewModel.setDeliveryProofPhoto("order-1", proof)
        viewModel.selectTab(tab)
        capture(name) {
            CaptainDashboardScreen(
                onRoleSwitch = {},
                onLogout = {},
                onContactAdmin = {},
                captainViewModel = viewModel
            )
        }
    }

    /**
     * A stand-in for the camera: a page with lines on it, so the card's photo area can be seen
     * holding an image. It is not a real invoice and it claims no amounts.
     */
    private fun invoicePhotoFixture(): File {
        val bitmap = Bitmap.createBitmap(640, 900, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        // A receipt: a dark header with the restaurant, item lines, a divider and a total row.
        val header = Paint().apply { color = Color.rgb(70, 70, 70) }
        canvas.drawRect(0f, 0f, 640f, 110f, header)
        val title = Paint().apply { color = Color.WHITE; strokeWidth = 14f }
        canvas.drawLine(60f, 55f, 360f, 55f, title)
        val line = Paint().apply { color = Color.rgb(150, 150, 150); strokeWidth = 5f }
        for (index in 0 until 7) {
            val y = 190f + index * 70f
            canvas.drawLine(60f, y, 430f, y, line)
            canvas.drawLine(500f, y, 580f, y, line)
        }
        val divider = Paint().apply { color = Color.rgb(110, 110, 110); strokeWidth = 4f }
        canvas.drawLine(60f, 720f, 580f, 720f, divider)
        val total = Paint().apply { color = Color.rgb(60, 60, 60); strokeWidth = 12f }
        canvas.drawLine(60f, 780f, 330f, 780f, total)
        canvas.drawLine(430f, 780f, 580f, 780f, total)
        val file = File.createTempFile("invoice_", ".jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return file
    }

    /** A stand-in for the photo of the building at the customer's door. */
    private fun buildingPhotoFixture(): File {
        val bitmap = Bitmap.createBitmap(640, 900, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(214, 208, 196))
        val paint = Paint().apply { color = Color.rgb(96, 92, 84); strokeWidth = 10f }
        canvas.drawRect(140f, 260f, 500f, 760f, paint)
        val door = Paint().apply { color = Color.rgb(150, 145, 135) }
        canvas.drawRect(280f, 500f, 360f, 760f, door)
        val file = File.createTempFile("building_", ".jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return file
    }
}
