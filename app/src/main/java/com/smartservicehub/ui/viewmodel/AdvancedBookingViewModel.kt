package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.smartservicehub.data.model.Address
import com.smartservicehub.data.model.Booking
import com.smartservicehub.data.model.BookingStatus
import com.smartservicehub.data.model.PaymentStatus
import com.smartservicehub.data.models.Service
import com.smartservicehub.data.models.SubService
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.data.repository.OrderRepository
import com.smartservicehub.data.repository.ServiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingUiState(
    val currentStep: Int = 1, // 1: Details, 2: Slot, 3: Address, 4: Summary, 5: Success
    val selectedService: Service? = null,
    val selectedSubService: SubService? = null,
    val selectedDate: String = "",
    val selectedTime: String = "",
    val selectedAddress: Address? = null,
    val paymentMethod: String = "Cash on Delivery",
    val specialInstructions: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AdvancedBookingViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val orderRepository: OrderRepository,
    private val serviceRepository: ServiceRepository,
    private val application: android.app.Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun loadService(serviceId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = serviceRepository.getServiceById(serviceId)
            if (result.isSuccess) {
                _uiState.update { it.copy(selectedService = result.getOrNull(), isLoading = false) }
                loadSubServices(serviceId)
            } else {
                _uiState.update { it.copy(error = "Service not found", isLoading = false) }
            }
        }
    }

    private fun loadSubServices(serviceId: String) {
        viewModelScope.launch {
            val result = serviceRepository.getSubServices(serviceId)
            if (result.isSuccess) {
                _uiState.update { it.copy(selectedSubService = result.getOrNull()?.firstOrNull()) }
            }
        }
    }

    fun setStep(step: Int) {
        _uiState.update { it.copy(currentStep = step) }
    }

    fun selectDate(date: String) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun selectTime(time: String) {
        _uiState.update { it.copy(selectedTime = time) }
    }

    fun selectAddress(address: Address) {
        _uiState.update { it.copy(selectedAddress = address) }
    }

    fun setSpecialInstructions(text: String) {
        _uiState.update { it.copy(specialInstructions = text) }
    }

    fun setPaymentMethod(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun createBooking() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            try {
                val user = auth.currentUser
                if (user == null) {
                    _uiState.update { it.copy(error = "User not authenticated", isLoading = false) }
                    return@launch
                }

                val state = _uiState.value
                val bookingId = firestore.collection("orders").document().id
                
                val order = Order(
                    orderId = bookingId,
                    customerId = user.uid,
                    customerName = user.displayName ?: "Enterprise User",
                    providerId = "",
                    serviceType = state.selectedService?.name ?: "Professional Service",
                    latitude = state.selectedAddress?.latitude ?: 19.0760,
                    longitude = state.selectedAddress?.longitude ?: 72.8777,
                    pickupAddress = state.selectedAddress?.fullAddress ?: "Default Location",
                    status = OrderStatus.PENDING,
                    totalPrice = state.selectedService?.basePrice ?: 0.0,
                    createdAt = System.currentTimeMillis()
                )

                orderRepository.createOrder(order)
                
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        currentStep = 5 // Success step
                    )
                }
                
                // Trigger localized notification
                sendBookingNotification(state.selectedService?.name ?: "Service")
                
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = e.message ?: "Failed to create booking",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun sendBookingNotification(serviceName: String) {
        com.smartservicehub.data.utils.NotificationHelper.showBookingNotification(
            application,
            "Booking Confirmed! ✅",
            "Your booking for $serviceName has been successfully placed. A professional will arrive at your location as scheduled."
        )
    }

    fun resetBooking() {
        _uiState.value = BookingUiState()
    }
}
