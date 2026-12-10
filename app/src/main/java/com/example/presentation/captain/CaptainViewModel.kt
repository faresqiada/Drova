package com.example.presentation.captain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.di.ServiceLocator
import com.example.domain.model.*
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.CaptainRepository
import com.example.domain.repository.OrderRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

class CaptainViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
    private val captainRepository: CaptainRepository = ServiceLocator.captainRepository,
    private val orderRepository: OrderRepository = ServiceLocator.orderRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(CaptainMainTab.HOME)
    val selectedTab: StateFlow<CaptainMainTab> = _selectedTab.asStateFlow()

    private val _selectedHistoryTask = MutableStateFlow<DeliveryTask?>(null)
    val selectedHistoryTask: StateFlow<DeliveryTask?> = _selectedHistoryTask.asStateFlow()

    private val _showNotificationDialog = MutableStateFlow(false)
    val showNotificationDialog: StateFlow<Boolean> = _showNotificationDialog.asStateFlow()

    private val _payoutDialogState = MutableStateFlow(false)
    val payoutDialogState: StateFlow<Boolean> = _payoutDialogState.asStateFlow()

    private val _userFeedbackMessage = MutableStateFlow<String?>(null)
    val userFeedbackMessage: StateFlow<String?> = _userFeedbackMessage.asStateFlow()

    private val _pickupProofState = MutableStateFlow<PickupProofUiState>(PickupProofUiState.Idle)
    val pickupProofState: StateFlow<PickupProofUiState> = _pickupProofState.asStateFlow()

    val currentUser: StateFlow<User?> = authRepository.currentUser
    val isOnline: StateFlow<Boolean> = captainRepository.isOnline
    val captainMode: StateFlow<CaptainMode> = captainRepository.captainMode
    val earnings: StateFlow<CaptainEarnings> = captainRepository.earnings
    val shiftData: StateFlow<CaptainShiftData> = captainRepository.shiftData
    val availableTasks: StateFlow<List<DeliveryTask>> = captainRepository.availableTasks
    val queuedTasks: StateFlow<List<DeliveryTask>> = captainRepository.queuedTasks
    val activeTask: StateFlow<DeliveryTask?> = captainRepository.activeTask
    val completedTasks: StateFlow<List<DeliveryTask>> = captainRepository.completedTasks

    /** The trip he just closed, so «سلمت الطلب» visibly lands on the home page. */
    val justDelivered: StateFlow<DeliveryTask?> = captainRepository.justDelivered
    val transactions: StateFlow<List<CaptainTransaction>> = captainRepository.transactions
    val notifications: StateFlow<List<CaptainNotification>> = captainRepository.notifications
    val alternatePayoutPhone: StateFlow<String?> = captainRepository.alternatePayoutPhone

    val unreadNotificationsCount: StateFlow<Int> = captainRepository.notifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingRequestsCount: StateFlow<Int> = captainRepository.availableTasks.map { list ->
        list.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    /**
     * The trips he already collected from the restaurant. They are the only ones in "رحلتي":
     * an order he merely accepted is still on the way to the restaurant, not in his hand.
     */
    val pickedUpTasks: StateFlow<List<DeliveryTask>> =
        combine(activeTask, queuedTasks) { active, queued ->
            (listOfNotNull(active) + queued).filter {
                it.status == OrderStatus.PICKED_UP || it.status == OrderStatus.ON_THE_WAY
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** The trips he accepted and is riding to the restaurant for. They live on the home page. */
    val assignedTasks: StateFlow<List<DeliveryTask>> =
        combine(activeTask, queuedTasks) { active, queued ->
            (listOfNotNull(active) + queued).filter { it.status == OrderStatus.CAPTAIN_ASSIGNED }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _deliveryProofState = MutableStateFlow<DeliveryProofUiState>(DeliveryProofUiState.Idle)
    val deliveryProofState: StateFlow<DeliveryProofUiState> = _deliveryProofState.asStateFlow()

    // The card shows the invoice photo and the delivery proof photo before the captain confirms the
    // step they belong to, so both are kept per order until that confirmation.
    private val _invoicePhotos = MutableStateFlow<Map<String, File>>(emptyMap())
    val invoicePhotos: StateFlow<Map<String, File>> = _invoicePhotos.asStateFlow()

    private val _deliveryProofPhotos = MutableStateFlow<Map<String, File>>(emptyMap())
    val deliveryProofPhotos: StateFlow<Map<String, File>> = _deliveryProofPhotos.asStateFlow()

    /** Where the captain is on his trip: the card's field follows this. */
    val arrivalDistanceMeters: StateFlow<Double?> = captainRepository.arrivalDistanceMeters
    val arrivalConfirmed: StateFlow<Boolean> = captainRepository.arrivalConfirmed
    val cancellationRequest: StateFlow<CaptainCancellationRequest?> = captainRepository.cancellationRequest

    /** The photo of the invoice he took at the restaurant, shown on the card before he confirms. */
    fun setInvoicePhoto(orderId: String, imageFile: File) {
        _invoicePhotos.update { it + (orderId to imageFile) }
    }

    /** The photo of the building at the customer's door, shown on the card before he confirms. */
    fun setDeliveryProofPhoto(orderId: String, imageFile: File) {
        _deliveryProofPhotos.update { it + (orderId to imageFile) }
    }

    fun invoicePhotoFor(orderId: String): File? = _invoicePhotos.value[orderId]

    fun deliveryProofPhotoFor(orderId: String): File? = _deliveryProofPhotos.value[orderId]

    /** He pressed «وصلت المطعم»: the field turns into «استلمت الطلب». */
    fun confirmArrival(orderId: String) {
        viewModelScope.launch {
            if (!captainRepository.confirmArrival(orderId)) {
                _userFeedbackMessage.value = "لازم تكون في حدود ٢٠ متر من المطعم الأول"
            }
        }
    }

    /** He asked to be taken off the order; the reason is kept on it. */
    fun requestCancellation(orderId: String, reason: String) {
        viewModelScope.launch {
            val success = captainRepository.requestCancellation(orderId, reason)
            _userFeedbackMessage.value = if (success) {
                "تم رفع طلب الإلغاء"
            } else {
                "تعذر رفع طلب الإلغاء. جرّب تاني."
            }
        }
    }

    /** Closes the trip with the photo of the building the customer's address belongs to. */
    fun confirmDelivery(orderId: String, imageFile: File) {
        _deliveryProofState.value = DeliveryProofUiState.Uploading
        viewModelScope.launch {
            when (val result = captainRepository.confirmDelivery(orderId, imageFile)) {
                is DeliveryConfirmation.Success -> {
                    _deliveryProofState.value = DeliveryProofUiState.Success
                    _userFeedbackMessage.value = "تم تسليم الطلب وتأكيده بصورة العمارة"
                }
                is DeliveryConfirmation.Failure -> {
                    _deliveryProofState.value = DeliveryProofUiState.Failure(result.messageAr)
                    _userFeedbackMessage.value = result.messageAr
                }
            }
        }
    }

    fun clearDeliveryProofState() {
        _deliveryProofState.value = DeliveryProofUiState.Idle
    }

    fun setDeliveryProofFailure(messageAr: String) {
        _deliveryProofState.value = DeliveryProofUiState.Failure(messageAr)
        _userFeedbackMessage.value = messageAr
    }

    fun selectTab(tab: CaptainMainTab) {
        _selectedTab.value = tab
    }

    fun toggleOnline(online: Boolean) {
        viewModelScope.launch {
            captainRepository.toggleOnlineStatus(online)
            _userFeedbackMessage.value = if (online) "أنت الآن متصل وجاهز لاستقبال الطلبات" else "تم إيقاف الاتصال مؤقتاً"
        }
    }

    fun setCaptainMode(mode: CaptainMode, onComplete: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val success = captainRepository.setCaptainMode(mode)
            if (success) {
                _userFeedbackMessage.value = "تم التبديل إلى ${mode.titleAr}"
            } else {
                _userFeedbackMessage.value = "لا يمكن تبديل نظام العمل أثناء وجود رحلة جارية"
            }
            onComplete?.invoke(success)
        }
    }

    fun acceptTask(orderId: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val success = captainRepository.acceptTask(orderId)
            if (success) {
                // He stays where the card is: the trip he just took turns into the restaurant
                // location, its phone and «التوجه للمطعم». Sending him to «رحلتي», which only
                // holds food already in his hand, used to land him on an empty page right after
                // he accepted.
                _userFeedbackMessage.value = "تم قبول الطلب — توجه للمطعم واستلم الأوردر"
                onSuccess?.invoke()
            } else {
                _userFeedbackMessage.value = "تعذر قبول الطلب (تأكد من حالة الاتصال وعدم وجود طلب نشط)"
            }
        }
    }

    fun acceptOnTheWay(orderId: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val success = captainRepository.acceptOnTheWayTask(orderId)
            if (success) {
                _userFeedbackMessage.value = "تم إضافة الطلب في سكتك، هيبدأ بعد ما تخلّص الطلب الحالي"
                onSuccess?.invoke()
            } else {
                _userFeedbackMessage.value = "تعذر إضافة الطلب في سكتك"
            }
        }
    }

    fun rejectTask(orderId: String) {
        viewModelScope.launch {
            captainRepository.rejectTask(orderId)
            _userFeedbackMessage.value = "تم تخطي الطلب"
        }
    }

    fun confirmPickupWithProof(orderId: String, imageFile: File) {
        _pickupProofState.value = PickupProofUiState.Validating
        viewModelScope.launch {
            when (val result = captainRepository.confirmPickup(orderId, imageFile)) {
                is PickupProofConfirmation.Success -> {
                    _pickupProofState.value = PickupProofUiState.Success
                    _userFeedbackMessage.value = "تم التحقق من الإثبات وتأكيد استلام الطلب"
                }
                is PickupProofConfirmation.Failure -> {
                    _pickupProofState.value = PickupProofUiState.Failure(result.messageAr)
                    _userFeedbackMessage.value = result.messageAr
                }
            }
        }
    }

    fun clearPickupProofState() {
        _pickupProofState.value = PickupProofUiState.Idle
    }

    fun setPickupProofFailure(messageAr: String) {
        _pickupProofState.value = PickupProofUiState.Failure(messageAr)
        _userFeedbackMessage.value = messageAr
    }

    fun updateActiveTaskStatus(orderId: String, newStatus: OrderStatus, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            val success = captainRepository.updateTaskStatus(orderId, newStatus)
            if (success) {
                when (newStatus) {
                    OrderStatus.PICKED_UP -> _userFeedbackMessage.value = "تم تأكيد استلام الطلب من المطعم"
                    OrderStatus.ON_THE_WAY -> _userFeedbackMessage.value = "أنت الآن في الطريق إلى العميل"
                    OrderStatus.DELIVERED -> {
                        _userFeedbackMessage.value = "تم تسليم الطلب بنجاح وإيداع الأرباح في محفظتك"
                        _selectedTab.value = CaptainMainTab.HOME
                    }
                    else -> {}
                }
                onComplete?.invoke()
            } else {
                _userFeedbackMessage.value = "لا يمكن الانتقال لهذه المرحلة مباشرة"
            }
        }
    }

    fun requestPayout(
        amountEgp: Double,
        method: PayoutMethod,
        phone: String,
        saveAsAlternate: Boolean = false,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val success = captainRepository.requestPayout(amountEgp, method, phone)
            if (success && saveAsAlternate) {
                captainRepository.saveAlternatePayoutPhone(phone)
            }
            _userFeedbackMessage.value = if (success) {
                "تم إرسال طلب تحويل $amountEgp ج.م على ${method.labelAr}"
            } else {
                "تعذر إرسال الطلب — تأكد من الرصيد ووسيلة التحويل والرقم"
            }
            onResult(success)
        }
    }

    fun selectHistoryTask(task: DeliveryTask?) {
        _selectedHistoryTask.value = task
    }

    fun setNotificationDialogVisible(visible: Boolean) {
        _showNotificationDialog.value = visible
    }

    fun setPayoutDialogVisible(visible: Boolean) {
        _payoutDialogState.value = visible
    }

    fun markNotificationAsRead(id: String) {
        viewModelScope.launch {
            captainRepository.markNotificationAsRead(id)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            captainRepository.clearAllNotifications()
        }
    }

    fun clearFeedbackMessage() {
        _userFeedbackMessage.value = null
    }
}

sealed interface PickupProofUiState {
    data object Idle : PickupProofUiState
    data object Validating : PickupProofUiState
    data object Success : PickupProofUiState
    data class Failure(val messageAr: String) : PickupProofUiState
}

sealed interface DeliveryProofUiState {
    data object Idle : DeliveryProofUiState
    data object Uploading : DeliveryProofUiState
    data object Success : DeliveryProofUiState
    data class Failure(val messageAr: String) : DeliveryProofUiState
}
